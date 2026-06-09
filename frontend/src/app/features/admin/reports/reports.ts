import { Component, inject, signal, OnInit } from '@angular/core';
import { CommonModule, TitleCasePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../../core/api.service';
import { ExamReportResponse, GenerateReportRequest, ReportType } from '../../../core/models';

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [CommonModule, FormsModule, TitleCasePipe],
  templateUrl: './reports.html',
  styleUrl: './reports.css'
})
export class ReportsComponent implements OnInit {
  private api = inject(ApiService);
  reports    = signal<ExamReportResponse[]>([]);
  loading    = signal(false);
  generating = signal(false);
  error      = signal('');
  success    = signal('');

  // Backend ReportType: ATTENDANCE_PERCENTAGE | HALL_UTILIZATION
  reportTypes: ReportType[] = ['ATTENDANCE_PERCENTAGE', 'HALL_UTILIZATION'];
  filterType: ReportType = 'ATTENDANCE_PERCENTAGE';
  filterStart = '';
  filterEnd   = '';

  // Backend GenerateReportRequest(reportType, startDate, endDate)
  genReq: GenerateReportRequest = { reportType: 'ATTENDANCE_PERCENTAGE', startDate: '', endDate: '' };

  ngOnInit() {}

  fetchReports() {
    if (!this.filterStart || !this.filterEnd) { this.error.set('Select a date range.'); return; }
    this.loading.set(true);
    this.api.getReports(this.filterType, this.filterStart, this.filterEnd).subscribe({
      next: res => { this.reports.set(res.data); this.loading.set(false); },
      error: () => { this.error.set('Failed to fetch reports.'); this.loading.set(false); }
    });
  }

  generateReport() {
    if (!this.genReq.startDate || !this.genReq.endDate) { this.error.set('Select date range.'); return; }
    this.generating.set(true);
    this.api.generateReport(this.genReq).subscribe({
      next: res => {
        this.success.set('Report generated!'); this.generating.set(false);
        this.reports.set([res.data, ...this.reports()]);
        setTimeout(() => this.success.set(''), 3000);
      },
      error: (err) => { this.error.set(err?.error?.message || 'Failed.'); this.generating.set(false); }
    });
  }

  typeBadge(type: ReportType) {
    return type === 'ATTENDANCE_PERCENTAGE' ? 'badge-teal' : 'badge-purple';
  }
}
