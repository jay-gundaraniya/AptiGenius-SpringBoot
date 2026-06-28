package com.aptigenius.backend.repositories;

import com.aptigenius.backend.entities.Result;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ResultRepository extends JpaRepository<Result, Long> {
    List<Result> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Result> findAllByOrderByCreatedAtDesc();
}
