package com.nexhr.controller;
import com.nexhr.service.Reports;
import java.time.LocalDate;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class ReportController {
    private final Reports reports;
    public ReportController(Reports reports){this.reports=reports;}
    @GetMapping("/api/dashboard/admin") public Map<String,Object> dashboard(){return reports.dashboard();}
    @GetMapping("/api/reports/{kind}") public List<Map<String,Object>> rows(@PathVariable String kind,
        @RequestParam(defaultValue="1900-01-01") LocalDate start,@RequestParam(defaultValue="9999-12-31") LocalDate end,
        @RequestParam(defaultValue="") String department,@RequestParam(required=false) Long employee,
        @RequestParam(defaultValue="") String status){return reports.rows(kind,start,end,department,employee,status);}
}
