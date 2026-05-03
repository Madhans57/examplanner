# ExamPlanner Manual API Testing Guide

This guide tests the full backend flow in Postman:

- Admin login
- Create 10 students
- Create 1 invigilator
- Create 4 courses: 2 CSE and 2 ECE
- Create 2 halls with capacity 10
- Enroll 5 CSE students into 2 CSE courses
- Enroll 5 ECE students into 2 ECE courses
- Create schedules
- Generate mixed seating where CSE and ECE write in the same hall at the same time
- Assign the same invigilator to the same-hall CSE and ECE schedules
- Login as student and download admit card
- Login as invigilator, mark attendance, and file incident report
- Generate admin reports

Base URL:

```text
http://localhost:8081/api
```

Swagger URL:

```text
http://localhost:8081/api/swagger-ui/index.html
```

## 0. Start Application

From project root:

```powershell
.\mvnw.cmd spring-boot:run
```

Built-in admin:

```text
username: admin
password: admin123
```

Important ID note:

The create-user API returns `UserResponse.id`, but enrollment and attendance APIs need internal `studentId` and `invigilatorId`. In a fresh database, students usually become IDs `1` to `10`, and the first invigilator usually becomes ID `1`. If your database already has data, verify IDs using MySQL:

```sql
SELECT id, student_code FROM students ORDER BY id;
SELECT id, employee_code FROM invigilators ORDER BY id;
SELECT id, code FROM courses ORDER BY id;
SELECT id, code FROM exam_halls ORDER BY id;
SELECT id, course_id, exam_date, session FROM exam_schedules ORDER BY id;
SELECT id, schedule_id, invigilator_id FROM invigilator_assignments ORDER BY id;
```

## 1. Postman Environment

Create an environment named `ExamPlanner Local` with:

```text
baseUrl = http://localhost:8081/api
adminToken =
studentToken =
invigilatorToken =
```

For authenticated admin requests, use header:

```text
Authorization: Bearer {{adminToken}}
Content-Type: application/json
```

For student requests:

```text
Authorization: Bearer {{studentToken}}
```

For invigilator requests:

```text
Authorization: Bearer {{invigilatorToken}}
Content-Type: application/json
```

## 2. Login As Admin

Request:

```http
POST {{baseUrl}}/auth/login
Content-Type: application/json
```

Body:

```json
{
  "username": "admin",
  "password": "admin123"
}
```

Postman Tests tab:

```javascript
pm.test("Admin login successful", function () {
  pm.response.to.have.status(200);
});
pm.environment.set("adminToken", pm.response.json().data.token);
```

Expected:

```text
200 OK
data.token is returned
```

## 3. Create Students

Endpoint:

```http
POST {{baseUrl}}/admin/users
Authorization: Bearer {{adminToken}}
Content-Type: application/json
```

Create 5 CSE students.

### CSE Student 1

```json
{
  "username": "cse_student1",
  "password": "password123",
  "fullName": "CSE Student 1",
  "email": "cse1@test.com",
  "role": "ROLE_STUDENT",
  "referenceCode": "CSE-001",
  "department": "CSE"
}
```

### CSE Student 2

```json
{
  "username": "cse_student2",
  "password": "password123",
  "fullName": "CSE Student 2",
  "email": "cse2@test.com",
  "role": "ROLE_STUDENT",
  "referenceCode": "CSE-002",
  "department": "CSE"
}
```

### CSE Student 3

```json
{
  "username": "cse_student3",
  "password": "password123",
  "fullName": "CSE Student 3",
  "email": "cse3@test.com",
  "role": "ROLE_STUDENT",
  "referenceCode": "CSE-003",
  "department": "CSE"
}
```

### CSE Student 4

```json
{
  "username": "cse_student4",
  "password": "password123",
  "fullName": "CSE Student 4",
  "email": "cse4@test.com",
  "role": "ROLE_STUDENT",
  "referenceCode": "CSE-004",
  "department": "CSE"
}
```

### CSE Student 5

```json
{
  "username": "cse_student5",
  "password": "password123",
  "fullName": "CSE Student 5",
  "email": "cse5@test.com",
  "role": "ROLE_STUDENT",
  "referenceCode": "CSE-005",
  "department": "CSE"
}
```

Create 5 ECE students.

### ECE Student 1

