package com.skillloop.catalog.config;

import com.skillloop.catalog.domain.Category;
import com.skillloop.catalog.domain.Skill;
import com.skillloop.catalog.repository.CategoryRepository;
import com.skillloop.catalog.repository.SkillRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataSeeder implements ApplicationRunner {

    private final CategoryRepository categories;
    private final SkillRepository skills;

    public DataSeeder(CategoryRepository categories, SkillRepository skills) {
        this.categories = categories;
        this.skills = skills;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (categories.count() == 0) {
            categories.saveAll(List.of(
                    new Category("programming", "Programmation", "Java, Python, web, bases de donnees..."),
                    new Category("mathematics", "Mathematiques", "Analyse, algebre, probabilites, statistiques"),
                    new Category("design", "Design", "UI/UX, graphisme, retouche, prototypage"),
                    new Category("languages", "Langues", "Anglais, francais, arabe, allemand..."),
                    new Category("music", "Musique", "Instruments, solfege, composition")));
        }
        if (skills.count() == 0) {
            skills.saveAll(List.of(
                    skill("java", "Java", "programming", null),
                    skill("spring-boot", "Spring Boot", "programming", "java"),
                    skill("python", "Python", "programming", null),
                    skill("data-science", "Data Science", "programming", "python"),
                    skill("javascript", "JavaScript", "programming", null),
                    skill("react", "React", "programming", "javascript"),
                    skill("sql", "SQL", "programming", null),
                    skill("algebra", "Algebre", "mathematics", null),
                    skill("calculus", "Analyse", "mathematics", null),
                    skill("statistics", "Statistiques", "mathematics", null),
                    skill("ui-ux", "UI/UX", "design", null),
                    skill("graphic-design", "Design graphique", "design", null),
                    skill("english", "Anglais", "languages", null),
                    skill("french", "Francais", "languages", null),
                    skill("arabic", "Arabe", "languages", null),
                    skill("guitar", "Guitare", "music", null),
                    skill("piano", "Piano", "music", null)));
        }
    }

    private Skill skill(String id, String name, String categoryId, String parentId) {
        String path = categoryId + "/" + (parentId == null ? id : parentId + "/" + id);
        return new Skill(id, name, categoryId, parentId, path);
    }
}
