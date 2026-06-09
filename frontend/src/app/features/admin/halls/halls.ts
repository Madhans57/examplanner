import { Component, inject, signal, computed, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../../core/api.service';
import { HallResponse, CreateHallRequest } from '../../../core/models';

@Component({
  selector: 'app-halls',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './halls.html',
  styleUrl: './halls.css'
})
export class HallsComponent implements OnInit {
  private api = inject(ApiService);
  halls      = signal<HallResponse[]>([]);
  totalCapacity = computed(() => this.halls().reduce((s, h) => s + h.capacity, 0));
  loading    = signal(false);
  error      = signal('');
  success    = signal('');
  showModal  = signal(false);
  submitting = signal(false);

  // Backend: code, name, capacity, rowsCount, columnsCount
  newHall: CreateHallRequest = { code: '', name: '', capacity: 30, rowsCount: 5, columnsCount: 6 };

  ngOnInit() { this.load(); }

  load() {
    this.loading.set(true);
    this.api.getHalls().subscribe({
      next: res => { this.halls.set(res.data); this.loading.set(false); },
      error: () => { this.error.set('Failed to load halls.'); this.loading.set(false); }
    });
  }

  openCreate() {
    this.newHall = { code: '', name: '', capacity: 30, rowsCount: 5, columnsCount: 6 };
    this.showModal.set(true);
  }

  onDimensionChange() {
    this.newHall.capacity = this.newHall.rowsCount * this.newHall.columnsCount;
  }

  createHall() {
    if (!this.newHall.code || !this.newHall.name || this.newHall.rowsCount < 1 || this.newHall.columnsCount < 1) {
      this.error.set('Code, name, rows, and columns are required.'); return;
    }
    this.onDimensionChange();
    this.submitting.set(true);
    this.api.createHall(this.newHall).subscribe({
      next: () => {
        this.success.set('Hall created!'); this.showModal.set(false);
        this.submitting.set(false); this.load();
        setTimeout(() => this.success.set(''), 3000);
      },
      error: (err) => { this.error.set(err?.error?.message || 'Failed.'); this.submitting.set(false); }
    });
  }

  deleteHall(id: number) {
    if (!confirm('Delete this hall?')) return;
    this.api.deleteHall(id).subscribe({
      next: () => { this.success.set('Hall deleted.'); this.load(); setTimeout(() => this.success.set(''), 3000); },
      error: () => this.error.set('Failed to delete hall.')
    });
  }
}
