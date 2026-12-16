package com.project.doc_mind.dto;

import com.project.doc_mind.entity.MessageType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChatMessageResponseDto {

    private Long id;
    private MessageType messageType;
    private String content;
    private LocalDateTime createdAt;
}
