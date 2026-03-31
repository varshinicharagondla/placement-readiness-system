package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentProfileRepository 
        extends JpaRepository<StudentProfile, Long> {

    StudentProfile findByUsername(String username);
    StudentProfile findTopByOrderByIdDesc();
}