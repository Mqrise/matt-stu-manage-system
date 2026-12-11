package com.example.studentmanagement.classroom;

/**
 * 班级列表与详情响应，studentCount 为班级下未删除学生数。
 */
public record ClassroomResponse(Long id, String name, String grade, String headTeacher, long studentCount) {
}
