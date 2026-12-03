package com.nexhr.dto;
import jakarta.validation.constraints.*;
import java.time.*;
public class Directory {
    public record Details(Long id,String employeeCode,String firstName,String lastName,String email,
        String phone,String department,String jobTitle,LocalDate joiningDate,String employmentStatus,
        String role,String address,String profileImageUrl,Instant createdAt,Instant updatedAt) {}
    public record Edit(@NotBlank @Size(max=80) String firstName,@NotBlank @Size(max=80) String lastName,
        @Email @NotBlank @Size(max=254) String email,@Size(max=30) String phone,
        @NotBlank @Size(max=120) String department,@NotBlank @Size(max=120) String jobTitle,
        @NotNull LocalDate joiningDate,@NotNull @Pattern(regexp="ACTIVE|INACTIVE|TERMINATED") String employmentStatus,
        @NotNull @Pattern(regexp="ADMIN|EMPLOYEE") String role,@Size(max=2000) String address,
        @Size(max=2048) String profileImageUrl,@Size(min=12,max=72) String password) {}
}
