package com.examplanner.repository;

import com.examplanner.entity.ExamReport;
import com.examplanner.entity.ReportType;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamReportRepository extends JpaRepository<ExamReport, Long> {

    List<ExamReport> findByReportTypeAndReportDateBetweenOrderByGeneratedAtDesc(ReportType reportType, LocalDate start, LocalDate end);
}
