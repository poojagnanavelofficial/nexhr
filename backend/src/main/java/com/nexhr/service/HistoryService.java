package com.nexhr.service;
import com.nexhr.dto.Work.*;
import com.nexhr.entity.*;
import com.nexhr.repository.*;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.jdbc.core.JdbcTemplate;

@Service
public class HistoryService {
    public record Filters(Long employee,String department,String status,String type,LocalDate start,LocalDate end) {}
    private final AttendanceRecords shifts;private final Leaves leaves;private final JdbcTemplate db;
    public HistoryService(AttendanceRecords shifts,Leaves leaves,JdbcTemplate db){this.shifts=shifts;this.leaves=leaves;this.db=db;}
    private void dates(Filters f){if(f.start()!=null && f.end()!=null && f.start().isAfter(f.end()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);}
    public Page<Shift> shifts(Filters f,Pageable page){
        dates(f);
        return shifts.findAll((root,query,cb)->{
            var terms=new ArrayList<Predicate>();
            if(f.employee()!=null)terms.add(cb.equal(root.get("employeeId"),f.employee()));
            if(f.status()!=null&&!f.status().isBlank())terms.add(cb.equal(root.get("status"),f.status()));
            if(f.start()!=null)terms.add(cb.greaterThanOrEqualTo(root.get("attendanceDate"),f.start()));
            if(f.end()!=null)terms.add(cb.lessThanOrEqualTo(root.get("attendanceDate"),f.end()));
            if(f.department()!=null&&!f.department().isBlank()){
                var sub=query.subquery(Long.class);var e=sub.from(Employee.class);
                var ids=db.queryForList("select id from departments where name=?",Long.class,f.department());
                if(ids.isEmpty())terms.add(cb.disjunction());else{ sub.select(e.get("id")).where(e.get("departmentId").in(ids));terms.add(root.get("employeeId").in(sub));}
            }
            return cb.and(terms.toArray(Predicate[]::new));
        },page).map(Shift::from);
    }
    public Page<Leave> leaves(Filters f,Pageable page){
        dates(f);
        return leaves.findAll((root,query,cb)->{
            var terms=new ArrayList<Predicate>();
            if(f.employee()!=null)terms.add(cb.equal(root.get("employeeId"),f.employee()));
            if(f.status()!=null&&!f.status().isBlank())terms.add(cb.equal(root.get("status"),f.status()));
            if(f.type()!=null&&!f.type().isBlank())terms.add(cb.equal(root.get("leaveType"),f.type()));
            if(f.start()!=null)terms.add(cb.greaterThanOrEqualTo(root.get("endDate"),f.start()));
            if(f.end()!=null)terms.add(cb.lessThanOrEqualTo(root.get("startDate"),f.end()));
            return cb.and(terms.toArray(Predicate[]::new));
        },page).map(Leave::from);
    }
    public Shift shift(Long id,Long owner){return shifts.findById(id).filter(a->owner==null||a.employeeId.equals(owner)).map(Shift::from).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
    public Leave leave(Long id,Long owner){return leaves.findById(id).filter(a->owner==null||a.employeeId.equals(owner)).map(Leave::from).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
}
