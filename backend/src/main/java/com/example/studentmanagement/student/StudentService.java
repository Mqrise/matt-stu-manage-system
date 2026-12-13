package com.example.studentmanagement.student;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.studentmanagement.auth.AuthenticatedUser;
import com.example.studentmanagement.auth.Role;
import com.example.studentmanagement.auth.UserAccount;
import com.example.studentmanagement.auth.UserAccountMapper;
import com.example.studentmanagement.classroom.Classroom;
import com.example.studentmanagement.classroom.ClassroomMapper;
import com.example.studentmanagement.common.api.PageResponse;
import com.example.studentmanagement.common.api.SortWhitelist;
import com.example.studentmanagement.common.exception.ConflictException;
import com.example.studentmanagement.common.exception.ForbiddenException;
import com.example.studentmanagement.common.exception.InvalidParameterException;
import com.example.studentmanagement.common.exception.ResourceNotFoundException;
import com.example.studentmanagement.enrollment.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 学生档案维护：管理员可读写全部档案，学生只能读取与自己账号关联的档案。
 */
@Service
@RequiredArgsConstructor
public class StudentService {

    /** 学生列表允许的排序字段。 */
    private static final Map<String, SFunction<Student, ?>> SORTS = Map.of(
            "id", Student::getId,
            "studentNo", Student::getStudentNo,
            "name", Student::getName,
            "status", Student::getStatus,
            "enrollmentDate", Student::getEnrollmentDate,
            "createdAt", Student::getCreatedAt);

    private final StudentMapper studentMapper;

    private final ClassroomMapper classroomMapper;

    private final UserAccountMapper userAccountMapper;

    private final EnrollmentService enrollmentService;

    public PageResponse<StudentResponse> list(StudentQuery query) {
        LambdaQueryWrapper<Student> wrapper = Wrappers.<Student>lambdaQuery();
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(condition -> condition
                    .like(Student::getName, keyword)
                    .or()
                    .like(Student::getStudentNo, keyword));
        }
        wrapper.eq(query.getClassId() != null, Student::getClassId, query.getClassId());
        wrapper.eq(query.getStatus() != null, Student::getStatus, query.getStatus());
        SortWhitelist.apply(wrapper, query, SORTS, Student::getId);

