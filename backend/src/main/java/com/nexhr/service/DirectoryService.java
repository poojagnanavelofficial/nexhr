package com.nexhr.service;
import com.nexhr.dto.Auth.Registration;
import com.nexhr.dto.Directory.*;
import com.nexhr.entity.*;
import com.nexhr.repository.*;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.namedparam.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.*;

@Service
@Transactional
public class DirectoryService {
    private final Accounts accounts;
    private final AuthenticationService auth;
    private final NamedParameterJdbcTemplate db;
    public DirectoryService(Accounts accounts,AuthenticationService auth,NamedParameterJdbcTemplate db){
        this.accounts=accounts;this.auth=auth;this.db=db;
    }
    private Account account(Long id){return accounts.findByEmployeeId(id)
        .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
    public Details details(Long id){
        Account a=account(id); Employee e=a.employee;
        String department=e.departmentId==null?null:db.queryForObject("select name from departments where id=:id",Map.of("id",e.departmentId),String.class);
        return new Details(e.id,e.employeeCode,e.firstName,e.lastName,e.email,e.phone,department,e.jobTitle,
            e.joiningDate,e.employmentStatus,a.role,e.address,e.profileImageUrl,e.createdAt,e.updatedAt);
    }
    public Details save(Long id,Long actor,Edit f){
        if(actor>0)db.queryForObject("select set_config('nexhr.actor_id',cast(u.id as text),true) from users u where u.employee_id=:id",Map.of("id",actor),String.class);
        if(id==null){
            if(f.password()==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Initial password required");
            id=auth.register(new Registration(f.firstName(),f.lastName(),f.email(),f.password())).employeeId();
        }
        Account a=account(id); Employee e=a.employee;
        if(id.equals(actor) && (!f.role().equals("ADMIN") || !f.employmentStatus().equals("ACTIVE")))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Cannot disable your own administrator access");
        e.departmentId=db.queryForObject("insert into departments(name) values(:name) on conflict(name) do update set name=excluded.name returning id",
            Map.of("name",f.department().strip()),Long.class);
        e.firstName=f.firstName().strip();e.lastName=f.lastName().strip();e.email=f.email().strip().toLowerCase(Locale.ROOT);
        e.phone=f.phone();e.jobTitle=f.jobTitle().strip();e.joiningDate=f.joiningDate();e.employmentStatus=f.employmentStatus();
        e.address=f.address();e.profileImageUrl=f.profileImageUrl();e.updatedAt=Instant.now();
        a.email=e.email;a.enabled="ACTIVE".equals(e.employmentStatus);a.role=f.role();a.sessionVersion++;
        accounts.flush();return details(id);
    }
    public void deactivate(Long id,Long actor){
        db.queryForObject("select set_config('nexhr.actor_id',cast(u.id as text),true) from users u where u.employee_id=:id",Map.of("id",actor),String.class);
        if(id.equals(actor))throw new ResponseStatusException(HttpStatus.CONFLICT);
        Account a=account(id);a.enabled=false;a.sessionVersion++;a.employee.employmentStatus="INACTIVE";a.employee.updatedAt=Instant.now();
    }
    public Page<Details> search(String q,String department,String title,String status,Pageable page){
        String source="""
            from employees e join users u on u.employee_id=e.id left join departments d on e.department_id=d.id where
            lower(concat_ws(' ',e.employee_code,e.first_name,e.last_name,e.email,d.name,e.job_title)) like :q
            and (:d='' or d.name=:d) and (:t='' or e.job_title=:t) and (:s='' or e.employment_status=:s)
            """;
        var args=new MapSqlParameterSource().addValue("q","%"+q.toLowerCase(Locale.ROOT)+"%")
            .addValue("d",department).addValue("t",title).addValue("s",status).addValue("limit",page.getPageSize()).addValue("offset",page.getOffset());
        var columns=Map.ofEntries(Map.entry("id","e.id"),Map.entry("name","e.last_name"),Map.entry("firstName","e.first_name"),
            Map.entry("lastName","e.last_name"),Map.entry("employeeCode","e.employee_code"),Map.entry("email","e.email"),
            Map.entry("department","d.name"),Map.entry("jobTitle","e.job_title"),Map.entry("joiningDate","e.joining_date"),
            Map.entry("role","u.role"),Map.entry("employmentStatus","e.employment_status"));
        var order=page.getSort().stream().findFirst().orElse(Sort.Order.asc("name"));
        String sort=columns.getOrDefault(order.getProperty(),"e.last_name")+(order.isDescending()?" desc":" asc")+", e.id";
        var ids=db.queryForList("select e.id "+source+" order by "+sort+" limit :limit offset :offset",args,Long.class);
        return new PageImpl<>(ids.stream().map(this::details).toList(),page,db.queryForObject("select count(*) "+source,args,Long.class));
    }
}
