package com.skillloop.catalog.dto;

import java.util.List;

public record SkillNode(String id, String name, String type, List<SkillNode> children) {
}