```json
{
  "username": "ece_student1",
  "password": "password123",
  "fullName": "ECE Student 1",
  "email": "ece1@test.com",
  "role": "ROLE_STUDENT",
  "referenceCode": "ECE-001",
  "department": "ECE"
}
```

### ECE Student 2

```json
{
  "username": "ece_student2",
  "password": "password123",
  "fullName": "ECE Student 2",
  "email": "ece2@test.com",
  "role": "ROLE_STUDENT",
  "referenceCode": "ECE-002",
  "department": "ECE"
}
```

### ECE Student 3

```json
{
  "username": "ece_student3",
  "password": "password123",
  "fullName": "ECE Student 3",
  "email": "ece3@test.com",
  "role": "ROLE_STUDENT",
  "referenceCode": "ECE-003",
  "department": "ECE"
}
```

### ECE Student 4

```json
{
  "username": "ece_student4",
  "password": "password123",
  "fullName": "ECE Student 4",
  "email": "ece4@test.com",
  "role": "ROLE_STUDENT",
  "referenceCode": "ECE-004",
  "department": "ECE"
}
```

### ECE Student 5

```json
{
  "username": "ece_student5",
  "password": "password123",
  "fullName": "ECE Student 5",
  "email": "ece5@test.com",
  "role": "ROLE_STUDENT",
  "referenceCode": "ECE-005",
  "department": "ECE"
}
```

Expected for each:

```text
200 OK
message: User created
data.role: ROLE_STUDENT
```

## 4. Create Invigilator

Request:

```http
POST {{baseUrl}}/admin/users
Authorization: Bearer {{adminToken}}
Content-Type: application/json
```

Body:

```json
{
  "username": "invigilator1",
  "password": "password123",
  "fullName": "Invigilator One",
  "email": "invigilator1@test.com",
  "role": "ROLE_INVIGILATOR",
  "referenceCode": "INV-001",
  "department": "Exam Cell"
}
```

Expected:

```text
200 OK
data.role: ROLE_INVIGILATOR
```

Fresh DB assumption:

```text
invigilatorId = 1
```

## 5. Create Courses

Endpoint:

```http
POST {{baseUrl}}/admin/courses
Authorization: Bearer {{adminToken}}
Content-Type: application/json
```

### CSE Course 1

```json
{
  "code": "CSE101",
  "title": "Data Structures",
  "credits": 4
}
```

### CSE Course 2

```json
{
  "code": "CSE102",
  "title": "Database Management Systems",
  "credits": 4
}
```

### ECE Course 1

```json
{
  "code": "ECE101",
  "title": "Digital Electronics",
  "credits": 4
}
```

### ECE Course 2

```json
{
  "code": "ECE102",
  "title": "Signals and Systems",
  "credits": 4
}
```

Expected:

```text
200 OK
message: Course created
```

Fresh DB assumption:

```text
CSE101 courseId = 1
CSE102 courseId = 2
ECE101 courseId = 3
ECE102 courseId = 4
```

Check courses:

```http
GET {{baseUrl}}/admin/courses
Authorization: Bearer {{adminToken}}
```

## 6. Create Halls

Endpoint:

```http
POST {{baseUrl}}/admin/halls
Authorization: Bearer {{adminToken}}
Content-Type: application/json
```

### Hall 1

```json
{
  "code": "HALL-A",
  "name": "Main Hall A",
  "capacity": 10,
  "rowsCount": 2,
  "columnsCount": 5
}
```

### Hall 2

```json
{
  "code": "HALL-B",
  "name": "Main Hall B",
  "capacity": 10,
  "rowsCount": 2,
  "columnsCount": 5
}
```

Expected:

```text
200 OK
message: Hall created
```

Check halls:

```http
GET {{baseUrl}}/admin/halls
Authorization: Bearer {{adminToken}}
```

## 7. Enroll Students In Courses

Endpoint:

```http
POST {{baseUrl}}/admin/enrollments
Authorization: Bearer {{adminToken}}
Content-Type: application/json
```

Fresh DB student ID assumption:

```text
CSE students: studentId 1, 2, 3, 4, 5
ECE students: studentId 6, 7, 8, 9, 10
```

If your DB is not fresh, run:

```sql
SELECT id, student_code FROM students ORDER BY id;
```

### Enroll CSE Students In CSE101 And CSE102

Run these 10 requests:

