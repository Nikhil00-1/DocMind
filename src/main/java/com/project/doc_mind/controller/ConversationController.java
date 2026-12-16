package com.project.doc_mind.controller;

import com.project.doc_mind.Service.ConversationService;
import com.project.doc_mind.dto.*;
import com.project.doc_mind.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ConversationResponseDto>>> getConversation(
            Authentication authentication
    ){
        User user=(User) authentication.getPrincipal();
        java.util.List<ConversationResponseDto> conversations=conversationService.getAllConversationsByUser(user);

        return ResponseEntity.ok(
                ApiResponse
                        .<List<ConversationResponseDto>> builder()
                        .message("All Conversations are retrived")
                        .success(true)
                        .data(conversations)
                        .build()
        );

    }

    @GetMapping("/{conversationId}/messages")
    public ResponseEntity<ApiResponse<List<ChatMessageResponseDto>>> getMessageByConversationIdAndUserId(
            @PathVariable("conversationId") String conversationId, Authentication authentication){
        User user=(User) authentication.getPrincipal();
        java.util.List<ChatMessageResponseDto> messages=conversationService.getChatMessages(conversationId, user);

        return ResponseEntity.ok(
                ApiResponse.<List<ChatMessageResponseDto>> builder()
                        .message("Chat messages retrieved successfully")
                        .success(true)
                        .data(messages )
                        .build()
        );
    }

    @PatchMapping("/{conversationId}")
    public ResponseEntity<ApiResponse<ConversationResponseDto>> renameConversation(
            @PathVariable("conversationId") String conversationId,
            @RequestBody Map<String, String> body,
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();
        ConversationResponseDto updated = conversationService.renameConversation(conversationId,body.get("title"), user);

        return ResponseEntity.ok(
                ApiResponse.<ConversationResponseDto>builder()
                        .success(true)
                        .message("Chat renamed sucessfully..!")
                        .data(updated)
                        .build()
        );
    }

    @DeleteMapping("/{conversationId}")
    public ResponseEntity<ApiResponse<Void>> deleteConversation(
            @PathVariable("conversationId")  String conversationId,
            Authentication authentication){
        User user=(User) authentication.getPrincipal();
        conversationService.deleteConversation(conversationId, user);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true).message("Conversation Deleted Sucessfully").data(null).timestamp(LocalDateTime.now()).build()
        );
    }

}
