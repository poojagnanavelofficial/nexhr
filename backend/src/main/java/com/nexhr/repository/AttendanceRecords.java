package com.nexhr.repository;
import com.nexhr.entity.Attendance;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import java.time.LocalDate;
import java.util.Optional;
public interface AttendanceRecords extends JpaRepository<Attendance,Long>, JpaSpecificationExecutor<Attendance>{
    Optional<Attendance> findByEmployeeIdAndAttendanceDate(Long id,LocalDate date);
    Page<Attendance> findByEmployeeId(Long employeeId,Pageable page);
}
