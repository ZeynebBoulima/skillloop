package com.skillloop.catalog.service;

import com.skillloop.catalog.domain.Category;
import com.skillloop.catalog.domain.Skill;
import com.skillloop.catalog.dto.SkillNode;
import com.skillloop.catalog.dto.SkillRequest;
import com.skillloop.catalog.exception.BadRequestException;
import com.skillloop.catalog.exception.ConflictException;
import com.skillloop.catalog.repository.CategoryRepository;
import com.skillloop.catalog.repository.SkillRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SkillTreeServiceTest {

    @Mock CategoryRepository categories;
    @Mock SkillRepository skills;
    @InjectMocks SkillTreeService service;

    @Test
    void treeNestsSkillsUnderTheirCategoryAndParent() {
        when(categories.findAll()).thenReturn(List.of(
                new Category("programming", "Programmation", ""),
                new Category("music", "Musique", "")));
        when(skills.findAll()).thenReturn(List.of(
                new Skill("java", "Java", "programming", null, "programming/java"),
                new Skill("spring-boot", "Spring Boot", "programming", "java", "programming/java/spring-boot"),
                new Skill("piano", "Piano", "music", null, "music/piano")));

        List<SkillNode> tree = service.tree();

        assertEquals(2, tree.size());
        assertEquals("music", tree.get(0).id());            // tri alphabetique : Musique avant Programmation
        SkillNode programming = tree.get(1);
        assertEquals("CATEGORY", programming.type());
        assertEquals("java", programming.children().get(0).id());
        assertEquals("spring-boot", programming.children().get(0).children().get(0).id());
    }

    @Test
    void createBuildsPathFromParent() {
        when(categories.existsById("programming")).thenReturn(true);
        when(skills.existsById("kotlin")).thenReturn(false);
        when(skills.findById("java")).thenReturn(Optional.of(
                new Skill("java", "Java", "programming", null, "programming/java")));
        when(skills.save(any(Skill.class))).thenAnswer(i -> i.getArgument(0));

        Skill created = service.create(new SkillRequest("kotlin", "Kotlin", "programming", "java"));

        assertEquals("programming/java/kotlin", created.getPath());
        assertEquals("java", created.getParentId());
    }

    @Test
    void createRejectsDuplicateId() {
        when(categories.existsById("programming")).thenReturn(true);
        when(skills.existsById("java")).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> service.create(new SkillRequest("java", "Java", "programming", null)));
    }

    @Test
    void createRejectsParentFromAnotherCategory() {
        when(categories.existsById("music")).thenReturn(true);
        when(skills.existsById("kotlin")).thenReturn(false);
        when(skills.findById("java")).thenReturn(Optional.of(
                new Skill("java", "Java", "programming", null, "programming/java")));

        assertThrows(BadRequestException.class,
                () -> service.create(new SkillRequest("kotlin", "Kotlin", "music", "java")));
    }
}
