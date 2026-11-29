package com.skillloop.catalog.repository;

import com.skillloop.catalog.domain.Skill;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface SkillRepository extends MongoRepository<Skill, String> {

    List<Skill> findByNameStartingWithIgnoreCase(String prefix, Pageable pageable);
}
