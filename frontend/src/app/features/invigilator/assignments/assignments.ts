import { Component, inject, signal, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../../core/api.service';
import { InvigilatorAssignmentResponse, AttendanceEntryRequest, AttendanceStatus } from '../../../core/models';

@Component({
  selector: 'app-assignments',
  standalone: true,
  imports: [CommonModule, FormsModule, DatePipe],
  templateUrl: './assignments.html',
  styleUrl: './assignments.css'
})
export class AssignmentsComponent implements OnInit {
  private api = inject(ApiService);
  assignments = signal<InvigilatorAssignmentResponse[]>([]);
  loading     = signal(false);
  error       = signal('');
  success     = signal('');

  showAttendanceModal = signal(false);
  showIncidentModal   = signal(false);
  selectedAssignment  = signal<InvigilatorAssignmentResponse | null>(null);
  submitting          = signal(false);

  attendanceEntries: AttendanceEntryRequest[] = [];
  newEntry: AttendanceEntryRequest = { studentId: 0, status: 'PRESENT' };
  statuses: AttendanceStatus[] = ['PRESENT', 'ABSENT'];

  // Backend: IncidentReportRequest(incidentReport)
  incidentReport = '';

  ngOnInit() { this.load(); }

  load() {
    this.loading.set(true);
    this.api.getAssignments().subscribe({
      next: res => { this.assignments.set(res.data); this.loading.set(false); },
      error: () => { this.error.set('Failed to load assignments.'); this.loading.set(false); }
    });
  }

  openAttendance(a: InvigilatorAssignmentResponse) {
    this.selectedAssignment.set(a);
    this.attendanceEntries = [];
    this.newEntry = { studentId: 0, status: 'PRESENT' };
    this.showAttendanceModal.set(true);
  }

  addEntry() {
    if (!this.newEntry.studentId) { this.error.set('Enter a valid Student ID.'); return; }
    this.attendanceEntries = [...this.attendanceEntries, { ...this.newEntry }];
    this.newEntry = { studentId: 0, status: 'PRESENT' };
    this.error.set('');
  }

  removeEntry(i: number) { this.attendanceEntries = this.attendanceEntries.filter((_, idx) => idx !== i); }

  submitAttendance() {
    if (!this.selectedAssignment() || this.attendanceEntries.length === 0) { this.error.set('Add at least one entry.'); return; }
    this.submitting.set(true);
    this.api.markAttendance(this.selectedAssignment()!.assignmentId, { entries: this.attendanceEntries }).subscribe({
      next: () => {
        this.success.set('Attendance marked!'); this.showAttendanceModal.set(false);
        this.submitting.set(false); setTimeout(() => this.success.set(''), 3000);
      },
      error: (err) => { this.error.set(err?.error?.message || 'Failed.'); this.submitting.set(false); }
    });
  }

  openIncident(a: InvigilatorAssignmentResponse) {
    this.selectedAssignment.set(a); this.incidentReport = '';
    this.showIncidentModal.set(true);
  }

  submitIncident() {
    if (!this.incidentReport.trim()) { this.error.set('Enter a description.'); return; }
    this.submitting.set(true);
    // Backend: IncidentReportRequest(incidentReport)
    this.api.reportIncident(this.selectedAssignment()!.assignmentId, { incidentReport: this.incidentReport }).subscribe({
      next: () => {
        this.success.set('Incident reported!'); this.showIncidentModal.set(false);
        this.submitting.set(false); this.load(); setTimeout(() => this.success.set(''), 3000);
      },
      error: (err) => { this.error.set(err?.error?.message || 'Failed.'); this.submitting.set(false); }
    });
  }
}
