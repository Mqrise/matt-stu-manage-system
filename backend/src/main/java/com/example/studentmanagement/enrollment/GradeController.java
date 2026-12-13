package com.example.studentmanagement.enrollment;

import com.example.studentmanagement.auth.AuthInterceptor;
import com.example.studentmanagement.auth.AuthenticatedUser;
import com.example.studentmanagement.auth.RequireRole;
import com.example.studentmanagement.auth.Role;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 成绩接口：教师为本人开课批量录入成绩，管理员与教师读开课成绩单，学生只读自己的成绩。
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class GradeController {

    private final GradeService gradeService;

    @PutMapping("/offerings/{offeringId}/grades")
    @RequireRole(Role.TEACHER)
    public List<GradeItemResponse> submit(
            @PathVariable Long offeringId,
            @Valid @RequestBody GradeRequest request,
            @RequestAttribute(AuthInterceptor.CURRENT_USER) AuthenticatedUser user) {
        return gradeService.submit(offeringId, request, user);
    }

    @GetMapping("/offerings/{offeringId}/grades")
    @RequireRole({Role.ADMIN, Role.TEACHER})
    public List<GradeItemResponse> roster(
            @PathVariable Long offeringId,
            @RequestAttribute(AuthInterceptor.CURRENT_USER) AuthenticatedUser user) {
        return gradeService.roster(offeringId, user);
    }

    @GetMapping("/me/grades")
    @RequireRole(Role.STUDENT)
    public List<MyGradeItem> mine(@RequestAttribute(AuthInterceptor.CURRENT_USER) AuthenticatedUser user) {
        return gradeService.mine(user);
    }
}
