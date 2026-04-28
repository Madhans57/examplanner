package com.examplanner.repository;

import com.examplanner.entity.AttendanceRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {

    List<AttendanceRecord> findByScheduleId(Long scheduleId);

    @Query("""
            select count(ar)
            from AttendanceRecord ar
            where ar.schedule.id = :scheduleId
              and ar.status = com.examplanner.entity.AttendanceStatus.PRESENT
            """)
    long countPresentByScheduleId(@Param("scheduleId") Long scheduleId);
}
