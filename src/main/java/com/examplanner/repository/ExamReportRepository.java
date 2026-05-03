package com.examplanner.repository;

import com.examplanner.entity.ExamReport;
import com.examplanner.entity.ReportType;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExamReportRepository extends JpaRepository<ExamReport, Long> {

    @Query("""
            select er
            from ExamReport er
            join fetch er.generatedBy
            where er.reportType = :reportType
              and er.reportDate between :start and :end
            order by er.generatedAt desc
            """)
    List<ExamReport> findDetailedByReportTypeAndReportDateBetween(
            @Param("reportType") ReportType reportType,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );
}
