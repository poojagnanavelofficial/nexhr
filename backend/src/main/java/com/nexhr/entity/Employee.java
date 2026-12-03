package com.nexhr.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="employees")
public class Employee {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public String employeeCode;
    public String firstName;
    public String lastName;
    public String email;
    public String jobTitle;
    public Long departmentId;
    public String phone;
    public String address;
    public String profileImageUrl;
    @Column(insertable=false,updatable=false) public java.time.Instant createdAt;
    @Column(insertable=false) public java.time.Instant updatedAt;
    public LocalDate joiningDate;
    public String employmentStatus;
}
