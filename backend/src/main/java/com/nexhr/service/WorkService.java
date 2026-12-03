package com.nexhr.service;
import com.nexhr.dto.Auth.Profile;
import com.nexhr.dto.Work.*;
import com.nexhr.entity.*;
import com.nexhr.repository.*;
import jakarta.persistence.*;
import java.math.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class WorkService {
    private final EntityManager db;
    private final AttendanceRecords shifts;
    private final Leaves leaves;
    private final ZoneId zone;
    public WorkService(EntityManager db,AttendanceRecords shifts,Leaves leaves,
            @Value("${app.business-zone:Asia/Kolkata}") String zone) {
        this.db=db; this.shifts=shifts; this.leaves=leaves; this.zone=ZoneId.of(zone);
    }
    public Shift punch(Long employeeId,boolean entering) {
        db.find(Employee.class,employeeId,LockModeType.PESSIMISTIC_WRITE);
        db.createNativeQuery("select set_config('nexhr.actor_id',cast(id as text),true) from users where employee_id=:employee").setParameter("employee",employeeId).getSingleResult();
        ZonedDateTime now=ZonedDateTime.now(zone);
        Attendance a=shifts.findByEmployeeIdAndAttendanceDate(employeeId,now.toLocalDate()).orElse(null);
        if(entering){
            if(a!=null) throw conflict("Already checked in today");
            a=new Attendance(); a.employeeId=employeeId; a.attendanceDate=now.toLocalDate();
            a.checkIn=now.toInstant(); a.status=now.toLocalTime().isAfter(LocalTime.of(9,30))?"LATE":"PRESENT";
        } else {
            if(a==null || a.checkOut!=null) throw conflict("An open shift is required");
            a.checkOut=now.toInstant();
            long seconds=Duration.between(a.checkIn,a.checkOut).getSeconds();
            a.workingHours=BigDecimal.valueOf(seconds).divide(BigDecimal.valueOf(3600),2,RoundingMode.HALF_UP);
            if(seconds<4*3600) a.status="HALF_DAY";
        }
        return Shift.from(shifts.save(a));
    }
    public Leave apply(Long employeeId,Application f) {
        long days=ChronoUnit.DAYS.between(f.startDate(),f.endDate())+1;
        if(f.startDate().isBefore(LocalDate.now(zone)) || days<1 || days>999)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid leave dates");
        db.find(Employee.class,employeeId,LockModeType.PESSIMISTIC_WRITE);
        db.createNativeQuery("select set_config('nexhr.actor_id',cast(id as text),true) from users where employee_id=:employee").setParameter("employee",employeeId).getSingleResult();
        if(leaves.existsByEmployeeIdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            employeeId,List.of("PENDING","APPROVED"),f.endDate(),f.startDate())) throw conflict("Overlapping leave");
        LeaveRequest l=new LeaveRequest(); l.employeeId=employeeId; l.leaveType=f.type();
        l.startDate=f.startDate(); l.endDate=f.endDate(); l.numberOfDays=BigDecimal.valueOf(days);
        l.reason=f.reason().strip(); l.applicationDate=Instant.now(); l.status="PENDING";
        return Leave.from(leaves.save(l));
    }
    public Leave decide(Profile actor,Long id,String decision,String remarks){
        LeaveRequest l=db.find(LeaveRequest.class,id,LockModeType.PESSIMISTIC_WRITE);
        if(l==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        boolean own=l.employeeId.equals(actor.employeeId());
        if(decision.equals("CANCELLED")?!own:own || !actor.role().equals("ADMIN"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if(!l.status.equals("PENDING")) throw conflict("Request already resolved");
        db.createNativeQuery("select set_config('nexhr.actor_id',:actor,true)").setParameter("actor",actor.id().toString()).getSingleResult();
        l.status=decision; l.reviewedBy=actor.id(); l.reviewedAt=Instant.now(); l.adminRemarks=remarks;
        return Leave.from(l);
    }
    private ResponseStatusException conflict(String message){return new ResponseStatusException(HttpStatus.CONFLICT,message);}
    public Page<Leave> leaveHistory(Long employee, Pageable page){
        return (employee==null?leaves.findAll(page):leaves.findByEmployeeId(employee,page)).map(Leave::from);
    }
    public Page<Shift> attendanceHistory(Long employee, Pageable page){
        return (employee==null?shifts.findAll(page):shifts.findByEmployeeId(employee,page)).map(Shift::from);
    }
}
