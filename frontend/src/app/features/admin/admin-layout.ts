import { Component, inject } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-admin-layout',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './admin-layout.html',
  styleUrl: './admin-layout.css'
})
export class AdminLayoutComponent {
  auth = inject(AuthService);

  username = this.auth.getUsername();
  userInitial = this.username.charAt(0).toUpperCase();

  navItems = [
    { path: 'users',       label: 'Users' },
    { path: 'courses',     label: 'Courses' },
    { path: 'enrollments', label: 'Enrollments' },
    { path: 'halls',       label: 'Exam Halls' },
    { path: 'schedules',   label: 'Schedules' },
    { path: 'seating',     label: 'Seating Plans' },
    { path: 'reports',     label: 'Reports' },
  ];

  logout() { this.auth.logout(); }
}
