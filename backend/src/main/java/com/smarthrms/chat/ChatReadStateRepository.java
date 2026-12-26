package com.smarthrms.chat;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatReadStateRepository extends JpaRepository<ChatReadState, String> {
    java.util.Optional<ChatReadState> findByConversationIdAndUserId(String conversationId, String userId);
}
