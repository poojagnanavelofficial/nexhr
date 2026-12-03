package com.nexhr.security;
import com.nexhr.dto.Auth.Profile;
import com.nexhr.repository.Accounts;
import io.jsonwebtoken.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.*;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
public class ApiSecurity {
    @Bean BCryptPasswordEncoder encoder() { return new BCryptPasswordEncoder(); }
    @Bean SecurityFilterChain api(HttpSecurity http, Tokens tokens, Accounts accounts,
        @Value("${app.cors.allowed-origin}") String origin) throws Exception {
        CorsConfiguration cors=new CorsConfiguration();
        cors.setAllowedOrigins(List.of(origin));
        cors.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization","Content-Type"));
        return http.csrf(c->c.disable()).cors(c->c.configurationSource(request->cors))
            .sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(e->e.authenticationEntryPoint((req,res,ex)->res.setStatus(401)))
            .authorizeHttpRequests(a->a.requestMatchers("/api/auth/register","/api/auth/login","/api/auth/reset",
                "/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**").permitAll()
                .requestMatchers("/api/auth/me","/api/auth/logout","/api/profile","/api/dashboard/employee").authenticated()
                .requestMatchers("/","/login","/register","/recovery","/index.html","/assets/**","/health").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.POST,"/api/leaves").authenticated()
                .requestMatchers("/api/attendance/check-in","/api/attendance/check-out","/api/attendance/my","/api/leaves/my","/api/leaves/*/cancel").authenticated()
                .requestMatchers(org.springframework.http.HttpMethod.GET,"/api/attendance/{id}","/api/leaves/{id}").authenticated()
                .requestMatchers("/api/leaves/**","/api/attendance/**").hasRole("ADMIN")
                .requestMatchers("/api/employees/**","/api/dashboard/admin","/api/reports/**").hasRole("ADMIN")
                .anyRequest().denyAll())
            .addFilterBefore(new OncePerRequestFilter() {
                protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)
                        throws IOException,ServletException {
                    String header=req.getHeader("Authorization");
                    if(header!=null && header.startsWith("Bearer ")) {
                        try {
                            Claims c=tokens.verify(header.substring(7));
                            accounts.findById(Long.valueOf(c.getSubject()))
                                .filter(a->a.enabled && a.sessionVersion==c.get("version",Long.class))
                                .ifPresent(a->SecurityContextHolder.getContext().setAuthentication(
                                    new UsernamePasswordAuthenticationToken(Profile.from(a),null,
                                        List.of(new SimpleGrantedAuthority("ROLE_"+a.role)))));
                        } catch(JwtException | IllegalArgumentException e) { res.setStatus(401); return; }
                    }
                    chain.doFilter(req,res);
                }
            },UsernamePasswordAuthenticationFilter.class).build();
    }
}
