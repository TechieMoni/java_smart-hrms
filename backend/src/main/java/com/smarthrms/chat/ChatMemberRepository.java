package com.smarthrms.chat;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatMemberRepository extends JpaRepository<ChatMember, String> {
    java.util.List<ChatMember> findByUserId(String userId); java.util.List<ChatMember> findByConversationId(String conversationId); boolean existsByConversationIdAndUserId(String conversationId, String userId);
}
