package com.example.studentmanagement.student;

import com.example.studentmanagement.auth.AuthInterceptor;
import com.example.studentmanagement.auth.AuthenticatedUser;
import com.example.studentmanagement.auth.RequireRole;
import com.example.studentmanagement.auth.Role;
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
 * 学生档案接口：列表与写操作仅管理员可用，详情允许管理员或档案本人的学生账号读取。
 */
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    @RequireRole(Role.ADMIN)
    public PageResponse<StudentResponse> list(@Valid StudentQuery query) {
        return studentService.list(query);
    }

    @GetMapping("/{id}")
    public StudentDetailResponse get(@PathVariable Long id,
            @RequestAttribute(AuthInterceptor.CURRENT_USER) AuthenticatedUser currentUser) {
        return studentService.get(id, currentUser);
    }

    @PostMapping
    @RequireRole(Role.ADMIN)
    public ResponseEntity<StudentCreateResponse> create(@Valid @RequestBody StudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.create(request));
    }

    @PutMapping("/{id}")
    @RequireRole(Role.ADMIN)
    public StudentResponse update(@PathVariable Long id, @Valid @RequestBody StudentRequest request) {
        return studentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @RequireRole(Role.ADMIN)
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.ok().build();
    }
}
