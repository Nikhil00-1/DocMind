package com.project.doc_mind.repository;

import com.project.doc_mind.entity.ChatMessage;
import com.project.doc_mind.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    // Option A: Pass the Conversation entity
    List<ChatMessage> findByConversationOrderByCreatedAtAsc(Conversation conversation);

    // Option B (if you specifically want to query by conversation ID, adjust Long/UUID/String to match your ID type):
    // List<ChatMessage> findByConversation_IdOrderByCreatedAtAsc(Long conversationId);

    @Query(
            value = "SELECT * FROM chat_messages WHERE conversation_id = :conversationId ORDER BY created_at DESC LIMIT :lastN",
            nativeQuery = true
    )
    List<ChatMessage> findLastMessages(
            @Param("conversationId") String conversationId,
            @Param("lastN") int lastN
    );

    void deleteByConversation_Id(String conversationId);

    List<ChatMessage> findByConversation_IdOrderByCreatedAtAsc(String conversationId);
}