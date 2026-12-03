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
    public LocalDate joiningDate;
    public String employmentStatus;
}
