package com.nexhr.controller;
import com.nexhr.dto.Auth.Profile;
import com.nexhr.dto.Directory.Details;
import com.nexhr.service.*;
import com.nexhr.service.ProfileService.*;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public class ProfileController {
    private final org.springframework.jdbc.core.JdbcTemplate db; private final DirectoryService directory;private final ProfileService profiles;private final WorkService work;
    public ProfileController(DirectoryService directory,ProfileService profiles,WorkService work,org.springframework.jdbc.core.JdbcTemplate db){
        this.db=db;
        this.directory=directory;this.profiles=profiles;this.work=work;
    }
    @GetMapping("/api/dashboard/employee") public Map<String,Object> dashboard(@AuthenticationPrincipal Profile p){
        var page=PageRequest.of(0,5,Sort.by("id").descending());
        return Map.of("profile",directory.details(p.employeeId()),"attendance",work.attendanceHistory(p.employeeId(),page),
            "leave",work.leaveHistory(p.employeeId(),page),
            "summary",db.queryForMap("""
                select (select count(*) from leave_requests where employee_id=? and status='PENDING') as pending,
                (select coalesce(sum(number_of_days),0) from leave_requests where employee_id=? and status='APPROVED') as approved_days,
                (select coalesce(sum(working_hours),0) from attendance where employee_id=? and date_trunc('month',attendance_date)=date_trunc('month',cast(? as date))) as month_hours
                """,p.employeeId(),p.employeeId(),p.employeeId(),java.time.LocalDate.now(java.time.ZoneId.of("Asia/Kolkata"))));
    }
    @PutMapping("/api/profile") public Details update(@AuthenticationPrincipal Profile p,@Valid @RequestBody Contact f){return profiles.update(p.employeeId(),f);}
    @PostMapping("/api/employees/{id}/recovery") public Map<String,String> issue(@PathVariable Long id){return profiles.issue(id);}
    @PostMapping("/api/auth/reset") public void reset(@Valid @RequestBody Reset f){profiles.reset(f);}
}
