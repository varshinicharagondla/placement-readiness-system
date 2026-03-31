package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    List<Skill> findByUsername(String username);

    long countByUsername(String username);

    List<Skill> findByUsernameOrderByIdDesc(String username);

    boolean existsByUsername(String username);

    void deleteByUsername(String username);
}