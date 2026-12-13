package com.example.studentmanagement.offering;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.studentmanagement.auth.AuthenticatedUser;
import com.example.studentmanagement.auth.Role;
import com.example.studentmanagement.auth.UserAccount;
import com.example.studentmanagement.auth.UserAccountMapper;
import com.example.studentmanagement.common.api.PageResponse;
import com.example.studentmanagement.common.api.SortWhitelist;
import com.example.studentmanagement.common.exception.ConflictException;
import com.example.studentmanagement.common.exception.ForbiddenException;
import com.example.studentmanagement.common.exception.ResourceNotFoundException;
import com.example.studentmanagement.course.Course;
import com.example.studentmanagement.course.CourseMapper;
import com.example.studentmanagement.enrollment.Enrollment;
import com.example.studentmanagement.enrollment.EnrollmentMapper;
import com.example.studentmanagement.term.Term;
import com.example.studentmanagement.term.TermMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 开课维护：管理员可读写全部开课，教师只能读取自己的开课，学生可读全部。
 * 已选人数按选课表实时统计。
 */
@Service
@RequiredArgsConstructor
public class OfferingService {

    /** 开课列表允许的排序字段（课程名、学期名等联表字段不参与排序）。 */
    private static final Map<String, SFunction<Offering, ?>> SORTS = Map.of(
            "id", Offering::getId,
            "capacity", Offering::getCapacity);

    private final OfferingMapper offeringMapper;

    private final CourseMapper courseMapper;

    private final TermMapper termMapper;

    private final UserAccountMapper userAccountMapper;

    private final EnrollmentMapper enrollmentMapper;

    public PageResponse<OfferingResponse> list(OfferingQuery query, AuthenticatedUser currentUser) {
        Long teacherId = currentUser.role() == Role.TEACHER ? currentUser.id() : query.getTeacherId();
        LambdaQueryWrapper<Offering> wrapper = Wrappers.<Offering>lambdaQuery()
                .eq(query.getCourseId() != null, Offering::getCourseId, query.getCourseId())
                .eq(query.getTermId() != null, Offering::getTermId, query.getTermId())
                .eq(teacherId != null, Offering::getTeacherId, teacherId);
        SortWhitelist.apply(wrapper, query, SORTS, Offering::getId);
        IPage<Offering> page = offeringMapper.selectPage(
                new Page<>(query.getPage(), query.getSize()), wrapper);
        return new PageResponse<>(
                page.getTotal(), page.getCurrent(), page.getSize(), describe(page.getRecords()));
    }

    public OfferingResponse get(Long id, AuthenticatedUser currentUser) {
        Offering offering = find(id);
        if (currentUser.role() == Role.TEACHER && !Objects.equals(offering.getTeacherId(), currentUser.id())) {
            throw new ForbiddenException("没有访问该资源的权限");
        }
        return describe(offering);
    }

    public OfferingResponse create(OfferingRequest request) {
        ensureReferences(request);
        ensureUnique(request.courseId(), request.termId(), request.teacherId(), null);
        Offering offering = new Offering();
        apply(offering, request);
        offeringMapper.insert(offering);
        return describe(offering);
    }

    public OfferingResponse update(Long id, OfferingRequest request) {
        Offering offering = find(id);
        ensureReferences(request);
        ensureUnique(request.courseId(), request.termId(), request.teacherId(), id);
        apply(offering, request);
        offeringMapper.updateById(offering);
        return describe(offering);
    }

    public void delete(Long id) {
        find(id);
        offeringMapper.deleteById(id);
    }

    private Offering find(Long id) {
        Offering offering = offeringMapper.selectById(id);
        if (offering == null) {
            throw new ResourceNotFoundException("开课不存在");
        }
        return offering;
    }

    private void apply(Offering offering, OfferingRequest request) {
        offering.setCourseId(request.courseId());
        offering.setTermId(request.termId());
        offering.setTeacherId(request.teacherId());
        offering.setCapacity(request.capacity());
    }

