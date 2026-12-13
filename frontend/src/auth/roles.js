export const ROLE_HOME = {
  ADMIN: '/admin',
  TEACHER: '/teacher',
  STUDENT: '/student'
}

export const ROLE_LABELS = {
  ADMIN: '管理员',
  TEACHER: '教师',
  STUDENT: '学生'
}

export function homeForRole(role) {
  return ROLE_HOME[role] || '/login'
}

const MENUS = [
  { path: '/admin', label: '管理工作台', roles: ['ADMIN'] },
  { path: '/admin/students', label: '学生管理', roles: ['ADMIN'] },
  { path: '/admin/classes', label: '班级管理', roles: ['ADMIN'] },
  { path: '/admin/courses', label: '课程与开课', roles: ['ADMIN'] },
  { path: '/admin/grades', label: '成绩管理', roles: ['ADMIN'] },
  { path: '/admin/users', label: '用户账号', roles: ['ADMIN'] },
  { path: '/teacher', label: '我的开课', roles: ['TEACHER'] },
  { path: '/teacher/grades', label: '录入成绩', roles: ['TEACHER'] },
  { path: '/student', label: '我的选课', roles: ['STUDENT'] },
  { path: '/student/grades', label: '我的成绩', roles: ['STUDENT'] }
]

export function menusForRole(role) {
  return MENUS.filter((menu) => menu.roles.includes(role))
}