```json
{ "studentId": 1, "courseId": 1 }
```

```json
{ "studentId": 1, "courseId": 2 }
```

```json
{ "studentId": 2, "courseId": 1 }
```

```json
{ "studentId": 2, "courseId": 2 }
```

```json
{ "studentId": 3, "courseId": 1 }
```

```json
{ "studentId": 3, "courseId": 2 }
```

```json
{ "studentId": 4, "courseId": 1 }
```

```json
{ "studentId": 4, "courseId": 2 }
```

```json
{ "studentId": 5, "courseId": 1 }
```

```json
{ "studentId": 5, "courseId": 2 }
```

### Enroll ECE Students In ECE101 And ECE102

Run these 10 requests:

```json
{ "studentId": 6, "courseId": 3 }
```

```json
{ "studentId": 6, "courseId": 4 }
```

```json
{ "studentId": 7, "courseId": 3 }
```

```json
{ "studentId": 7, "courseId": 4 }
```

```json
{ "studentId": 8, "courseId": 3 }
```

```json
{ "studentId": 8, "courseId": 4 }
```

```json
{ "studentId": 9, "courseId": 3 }
```

```json
{ "studentId": 9, "courseId": 4 }
```

```json
{ "studentId": 10, "courseId": 3 }
```

```json
{ "studentId": 10, "courseId": 4 }
```

Expected for each:

```text
200 OK
message: Student enrolled
```

## 8. Create Exam Schedules

Endpoint:

```http
POST {{baseUrl}}/admin/schedules
Authorization: Bearer {{adminToken}}
Content-Type: application/json
```

Use future dates. If these dates are past on your machine, replace them with future dates.

### Schedule CSE101

```json
{
  "courseId": 1,
  "examDate": "2026-12-10",
  "session": "MORNING",
  "startTime": "09:00:00",
  "endTime": "12:00:00"
}
```

### Schedule CSE102

```json
{
  "courseId": 2,
  "examDate": "2026-12-10",
  "session": "AFTERNOON",
  "startTime": "14:00:00",
  "endTime": "17:00:00"
}
```

### Schedule ECE101

```json
{
  "courseId": 3,
  "examDate": "2026-12-10",
  "session": "MORNING",
  "startTime": "09:00:00",
  "endTime": "12:00:00"
}
```

### Schedule ECE102

```json
{
  "courseId": 4,
  "examDate": "2026-12-10",
  "session": "AFTERNOON",
  "startTime": "14:00:00",
  "endTime": "17:00:00"
}
```

Expected:

```text
200 OK
message: Exam schedule created
data.expectedStudents: 5
data.status: SCHEDULED
```

Important expected hall behavior:

```text
CSE101 and ECE101 should both be MORNING exams in the same hall.
CSE102 and ECE102 should both be AFTERNOON exams in the same hall.
Each hall has capacity 10, so 5 CSE + 5 ECE students fit exactly.
```

Fresh DB assumption:

```text
CSE101 scheduleId = 1
CSE102 scheduleId = 2
ECE101 scheduleId = 3
ECE102 scheduleId = 4
```

Check schedules:

```http
GET {{baseUrl}}/admin/schedules
Authorization: Bearer {{adminToken}}
```

## 9. Generate Seating

Endpoint:

```http
POST {{baseUrl}}/admin/schedules/{scheduleId}/seating
Authorization: Bearer {{adminToken}}
```

Generate seating for the two mixed exam sessions:

```http
POST {{baseUrl}}/admin/schedules/1/seating
POST {{baseUrl}}/admin/schedules/2/seating
```

Expected:

```text
200 OK
message: Seating generated
data contains 5 seat assignments for the requested schedule
```

Because CSE101 and ECE101 are in the same hall/date/session, generating seating for schedule `1` also creates ECE101 seating for schedule `3`.

Check CSE101 seating:

```http
GET {{baseUrl}}/admin/schedules/1/seating
Authorization: Bearer {{adminToken}}
```

Check ECE101 seating:

```http
GET {{baseUrl}}/admin/schedules/3/seating
Authorization: Bearer {{adminToken}}
```

Expected:

```text
200 OK
CSE101 seats should be R1C1, R1C3, R1C5, R2C2, R2C4
ECE101 seats should be R1C2, R1C4, R2C1, R2C3, R2C5
Overall hall order is CSE, ECE, CSE, ECE, CSE, ECE...
```

