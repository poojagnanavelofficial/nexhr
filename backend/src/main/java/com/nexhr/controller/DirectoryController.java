package com.nexhr.controller;
import com.nexhr.dto.Auth.Profile;
import com.nexhr.dto.Directory.*;
import com.nexhr.service.DirectoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/employees")
public class DirectoryController {
    private final DirectoryService service;
    public DirectoryController(DirectoryService service){this.service=service;}
    @GetMapping public Page<Details> list(@RequestParam(defaultValue="") String q,@RequestParam(defaultValue="") String department,
        @RequestParam(defaultValue="") String jobTitle,@RequestParam(defaultValue="") String status,Pageable page){
        return service.search(q,department,jobTitle,status,page);
    }
    @GetMapping("/{id}") public Details get(@PathVariable Long id){return service.details(id);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Details create(@Valid @RequestBody Edit form,@AuthenticationPrincipal Profile p){
        return service.save(null,p.employeeId(),form);
    }
    @PutMapping("/{id}") public Details edit(@PathVariable Long id,@Valid @RequestBody Edit form,@AuthenticationPrincipal Profile p){
        return service.save(id,p.employeeId(),form);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Long id,@AuthenticationPrincipal Profile p){service.deactivate(id,p.employeeId());}
}
