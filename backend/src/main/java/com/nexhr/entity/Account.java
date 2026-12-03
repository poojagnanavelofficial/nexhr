package com.nexhr.entity;

import jakarta.persistence.*;

@Entity
@Table(name="users")
public class Account {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @OneToOne(optional=false) @JoinColumn(name="employee_id") public Employee employee;
    public String email;
    public String passwordHash;
    public String role;
    public boolean enabled;
    public long sessionVersion;
}
