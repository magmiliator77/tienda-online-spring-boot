package com.torres.tienda.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.torres.tienda.exception.ResourceInUseException;
import com.torres.tienda.exception.ResourceNotFoundException;
import com.torres.tienda.model.Tag;
import com.torres.tienda.repository.ProductRepository;
import com.torres.tienda.repository.TagRepository;

@Service
public class TagService {

    private final TagRepository tagRepository;
    private final ProductRepository productRepository;

    public TagService(TagRepository tagRepository, ProductRepository productRepository) {
        this.tagRepository = tagRepository;
        this.productRepository = productRepository;
    }

    public List<Tag> findAll() {
        return tagRepository.findAllByOrderByNameAsc();
    }

    public Tag findById(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Etiqueta " + id + " no encontrada"));
    }

    public boolean isNameTaken(String name, Long id) {
        if (name == null || name.isBlank()) {
            return false;
        }
        if (id == null) {
            return tagRepository.existsByNameIgnoreCase(name);
        }
        return tagRepository.existsByNameIgnoreCaseAndIdNot(name, id);
    }

    public Tag save(Tag tag) {
        return tagRepository.save(tag);
    }

    @Transactional
    public void delete(Long id) {
        Tag tag = findById(id);
        if (productRepository.existsByTagsId(id)) {
            throw new ResourceInUseException("la etiqueta \"" + tag.getName() + "\"");
        }
        tagRepository.delete(tag);
    }
}
