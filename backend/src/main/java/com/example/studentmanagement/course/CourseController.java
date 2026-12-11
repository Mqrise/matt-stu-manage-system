package com.example.studentmanagement.course;

import com.example.studentmanagement.auth.RequireRole;
import com.example.studentmanagement.auth.Role;
import com.example.studentmanagement.common.api.PageQuery;
import com.example.studentmanagement.common.api.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 课程接口：所有已登录角色可读，仅管理员可写。
 */
@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @GetMapping
    @RequireRole({Role.ADMIN, Role.TEACHER, Role.STUDENT})
    public PageResponse<CourseResponse> list(@Valid PageQuery pageQuery,
                                             @RequestParam(required = false) String keyword) {
        return courseService.list(pageQuery, keyword);
    }

    @GetMapping("/{id}")
    @RequireRole({Role.ADMIN, Role.TEACHER, Role.STUDENT})
    public CourseResponse detail(@PathVariable Long id) {
        return courseService.get(id);
    }

    @PostMapping
    @RequireRole(Role.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse create(@Valid @RequestBody CourseRequest request) {
        return courseService.create(request);
    }

    @PutMapping("/{id}")
    @RequireRole(Role.ADMIN)
    public CourseResponse update(@PathVariable Long id, @Valid @RequestBody CourseRequest request) {
        return courseService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @RequireRole(Role.ADMIN)
    public void delete(@PathVariable Long id) {
        courseService.delete(id);
    }
}
