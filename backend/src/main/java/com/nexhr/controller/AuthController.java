package com.nexhr.controller;
import com.nexhr.dto.Auth.*;
import com.nexhr.service.AuthenticationService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationService service;
    public AuthController(AuthenticationService service) { this.service=service; }
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public Profile register(@Valid @RequestBody Registration form) { return service.register(form); }
    @PostMapping("/login") public Session login(@Valid @RequestBody Login form) { return service.login(form); }
    @GetMapping("/me") public Profile me(@AuthenticationPrincipal Profile profile) { return profile; }
    @PostMapping("/logout") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@AuthenticationPrincipal Profile profile) { service.logout(profile.id()); }
    @ExceptionHandler(DataIntegrityViolationException.class) @ResponseStatus(HttpStatus.CONFLICT)
    public void conflict() {}
}
