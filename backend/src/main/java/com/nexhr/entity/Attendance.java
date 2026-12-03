package com.nexhr.entity;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name="attendance")
public class Attendance {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public Long employeeId;
    public LocalDate attendanceDate;
    public Instant checkIn;
    public Instant checkOut;
    public BigDecimal workingHours;
    public String status;
}
