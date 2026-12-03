package com.nexhr.config;
import com.nexhr.dto.Auth.Registration;
import com.nexhr.dto.Directory.Edit;
import com.nexhr.repository.Accounts;
import com.nexhr.service.DirectoryService;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import java.time.LocalDate;

@Configuration
public class AdminBootstrap {
    @Bean ApplicationRunner firstAdmin(Accounts accounts,DirectoryService directory,Validator validator,
        @Value("${ADMIN_EMAIL:}") String email,@Value("${ADMIN_PASSWORD:}") String password){
        return args->{
            if(email.isBlank() && password.isBlank())return;
            if(!validator.validate(new Registration("Workspace","Admin",email,password)).isEmpty())
                throw new IllegalStateException("Invalid administrator configuration");
            if(accounts.count()==0)directory.save(null,-1L,new Edit("Workspace","Admin",email,null,"Operations",
                "Administrator",LocalDate.now(),"ACTIVE","ADMIN",null,null,password));
        };
    }
}
