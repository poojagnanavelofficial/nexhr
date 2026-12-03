package com.nexhr.controller;
import com.nexhr.dto.Auth.Profile;
import com.nexhr.dto.Work.*;
import com.nexhr.service.WorkService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class WorkController {
    private final WorkService service;
    public WorkController(WorkService service){this.service=service;}
    @PostMapping("/attendance/check-in") public Shift enter(@AuthenticationPrincipal Profile p){return service.punch(p.employeeId(),true);}
    @PostMapping("/attendance/check-out") public Shift exit(@AuthenticationPrincipal Profile p){return service.punch(p.employeeId(),false);}
    @GetMapping("/attendance/my") public Page<Shift> shifts(@AuthenticationPrincipal Profile p,Pageable page){return service.attendanceHistory(p.employeeId(),page);}
    @GetMapping("/attendance") public Page<Shift> allShifts(Pageable page){return service.attendanceHistory(null,page);}
    @PostMapping("/leaves") public Leave apply(@AuthenticationPrincipal Profile p,@Valid @RequestBody Application f){return service.apply(p.employeeId(),f);}
    @GetMapping("/leaves/my") public Page<Leave> mine(@AuthenticationPrincipal Profile p,Pageable page){return service.leaveHistory(p.employeeId(),page);}
    @GetMapping("/leaves") public Page<Leave> all(Pageable page){return service.leaveHistory(null,page);}
    @PutMapping("/leaves/{id}/approve") public Leave approve(@AuthenticationPrincipal Profile p,@PathVariable Long id,@Valid @RequestBody Review r){return service.decide(p,id,"APPROVED",r.remarks());}
    @PutMapping("/leaves/{id}/reject") public Leave reject(@AuthenticationPrincipal Profile p,@PathVariable Long id,@Valid @RequestBody Review r){return service.decide(p,id,"REJECTED",r.remarks());}
    @PutMapping("/leaves/{id}/cancel") public Leave cancel(@AuthenticationPrincipal Profile p,@PathVariable Long id){return service.decide(p,id,"CANCELLED",null);}
}
