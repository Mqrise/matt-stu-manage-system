/* 共享 mock 数据与查询辅助 —— 全部内存，刷新即还原；容量按演示密度调小 */
window.VARIANTS = window.VARIANTS || {};
window.DB = (function () {
  const CUR_TERM = '2026-2027 第一学期';
  const PREV_TERM = '2025-2026 第二学期';
  const TODAY = '2026年12月13日 · 周日';

  const ROLE_LABEL = { ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' };

  const TEACHERS = [
    { id: 't1', name: '王建国', subject: '数学' },
    { id: 't2', name: '李慧敏', subject: '英语' },
    { id: 't3', name: '赵志强', subject: '计算机' }
  ];

  const CLASSES = [
    { id: 'c1', name: '高一(1)班', grade: '高一', headTeacher: '王建国' },
    { id: 'c2', name: '高一(2)班', grade: '高一', headTeacher: '李慧敏' },
    { id: 'c3', name: '高二(1)班', grade: '高二', headTeacher: '赵志强' },
    { id: 'c4', name: '高三(1)班', grade: '高三', headTeacher: '王建国' },
    { id: 'c5', name: '高三(3)班', grade: '高三', headTeacher: '李慧敏' }
  ];

  const STUDENTS = [
    ['s1', '20260101', '张伟', '男', 'c1', '在读', '13800002101', '2026-09-01'],
    ['s2', '20260102', '李娜', '女', 'c1', '在读', '13800002102', '2026-09-01'],
    ['s3', '20260103', '王强', '男', 'c1', '休学', '13800002103', '2026-09-01'],
    ['s4', '20260104', '刘洋', '男', 'c1', '在读', '13800002104', '2026-09-01'],
    ['s5', '20260201', '陈静', '女', 'c2', '在读', '13800002105', '2026-09-01'],
    ['s6', '20260202', '杨帆', '女', 'c2', '在读', '13800002106', '2026-09-01'],
    ['s7', '20260203', '赵雨桐', '女', 'c2', '在读', '13800002107', '2026-09-01'],
    ['s8', '20260204', '孙博文', '男', 'c2', '退学', '13800002108', '2026-09-01'],
    ['s9', '20250301', '周欣妍', '女', 'c3', '在读', '13800002109', '2025-09-01'],
    ['s10', '20250302', '吴天宇', '男', 'c3', '在读', '13800002110', '2025-09-01'],
    ['s11', '20250303', '郑可欣', '女', 'c3', '在读', '13800002111', '2025-09-01'],
    ['s12', '20240101', '冯俊杰', '男', 'c4', '休学', '13800002112', '2024-09-01'],
    ['s13', '20240102', '许诺', '女', 'c4', '在读', '13800002113', '2024-09-01'],
    ['s14', '20240103', '黄书瑶', '女', 'c4', '在读', '13800002114', '2024-09-01'],
    ['s15', '20240301', '徐一凡', '男', 'c5', '退学', '13800002115', '2024-09-01'],
    ['s16', '20240302', '何雅雯', '女', 'c5', '在读', '13800002116', '2024-09-01']
  ].map(function (r) {
    return {
      id: r[0], no: r[1], name: r[2], gender: r[3], classId: r[4],
      status: r[5], phone: r[6], enrolled: r[7]
    };
  });

  const COURSES = [
    { id: 'k1', code: 'MATH101', name: '高等数学', credit: 4, tone: 'indigo' },
    { id: 'k2', code: 'ENG101', name: '大学英语', credit: 4, tone: 'orange' },
    { id: 'k3', code: 'CS201', name: '数据结构', credit: 3, tone: 'green' },
    { id: 'k4', code: 'HIS101', name: '中国近现代史', credit: 2, tone: 'violet' },
    { id: 'k5', code: 'PE101', name: '体育', credit: 1, tone: 'teal' }
  ];

  const OFFERINGS = [
    { id: 'o1', courseId: 'k1', term: CUR_TERM, teacherId: 't1', capacity: 16 },
    { id: 'o2', courseId: 'k2', term: CUR_TERM, teacherId: 't2', capacity: 15 },
    { id: 'o3', courseId: 'k3', term: CUR_TERM, teacherId: 't3', capacity: 15 },
    { id: 'o6', courseId: 'k5', term: CUR_TERM, teacherId: 't2', capacity: 16 },
    { id: 'o4', courseId: 'k4', term: PREV_TERM, teacherId: 't1', capacity: 16 },
    { id: 'o5', courseId: 'k5', term: PREV_TERM, teacherId: 't2', capacity: 15 },
    { id: 'o7', courseId: 'k3', term: PREV_TERM, teacherId: 't3', capacity: 14 }
  ];

  const USERS = [
    { username: 'admin', name: '系统管理员', role: 'ADMIN', status: '启用', lastLogin: '2026-12-13 08:42' },
    { username: 'teacher01', name: '王建国', role: 'TEACHER', status: '启用', lastLogin: '2026-12-12 16:05' },
    { username: 'teacher02', name: '李慧敏', role: 'TEACHER', status: '启用', lastLogin: '2026-12-12 09:18' },
    { username: 'teacher03', name: '赵志强', role: 'TEACHER', status: '启用', lastLogin: '2026-12-11 14:30' },
    { username: 'student01', name: '张伟', role: 'STUDENT', status: '启用', lastLogin: '2026-12-13 07:55' },
    { username: 'student02', name: '李娜', role: 'STUDENT', status: '启用', lastLogin: '2026-12-12 20:11' },
    { username: 'student03', name: '王强', role: 'STUDENT', status: '启用', lastLogin: '2026-11-03 10:22' },
    { username: 'student04', name: '刘洋', role: 'STUDENT', status: '启用', lastLogin: '2026-12-10 12:40' },
    { username: 'student05', name: '陈静', role: 'STUDENT', status: '启用', lastLogin: '2026-12-11 18:26' },
    { username: 'student06', name: '杨帆', role: 'STUDENT', status: '停用', lastLogin: '2026-09-20 09:03' }
  ];

  const PLAN = {
    o1: ['s1', 's2', 's3', 's4', 's5', 's6', 's7', 's8', 's9', 's10', 's12', 's13', 's15', 's16'],
    o2: ['s1', 's2', 's3', 's4', 's5', 's6', 's8', 's9', 's10', 's11', 's12', 's14', 's15'],
    o3: ['s2', 's4', 's5', 's7', 's8', 's9', 's10', 's11', 's12', 's13', 's14', 's15', 's16'],
    o6: ['s1', 's3', 's4', 's5', 's6', 's7', 's8', 's9', 's10', 's11', 's12', 's13', 's14', 's16'],
    o4: ['s1', 's2', 's3', 's4', 's5', 's6', 's7', 's8', 's9', 's10', 's11', 's12', 's13', 's14', 's15', 's16'],
    o5: ['s1', 's2', 's3', 's4', 's5', 's6', 's7', 's8', 's9', 's10', 's11', 's12', 's13', 's14'],
    o7: ['s1', 's2', 's3', 's4', 's5', 's6', 's7', 's8', 's9', 's10', 's11', 's12', 's13']
  };

  const ENROLLMENTS = [];
  Object.keys(PLAN).forEach(function (oid, oi) {
    const offering = OFFERINGS.find(function (o) { return o.id === oid; });
    PLAN[oid].forEach(function (sid, si) {
      let score = null;
      if (offering.term === PREV_TERM) {
        score = 62 + ((si * 7 + oi * 11) % 38);
        if (sid === 's1' && oid === 'o4') score = 88;
        if (sid === 's1' && oid === 'o5') score = 92;
        if (sid === 's1' && oid === 'o7') score = 76;
      }
      ENROLLMENTS.push({ studentId: sid, offeringId: oid, score: score });
    });
  });

  const NAV = {
    ADMIN: [
      { key: 'home', label: '总览', full: '教务总览', icon: 'home' },
      { key: 'students', label: '学生', full: '学生档案', icon: 'users' },
      { key: 'classes', label: '班级', full: '班级管理', icon: 'grid' },
      { key: 'courses', label: '课程', full: '课程与开课', icon: 'book' },
      { key: 'grades', label: '成绩', full: '成绩管理', icon: 'chart' },
      { key: 'users', label: '账号', full: '用户账号', icon: 'key' }
    ],
    TEACHER: [
      { key: 'offerings', label: '我的开课', full: '我的开课', icon: 'book' },
      { key: 'roster', label: '录入成绩', full: '录入成绩', icon: 'chart' }
    ],
    STUDENT: [
      { key: 'myCourses', label: '我的选课', full: '我的选课', icon: 'book' },
      { key: 'myGrades', label: '我的成绩', full: '我的成绩', icon: 'chart' }
    ]
  };

  const PAGE_LABEL = {
    home: '教务总览', students: '学生档案', classes: '班级管理', courses: '课程与开课',
    grades: '成绩管理', users: '用户账号', offerings: '我的开课', roster: '录入成绩',
    myCourses: '我的选课', myGrades: '我的成绩'
  };

  const DEMO = {
    admin: { key: 'admin', name: '系统管理员', role: 'ADMIN' },
    teacher: { key: 'teacher', name: '王建国', role: 'TEACHER', teacherId: 't1' },
    student: { key: 'student', name: '张伟', role: 'STUDENT', studentId: 's1' }
  };

  const ICONS = {
    home: '<path d="M4 10.5 12 4l8 6.5V20a1 1 0 0 1-1 1h-5v-6H10v6H5a1 1 0 0 1-1-1z"/>',
    users: '<circle cx="9" cy="8" r="3"/><path d="M3 20c0-3.3 2.7-6 6-6s6 2.7 6 6"/><circle cx="17" cy="9" r="2.2"/><path d="M16 14.4c2.8.3 5 2.6 5 5.6"/>',
    grid: '<rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/>',
    book: '<path d="M4 5.5A2.5 2.5 0 0 1 6.5 3H20v18H6.5A2.5 2.5 0 0 1 4 18.5z"/><path d="M8 3v18"/>',
    chart: '<path d="M4 20V10M10 20V4M16 20v-7M22 20H2"/>',
    key: '<circle cx="8" cy="12" r="4"/><path d="M12 12h9M17 12v3M20 12v2"/>',
    logout: '<path d="M15 4h4a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1h-4"/><path d="M10 8l-4 4 4 4M6 12h9"/>',
    search: '<circle cx="11" cy="11" r="6"/><path d="m16 16 4 4"/>',
    arrow: '<path d="M4 12h15M13 6l6 6-6 6"/>',
    plus: '<path d="M12 5v14M5 12h14"/>',
    check: '<path d="m4 12 5 5L20 6"/>'
  };

  const byId = function (list, id) {
    return list.find(function (x) { return x.id === id; }) || null;
  };
  const classById = function (id) { return byId(CLASSES, id); };
  const courseById = function (id) { return byId(COURSES, id); };
  const offeringById = function (id) { return byId(OFFERINGS, id); };
  const teacherById = function (id) { return byId(TEACHERS, id); };
  const studentById = function (id) { return byId(STUDENTS, id); };
  const userByName = function (username) {
    return USERS.find(function (u) { return u.username === username; }) || null;
  };

  const enrollmentsOfOffering = function (oid) {
    return ENROLLMENTS.filter(function (e) { return e.offeringId === oid; });
  };
  const enrollmentsOfStudent = function (sid) {
    return ENROLLMENTS.filter(function (e) { return e.studentId === sid; });
  };
  const enrolledCount = function (oid) { return enrollmentsOfOffering(oid).length; };
  const isFull = function (offering) { return enrolledCount(offering.id) >= offering.capacity; };
  const offeringCourse = function (offering) { return courseById(offering.courseId); };
  const offeringTeacher = function (offering) {
    const t = teacherById(offering.teacherId);
    return t ? t.name : '—';
  };

  const averageOf = function (scores) {
    const scored = scores.filter(function (s) { return s !== null && s !== undefined; });
    if (!scored.length) return null;
    const sum = scored.reduce(function (a, b) { return a + b; }, 0);
    return Math.round((sum / scored.length) * 10) / 10;
  };
  const studentAverage = function (sid) {
    return averageOf(enrollmentsOfStudent(sid).map(function (e) { return e.score; }));
  };
  const offeringStats = function (oid) {
    const offering = offeringById(oid);
    const rows = enrollmentsOfOffering(oid);
    const scores = rows.map(function (e) { return e.score; });
    return {
      enrolled: rows.length,
      capacity: offering.capacity,
      pct: Math.round((rows.length / offering.capacity) * 100),
      full: rows.length >= offering.capacity,
      avg: averageOf(scores),
      scored: scores.filter(function (s) { return s !== null; }).length,
      pending: scores.filter(function (s) { return s === null; }).length
    };
  };

  const filterStudents = function (q, classId, status) {
    const key = (q || '').trim();
    return STUDENTS.filter(function (s) {
      if (classId && classId !== 'all' && s.classId !== classId) return false;
      if (status && status !== 'all' && s.status !== status) return false;
      if (key && s.name.indexOf(key) < 0 && s.no.indexOf(key) < 0) return false;
      return true;
    });
  };

  const studentsOfClass = function (classId) {
    return STUDENTS.filter(function (s) { return s.classId === classId; });
  };

  const statusTone = function (status) {
    if (status === '在读') return 'ok';
    if (status === '休学') return 'warn';
    return 'off';
  };

  const scoreBand = function (score) {
    if (score === null || score === undefined) return 'none';
    if (score >= 90) return 'a';
    if (score >= 80) return 'b';
    if (score >= 60) return 'c';
    return 'd';
  };

  const initials = function (name) {
    return name ? name.slice(0, 1) : '?';
  };

  const FEED = [
    { time: '今天 09:42', text: '王建国 提交了「高等数学」平时分草稿', tone: 'ok' },
    { time: '今天 08:15', text: '教务处 开放 2026-2027 第一学期补选', tone: 'info' },
    { time: '昨天 17:03', text: '李慧敏 调整了「大学英语」课程容量', tone: 'warn' },
    { time: '昨天 11:26', text: '系统 停用 1 个长期未登录的学生账号', tone: 'danger' },
    { time: '12-11 16:40', text: '赵志强 录入了「数据结构」上学期成绩', tone: 'ok' }
  ];

  return {
    CUR_TERM: CUR_TERM, PREV_TERM: PREV_TERM, TODAY: TODAY,
    ROLE_LABEL: ROLE_LABEL, TEACHERS: TEACHERS, CLASSES: CLASSES, STUDENTS: STUDENTS,
    COURSES: COURSES, OFFERINGS: OFFERINGS, USERS: USERS, ENROLLMENTS: ENROLLMENTS,
    NAV: NAV, PAGE_LABEL: PAGE_LABEL, DEMO: DEMO, ICONS: ICONS, FEED: FEED,
    classById: classById, courseById: courseById, offeringById: offeringById,
    teacherById: teacherById, studentById: studentById, userByName: userByName,
    enrollmentsOfOffering: enrollmentsOfOffering, enrollmentsOfStudent: enrollmentsOfStudent,
    enrolledCount: enrolledCount, isFull: isFull, offeringCourse: offeringCourse,
    offeringTeacher: offeringTeacher, averageOf: averageOf, studentAverage: studentAverage,
    offeringStats: offeringStats, filterStudents: filterStudents, studentsOfClass: studentsOfClass,
    statusTone: statusTone, scoreBand: scoreBand, initials: initials
  };
})();
