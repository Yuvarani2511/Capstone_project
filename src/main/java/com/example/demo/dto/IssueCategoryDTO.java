package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IssueCategoryDTO {
    private Long categoryId;
    private String categoryName;  // E.g. Connectivity, ONT Issue
}
