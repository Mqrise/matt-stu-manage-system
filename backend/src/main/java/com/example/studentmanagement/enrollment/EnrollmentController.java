package com.example.studentmanagement.enrollment;

import com.example.studentmanagement.auth.AuthInterceptor;
import com.example.studentmanagement.auth.AuthenticatedUser;
import com.example.studentmanagement.auth.RequireRole;
import com.example.studentmanagement.auth.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 选课接口：选课与退课只允许学生本人操作，名单供管理员与开课教师读取。
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping("/offerings/{offeringId}/enrollments")
    @RequireRole(Role.STUDENT)
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse enroll(
            @PathVariable Long offeringId,
            @RequestAttribute(AuthInterceptor.CURRENT_USER) AuthenticatedUser user) {
        return enrollmentService.enroll(offeringId, user);
    }

    @GetMapping("/offerings/{offeringId}/enrollments")
    @RequireRole({Role.ADMIN, Role.TEACHER})
    public List<EnrollmentResponse> roster(
            @PathVariable Long offeringId,
            @RequestAttribute(AuthInterceptor.CURRENT_USER) AuthenticatedUser user) {
        return enrollmentService.roster(offeringId, user);
    }

    @GetMapping("/me/enrollments")
    @RequireRole(Role.STUDENT)
    public MyEnrollmentsResponse mine(@RequestAttribute(AuthInterceptor.CURRENT_USER) AuthenticatedUser user) {
        return enrollmentService.mine(user);
    }

    @DeleteMapping("/enrollments/{id}")
    @RequireRole(Role.STUDENT)
    public void drop(
            @PathVariable Long id,
            @RequestAttribute(AuthInterceptor.CURRENT_USER) AuthenticatedUser user) {
        enrollmentService.drop(id, user);
    }
}
