package com.example.studentmanagement.course;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.studentmanagement.common.api.PageQuery;
import com.example.studentmanagement.common.api.PageResponse;
import com.example.studentmanagement.common.api.SortWhitelist;
import com.example.studentmanagement.common.exception.ConflictException;
import com.example.studentmanagement.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;

/**
 * 课程的增删改查：课程编号唯一，重复时返回 409；不存在时返回 404。
 */
@Service
@RequiredArgsConstructor
public class CourseService {

    /** 课程列表允许的排序字段。 */
    private static final Map<String, SFunction<Course, ?>> SORTS = Map.of(
            "id", Course::getId,
            "code", Course::getCode,
            "name", Course::getName,
            "credits", Course::getCredits);

    private final CourseMapper courseMapper;

    public PageResponse<CourseResponse> list(PageQuery pageQuery, String keyword) {
        LambdaQueryWrapper<Course> wrapper = Wrappers.lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            String trimmed = keyword.trim();
            wrapper.and(condition -> condition
                    .like(Course::getCode, trimmed)
                    .or()
                    .like(Course::getName, trimmed));
        }
        SortWhitelist.apply(wrapper, pageQuery, SORTS, Course::getId);
        IPage<Course> page = courseMapper.selectPage(
                new Page<>(pageQuery.getPage(), pageQuery.getSize()), wrapper);
        return PageResponse.from(page.convert(CourseResponse::from));
    }

    public CourseResponse get(Long id) {
        return CourseResponse.from(findExisting(id));
    }

    public CourseResponse create(CourseRequest request) {
        ensureCodeAvailable(request.code().trim(), null);
        Course course = new Course();
        course.setCode(request.code().trim());
        course.setName(request.name().trim());
        course.setCredits(request.credits());
        courseMapper.insert(course);
        return CourseResponse.from(course);
    }

    public CourseResponse update(Long id, CourseRequest request) {
        Course course = findExisting(id);
        ensureCodeAvailable(request.code().trim(), id);
        course.setCode(request.code().trim());
        course.setName(request.name().trim());
        course.setCredits(request.credits());
        courseMapper.updateById(course);
        return CourseResponse.from(course);
    }

    public void delete(Long id) {
        findExisting(id);
        courseMapper.deleteById(id);
    }

    private Course findExisting(Long id) {
        Course course = courseMapper.selectById(id);
        if (course == null) {
            throw new ResourceNotFoundException("课程不存在");
        }
        return course;
    }

    private void ensureCodeAvailable(String code, Long excludeId) {
        LambdaQueryWrapper<Course> wrapper = Wrappers.<Course>lambdaQuery().eq(Course::getCode, code);
        if (excludeId != null) {
            wrapper.ne(Course::getId, excludeId);
        }
        if (courseMapper.selectCount(wrapper) > 0) {
            throw new ConflictException("课程编号已存在");
        }
    }
}