    private void ensureReferences(OfferingRequest request) {
        if (courseMapper.selectById(request.courseId()) == null) {
            throw new ResourceNotFoundException("课程不存在");
        }
        if (termMapper.selectById(request.termId()) == null) {
            throw new ResourceNotFoundException("学期不存在");
        }
        UserAccount teacher = userAccountMapper.selectById(request.teacherId());
        if (teacher == null || teacher.getRole() != Role.TEACHER) {
            throw new ResourceNotFoundException("教师不存在");
        }
    }

    private void ensureUnique(Long courseId, Long termId, Long teacherId, Long excludeId) {
        Long duplicated = offeringMapper.selectCount(Wrappers.<Offering>lambdaQuery()
                .eq(Offering::getCourseId, courseId)
                .eq(Offering::getTermId, termId)
                .eq(Offering::getTeacherId, teacherId)
                .ne(excludeId != null, Offering::getId, excludeId));
        if (duplicated > 0) {
            throw new ConflictException("该教师在该学期已开此课程");
        }
    }

    /**
     * 供选课接口复用：批量补全开课的课程、学期、教师与已选人数信息。
     */
    public List<OfferingResponse> describe(List<Offering> offerings) {
        if (offerings.isEmpty()) {
            return List.of();
        }
        Map<Long, Course> courses = byId(courseMapper.selectBatchIds(
                ids(offerings, Offering::getCourseId)), Course::getId);
        Map<Long, Term> terms = byId(termMapper.selectBatchIds(
                ids(offerings, Offering::getTermId)), Term::getId);
        Map<Long, UserAccount> teachers = byId(userAccountMapper.selectBatchIds(
                ids(offerings, Offering::getTeacherId)), UserAccount::getId);
        Map<Long, Integer> enrolledCounts = enrolledCounts(offerings);

        return offerings.stream()
                .map(offering -> toResponse(offering, courses, terms, teachers, enrolledCounts))
                .collect(Collectors.toList());
    }

    public OfferingResponse describe(Offering offering) {
        return describe(List.of(offering)).get(0);
    }

    /**
     * 按开课统计已选人数：一次查询取回本次涉及的全部选课记录，避免逐条 count。
     */
    private Map<Long, Integer> enrolledCounts(List<Offering> offerings) {
        Set<Long> offeringIds = ids(offerings, Offering::getId);
        if (offeringIds.isEmpty()) {
            return Map.of();
        }
        return enrollmentMapper.selectList(Wrappers.<Enrollment>lambdaQuery()
                        .select(Enrollment::getOfferingId)
                        .in(Enrollment::getOfferingId, offeringIds))
                .stream()
                .collect(Collectors.groupingBy(Enrollment::getOfferingId, Collectors.counting()))
                .entrySet()
                .stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().intValue()));
    }

    private OfferingResponse toResponse(Offering offering,
                                        Map<Long, Course> courses,
                                        Map<Long, Term> terms,
                                        Map<Long, UserAccount> teachers,
                                        Map<Long, Integer> enrolledCounts) {
        Course course = courses.get(offering.getCourseId());
        Term term = terms.get(offering.getTermId());
        UserAccount teacher = teachers.get(offering.getTeacherId());
        int enrolled = enrolledCounts.getOrDefault(offering.getId(), 0);
        return new OfferingResponse(
                offering.getId(),
                offering.getCourseId(),
                course != null ? course.getCode() : null,
                course != null ? course.getName() : null,
                course != null ? course.getCredits() : null,
                offering.getTermId(),
                term != null ? term.getName() : null,
                offering.getTeacherId(),
                teacher != null ? teacher.getDisplayName() : null,
                offering.getCapacity(),
                enrolled,
                enrolled >= offering.getCapacity());
    }

    private static Set<Long> ids(List<Offering> offerings, Function<Offering, Long> getter) {
        return offerings.stream().map(getter).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    private static <T> Map<Long, T> byId(List<T> records, Function<T, Long> idGetter) {
        return records.stream().collect(Collectors.toMap(idGetter, Function.identity()));
    }
}
