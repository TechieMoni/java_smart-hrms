package com.smarthrms.chat;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatConversationRepository extends JpaRepository<ChatConversation, String> {
    java.util.List<ChatConversation> findByCompanyId(String companyId);
}
