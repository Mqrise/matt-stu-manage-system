package com.example.studentmanagement.offering;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.studentmanagement.auth.AuthenticatedUser;
import com.example.studentmanagement.auth.Role;
import com.example.studentmanagement.auth.UserAccount;
import com.example.studentmanagement.auth.UserAccountMapper;
import com.example.studentmanagement.common.api.PageResponse;
import com.example.studentmanagement.common.exception.ConflictException;
import com.example.studentmanagement.common.exception.ForbiddenException;
import com.example.studentmanagement.common.exception.ResourceNotFoundException;
import com.example.studentmanagement.course.Course;
import com.example.studentmanagement.course.CourseMapper;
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
 * 已选人数依赖选课表（工单 07），当前固定返回 0。
 */
@Service
@RequiredArgsConstructor
public class OfferingService {

    /** 选课表建立前已选人数的占位值。 */
    private static final int ENROLLED_PLACEHOLDER = 0;

    private final OfferingMapper offeringMapper;

    private final CourseMapper courseMapper;

    private final TermMapper termMapper;

    private final UserAccountMapper userAccountMapper;

    public PageResponse<OfferingResponse> list(OfferingQuery query, AuthenticatedUser currentUser) {
        Long teacherId = currentUser.role() == Role.TEACHER ? currentUser.id() : query.getTeacherId();
        LambdaQueryWrapper<Offering> wrapper = Wrappers.<Offering>lambdaQuery()
                .eq(query.getCourseId() != null, Offering::getCourseId, query.getCourseId())
                .eq(query.getTermId() != null, Offering::getTermId, query.getTermId())
                .eq(teacherId != null, Offering::getTeacherId, teacherId)
                .orderByAsc(Offering::getId);
        IPage<Offering> page = offeringMapper.selectPage(
                new Page<>(query.getPage(), query.getSize()), wrapper);
        return new PageResponse<>(
                page.getTotal(), page.getCurrent(), page.getSize(), toResponses(page.getRecords()));
    }

    public OfferingResponse get(Long id, AuthenticatedUser currentUser) {
        Offering offering = find(id);
        if (currentUser.role() == Role.TEACHER && !Objects.equals(offering.getTeacherId(), currentUser.id())) {
            throw new ForbiddenException("没有访问该资源的权限");
        }
        return toResponses(List.of(offering)).get(0);
    }

    public OfferingResponse create(OfferingRequest request) {
        ensureReferences(request);
        ensureUnique(request.courseId(), request.termId(), request.teacherId(), null);
        Offering offering = new Offering();
        apply(offering, request);
        offeringMapper.insert(offering);
        return toResponses(List.of(offering)).get(0);
    }

    public OfferingResponse update(Long id, OfferingRequest request) {
        Offering offering = find(id);
        ensureReferences(request);
        ensureUnique(request.courseId(), request.termId(), request.teacherId(), id);
        apply(offering, request);
        offeringMapper.updateById(offering);
        return toResponses(List.of(offering)).get(0);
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

    private List<OfferingResponse> toResponses(List<Offering> offerings) {
        if (offerings.isEmpty()) {
            return List.of();
        }
        Map<Long, Course> courses = byId(courseMapper.selectBatchIds(
                ids(offerings, Offering::getCourseId)), Course::getId);
        Map<Long, Term> terms = byId(termMapper.selectBatchIds(
                ids(offerings, Offering::getTermId)), Term::getId);
        Map<Long, UserAccount> teachers = byId(userAccountMapper.selectBatchIds(
                ids(offerings, Offering::getTeacherId)), UserAccount::getId);

        return offerings.stream()
                .map(offering -> toResponse(offering, courses, terms, teachers))
                .collect(Collectors.toList());
    }

    private OfferingResponse toResponse(Offering offering,
                                        Map<Long, Course> courses,
                                        Map<Long, Term> terms,
                                        Map<Long, UserAccount> teachers) {
        Course course = courses.get(offering.getCourseId());
        Term term = terms.get(offering.getTermId());
        UserAccount teacher = teachers.get(offering.getTeacherId());
        int enrolled = ENROLLED_PLACEHOLDER;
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
