package com.example.logsanalyzer.repository;

import com.example.logsanalyzer.entity.LogEntry;
import com.example.logsanalyzer.entity.LogLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;

import java.util.List;

public interface LogEntryRepository extends JpaRepository<LogEntry, Long> {

    Page<LogEntry> findByLogFileId(Long logFileId, Pageable pageable);

    Page<LogEntry> findByLogFileIdAndLevel(Long logFileId, LogLevel level, Pageable pageable);

    long countByLogFileId(Long logFileId);

    @Query("""
            select e.level as level, count(e) as total
            from LogEntry e
            where e.logFile.id = :fileId
            group by e.level
            """)
    List<LevelCount> countByLevel(@Param("fileId") Long fileId);

    @Query("""
        select count(e)
        from LogEntry e
        where e.logFile.user.id = :userId
        """)
    long countByUserId(@Param("userId") Long userId);

    @Query("""
        select e.level as level, count(e) as total
        from LogEntry e
        where e.logFile.user.id = :userId
        group by e.level
        """)
    List<LevelCount> countByLevelForUser(@Param("userId") Long userId);

    @Query("""
        select cast(e.timestamp as LocalDate) as data, count(e) as total
        from LogEntry e
        where e.logFile.user.id = :userId
        group by cast(e.timestamp as LocalDate)
        order by cast(e.timestamp as LocalDate)
        """)
    List<DailyCount> countByDayForUser(@Param("userId") Long userId);

    interface DailyCount {
        LocalDate getData();
        Long getTotal();
    }

    @Query("""
        select e.logFile.fileName as fileName, count(e) as total
        from LogEntry e
        where e.logFile.user.id = :userId
        and e.level = :level
        group by e.logFile.id, e.logFile.fileName
        order by count(e) desc
        """)
    List<FileErrorCount> countErrorsByFileForUser(
            @Param("userId") Long userId,
            @Param("level") LogLevel level
    );

    interface FileErrorCount {
        String getFileName();
        Long getTotal();
    }

    @Query("""
        select cast(e.timestamp as LocalDate) as data,
               e.level as level,
               count(e) as total
        from LogEntry e
        where e.logFile.user.id = :userId
        and e.level in :levels
        group by cast(e.timestamp as LocalDate), e.level
        order by cast(e.timestamp as LocalDate)
        """)
    List<DailyLevelCount> countByDayAndLevelForUser(
            @Param("userId") Long userId,
            @Param("levels") List<LogLevel> levels
    );

    interface DailyLevelCount {
        LocalDate getData();
        LogLevel getLevel();
        Long getTotal();
    }
}