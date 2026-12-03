package com.nexhr.service;
import com.nexhr.repository.*;
import com.nexhr.entity.*;
import com.nexhr.dto.Directory.Details;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.constraints.*;
import java.security.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service @Transactional
public class ProfileService {
    public record Contact(@Size(max=30) String phone,@Size(max=2000) String address,@Size(max=2048) String profileImageUrl){}
    public record Reset(@NotBlank @Size(max=100) String code,@NotBlank @Size(min=12,max=72) String password){}
    private final Accounts accounts; private final JdbcTemplate db; private final DirectoryService directory;
    private final BCryptPasswordEncoder encoder;
    public ProfileService(Accounts accounts,JdbcTemplate db,DirectoryService directory,BCryptPasswordEncoder encoder){
        this.accounts=accounts;this.db=db;this.directory=directory;this.encoder=encoder;
    }
    public Details update(Long id,Contact f){
        db.queryForObject("select set_config('nexhr.actor_id',cast(id as text),true) from users where employee_id=?",String.class,id);
        Employee e=accounts.findByEmployeeId(id).orElseThrow().employee;
        e.phone=f.phone();e.address=f.address();e.profileImageUrl=f.profileImageUrl();e.updatedAt=java.time.Instant.now();
        return directory.details(id);
    }
    private String digest(String value){
        try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}
        catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}
    }
    public Map<String,String> issue(Long employeeId){
        Account a=accounts.findByEmployeeId(employeeId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        db.queryForObject("select id from users where id=? for update",Long.class,a.id);
        byte[] bytes=new byte[32];new SecureRandom().nextBytes(bytes);
        String code=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        db.update("delete from password_resets where user_id=? or expires_at<now()",a.id);
        db.update("insert into password_resets(token_hash,user_id,expires_at) values(?,?,now()+interval '15 minutes')",digest(code),a.id);
        return Map.of("code",code);
    }
    public void reset(Reset form){
        if(form.password().getBytes(StandardCharsets.UTF_8).length>72)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        var ids=db.queryForList("delete from password_resets where token_hash=? and expires_at>now() returning user_id",Long.class,digest(form.code()));
        if(ids.isEmpty())throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        Account a=accounts.findById(ids.get(0)).orElseThrow();a.passwordHash=encoder.encode(form.password());a.sessionVersion++;
    }
}
