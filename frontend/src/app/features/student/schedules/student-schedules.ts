import { Component, inject, signal, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ApiService } from '../../../core/api.service';
import { StudentScheduleResponse } from '../../../core/models';

@Component({
  selector: 'app-student-schedules',
  standalone: true,
  imports: [CommonModule, DatePipe],
  templateUrl: './student-schedules.html',
  styleUrl: './student-schedules.css'
})
export class StudentSchedulesComponent implements OnInit {
  private api = inject(ApiService);
  schedules   = signal<StudentScheduleResponse[]>([]);
  loading     = signal(false);
  error       = signal('');
  downloading = signal<number | null>(null);

  ngOnInit() { this.load(); }

  load() {
    this.loading.set(true);
    this.api.getMySchedules().subscribe({
      next: res => { this.schedules.set(res.data); this.loading.set(false); },
      error: () => { this.error.set('Failed to load schedules.'); this.loading.set(false); }
    });
  }

  downloadAdmitCard(scheduleId: number) {
    this.downloading.set(scheduleId);
    this.api.downloadAdmitCard(scheduleId).subscribe({
      next: (blob: Blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url; a.download = `admit-card-${scheduleId}.pdf`; a.click();
        URL.revokeObjectURL(url); this.downloading.set(null);
      },
      error: () => { this.error.set('Failed to download admit card.'); this.downloading.set(null); }
    });
  }
}
