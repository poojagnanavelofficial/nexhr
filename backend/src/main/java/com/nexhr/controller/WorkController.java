package com.nexhr.controller;
import com.nexhr.dto.Auth.Profile;
import com.nexhr.dto.Work.*;
import com.nexhr.service.WorkService;
import com.nexhr.service.HistoryService;
import com.nexhr.service.HistoryService.Filters;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class WorkController {
    private final WorkService service;
    private final HistoryService history;
    public WorkController(WorkService service,HistoryService history){this.service=service;this.history=history;}
    @PostMapping("/attendance/check-in") public Shift enter(@AuthenticationPrincipal Profile p){return service.punch(p.employeeId(),true);}
    @PostMapping("/attendance/check-out") public Shift exit(@AuthenticationPrincipal Profile p){return service.punch(p.employeeId(),false);}
    @GetMapping("/attendance/my") public Page<Shift> shifts(@AuthenticationPrincipal Profile p,Pageable page){return service.attendanceHistory(p.employeeId(),page);}
    @GetMapping("/attendance") public Page<Shift> allShifts(@ModelAttribute Filters filters,Pageable page){return history.shifts(filters,page);}
    @PostMapping("/leaves") public Leave apply(@AuthenticationPrincipal Profile p,@Valid @RequestBody Application f){return service.apply(p.employeeId(),f);}
    @GetMapping("/leaves/my") public Page<Leave> mine(@AuthenticationPrincipal Profile p,Pageable page){return service.leaveHistory(p.employeeId(),page);}
    @GetMapping("/leaves") public Page<Leave> all(@ModelAttribute Filters filters,Pageable page){return history.leaves(filters,page);}
    @GetMapping("/attendance/{id}") public Shift shift(@PathVariable Long id,@AuthenticationPrincipal Profile p){return history.shift(id,p.role().equals("ADMIN")?null:p.employeeId());}
    @GetMapping("/leaves/{id}") public Leave leave(@PathVariable Long id,@AuthenticationPrincipal Profile p){return history.leave(id,p.role().equals("ADMIN")?null:p.employeeId());}
    @PutMapping("/leaves/{id}/approve") public Leave approve(@AuthenticationPrincipal Profile p,@PathVariable Long id,@Valid @RequestBody Review r){return service.decide(p,id,"APPROVED",r.remarks());}
    @PutMapping("/leaves/{id}/reject") public Leave reject(@AuthenticationPrincipal Profile p,@PathVariable Long id,@Valid @RequestBody Review r){return service.decide(p,id,"REJECTED",r.remarks());}
    @PutMapping("/leaves/{id}/cancel") public Leave cancel(@AuthenticationPrincipal Profile p,@PathVariable Long id){return service.decide(p,id,"CANCELLED",null);}
}
