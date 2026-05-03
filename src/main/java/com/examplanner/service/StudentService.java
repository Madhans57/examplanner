package com.examplanner.service;

import com.examplanner.dto.StudentScheduleResponse;
import com.examplanner.entity.ExamSchedule;
import com.examplanner.entity.SeatingPlan;
import com.examplanner.entity.Student;
import com.examplanner.exception.NotFoundException;
import com.examplanner.repository.ExamScheduleRepository;
import com.examplanner.repository.SeatingPlanRepository;
import com.examplanner.repository.StudentRepository;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final ExamScheduleRepository examScheduleRepository;
    private final SeatingPlanRepository seatingPlanRepository;

    @Transactional(readOnly = true)
    public List<StudentScheduleResponse> getMySchedules(String username) {
        Student student = studentRepository.findByUserUsername(username)
                .orElseThrow(() -> new NotFoundException("Student profile not found"));
        return examScheduleRepository.findDetailedSchedulesForStudent(student.getId()).stream()
                .map(schedule -> new StudentScheduleResponse(
                        DtoMapper.toScheduleResponse(schedule),
                        seatingPlanRepository.findByScheduleIdAndStudentId(schedule.getId(), student.getId())
                                .map(DtoMapper::toSeatingResponse)
                                .orElse(null)
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public byte[] generateAdmitCard(String username, Long scheduleId) {
        Student student = studentRepository.findByUserUsername(username)
                .orElseThrow(() -> new NotFoundException("Student profile not found"));
        ExamSchedule schedule = examScheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new NotFoundException("Exam schedule not found"));
        SeatingPlan seatingPlan = seatingPlanRepository.findByScheduleIdAndStudentId(scheduleId, student.getId())
                .orElseThrow(() -> new NotFoundException("Seating has not been generated for this student"));

        try (PDDocument document = new PDDocument(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.setLeading(18f);
                content.beginText();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 18);
                content.newLineAtOffset(50, 760);
                content.showText("ExamPlanner Admit Card");
                content.newLine();
                content.newLine();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                content.showText("Student Name: " + student.getUser().getFullName());
                content.newLine();
                content.showText("Student Code: " + student.getStudentCode());
                content.newLine();
                content.showText("Course: " + schedule.getCourse().getCode() + " - " + schedule.getCourse().getTitle());
                content.newLine();
                content.showText("Exam Date: " + schedule.getExamDate());
                content.newLine();
                content.showText("Session: " + schedule.getSession());
                content.newLine();
                content.showText("Hall: " + schedule.getHall().getCode() + " - " + schedule.getHall().getName());
                content.newLine();
                content.showText("Seat Number: " + seatingPlan.getSeatNumber());
                content.endText();
            }
            document.save(outputStream);
            return outputStream.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to generate admit card PDF");
        }
    }
}