        IPage<Student> page = studentMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);
        Map<Long, String> classNames = classNames(page.getRecords());
        Map<Long, String> accountUsernames = accountUsernames(page.getRecords());
        return PageResponse.from(page.convert(student -> toResponse(student, classNames, accountUsernames)));
    }

    public StudentDetailResponse get(Long id, AuthenticatedUser currentUser) {
        Student student = find(id);
        if (!canRead(student, currentUser)) {
            throw new ForbiddenException("没有访问该资源的权限");
        }
        return StudentDetailResponse.of(
                toResponse(student, classNames(List.of(student)), accountUsernames(List.of(student))),
                enrollmentService.summariesOf(id));
    }

    public StudentResponse create(StudentRequest request) {
        ensureClassExists(request.getClassId());
        ensureStudentNoAvailable(request.getStudentNo().trim(), null);
        ensureAccountBindable(request.getUserAccountId(), null);
        Student student = new Student();
        apply(student, request);
        studentMapper.insert(student);
        return toResponse(student, classNames(List.of(student)), accountUsernames(List.of(student)));
    }

    public StudentResponse update(Long id, StudentRequest request) {
        Student student = find(id);
        ensureClassExists(request.getClassId());
        ensureStudentNoAvailable(request.getStudentNo().trim(), id);
        ensureAccountBindable(request.getUserAccountId(), id);
        apply(student, request);
        studentMapper.updateById(student);
        return toResponse(student, classNames(List.of(student)), accountUsernames(List.of(student)));
    }

    /**
     * 逻辑删除学生，同时停用其关联登录账号，避免已删除学生仍能登录系统。
     */
    public void delete(Long id) {
        Student student = find(id);
        studentMapper.deleteById(id);
        if (student.getUserAccountId() != null) {
            userAccountMapper.update(null, Wrappers.<UserAccount>lambdaUpdate()
                    .eq(UserAccount::getId, student.getUserAccountId())
                    .set(UserAccount::getEnabled, false));
        }
    }

    private boolean canRead(Student student, AuthenticatedUser currentUser) {
        if (currentUser.role() == Role.ADMIN) {
            return true;
        }
        return currentUser.role() == Role.STUDENT
                && Objects.equals(student.getUserAccountId(), currentUser.id());
    }

    private Student find(Long id) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            throw new ResourceNotFoundException("学生不存在");
        }
        return student;
    }

    private void apply(Student student, StudentRequest request) {
        student.setStudentNo(request.getStudentNo().trim());
        student.setName(request.getName().trim());
        student.setGender(Gender.valueOf(request.getGender()));
        student.setClassId(request.getClassId());
        student.setStatus(StudentStatus.valueOf(request.getStatus()));
        student.setPhone(StringUtils.hasText(request.getPhone()) ? request.getPhone().trim() : null);
        student.setEnrollmentDate(request.getEnrollmentDate());
        student.setUserAccountId(request.getUserAccountId());
    }

    private void ensureClassExists(Long classId) {
        Classroom classroom = classroomMapper.selectById(classId);
        if (classroom == null) {
            throw new ResourceNotFoundException("班级不存在");
        }
    }

    private void ensureStudentNoAvailable(String studentNo, Long excludeId) {
        Long duplicated = studentMapper.selectCount(Wrappers.<Student>lambdaQuery()
                .eq(Student::getStudentNo, studentNo)
                .ne(excludeId != null, Student::getId, excludeId));
        if (duplicated != null && duplicated > 0) {
            throw new ConflictException("学号已存在");
        }
    }

    /**
     * 校验关联登录账号：账号必须存在且未软删除（404）、角色为学生（400）、
     * 且没有被其它未删除的学生档案绑定（409）。传 null 表示不绑定或解绑。
     */
    private void ensureAccountBindable(Long userAccountId, Long excludeStudentId) {
        if (userAccountId == null) {
            return;
        }
        UserAccount account = userAccountMapper.selectById(userAccountId);
        if (account == null) {
            throw new ResourceNotFoundException("登录账号不存在");
        }
        if (account.getRole() != Role.STUDENT) {
            throw new InvalidParameterException("该账号不是学生账号",
                    Map.of("userAccountId", "只能关联角色为学生（STUDENT）的账号"));
        }
        Long bound = studentMapper.selectCount(Wrappers.<Student>lambdaQuery()
                .eq(Student::getUserAccountId, userAccountId)
                .ne(excludeStudentId != null, Student::getId, excludeStudentId));
        if (bound != null && bound > 0) {
            throw new ConflictException("该登录账号已绑定其他学生档案");
        }
    }

    private Map<Long, String> classNames(List<Student> students) {
        Set<Long> classIds = students.stream()
                .map(Student::getClassId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (classIds.isEmpty()) {
            return Map.of();
        }
        return classroomMapper.selectBatchIds(classIds).stream()
                .collect(Collectors.toMap(Classroom::getId, Classroom::getName));
    }

    /**
     * 批量补齐关联账号的用户名，避免逐行查询；账号已软删除时查不到，响应里留空。
     */
    private Map<Long, String> accountUsernames(List<Student> students) {
        Set<Long> accountIds = students.stream()
                .map(Student::getUserAccountId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (accountIds.isEmpty()) {
            return Map.of();
        }
        return userAccountMapper.selectBatchIds(accountIds).stream()
                .collect(Collectors.toMap(UserAccount::getId, UserAccount::getUsername));
    }

    private StudentResponse toResponse(Student student, Map<Long, String> classNames,
            Map<Long, String> accountUsernames) {
        return new StudentResponse(
                student.getId(),
                student.getStudentNo(),
                student.getName(),
                student.getGender(),
                student.getClassId(),
                classNames.get(student.getClassId()),
                student.getStatus(),
                student.getPhone(),
                student.getEnrollmentDate(),
                student.getUserAccountId(),
                student.getUserAccountId() == null ? null : accountUsernames.get(student.getUserAccountId()));
    }
}
