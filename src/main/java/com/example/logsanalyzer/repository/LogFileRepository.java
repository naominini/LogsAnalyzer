package com.example.logsanalyzer.repository;

import com.example.logsanalyzer.entity.LogFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LogFileRepository extends JpaRepository<LogFile, Long> {

    List<LogFile> findAllByOrderByUploadDateDesc();

    List<LogFile> findAllByUserIdOrderByUploadDateDesc(Long userId);

    long countByUserId(Long userId);

    boolean existsByIdAndUserId(Long id, Long userId);
}