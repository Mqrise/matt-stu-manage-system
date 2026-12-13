package com.example.studentmanagement.classroom;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.studentmanagement.auth.AuthenticatedUser;
import com.example.studentmanagement.auth.Role;
import com.example.studentmanagement.common.api.PageQuery;
import com.example.studentmanagement.common.api.PageResponse;
import com.example.studentmanagement.common.api.SortWhitelist;
import com.example.studentmanagement.common.exception.ConflictException;
import com.example.studentmanagement.common.exception.ForbiddenException;
import com.example.studentmanagement.common.exception.ResourceNotFoundException;
import com.example.studentmanagement.student.Student;
import com.example.studentmanagement.student.StudentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;

/**
 * 班级维护：名称唯一，删除前要求班级下没有未删除的学生；学生只能读取自己所属的班级。
 */
@Service
@RequiredArgsConstructor
public class ClassroomService {

    /** 班级列表允许的排序字段。 */
    private static final Map<String, SFunction<Classroom, ?>> SORTS = Map.of(
            "id", Classroom::getId,
            "name", Classroom::getName,
            "grade", Classroom::getGrade,
            "headTeacher", Classroom::getHeadTeacher,
            "createdAt", Classroom::getCreatedAt);

    private final ClassroomMapper classroomMapper;

    private final StudentMapper studentMapper;

    public PageResponse<ClassroomResponse> list(PageQuery query) {
        LambdaQueryWrapper<Classroom> wrapper = Wrappers.lambdaQuery();
        SortWhitelist.apply(wrapper, query, SORTS, Classroom::getId);
        IPage<Classroom> page = classroomMapper.selectPage(
                new Page<>(query.getPage(), query.getSize()), wrapper);
        return PageResponse.from(page.convert(this::toResponse));
    }

    public ClassroomResponse get(Long id, AuthenticatedUser currentUser) {
        Classroom classroom = find(id);
        if (currentUser.role() == Role.STUDENT && !studentBelongsToClass(currentUser.id(), id)) {
            throw new ForbiddenException("没有访问该资源的权限");
        }
        return toResponse(classroom);
    }

    public ClassroomResponse create(ClassroomRequest request) {
        String name = request.getName().trim();
        ensureNameAvailable(name, null);
        Classroom classroom = new Classroom();
        classroom.setName(name);
        applyOptionalFields(classroom, request);
        classroomMapper.insert(classroom);
        return toResponse(classroom);
    }

    public ClassroomResponse update(Long id, ClassroomRequest request) {
        Classroom classroom = find(id);
        String name = request.getName().trim();
        ensureNameAvailable(name, id);
        classroom.setName(name);
        applyOptionalFields(classroom, request);
        classroomMapper.updateById(classroom);
        return toResponse(classroom);
    }

    public void delete(Long id) {
        find(id);
        long studentCount = studentMapper.selectCount(
                Wrappers.<Student>lambdaQuery().eq(Student::getClassId, id));
        if (studentCount > 0) {
            throw new ConflictException("班级下仍有学生，无法删除");
        }
        classroomMapper.deleteById(id);
    }

    private Classroom find(Long id) {
        Classroom classroom = classroomMapper.selectById(id);
        if (classroom == null) {
            throw new ResourceNotFoundException("班级不存在");
        }
        return classroom;
    }

    private void ensureNameAvailable(String name, Long excludeId) {
        Long duplicated = classroomMapper.selectCount(Wrappers.<Classroom>lambdaQuery()
                .eq(Classroom::getName, name)
                .ne(excludeId != null, Classroom::getId, excludeId));
        if (duplicated != null && duplicated > 0) {
            throw new ConflictException("班级名称已存在");
        }
    }

    private void applyOptionalFields(Classroom classroom, ClassroomRequest request) {
        classroom.setGrade(trimToNull(request.getGrade()));
        classroom.setHeadTeacher(trimToNull(request.getHeadTeacher()));
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private boolean studentBelongsToClass(Long accountId, Long classId) {
        return studentMapper.selectCount(Wrappers.<Student>lambdaQuery()
                .eq(Student::getUserAccountId, accountId)
                .eq(Student::getClassId, classId)) > 0;
    }

    private ClassroomResponse toResponse(Classroom classroom) {
        long studentCount = studentMapper.selectCount(
                Wrappers.<Student>lambdaQuery().eq(Student::getClassId, classroom.getId()));
        return new ClassroomResponse(
                classroom.getId(),
                classroom.getName(),
                classroom.getGrade(),
                classroom.getHeadTeacher(),
                studentCount);
    }
}
