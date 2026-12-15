package org.example.supportassistantspringai.repository;

import org.example.supportassistantspringai.domain.Refund;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefundRepository extends JpaRepository<Refund, String> {
}