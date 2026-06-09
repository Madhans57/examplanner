import { Component, inject, signal, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { ApiService } from '../../../core/api.service';
import {
  ExamScheduleResponse, CreateExamScheduleRequest,
  CourseResponse, AssignInvigilatorRequest,
  UserResponse, ExamSession
} from '../../../core/models';

@Component({
  selector: 'app-schedules',
  standalone: true,
  imports: [CommonModule, FormsModule, DatePipe],
  templateUrl: './schedules.html',
  styleUrl: './schedules.css'
})
export class SchedulesComponent implements OnInit {
  private api = inject(ApiService);

  schedules = signal<ExamScheduleResponse[]>([]);
  courses   = signal<CourseResponse[]>([]);
  invigilators = signal<UserResponse[]>([]);
  loading   = signal(false);
  error     = signal('');
  success   = signal('');
  showCreateModal = signal(false);
  showAssignModal = signal(false);
  submitting      = signal(false);
  selectedScheduleId = signal<number | null>(null);

  sessions: ExamSession[] = ['MORNING', 'AFTERNOON', 'EVENING'];
  newSchedule: CreateExamScheduleRequest = {
    courseId: 0, examDate: '', session: 'MORNING', startTime: '', endTime: ''
  };
  invigilatorId = 0;
  instructions = '';

  ngOnInit() { this.load(); }

  load() {
    this.loading.set(true);
    this.error.set('');
    // Load schedules first; courses and invigilators loaded for modals
    forkJoin({
      schedules:    this.api.getSchedules(),
      courses:      this.api.getCourses(),
      users:        this.api.getUsers()
    }).subscribe({
      next: ({ schedules, courses, users }) => {
        this.schedules.set(schedules.data);
        this.courses.set(courses.data.filter(c => c.active));
        this.invigilators.set(users.data.filter(u => u.role === 'ROLE_INVIGILATOR' && !!u.profileId));
        this.loading.set(false);
      },
      error: err => {
        this.error.set(err?.error?.message || 'Failed to load data. Please refresh.');
        this.loading.set(false);
      }
    });
  }

  openCreate() {
    this.error.set('');
    this.newSchedule = { courseId: 0, examDate: '', session: 'MORNING', startTime: '', endTime: '' };
    this.showCreateModal.set(true);
  }

  createSchedule() {
    this.error.set('');
    if (!this.newSchedule.courseId)   { this.error.set('Please select a course.'); return; }
    if (!this.newSchedule.examDate)   { this.error.set('Please select an exam date.'); return; }
    if (!this.newSchedule.startTime)  { this.error.set('Please set a start time.'); return; }
    if (!this.newSchedule.endTime)    { this.error.set('Please set an end time.'); return; }

    this.submitting.set(true);
    this.api.createSchedule(this.newSchedule).subscribe({
      next: () => {
        this.success.set('Exam schedule created successfully!');
        this.showCreateModal.set(false);
        this.submitting.set(false);
        this.load();
        setTimeout(() => this.success.set(''), 4000);
      },
      error: err => { this.error.set(err?.error?.message || 'Failed to create schedule.'); this.submitting.set(false); }
    });
  }

  openAssign(scheduleId: number) {
    this.selectedScheduleId.set(scheduleId);
    this.invigilatorId = 0;
    this.instructions = '';
    this.error.set('');
    this.showAssignModal.set(true);
  }

  assignInvigilator() {
    this.error.set('');
    if (!this.selectedScheduleId()) { this.error.set('No schedule selected.'); return; }
    if (!this.invigilatorId)        { this.error.set('Please select an invigilator.'); return; }
    this.submitting.set(true);
    const req: AssignInvigilatorRequest = { invigilatorId: this.invigilatorId, instructions: this.instructions || undefined };
    this.api.assignInvigilator(this.selectedScheduleId()!, req).subscribe({
      next: () => {
        this.success.set('Invigilator assigned successfully.');
        this.showAssignModal.set(false);
        this.submitting.set(false);
        setTimeout(() => this.success.set(''), 4000);
      },
      error: err => { this.error.set(err?.error?.message || 'Failed to assign invigilator.'); this.submitting.set(false); }
    });
  }

  statusBadge(status: string) {
    return status === 'SCHEDULED'         ? 'badge-teal'
         : status === 'SEATING_GENERATED' ? 'badge-orange'
         : status === 'COMPLETED'         ? 'badge-green'
         : '';
  }
}
