package com.skillloop.catalog.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Noeud de la taxonomie : une competence rattachee a une categorie, eventuellement sous une competence parente. */
@Document(collection = "skills")
public class Skill {

    @Id
    private String id;
    private String name;
    @Indexed
    private String categoryId;
    private String parentId;
    private String path;

    protected Skill() {
    }

    public Skill(String id, String name, String categoryId, String parentId, String path) {
        this.id = id;
        this.name = name;
        this.categoryId = categoryId;
        this.parentId = parentId;
        this.path = path;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategoryId() { return categoryId; }
    public String getParentId() { return parentId; }
    public String getPath() { return path; }
}
