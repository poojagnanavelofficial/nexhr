package com.nexhr.entity;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name="leave_requests")
public class LeaveRequest {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public Long employeeId;
    public String leaveType;
    public LocalDate startDate;
    public LocalDate endDate;
    public BigDecimal numberOfDays;
    public String reason;
    public String status;
    public Instant applicationDate;
    public Long reviewedBy;
    public String adminRemarks;
    public Instant reviewedAt;
}
