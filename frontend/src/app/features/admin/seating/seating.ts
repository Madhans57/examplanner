import { Component, inject, signal, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../../core/api.service';
import { SeatingPlanResponse, ExamScheduleResponse } from '../../../core/models';

@Component({
  selector: 'app-seating',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './seating.html',
  styleUrl: './seating.css'
})
export class SeatingComponent implements OnInit {
  private api = inject(ApiService);

  schedules = signal<ExamScheduleResponse[]>([]);
  seating = signal<SeatingPlanResponse[]>([]);
  selectedScheduleId = signal<number>(0);
  loading = signal(false);
  generating = signal(false);
  error = signal('');
  success = signal('');

  ngOnInit() {
    this.api.getSchedules().subscribe({ next: res => this.schedules.set(res.data) });
  }

  loadSeating() {
    if (!this.selectedScheduleId()) return;
    this.loading.set(true);
    this.api.getSeating(this.selectedScheduleId()).subscribe({
      next: res => { this.seating.set(res.data); this.loading.set(false); },
      error: () => { this.error.set('No seating found. Generate first.'); this.loading.set(false); this.seating.set([]); }
    });
  }

  generateSeating() {
    if (!this.selectedScheduleId()) return;
    this.generating.set(true);
    this.api.generateSeating(this.selectedScheduleId()).subscribe({
      next: res => {
        this.seating.set(res.data);
        this.success.set('Seating generated successfully!');
        this.generating.set(false);
        setTimeout(() => this.success.set(''), 3000);
      },
      error: (err) => { this.error.set(err?.error?.message || 'Failed.'); this.generating.set(false); }
    });
  }

  onScheduleChange() { this.seating.set([]); this.loadSeating(); }
}
