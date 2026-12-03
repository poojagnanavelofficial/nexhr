package com.nexhr.dto;
import jakarta.validation.constraints.*;
import com.nexhr.entity.Account;

public class Auth {
    public record Registration(@NotBlank @Size(max=80) String firstName,
        @NotBlank @Size(max=80) String lastName, @NotBlank @Email @Size(max=254) String email,
        @NotBlank @Size(min=12,max=72) String password) {}
    public record Login(@NotBlank @Email String email, @NotBlank @Size(max=72) String password) {}
    public record Profile(Long id, Long employeeId, String employeeCode, String firstName,
        String lastName, String email, String role) {
        public static Profile from(Account a) {
            return new Profile(a.id,a.employee.id,a.employee.employeeCode,a.employee.firstName,
                a.employee.lastName,a.email,a.role);
        }
    }
    public record Session(String accessToken, Profile user) {}
}
