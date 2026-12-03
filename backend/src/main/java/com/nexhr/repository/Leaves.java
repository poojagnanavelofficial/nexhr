package com.nexhr.repository;
import com.nexhr.entity.LeaveRequest;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import java.time.LocalDate;
import java.util.List;
public interface Leaves extends JpaRepository<LeaveRequest,Long>, JpaSpecificationExecutor<LeaveRequest>{
    Page<LeaveRequest> findByEmployeeId(Long id,Pageable page);
    boolean existsByEmployeeIdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
        Long employeeId,List<String> statuses,LocalDate end,LocalDate start);
}
