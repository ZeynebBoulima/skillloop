package com.skillloop.catalog.repository;

import com.skillloop.catalog.domain.Category;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CategoryRepository extends MongoRepository<Category, String> {
}
