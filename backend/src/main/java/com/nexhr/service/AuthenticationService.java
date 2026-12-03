package com.nexhr.service;
import com.nexhr.dto.Auth.*;
import com.nexhr.entity.*;
import com.nexhr.repository.*;
import com.nexhr.security.Tokens;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.*;
import java.nio.charset.StandardCharsets;

@Service
@Transactional
public class AuthenticationService {
    private final Accounts accounts;
    private final Employees employees;
    private final BCryptPasswordEncoder encoder;
    private final Tokens tokens;
    public AuthenticationService(Accounts accounts,Employees employees,BCryptPasswordEncoder encoder,Tokens tokens) {
        this.accounts=accounts; this.employees=employees; this.encoder=encoder; this.tokens=tokens;
    }
    public Profile register(Registration form) {
        if(form.password().getBytes(StandardCharsets.UTF_8).length>72)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password exceeds 72 bytes");
        Employee e=new Employee();
        e.email=form.email().strip().toLowerCase(Locale.ROOT);
        e.employeeCode="NX-"+UUID.randomUUID().toString().replace("-","").substring(0,24);
        e.firstName=form.firstName().strip(); e.lastName=form.lastName().strip();
        e.jobTitle="Employee"; e.joiningDate=LocalDate.now(); e.employmentStatus="ACTIVE";
        Account a=new Account();
        a.employee=employees.save(e); a.email=e.email; a.role="EMPLOYEE"; a.enabled=true;
        a.passwordHash=encoder.encode(form.password());
        return Profile.from(accounts.save(a));
    }
    public Session login(Login form) {
        Account a=accounts.findByEmail(form.email().strip().toLowerCase(Locale.ROOT))
            .filter(account->account.enabled && encoder.matches(form.password(),account.passwordHash))
            .orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return new Session(tokens.issue(a),Profile.from(a));
    }
    public void logout(Long id) { accounts.revoke(id); }
}
