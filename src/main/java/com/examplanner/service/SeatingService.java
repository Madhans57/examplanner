package com.examplanner.service;

import com.examplanner.dto.SeatingPlanResponse;
import com.examplanner.entity.Enrollment;
import com.examplanner.entity.ExamSchedule;
import com.examplanner.entity.ExamStatus;
import com.examplanner.entity.SeatingPlan;
import com.examplanner.exception.ConflictException;
import com.examplanner.exception.NotFoundException;
import com.examplanner.repository.EnrollmentRepository;
import com.examplanner.repository.ExamScheduleRepository;
import com.examplanner.repository.SeatingPlanRepository;
import jakarta.transaction.Transactional;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class SeatingService {

    private final ExamScheduleRepository examScheduleRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SeatingPlanRepository seatingPlanRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public List<SeatingPlanResponse> generateSeating(Long scheduleId) {
        ExamSchedule requestedSchedule = examScheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new NotFoundException("Exam schedule not found"));

        List<ExamSchedule> allSchedules = examScheduleRepository.findByHallIdAndExamDateAndSessionOrderByIdAsc(
                requestedSchedule.getHall().getId(), requestedSchedule.getExamDate(), requestedSchedule.getSession());

        int totalExpectedStudents = 0;
        List<List<SeatingPlan>> unassignedStudentsBySchedule = new ArrayList<>();

        for (ExamSchedule schedule : allSchedules) {
            List<Enrollment> enrollments = enrollmentRepository.findByCourseId(schedule.getCourse().getId());
            totalExpectedStudents += enrollments.size();

            if (!enrollments.isEmpty()) {
                List<Enrollment> shuffled = new ArrayList<>(enrollments);
                Collections.shuffle(shuffled, secureRandom);

                List<SeatingPlan> plansForSchedule = new ArrayList<>();
                for (Enrollment e : shuffled) {
                    plansForSchedule.add(SeatingPlan.builder()
                            .schedule(schedule)
                            .student(e.getStudent())
                            .build());
                }
                unassignedStudentsBySchedule.add(plansForSchedule);
            }
            seatingPlanRepository.deleteByScheduleId(schedule.getId());
        }

        if (totalExpectedStudents == 0) {
            throw new ConflictException("No enrolled students found for seating generation");
        }
        if (requestedSchedule.getHall().getRowsCount() * requestedSchedule.getHall().getColumnsCount() < totalExpectedStudents) {
            throw new ConflictException("Hall seating grid cannot accommodate all students");
        }

        List<SeatingPlan> interleavedPlans = new ArrayList<>();
        boolean moreStudents = true;
        while (moreStudents) {
            moreStudents = false;
            for (List<SeatingPlan> schedulePlans : unassignedStudentsBySchedule) {
                if (!schedulePlans.isEmpty()) {
                    interleavedPlans.add(schedulePlans.remove(0));
                    moreStudents = true;
                }
            }
        }

        int rowCount = requestedSchedule.getHall().getRowsCount();
        int columnCount = requestedSchedule.getHall().getColumnsCount();

        for (int index = 0; index < interleavedPlans.size(); index++) {
            int row = (index / columnCount) + 1;
            int column = (index % columnCount) + 1;
            if (row > rowCount) {
                throw new ConflictException("Not enough seat rows for the current hall");
            }
            String seatNumber = "R" + row + "C" + column;

            SeatingPlan plan = interleavedPlans.get(index);
            plan.setSeatRow(row);
            plan.setSeatColumn(column);
            plan.setSeatNumber(seatNumber);
        }

        List<SeatingPlan> saved = seatingPlanRepository.saveAll(interleavedPlans);

        for (ExamSchedule schedule : allSchedules) {
            schedule.setStatus(ExamStatus.SEATING_GENERATED);
            examScheduleRepository.save(schedule);
        }

        log.info("Generated {} seating assignments across {} schedules in hall {}",
                saved.size(), allSchedules.size(), requestedSchedule.getHall().getCode());

        return saved.stream()
                .filter(p -> p.getSchedule().getId().equals(scheduleId))
                .map(DtoMapper::toSeatingResponse)
                .toList();
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<SeatingPlanResponse> getSeating(Long scheduleId) {
        return seatingPlanRepository.findByScheduleIdOrderBySeatRowAscSeatColumnAsc(scheduleId)
                .stream()
                .map(DtoMapper::toSeatingResponse)
                .toList();
    }
}
