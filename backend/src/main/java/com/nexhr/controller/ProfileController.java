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
    private final DirectoryService directory;private final ProfileService profiles;private final WorkService work;
    public ProfileController(DirectoryService directory,ProfileService profiles,WorkService work){
        this.directory=directory;this.profiles=profiles;this.work=work;
    }
    @GetMapping("/api/dashboard/employee") public Map<String,Object> dashboard(@AuthenticationPrincipal Profile p){
        var page=PageRequest.of(0,5,Sort.by("id").descending());
        return Map.of("profile",directory.details(p.employeeId()),"attendance",work.attendanceHistory(p.employeeId(),page),
            "leave",work.leaveHistory(p.employeeId(),page));
    }
    @PutMapping("/api/profile") public Details update(@AuthenticationPrincipal Profile p,@Valid @RequestBody Contact f){return profiles.update(p.employeeId(),f);}
    @PostMapping("/api/employees/{id}/recovery") public Map<String,String> issue(@PathVariable Long id){return profiles.issue(id);}
    @PostMapping("/api/auth/reset") public void reset(@Valid @RequestBody Reset f){profiles.reset(f);}
}
