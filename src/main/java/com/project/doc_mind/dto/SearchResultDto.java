package com.project.doc_mind.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class SearchResultDto {
    private String query;
    private int totalMatches;
    private List<CitationDto> matches;
}
