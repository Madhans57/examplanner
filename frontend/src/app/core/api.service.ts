import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import {
  ApiResponse,
  AssignInvigilatorRequest,
  AttendanceMarkRequest,
  CourseResponse,
  CreateCourseRequest,
  CreateExamScheduleRequest,
  CreateHallRequest,
  CreateUserRequest,
  EnrollmentRequest,
  EnrollmentResponse,
  ExamReportResponse,
  ExamScheduleResponse,
  GenerateReportRequest,
  HallResponse,
  IncidentReportRequest,
  InvigilatorAssignmentResponse,
  ReportType,
  RoleUpdateRequest,
  SeatingPlanResponse,
  StudentScheduleResponse,
  UserResponse,
} from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  getUsers() { return this.http.get<ApiResponse<UserResponse[]>>('/api/admin/users'); }
  createUser(req: CreateUserRequest) { return this.http.post<ApiResponse<UserResponse>>('/api/admin/users', req); }
  updateRole(id: number, req: RoleUpdateRequest) { return this.http.put<ApiResponse<UserResponse>>(`/api/admin/users/${id}/role`, req); }
  deleteUser(id: number) { return this.http.delete<ApiResponse<void>>(`/api/admin/users/${id}`); }

  getCourses() { return this.http.get<ApiResponse<CourseResponse[]>>('/api/admin/courses'); }
  createCourse(req: CreateCourseRequest) { return this.http.post<ApiResponse<CourseResponse>>('/api/admin/courses', req); }
  deleteCourse(id: number) { return this.http.delete<ApiResponse<void>>(`/api/admin/courses/${id}`); }

  getEnrollments() { return this.http.get<ApiResponse<EnrollmentResponse[]>>('/api/admin/enrollments'); }
  enrollStudent(req: EnrollmentRequest) { return this.http.post<ApiResponse<void>>('/api/admin/enrollments', req); }
  removeEnrollment(studentId: number, courseId: number) {
    const params = new HttpParams().set('studentId', studentId).set('courseId', courseId);
    return this.http.delete<ApiResponse<void>>('/api/admin/enrollments', { params });
  }

  getHalls() { return this.http.get<ApiResponse<HallResponse[]>>('/api/admin/halls'); }
  createHall(req: CreateHallRequest) { return this.http.post<ApiResponse<HallResponse>>('/api/admin/halls', req); }
  deleteHall(id: number) { return this.http.delete<ApiResponse<void>>(`/api/admin/halls/${id}`); }

  getSchedules() { return this.http.get<ApiResponse<ExamScheduleResponse[]>>('/api/admin/schedules'); }
  createSchedule(req: CreateExamScheduleRequest) { return this.http.post<ApiResponse<ExamScheduleResponse>>('/api/admin/schedules', req); }
  generateSeating(scheduleId: number) {
    return this.http.post<ApiResponse<SeatingPlanResponse[]>>(`/api/admin/schedules/${scheduleId}/seating`, {});
  }
  getSeating(scheduleId: number) {
    return this.http.get<ApiResponse<SeatingPlanResponse[]>>(`/api/admin/schedules/${scheduleId}/seating`);
  }
  assignInvigilator(scheduleId: number, req: AssignInvigilatorRequest) {
    return this.http.post<ApiResponse<InvigilatorAssignmentResponse>>(`/api/admin/schedules/${scheduleId}/invigilators`, req);
  }

  generateReport(req: GenerateReportRequest) { return this.http.post<ApiResponse<ExamReportResponse>>('/api/admin/reports', req); }
  getReports(type: ReportType, startDate: string, endDate: string) {
    const params = new HttpParams().set('type', type).set('startDate', startDate).set('endDate', endDate);
    return this.http.get<ApiResponse<ExamReportResponse[]>>('/api/admin/reports', { params });
  }

  getMySchedules() { return this.http.get<ApiResponse<StudentScheduleResponse[]>>('/api/student/schedules'); }
  downloadAdmitCard(scheduleId: number) {
    return this.http.get(`/api/student/admit-cards/${scheduleId}`, { responseType: 'blob' });
  }

  getAssignments() { return this.http.get<ApiResponse<InvigilatorAssignmentResponse[]>>('/api/invigilator/assignments'); }
  markAttendance(assignmentId: number, req: AttendanceMarkRequest) {
    return this.http.post<ApiResponse<any>>(`/api/invigilator/assignments/${assignmentId}/attendance`, req);
  }
  reportIncident(assignmentId: number, req: IncidentReportRequest) {
    return this.http.post<ApiResponse<InvigilatorAssignmentResponse>>(`/api/invigilator/assignments/${assignmentId}/incident`, req);
  }
}
