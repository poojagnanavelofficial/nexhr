package com.nexhr.repository;
import com.nexhr.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
public interface Employees extends JpaRepository<Employee,Long> {}
