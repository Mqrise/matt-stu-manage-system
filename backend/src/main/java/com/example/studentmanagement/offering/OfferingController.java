package com.example.studentmanagement.offering;

import com.example.studentmanagement.auth.AuthInterceptor;
import com.example.studentmanagement.auth.AuthenticatedUser;
import com.example.studentmanagement.auth.RequireRole;
import com.example.studentmanagement.auth.Role;
import com.example.studentmanagement.common.api.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 开课接口：管理员可增删改查，教师只能读取自己的开课，学生可读取开课列表。
 */
@RestController
@RequestMapping("/api/offerings")
@RequiredArgsConstructor
public class OfferingController {

    private final OfferingService offeringService;

    @GetMapping
    @RequireRole({Role.ADMIN, Role.TEACHER, Role.STUDENT})
    public PageResponse<OfferingResponse> list(
            @Valid OfferingQuery query,
            @RequestAttribute(AuthInterceptor.CURRENT_USER) AuthenticatedUser user) {
        return offeringService.list(query, user);
    }

    @GetMapping("/{id}")
    @RequireRole({Role.ADMIN, Role.TEACHER, Role.STUDENT})
    public OfferingResponse detail(
            @PathVariable Long id,
            @RequestAttribute(AuthInterceptor.CURRENT_USER) AuthenticatedUser user) {
        return offeringService.get(id, user);
    }

    @PostMapping
    @RequireRole(Role.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public OfferingResponse create(@Valid @RequestBody OfferingRequest request) {
        return offeringService.create(request);
    }

    @PutMapping("/{id}")
    @RequireRole(Role.ADMIN)
    public OfferingResponse update(@PathVariable Long id, @Valid @RequestBody OfferingRequest request) {
        return offeringService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @RequireRole(Role.ADMIN)
    public void delete(@PathVariable Long id) {
        offeringService.delete(id);
    }
}
