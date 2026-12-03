package com.nexhr.dto;
import com.nexhr.entity.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.BigDecimal;

public class Work {
    public record Application(@NotNull @Pattern(regexp="CASUAL|SICK|EARNED|UNPAID") String type,
        @NotNull LocalDate startDate,@NotNull LocalDate endDate,@NotBlank @Size(max=2000) String reason) {}
    public record Review(@Size(max=2000) String remarks) {}
    public record Shift(Long id, Long employeeId, LocalDate date, Instant checkIn, Instant checkOut,
        BigDecimal workingHours,String status) {
        public static Shift from(Attendance a){return new Shift(a.id,a.employeeId,a.attendanceDate,
            a.checkIn,a.checkOut,a.workingHours,a.status);}
    }
    public record Leave(Long id,Long employeeId,String type,LocalDate startDate,LocalDate endDate,
        BigDecimal days,String reason,String status,Instant appliedAt,String remarks,Instant reviewedAt) {
        public static Leave from(LeaveRequest l){return new Leave(l.id,l.employeeId,l.leaveType,
            l.startDate,l.endDate,l.numberOfDays,l.reason,l.status,l.applicationDate,l.adminRemarks,l.reviewedAt);}
    }
}
