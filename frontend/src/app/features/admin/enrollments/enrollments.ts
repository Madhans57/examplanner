import { Component, inject, signal, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { ApiService } from '../../../core/api.service';
import { UserResponse, CourseResponse, EnrollmentRequest, EnrollmentResponse } from '../../../core/models';

@Component({
  selector: 'app-enrollments',
  standalone: true,
  imports: [CommonModule, FormsModule, DatePipe],
  templateUrl: './enrollments.html',
  styleUrl: './enrollments.css'
})
export class EnrollmentsComponent implements OnInit {
  private api = inject(ApiService);

  students    = signal<UserResponse[]>([]);
  courses     = signal<CourseResponse[]>([]);
  enrollments = signal<EnrollmentResponse[]>([]);
  loading     = signal(false);
  error       = signal('');
  success     = signal('');
  submitting  = signal(false);

  enroll: EnrollmentRequest = { studentId: 0, courseId: 0 };

  ngOnInit() { this.load(); }

  load() {
    this.loading.set(true);
    this.error.set('');

    // Use forkJoin so all 3 requests complete before marking loading=false.
    // This prevents the race condition where dropdowns appear empty while
    // the enrollment table has already loaded.
    forkJoin({
      users:       this.api.getUsers(),
      courses:     this.api.getCourses(),
      enrollments: this.api.getEnrollments()
    }).subscribe({
      next: ({ users, courses, enrollments }) => {
        this.students.set(users.data.filter(u => u.role === 'ROLE_STUDENT' && !!u.profileId));
        this.courses.set(courses.data.filter(c => c.active));
        this.enrollments.set(enrollments.data);
        this.loading.set(false);
      },
      error: err => {
        this.error.set(err?.error?.message || 'Failed to load data. Please refresh.');
        this.loading.set(false);
      }
    });
  }

  enrollStudent() {
    this.error.set('');
    this.success.set('');
    if (!this.enroll.studentId || !this.enroll.courseId) {
      this.error.set('Please select both a student and a course.');
      return;
    }
    this.submitting.set(true);
    this.api.enrollStudent(this.enroll).subscribe({
      next: () => {
        this.success.set('Student enrolled successfully.');
        this.submitting.set(false);
        this.enroll = { studentId: 0, courseId: 0 };
        this.load();
        setTimeout(() => this.success.set(''), 4000);
      },
      error: err => {
        this.error.set(err?.error?.message || 'Enrollment failed. Please try again.');
        this.submitting.set(false);
      }
    });
  }

  removeEnrollment(enrollment: EnrollmentResponse) {
    if (!confirm(`Remove ${enrollment.studentName} from ${enrollment.courseTitle}?`)) return;
    this.submitting.set(true);
    this.api.removeEnrollment(enrollment.studentId, enrollment.courseId).subscribe({
      next: () => {
        this.success.set('Enrollment removed successfully.');
        this.submitting.set(false);
        this.load();
        setTimeout(() => this.success.set(''), 4000);
      },
      error: err => {
        this.error.set(err?.error?.message || 'Failed to remove enrollment.');
        this.submitting.set(false);
      }
    });
  }
}
