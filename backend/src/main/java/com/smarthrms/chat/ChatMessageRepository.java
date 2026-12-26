package com.smarthrms.chat;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, String> {
    java.util.List<ChatMessage> findByConversationIdOrderByAtAsc(String conversationId); java.util.List<ChatMessage> findByConversationIdAndAtAfter(String conversationId, java.time.Instant at);
}
