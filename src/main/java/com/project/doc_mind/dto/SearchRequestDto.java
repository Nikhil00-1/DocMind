package com.project.doc_mind.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SearchRequestDto {

    @NotBlank(message = "Query Cannot be Empty")
    private String query;

    private UUID documentId;
    private Integer topK;
    private Double similaritySearch;
}