## 10. Assign Invigilator

Assign the same invigilator to both schedules running in the same hall and same session.

Endpoint:

```http
POST {{baseUrl}}/admin/schedules/1/invigilators
Authorization: Bearer {{adminToken}}
Content-Type: application/json
```

Body:

```json
{
  "invigilatorId": 1,
  "instructions": "Verify admit cards and mark attendance before exam starts."
}
```

Expected:

```text
200 OK
message: Invigilator assigned
data.id is assignmentId
```

Fresh DB assumption:

```text
CSE101 assignmentId = 1
```

Assign the same invigilator to ECE101 in the same hall/time:

```http
POST {{baseUrl}}/admin/schedules/3/invigilators
Authorization: Bearer {{adminToken}}
Content-Type: application/json
```

Body:

```json
{
  "invigilatorId": 1,
  "instructions": "Same hall mixed seating duty for ECE101."
}
```

Expected:

```text
200 OK
message: Invigilator assigned
```

Fresh DB assumption:

```text
ECE101 assignmentId = 2
```

## 11. Login As Student And Download Admit Card

Login as `cse_student1`.

Request:

```http
POST {{baseUrl}}/auth/login
Content-Type: application/json
```

Body:

```json
{
  "username": "cse_student1",
  "password": "password123"
}
```

Postman Tests tab:

```javascript
pm.test("Student login successful", function () {
  pm.response.to.have.status(200);
});
pm.environment.set("studentToken", pm.response.json().data.token);
```

View student schedule:

```http
GET {{baseUrl}}/student/schedules
Authorization: Bearer {{studentToken}}
```

Expected:

```text
200 OK
Student sees CSE101 and CSE102 schedules with seating after seating generation.
```

Download admit card for CSE101:

```http
GET {{baseUrl}}/student/admit-cards/1
Authorization: Bearer {{studentToken}}
```

Expected:

```text
200 OK
Content-Type: application/pdf
Postman can save the response as admit-card-1.pdf
```

## 12. Login As Invigilator

Request:

```http
POST {{baseUrl}}/auth/login
Content-Type: application/json
```

Body:

```json
{
  "username": "invigilator1",
  "password": "password123"
}
```

Postman Tests tab:

```javascript
pm.test("Invigilator login successful", function () {
  pm.response.to.have.status(200);
});
pm.environment.set("invigilatorToken", pm.response.json().data.token);
```

Check assignments:

```http
GET {{baseUrl}}/invigilator/assignments
Authorization: Bearer {{invigilatorToken}}
```

Expected:

```text
200 OK
data contains assignments for CSE101 and ECE101
```

## 13. Mark Attendance

Endpoint:

```http
POST {{baseUrl}}/invigilator/assignments/1/attendance
Authorization: Bearer {{invigilatorToken}}
Content-Type: application/json
```

Body:

```json
{
  "entries": [
    {
      "studentId": 1,
      "status": "PRESENT",
      "remarks": "Verified"
    },
    {
      "studentId": 2,
      "status": "PRESENT",
      "remarks": "Verified"
    },
    {
      "studentId": 3,
      "status": "ABSENT",
      "remarks": "Absent during attendance"
    },
    {
      "studentId": 4,
      "status": "PRESENT",
      "remarks": "Verified"
    },
    {
      "studentId": 5,
      "status": "PRESENT",
      "remarks": "Verified"
    }
  ]
}
```

Expected:

```text
200 OK
message: Attendance marked
data contains 5 attendance records
```

Mark ECE101 attendance using assignment `2`:

```http
POST {{baseUrl}}/invigilator/assignments/2/attendance
Authorization: Bearer {{invigilatorToken}}
Content-Type: application/json
```

Body:

```json
{
  "entries": [
    {
      "studentId": 6,
      "status": "PRESENT",
      "remarks": "Verified"
    },
    {
      "studentId": 7,
      "status": "PRESENT",
      "remarks": "Verified"
    },
    {
      "studentId": 8,
      "status": "PRESENT",
      "remarks": "Verified"
    },
    {
      "studentId": 9,
      "status": "ABSENT",
      "remarks": "Absent during attendance"
    },
    {
      "studentId": 10,
      "status": "PRESENT",
      "remarks": "Verified"
    }
  ]
}
```

Expected:

