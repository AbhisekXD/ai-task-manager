package com.abhisek.ai_task_manager.domain.repository;

import com.abhisek.ai_task_manager.domain.entity.Conversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, UUID> {
    List<Conversation> findAllByOrderByUpdatedAtDesc();

    Page<Conversation> findAllByOrderByUpdatedAtDesc(Pageable pageable);
}
