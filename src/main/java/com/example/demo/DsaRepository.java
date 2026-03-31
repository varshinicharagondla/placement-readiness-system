package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DsaRepository extends JpaRepository<DsaTopic, Long> {

    long countByUsername(String username);
    List<DsaTopic> findByUsername(String username);
}