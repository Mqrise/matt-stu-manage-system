package com.example.studentmanagement.enrollment;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.studentmanagement.auth.AuthenticatedUser;
import com.example.studentmanagement.auth.Role;
import com.example.studentmanagement.common.exception.ConflictException;
import com.example.studentmanagement.common.exception.ForbiddenException;
import com.example.studentmanagement.common.exception.ResourceNotFoundException;
import com.example.studentmanagement.offering.Offering;
import com.example.studentmanagement.offering.OfferingMapper;
import com.example.studentmanagement.offering.OfferingResponse;
import com.example.studentmanagement.offering.OfferingService;
import com.example.studentmanagement.student.Student;
import com.example.studentmanagement.student.StudentMapper;
import com.example.studentmanagement.term.Term;
import com.example.studentmanagement.term.TermMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 选课维护：只有学生可以为本人选课与退课，管理员与教师只读名单。
 * 学生身份由当前登录账号关联的学生档案决定，账号未绑定档案时视为越权。
 */
@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentMapper enrollmentMapper;

    private final OfferingMapper offeringMapper;

    private final StudentMapper studentMapper;

    private final TermMapper termMapper;

    private final OfferingService offeringService;

    public EnrollmentResponse enroll(Long offeringId, AuthenticatedUser currentUser) {
        Student student = requireStudent(currentUser);
        Offering offering = findOffering(offeringId);
        ensureTermOpen(offering);

        Enrollment existing = enrollmentMapper.selectIncludingDeleted(student.getId(), offeringId);
        if (existing != null && !Objects.equals(existing.getDeleted(), 1)) {
            throw new ConflictException("已选过该开课，不能重复选课");
        }

        Long enrolled = enrollmentMapper.selectCount(Wrappers.<Enrollment>lambdaQuery()
                .eq(Enrollment::getOfferingId, offeringId));
        if (enrolled != null && enrolled >= offering.getCapacity()) {
            throw new ConflictException("该开课已满，无法选课");
        }

        if (existing != null) {
            // 退课后复选：唯一键覆盖软删除行，只能恢复原记录
            enrollmentMapper.restoreIncludingDeleted(existing.getId());
            return toResponse(enrollmentMapper.selectById(existing.getId()), student);
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(student.getId());
        enrollment.setOfferingId(offeringId);
        enrollmentMapper.insert(enrollment);
        return toResponse(enrollmentMapper.selectById(enrollment.getId()), student);
    }

    /**
     * 退课：只允许学生退掉自己的选课记录；已有成绩的选课不可退课。
     */
    public void drop(Long enrollmentId, AuthenticatedUser currentUser) {
        Student student = requireStudent(currentUser);
        Enrollment enrollment = findEnrollment(enrollmentId);
        if (!Objects.equals(enrollment.getStudentId(), student.getId())) {
            throw new ForbiddenException("没有访问该资源的权限");
        }
        if (enrollment.getScore() != null) {
            throw new ConflictException("该选课已录入成绩，不能退课");
        }
        enrollmentMapper.deleteById(enrollmentId);
    }

    /**
     * 开课名单：管理员可读全部，教师只能读本人开课的名单。
     */
    public List<EnrollmentResponse> roster(Long offeringId, AuthenticatedUser currentUser) {
        Offering offering = findOffering(offeringId);
        if (currentUser.role() == Role.TEACHER && !Objects.equals(offering.getTeacherId(), currentUser.id())) {
            throw new ForbiddenException("没有访问该资源的权限");
        }
        List<Enrollment> enrollments = enrollmentMapper.selectList(Wrappers.<Enrollment>lambdaQuery()
                .eq(Enrollment::getOfferingId, offeringId)
                .orderByAsc(Enrollment::getId));
        if (enrollments.isEmpty()) {
            return List.of();
        }
        Set<Long> studentIds = enrollments.stream()
                .map(Enrollment::getStudentId)
                .collect(Collectors.toSet());
        Map<Long, Student> students = studentMapper.selectBatchIds(studentIds).stream()
                .collect(Collectors.toMap(Student::getId, Function.identity()));
        return enrollments.stream()
                .filter(enrollment -> students.containsKey(enrollment.getStudentId()))
                .map(enrollment -> toResponse(enrollment, students.get(enrollment.getStudentId())))
                .collect(Collectors.toList());
    }

    /**
     * 学生详情用：按学生汇总选课与成绩，成绩为 null 表示待录入。
     */
    public List<EnrollmentSummary> summariesOf(Long studentId) {
        List<Enrollment> enrollments = enrollmentMapper.selectList(Wrappers.<Enrollment>lambdaQuery()
                .eq(Enrollment::getStudentId, studentId)
                .orderByAsc(Enrollment::getId));
        if (enrollments.isEmpty()) {
            return List.of();
        }
        Set<Long> offeringIds = enrollments.stream()
                .map(Enrollment::getOfferingId)
                .collect(Collectors.toSet());
        Map<Long, OfferingResponse> described = offeringService.describe(
                        offeringMapper.selectBatchIds(offeringIds))
                .stream()
                .collect(Collectors.toMap(OfferingResponse::id, Function.identity()));
        return enrollments.stream()
                .filter(enrollment -> described.containsKey(enrollment.getOfferingId()))
                .map(enrollment -> {
                    OfferingResponse offering = described.get(enrollment.getOfferingId());
                    return new EnrollmentSummary(
                            offering.id(),
                            offering.courseCode(),
                            offering.courseName(),
                            offering.termName(),
                            enrollment.getScore());
                })
                .collect(Collectors.toList());
    }

    /**
     * 我的选课：按学期是否结束把已选记录分成「已选」与「历史」，
     * 「可选」列出学期未结束且本人尚未选的开课，带容量与是否已满。
     */
    public MyEnrollmentsResponse mine(AuthenticatedUser currentUser) {
        Student student = requireStudent(currentUser);
        LocalDate today = LocalDate.now();

        List<Enrollment> enrollments = enrollmentMapper.selectList(Wrappers.<Enrollment>lambdaQuery()
                .eq(Enrollment::getStudentId, student.getId())
                .orderByAsc(Enrollment::getId));
        Set<Long> enrolledOfferingIds = enrollments.stream()
                .map(Enrollment::getOfferingId)
                .collect(Collectors.toSet());
        Map<Long, Offering> enrolledOfferings = enrolledOfferingIds.isEmpty()
                ? Map.of()
                : offeringMapper.selectBatchIds(enrolledOfferingIds).stream()
                        .collect(Collectors.toMap(Offering::getId, Function.identity()));
        Map<Long, OfferingResponse> described = enrolledOfferings.isEmpty()
                ? Map.of()
                : offeringService.describe(new ArrayList<>(enrolledOfferings.values())).stream()
                        .collect(Collectors.toMap(OfferingResponse::id, Function.identity()));
        Map<Long, LocalDate> termEndDates = termEndDates(enrolledOfferings.values());

        List<MyEnrollmentItem> enrolled = new ArrayList<>();
        List<MyEnrollmentItem> history = new ArrayList<>();
        for (Enrollment enrollment : enrollments) {
            Offering offering = enrolledOfferings.get(enrollment.getOfferingId());
            if (offering == null) {
                continue;
            }
            MyEnrollmentItem item = new MyEnrollmentItem(
                    enrollment.getId(), enrollment.getCreatedAt(), described.get(offering.getId()));
            LocalDate endDate = termEndDates.get(offering.getTermId());
            if (endDate != null && endDate.isBefore(today)) {
                history.add(item);
            } else {
                enrolled.add(item);
            }
        }
        return new MyEnrollmentsResponse(enrolled, available(enrolledOfferingIds, today), history);
    }

    private List<MyEnrollmentItem> available(Set<Long> enrolledOfferingIds, LocalDate today) {
        Set<Long> openTermIds = termMapper.selectList(Wrappers.<Term>lambdaQuery()
                        .ge(Term::getEndDate, today))
                .stream()
                .map(Term::getId)
                .collect(Collectors.toSet());
        if (openTermIds.isEmpty()) {
            return List.of();
        }
        List<Offering> offerings = offeringMapper.selectList(Wrappers.<Offering>lambdaQuery()
                .in(Offering::getTermId, openTermIds)
                .notIn(!enrolledOfferingIds.isEmpty(), Offering::getId, enrolledOfferingIds)
                .orderByAsc(Offering::getId));
        return offeringService.describe(offerings).stream()
                .map(offering -> new MyEnrollmentItem(null, null, offering))
                .collect(Collectors.toList());
    }

    private Map<Long, LocalDate> termEndDates(Collection<Offering> offerings) {
        Set<Long> termIds = offerings.stream()
                .map(Offering::getTermId)
                .collect(Collectors.toSet());
        if (termIds.isEmpty()) {
            return Map.of();
        }
        return termMapper.selectBatchIds(termIds).stream()
                .collect(Collectors.toMap(Term::getId, Term::getEndDate));
    }

    private Enrollment findEnrollment(Long enrollmentId) {
        Enrollment enrollment = enrollmentMapper.selectById(enrollmentId);
        if (enrollment == null) {
            throw new ResourceNotFoundException("选课记录不存在");
        }
        return enrollment;
    }

    private Offering findOffering(Long offeringId) {
        Offering offering = offeringMapper.selectById(offeringId);
        if (offering == null) {
            throw new ResourceNotFoundException("开课不存在");
        }
        return offering;
    }

    /**
     * 选课只允许学期未结束的开课：学期结束日期早于今天时返回 409。
     */
    private void ensureTermOpen(Offering offering) {
        Term term = termMapper.selectById(offering.getTermId());
        if (term != null && term.getEndDate().isBefore(LocalDate.now())) {
            throw new ConflictException("该开课所属学期已结束，无法选课");
        }
    }

    /**
     * 当前账号对应的学生档案：学生只能操作自己的选课记录，成绩接口同样复用它。
     */
    Student requireStudent(AuthenticatedUser currentUser) {
        List<Student> students = studentMapper.selectList(Wrappers.<Student>lambdaQuery()
                .eq(Student::getUserAccountId, currentUser.id()));
        if (students.isEmpty()) {
            throw new ForbiddenException("当前账号未绑定学生档案");
        }
        return students.get(0);
    }

    private EnrollmentResponse toResponse(Enrollment enrollment, Student student) {
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getOfferingId(),
                student.getId(),
                student.getStudentNo(),
                student.getName(),
                enrollment.getCreatedAt());
    }
}
