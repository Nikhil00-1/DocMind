package com.project.doc_mind.Service;

import com.project.doc_mind.dto.ChatMessageResponseDto;
import com.project.doc_mind.dto.ConversationResponseDto;
import com.project.doc_mind.entity.Conversation;
import com.project.doc_mind.entity.User;
import com.project.doc_mind.repository.ChatMessageRepository;
import com.project.doc_mind.repository.ConversationRepository;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Getter
@Setter
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final ModelMapper modelMapper;
    private final ChatMessageRepository chatMessageRepository;

    @Transactional(readOnly = true)
    public List<ConversationResponseDto> getAllConversationsByUser(User user) {
        List<Conversation> conversations=conversationRepository.findByUserOrderByUpdatedAtDesc(user);

        return conversations.stream()
                .map(conversation -> modelMapper.map(conversation, ConversationResponseDto.class))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ChatMessageResponseDto> getChatMessages( String conversationId, User user) {

        Conversation conversation = conversationRepository.findByIdAndUser(conversationId, user)
                .orElseThrow(() -> new AccessDeniedException("Conversation not found or access denied"));

        return chatMessageRepository.findByConversationOrderByCreatedAtAsc(conversation)
                .stream()
                .map(msg -> ChatMessageResponseDto.builder()
                        .id(msg.getId())
                        .messageType(msg.getMessageType())
                        .content(msg.getContent())
                        .createdAt(msg.getCreatedAt())
                        .build())
                .toList();
    }

    @Transactional
    public ConversationResponseDto renameConversation(String conversationId, String newTitle, User user) {
        Conversation conversation = conversationRepository.findByIdAndUser(conversationId, user)
                .orElseThrow(() -> new AccessDeniedException("Conversation not found or access denied"));

        conversation.setTitle(newTitle.trim());
        conversation.setUpdatedAt(LocalDateTime.now());
        Conversation saved=conversationRepository.save(conversation);

        return modelMapper.map(saved, ConversationResponseDto.class);
    }

    @Transactional
    public void deleteConversation(String conversationId, User user) {
        Conversation conversation = conversationRepository.findByIdAndUser(conversationId, user)
                .orElseThrow(() -> new AccessDeniedException("Conversation not found or access denied"));
        conversationRepository.delete(conversation);
    }
}
