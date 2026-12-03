package com.example.logsanalyzer.service;

import com.example.logsanalyzer.entity.LogEntry;
import com.example.logsanalyzer.entity.LogFile;
import com.example.logsanalyzer.entity.LogLevel;
import com.example.logsanalyzer.exception.ResursaNegasitaException;
import com.example.logsanalyzer.repository.LogEntryRepository;
import com.example.logsanalyzer.repository.LogFileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.logsanalyzer.dto.LevelStat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;

@Service
@Transactional(readOnly = true)
public class LogFileService {

    private final LogFileRepository fisiere;
    private final LogEntryRepository intrari;
    private final SpringLogParser parser;
    private final int dimensiuneLot;

    public LogFileService(LogFileRepository fisiere,
                          LogEntryRepository intrari,
                          SpringLogParser parser,
                          @Value("${app.upload.dimensiune-lot:1000}") int dimensiuneLot) {
        this.fisiere = fisiere;
        this.intrari = intrari;
        this.parser = parser;
        this.dimensiuneLot = dimensiuneLot;
    }

    @Transactional
    public LogFile proceseaza(String numeFisier, InputStream continut) throws IOException {
        LogFile fisier = fisiere.save(new LogFile(numeFisier));

        List<LogEntry> lot = new ArrayList<>();
        LogEntry ultima = null;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(continut, StandardCharsets.UTF_8))) {
            String linie;
            while ((linie = reader.readLine()) != null) {
                if (linie.isBlank()) {
                    continue;
                }
                Optional<ParsedLine> parsata = parser.parseaza(linie);
                if (parsata.isPresent()) {
                    ParsedLine p = parsata.get();
                    ultima = new LogEntry(p.timestamp(), p.level(), p.message(), fisier);
                    lot.add(ultima);
                } else if (ultima != null) {
                    // stack trace: se lipeste de intrarea precedenta
                    ultima.setMessage(ultima.getMessage() + "\n" + linie);
                } else {
                    // linie fara data la inceputul fisierului
                    ultima = new LogEntry(LocalDateTime.now(), LogLevel.OTHER, linie, fisier);
                    lot.add(ultima);
                }

                if (lot.size() >= dimensiuneLot) {
                    intrari.saveAll(lot);
                    lot.clear();
                    ultima = null;
                }
            }
        }
        if (!lot.isEmpty()) {
            intrari.saveAll(lot);
        }
        return fisier;
    }

    public List<LogFile> toateFisierele() {
        return fisiere.findAllByOrderByUploadDateDesc();
    }

    public long numarIntrari(Long fisierId) {
        return intrari.countByLogFileId(fisierId);
    }

    public Page<LogEntry> intrari(Long fisierId, LogLevel nivel, Pageable pageable) {
        verificaFisier(fisierId);
        if (nivel != null) {
            return intrari.findByLogFileIdAndLevel(fisierId, nivel, pageable);
        }
        return intrari.findByLogFileId(fisierId, pageable);
    }

    public List<LevelStat> statistici(Long fisierId) {
        verificaFisier(fisierId);
        return intrari.countByLevel(fisierId).stream()
                .map(c -> new LevelStat(c.getLevel(), c.getTotal()))
                .toList();
    }

    private void verificaFisier(Long fisierId) {
        if (!fisiere.existsById(fisierId)) {
            throw new ResursaNegasitaException("Fișierul " + fisierId + " nu există");
        }
    }
}