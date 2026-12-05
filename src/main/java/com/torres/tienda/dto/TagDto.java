package com.torres.tienda.dto;

import com.torres.tienda.model.Tag;

public record TagDto(Long id, String name) {

    public static TagDto from(Tag tag) {
        return new TagDto(tag.getId(), tag.getName());
    }
}
