package com.example.demo.service;

import com.example.demo.dto.IssueCategoryDTO;
import com.example.demo.model.IssueCategory;
import com.example.demo.repository.IssueCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IssueCategoryService {

    private final IssueCategoryRepository issueCategoryRepository;

    public IssueCategoryDTO createCategory(IssueCategoryDTO dto) {
        IssueCategory category = IssueCategory.builder()
                .categoryName(dto.getCategoryName())
                .build();

        IssueCategory saved = issueCategoryRepository.save(category);
        return mapToDTO(saved);
    }

    public List<IssueCategoryDTO> getAllCategories() {
        return issueCategoryRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private IssueCategoryDTO mapToDTO(IssueCategory category) {
        return IssueCategoryDTO.builder()
                .categoryId(category.getCategoryId())
                .categoryName(category.getCategoryName())
                .build();
    }
}
