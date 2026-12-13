package com.example.studentmanagement.enrollment;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.studentmanagement.auth.AuthenticatedUser;
import com.example.studentmanagement.auth.Role;
import com.example.studentmanagement.common.exception.ForbiddenException;
import com.example.studentmanagement.common.exception.ResourceNotFoundException;
import com.example.studentmanagement.offering.Offering;
import com.example.studentmanagement.offering.OfferingMapper;
import com.example.studentmanagement.offering.OfferingResponse;
import com.example.studentmanagement.offering.OfferingService;
import com.example.studentmanagement.student.Student;
import com.example.studentmanagement.student.StudentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 成绩维护：成绩挂在选课记录上，教师只能录入本人开课的成绩，管理员只读全部，学生只读自己的。
 */
@Service
@RequiredArgsConstructor
public class GradeService {

    private final EnrollmentMapper enrollmentMapper;

    private final OfferingMapper offeringMapper;

    private final StudentMapper studentMapper;

    private final OfferingService offeringService;

    private final EnrollmentService enrollmentService;

    /**
     * 批量提交成绩：先定位全部选课记录再统一写入，批量中任一学生不在该开课名单时整批不落库；
     * 成绩覆盖写入，不保留历史。
     */
    @Transactional
    public List<GradeItemResponse> submit(Long offeringId, GradeRequest request, AuthenticatedUser currentUser) {
        Offering offering = findOffering(offeringId);
        if (currentUser.role() != Role.TEACHER || !Objects.equals(offering.getTeacherId(), currentUser.id())) {
            throw new ForbiddenException("没有访问该资源的权限");
        }
        List<GradeRequest.GradeItem> items = request.grades();
        List<Enrollment> targets = new ArrayList<>(items.size());
        for (GradeRequest.GradeItem item : items) {
            targets.add(findEnrollment(offeringId, item.studentId()));
        }
        for (int index = 0; index < items.size(); index++) {
            Enrollment update = new Enrollment();
            update.setId(targets.get(index).getId());
            update.setScore(items.get(index).score());
            enrollmentMapper.updateById(update);
        }
        return roster(offeringId);
    }

    /**
     * 开课成绩单：管理员可读全部，教师只能读本人开课，学生不在允许范围内。
     */
    public List<GradeItemResponse> roster(Long offeringId, AuthenticatedUser currentUser) {
        Offering offering = findOffering(offeringId);
        if (currentUser.role() == Role.TEACHER && !Objects.equals(offering.getTeacherId(), currentUser.id())) {
            throw new ForbiddenException("没有访问该资源的权限");
        }
        return roster(offeringId);
    }

    /**
     * 我的成绩：只返回当前账号关联学生档案的选课记录，待录入的成绩为 null。
     */
    public List<MyGradeItem> mine(AuthenticatedUser currentUser) {
        Student student = enrollmentService.requireStudent(currentUser);
        List<Enrollment> enrollments = enrollmentMapper.selectList(Wrappers.<Enrollment>lambdaQuery()
                .eq(Enrollment::getStudentId, student.getId())
                .orderByAsc(Enrollment::getId));
        if (enrollments.isEmpty()) {
            return List.of();
        }
        Set<Long> offeringIds = enrollments.stream()
                .map(Enrollment::getOfferingId)
                .collect(Collectors.toSet());
        Map<Long, OfferingResponse> described = offeringService.describe(
                        new ArrayList<>(offeringMapper.selectBatchIds(offeringIds)))
                .stream()
                .collect(Collectors.toMap(OfferingResponse::id, Function.identity()));
        return enrollments.stream()
                .filter(enrollment -> described.containsKey(enrollment.getOfferingId()))
                .map(enrollment -> toItem(enrollment, described.get(enrollment.getOfferingId())))
                .collect(Collectors.toList());
    }

    private List<GradeItemResponse> roster(Long offeringId) {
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
                .map(enrollment -> {
                    Student student = students.get(enrollment.getStudentId());
                    return new GradeItemResponse(
                            enrollment.getId(),
                            student.getId(),
                            student.getStudentNo(),
                            student.getName(),
                            enrollment.getScore());
                })
                .collect(Collectors.toList());
    }

    private MyGradeItem toItem(Enrollment enrollment, OfferingResponse offering) {
        return new MyGradeItem(
                enrollment.getId(),
                offering.id(),
                offering.courseCode(),
                offering.courseName(),
                offering.credits(),
                offering.termName(),
                offering.teacherName(),
                enrollment.getScore());
    }

    private Enrollment findEnrollment(Long offeringId, Long studentId) {
        Enrollment enrollment = enrollmentMapper.selectOne(Wrappers.<Enrollment>lambdaQuery()
                .eq(Enrollment::getOfferingId, offeringId)
                .eq(Enrollment::getStudentId, studentId));
        if (enrollment == null) {
            throw new ResourceNotFoundException("该学生未选此开课");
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
}
