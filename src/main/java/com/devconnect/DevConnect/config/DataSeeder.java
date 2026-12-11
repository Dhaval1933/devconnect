package com.devconnect.DevConnect.config;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds a baseline catalog of skills when the skills table is empty so skillIds
 * can be referenced immediately in Developer and Project API requests.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final SkillRepository skillRepository;

    public DataSeeder(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    public void run(String... args) {
        if (skillRepository.count() > 0) {
            return;
        }
        skillRepository.saveAll(List.of(
                new Skill("Java", "Backend"),
                new Skill("Spring Boot", "Backend"),
                new Skill("PostgreSQL", "Database"),
                new Skill("React", "Frontend"),
                new Skill("JavaScript", "Frontend"),
                new Skill("TypeScript", "Frontend"),
                new Skill("Python", "Backend"),
                new Skill("Docker", "DevOps"),
                new Skill("Kubernetes", "DevOps"),
                new Skill("Git", "Tools")
        ));
    }
}
