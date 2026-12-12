import { createRouter, createWebHistory } from 'vue-router'
import { homeForRole } from '../auth/roles'
import { useAuthStore } from '../stores/auth'
import MainLayout from '../layouts/MainLayout.vue'
import AdminHomeView from '../views/AdminHomeView.vue'
import ClassesView from '../views/admin/ClassesView.vue'
import CoursesView from '../views/admin/CoursesView.vue'
import GradesView from '../views/admin/GradesView.vue'
import LoginView from '../views/LoginView.vue'
import NotFoundView from '../views/NotFoundView.vue'
import StudentGradesView from '../views/StudentGradesView.vue'
import StudentHomeView from '../views/StudentHomeView.vue'
import StudentsView from '../views/admin/StudentsView.vue'
import TeacherGradesView from '../views/TeacherGradesView.vue'
import TeacherHomeView from '../views/TeacherHomeView.vue'
import UserAccountsView from '../views/admin/UserAccountsView.vue'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: LoginView,
    meta: { public: true }
  },
  {
    path: '/admin',
    component: MainLayout,
    meta: { roles: ['ADMIN'] },
    children: [
      { path: '', name: 'admin-home', component: AdminHomeView },
      { path: 'students', name: 'admin-students', component: StudentsView },
      { path: 'classes', name: 'admin-classes', component: ClassesView },
      { path: 'courses', name: 'admin-courses', component: CoursesView },
      { path: 'grades', name: 'admin-grades', component: GradesView },
      { path: 'users', name: 'admin-users', component: UserAccountsView }
    ]
  },
  {
    path: '/teacher',
    component: MainLayout,
    meta: { roles: ['TEACHER'] },
    children: [
      { path: '', name: 'teacher-home', component: TeacherHomeView },
      { path: 'grades', name: 'teacher-grades', component: TeacherGradesView }
    ]
  },
  {
    path: '/student',
    component: MainLayout,
    meta: { roles: ['STUDENT'] },
    children: [
      { path: '', name: 'student-home', component: StudentHomeView },
      { path: 'grades', name: 'student-grades', component: StudentGradesView }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: NotFoundView
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()

  if (to.meta.public) {
    if (auth.isAuthenticated) {
      try {
        if (!auth.user) {
          await auth.loadCurrentUser()
        }
        return homeForRole(auth.user.role)
      } catch {
        auth.signOut()
      }
    }
    return true
  }

  if (!auth.isAuthenticated) {
    const redirect = to.fullPath === '/' ? {} : { redirect: to.fullPath }
    return { name: 'login', query: redirect }
  }

  if (!auth.user) {
    try {
      await auth.loadCurrentUser()
    } catch {
      auth.signOut()
      return { name: 'login' }
    }
  }

  if (to.path === '/') {
    return homeForRole(auth.user.role)
  }

  const allowedRoles = to.meta.roles
  if (allowedRoles && !allowedRoles.includes(auth.user.role)) {
    return homeForRole(auth.user.role)
  }

  return true
})

export default router
