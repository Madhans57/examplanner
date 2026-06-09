import { Component, inject, signal, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../../core/api.service';
import { CourseResponse, CreateCourseRequest } from '../../../core/models';

@Component({
  selector: 'app-courses',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './courses.html',
  styleUrl: './courses.css'
})
export class CoursesComponent implements OnInit {
  private api = inject(ApiService);
  courses   = signal<CourseResponse[]>([]);
  loading   = signal(false);
  error     = signal('');
  success   = signal('');
  showModal = signal(false);
  submitting = signal(false);

  // Backend fields: code, title, credits
  newCourse: CreateCourseRequest = { code: '', title: '', credits: 3 };

  ngOnInit() { this.load(); }

  load() {
    this.loading.set(true);
    this.api.getCourses().subscribe({
      next: res => { this.courses.set(res.data); this.loading.set(false); },
      error: () => { this.error.set('Failed to load courses.'); this.loading.set(false); }
    });
  }

  openCreate() {
    this.newCourse = { code: '', title: '', credits: 3 };
    this.showModal.set(true);
  }

  createCourse() {
    if (!this.newCourse.code || !this.newCourse.title || !this.newCourse.credits) {
      this.error.set('All fields are required.'); return;
    }
    if (this.newCourse.credits < 1 || this.newCourse.credits > 10) {
      this.error.set('Credits must be between 1 and 10.'); return;
    }
    this.submitting.set(true);
    this.api.createCourse(this.newCourse).subscribe({
      next: () => {
        this.success.set('Course created!'); this.showModal.set(false);
        this.submitting.set(false); this.load();
        setTimeout(() => this.success.set(''), 3000);
      },
      error: (err) => { this.error.set(err?.error?.message || 'Failed to create.'); this.submitting.set(false); }
    });
  }

  deleteCourse(id: number) {
    if (!confirm('Delete this course?')) return;
    this.api.deleteCourse(id).subscribe({
      next: () => { this.success.set('Course deleted.'); this.load(); setTimeout(() => this.success.set(''), 3000); },
      error: () => this.error.set('Failed to delete.')
    });
  }
}
