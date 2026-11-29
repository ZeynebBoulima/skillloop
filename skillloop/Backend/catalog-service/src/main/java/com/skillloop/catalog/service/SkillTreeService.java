package com.skillloop.catalog.service;

import com.skillloop.catalog.domain.Category;
import com.skillloop.catalog.domain.Skill;
import com.skillloop.catalog.dto.SkillNode;
import com.skillloop.catalog.dto.SkillRequest;
import com.skillloop.catalog.exception.BadRequestException;
import com.skillloop.catalog.exception.ConflictException;
import com.skillloop.catalog.repository.CategoryRepository;
import com.skillloop.catalog.repository.SkillRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SkillTreeService {

    private final CategoryRepository categories;
    private final SkillRepository skills;

    public SkillTreeService(CategoryRepository categories, SkillRepository skills) {
        this.categories = categories;
        this.skills = skills;
    }

    public List<SkillNode> tree() {
        List<Skill> all = skills.findAll();
        Map<String, List<Skill>> childrenByParent = all.stream()
                .filter(s -> s.getParentId() != null)
                .collect(Collectors.groupingBy(Skill::getParentId));

        return categories.findAll().stream()
                .sorted(Comparator.comparing(Category::getName))
                .map(c -> new SkillNode(c.getId(), c.getName(), "CATEGORY",
                        all.stream()
                                .filter(s -> s.getParentId() == null && c.getId().equals(s.getCategoryId()))
                                .sorted(Comparator.comparing(Skill::getName))
                                .map(s -> node(s, childrenByParent))
                                .toList()))
                .toList();
    }

    public Skill create(SkillRequest request) {
        if (!categories.existsById(request.categoryId())) {
            throw new BadRequestException("Categorie inconnue : " + request.categoryId());
        }
        if (skills.existsById(request.id())) {
            throw new ConflictException("La competence " + request.id() + " existe deja");
        }
        String path = request.categoryId() + "/" + request.id();
        if (request.parentId() != null && !request.parentId().isBlank()) {
            Skill parent = skills.findById(request.parentId())
                    .orElseThrow(() -> new BadRequestException("Competence parente inconnue : " + request.parentId()));
            if (!parent.getCategoryId().equals(request.categoryId())) {
                throw new BadRequestException("La competence parente appartient a une autre categorie");
            }
            path = parent.getPath() + "/" + request.id();
        }
        String parentId = request.parentId() == null || request.parentId().isBlank() ? null : request.parentId();
        return skills.save(new Skill(request.id(), request.name().trim(), request.categoryId(), parentId, path));
    }

    private SkillNode node(Skill skill, Map<String, List<Skill>> childrenByParent) {
        List<SkillNode> children = childrenByParent.getOrDefault(skill.getId(), List.of()).stream()
                .sorted(Comparator.comparing(Skill::getName))
                .map(child -> node(child, childrenByParent))
                .toList();
        return new SkillNode(skill.getId(), skill.getName(), "SKILL", children);
    }
}
