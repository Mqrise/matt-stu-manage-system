package com.example.studentmanagement.term;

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
 * 学期接口：所有已登录角色可读，仅管理员可写。
 */
@RestController
@RequestMapping("/api/terms")
@RequiredArgsConstructor
public class TermController {

    private final TermService termService;

    @GetMapping
    @RequireRole({Role.ADMIN, Role.TEACHER, Role.STUDENT})
    public PageResponse<TermResponse> list(@Valid PageQuery pageQuery,
                                           @RequestParam(required = false) String keyword) {
        return termService.list(pageQuery, keyword);
    }

    @GetMapping("/{id}")
    @RequireRole({Role.ADMIN, Role.TEACHER, Role.STUDENT})
    public TermResponse detail(@PathVariable Long id) {
        return termService.get(id);
    }

    @PostMapping
    @RequireRole(Role.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public TermResponse create(@Valid @RequestBody TermRequest request) {
        return termService.create(request);
    }

    @PutMapping("/{id}")
    @RequireRole(Role.ADMIN)
    public TermResponse update(@PathVariable Long id, @Valid @RequestBody TermRequest request) {
        return termService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @RequireRole(Role.ADMIN)
    public void delete(@PathVariable Long id) {
        termService.delete(id);
    }
}
