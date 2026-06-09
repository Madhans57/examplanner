import { Routes } from '@angular/router';
import { authGuard, roleGuard } from './core/guards';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  {
    path: 'login',
    loadComponent: () => import('./features/login/login').then(m => m.LoginComponent)
  },
  {
    path: 'admin',
    canActivate: [authGuard, roleGuard('ROLE_ADMIN')],
    loadComponent: () => import('./features/admin/admin-layout').then(m => m.AdminLayoutComponent),
    children: [
      { path: '', redirectTo: 'users', pathMatch: 'full' },
      { path: 'users', loadComponent: () => import('./features/admin/users/users').then(m => m.UsersComponent) },
      { path: 'courses', loadComponent: () => import('./features/admin/courses/courses').then(m => m.CoursesComponent) },
      { path: 'halls', loadComponent: () => import('./features/admin/halls/halls').then(m => m.HallsComponent) },
      { path: 'schedules', loadComponent: () => import('./features/admin/schedules/schedules').then(m => m.SchedulesComponent) },
      { path: 'seating', loadComponent: () => import('./features/admin/seating/seating').then(m => m.SeatingComponent) },
      { path: 'enrollments', loadComponent: () => import('./features/admin/enrollments/enrollments').then(m => m.EnrollmentsComponent) },
      { path: 'reports', loadComponent: () => import('./features/admin/reports/reports').then(m => m.ReportsComponent) },
    ]
  },
  {
    path: 'student',
    canActivate: [authGuard, roleGuard('ROLE_STUDENT')],
    loadComponent: () => import('./features/student/student-layout').then(m => m.StudentLayoutComponent),
    children: [
      { path: '', redirectTo: 'schedules', pathMatch: 'full' },
      { path: 'schedules', loadComponent: () => import('./features/student/schedules/student-schedules').then(m => m.StudentSchedulesComponent) },
    ]
  },
  {
    path: 'invigilator',
    canActivate: [authGuard, roleGuard('ROLE_INVIGILATOR')],
    loadComponent: () => import('./features/invigilator/invigilator-layout').then(m => m.InvigilatorLayoutComponent),
    children: [
      { path: '', redirectTo: 'assignments', pathMatch: 'full' },
      { path: 'assignments', loadComponent: () => import('./features/invigilator/assignments/assignments').then(m => m.AssignmentsComponent) },
    ]
  },
  { path: '**', redirectTo: 'login' }
];
