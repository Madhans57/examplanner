export interface LoginRequest { username: string; password: string; }
export interface LoginResponse { token: string; user: UserResponse; }
export interface ApiResponse<T> { success: boolean; message: string; data: T; }

export type Role = 'ROLE_ADMIN' | 'ROLE_STUDENT' | 'ROLE_INVIGILATOR';

export interface UserResponse {
  id: number;
  username: string;
  fullName: string;
  email: string;
  role: Role;
  enabled: boolean;
  profileId: number | null;
  referenceCode: string | null;
  department: string | null;
}

export interface CreateUserRequest {
  username: string;
  password: string;
  fullName: string;
  email: string;
  role: Role;
  referenceCode?: string;
  department?: string;
}

export interface RoleUpdateRequest { role: Role; }

export interface CourseResponse { id: number; code: string; title: string; credits: number; active: boolean; }
export interface CreateCourseRequest { code: string; title: string; credits: number; }

export interface HallResponse {
  id: number;
  code: string;
  name: string;
  capacity: number;
  rowsCount: number;
  columnsCount: number;
  active: boolean;
}
export interface CreateHallRequest { code: string; name: string; capacity: number; rowsCount: number; columnsCount: number; }

export type ExamSession = 'MORNING' | 'AFTERNOON' | 'EVENING';
export type ExamStatus = 'SCHEDULED' | 'SEATING_GENERATED' | 'COMPLETED';

export interface ExamScheduleResponse {
  id: number;
  courseId: number;
  courseCode: string;
  courseTitle: string;
  examDate: string;
  session: ExamSession;
  startTime: string;
  endTime: string;
  expectedStudents: number;
  hall: HallResponse;
  status: ExamStatus;
}

export interface CreateExamScheduleRequest {
  courseId: number;
  examDate: string;
  session: ExamSession;
  startTime: string;
  endTime: string;
}

export interface AssignInvigilatorRequest { invigilatorId: number; instructions?: string; }

export interface InvigilatorAssignmentResponse {
  assignmentId: number;
  scheduleId: number;
  courseCode: string;
  courseTitle: string;
  hallCode: string;
  hallName: string;
  examDate: string;
  session: string;
  instructions: string | null;
  incidentReport: string | null;
  assignedAt: string;
}

export interface SeatingPlanResponse {
  studentId: number;
  studentName: string;
  studentCode: string;
  seatRow: number;
  seatColumn: number;
  seatNumber: string;
}

export interface EnrollmentRequest { studentId: number; courseId: number; }
export interface EnrollmentResponse {
  id: number;
  studentId: number;
  studentCode: string;
  studentName: string;
  courseId: number;
  courseCode: string;
  courseTitle: string;
  enrolledAt: string;
}

export type AttendanceStatus = 'PRESENT' | 'ABSENT';
export interface AttendanceEntryRequest { studentId: number; status: AttendanceStatus; remarks?: string; }
export interface AttendanceMarkRequest { entries: AttendanceEntryRequest[]; }

export interface IncidentReportRequest { incidentReport: string; }

export type ReportType = 'ATTENDANCE_PERCENTAGE' | 'HALL_UTILIZATION';
export interface GenerateReportRequest { reportType: ReportType; startDate: string; endDate: string; }
export interface ExamReportResponse {
  id: number;
  reportType: ReportType;
  reportDate: string;
  generatedAt: string;
  generatedBy: string;
  payload: string;
}

export interface StudentScheduleResponse {
  schedule: ExamScheduleResponse;
  seating: SeatingPlanResponse | null;
}
