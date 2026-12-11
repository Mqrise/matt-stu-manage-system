package com.example.studentmanagement.classroom;

import com.example.studentmanagement.auth.AuthInterceptor;
import com.example.studentmanagement.auth.AuthenticatedUser;
import com.example.studentmanagement.auth.RequireRole;
import com.example.studentmanagement.auth.Role;
import com.example.studentmanagement.common.api.PageQuery;
import com.example.studentmanagement.common.api.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 班级管理接口：增删改查仅管理员可用，详情额外放行给该班级的学生本人。
 */
@RestController
@RequestMapping("/api/classes")
@RequireRole(Role.ADMIN)
@RequiredArgsConstructor
public class ClassroomController {

    private final ClassroomService classroomService;

    @GetMapping
    public PageResponse<ClassroomResponse> list(@Valid PageQuery query) {
        return classroomService.list(query);
    }

    @GetMapping("/{id}")
    @RequireRole({Role.ADMIN, Role.STUDENT})
    public ClassroomResponse get(@PathVariable Long id,
            @RequestAttribute(AuthInterceptor.CURRENT_USER) AuthenticatedUser currentUser) {
        return classroomService.get(id, currentUser);
    }

    @PostMapping
    public ResponseEntity<ClassroomResponse> create(@Valid @RequestBody ClassroomRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(classroomService.create(request));
    }

    @PutMapping("/{id}")
    public ClassroomResponse update(@PathVariable Long id, @Valid @RequestBody ClassroomRequest request) {
        return classroomService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        classroomService.delete(id);
        return ResponseEntity.ok().build();
    }
}