```text
200 OK
message: Attendance marked
data contains 5 ECE attendance records
```

## 14. File Invigilator Incident Report

Endpoint:

```http
POST {{baseUrl}}/invigilator/assignments/1/incident
Authorization: Bearer {{invigilatorToken}}
Content-Type: application/json
```

Body:

```json
{
  "incidentReport": "Student CSE-003 was absent. No malpractice or violation observed."
}
```

Expected:

```text
200 OK
message: Incident report updated
data.incidentReport contains submitted report
```

Optional ECE101 incident report:

```http
POST {{baseUrl}}/invigilator/assignments/2/incident
Authorization: Bearer {{invigilatorToken}}
Content-Type: application/json
```

Body:

```json
{
  "incidentReport": "Student ECE-004 was absent. Mixed CSE/ECE seating followed correctly."
}
```

## 15. Generate Admin Reports

Login as admin again if needed, or reuse `adminToken`.

### Attendance Percentage Report

Request:

```http
POST {{baseUrl}}/admin/reports
Authorization: Bearer {{adminToken}}
Content-Type: application/json
```

Body:

```json
{
  "reportType": "ATTENDANCE_PERCENTAGE",
  "startDate": "2026-12-10",
  "endDate": "2026-12-11"
}
```

Expected:

```text
200 OK
message: Report generated
payload contains attendancePercentage
```

### Hall Utilization Report

Request:

```http
POST {{baseUrl}}/admin/reports
Authorization: Bearer {{adminToken}}
Content-Type: application/json
```

Body:

```json
{
  "reportType": "HALL_UTILIZATION",
  "startDate": "2026-12-10",
  "endDate": "2026-12-11"
}
```

Expected:

```text
200 OK
message: Report generated
payload contains utilizationPercentage
```

Fetch attendance reports:

```http
GET {{baseUrl}}/admin/reports?type=ATTENDANCE_PERCENTAGE&startDate=2026-12-10&endDate=2026-12-11
Authorization: Bearer {{adminToken}}
```

Fetch hall utilization reports:

```http
GET {{baseUrl}}/admin/reports?type=HALL_UTILIZATION&startDate=2026-12-10&endDate=2026-12-11
Authorization: Bearer {{adminToken}}
```

## 16. Negative Security Tests

### Invigilator Tries Admin API

```http
GET {{baseUrl}}/admin/users
Authorization: Bearer {{invigilatorToken}}
```

Expected:

```text
403 Forbidden
error: Forbidden
```

### Student Tries Invigilator API

```http
GET {{baseUrl}}/invigilator/assignments
Authorization: Bearer {{studentToken}}
```

Expected:

```text
403 Forbidden
error: Forbidden
```

### Invalid Token

```http
GET {{baseUrl}}/admin/users
Authorization: Bearer invalid-token
```

Expected:

```text
401 Unauthorized
error: Unauthorized
```

## 17. Quick Checklist

Use this to confirm the full workflow:

```text
[ ] Admin login works
[ ] 10 students created
[ ] 1 invigilator created
[ ] 4 courses created
[ ] 2 halls created
[ ] CSE students enrolled in CSE101 and CSE102
[ ] ECE students enrolled in ECE101 and ECE102
[ ] 4 schedules created
[ ] Seating generated for each schedule
[ ] Student can view schedule
[ ] Student can download admit card PDF
[ ] Invigilator can view assignment
[ ] Invigilator can mark attendance
[ ] Invigilator can file incident report
[ ] Admin can generate attendance report
[ ] Admin can generate hall utilization report
[ ] Wrong role returns 403
[ ] Invalid token returns 401
```

## 18. Common Errors

`409 Conflict: Username already exists`

The test data already exists. Use a fresh database, delete previous records, or change usernames/emails/reference codes.

`404 Student not found`

The `studentId` in enrollment or attendance is not correct. Check:

```sql
SELECT id, student_code FROM students ORDER BY id;
```

`404 Invigilator not found`

The `invigilatorId` is not correct. Check:

```sql
SELECT id, employee_code FROM invigilators ORDER BY id;
```

`400 Cannot schedule exam for a course with no enrolled students`

Enroll students before creating schedules.

`409 Student conflict detected`

The same students already have another exam on the same date and session. Change the session or date.

`404 Seating has not been generated for this student`

Generate seating before downloading admit card.
