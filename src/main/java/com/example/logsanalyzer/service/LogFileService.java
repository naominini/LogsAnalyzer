
package com.example.logsanalyzer.service;

import com.example.logsanalyzer.dto.LevelStat;
import com.example.logsanalyzer.entity.LogEntry;
import com.example.logsanalyzer.entity.LogFile;
import com.example.logsanalyzer.entity.LogLevel;
import com.example.logsanalyzer.entity.User;
import com.example.logsanalyzer.exception.ResursaNegasitaException;
import com.example.logsanalyzer.repository.LogEntryRepository;
import com.example.logsanalyzer.repository.LogFileRepository;
import com.example.logsanalyzer.repository.UserRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.logsanalyzer.dto.UserStatisticsDto;
import com.example.logsanalyzer.dto.DailyStat;
import com.example.logsanalyzer.dto.FileErrorStat;
import com.example.logsanalyzer.dto.DailyLevelStat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class LogFileService {

    private final LogFileRepository fisiere;
    private final LogEntryRepository intrari;
    private final LogParser parser;
    private final LogParser apacheParser;
    private final int dimensiuneLot;
    private final UserRepository utilizatori;
    private final ProgressService progressService;

    public LogFileService(LogFileRepository fisiere,
                          LogEntryRepository intrari,
                          UserRepository utilizatori,
                          LogParser parser,
                          @Qualifier("apache") LogParser apacheParser,
                          @Value("${app.upload.dimensiune-lot:1000}") int dimensiuneLot,
                          ProgressService progressService) {
        this.fisiere = fisiere;
        this.intrari = intrari;
        this.utilizatori = utilizatori;
        this.parser = parser;
        this.apacheParser = apacheParser;
        this.dimensiuneLot = dimensiuneLot;
        this.progressService = progressService;
    }

    @Transactional
    public LogFile proceseaza(String numeFisier, InputStream continut) throws IOException {
        return proceseaza(numeFisier, continut, "spring");
    }

    @Transactional
    public LogFile proceseaza(String numeFisier, InputStream continut, String format)
            throws IOException {
        return proceseaza(numeFisier, continut, format, null, -1);
    }

    @Transactional
    public LogFile proceseaza(
            String numeFisier,
            InputStream continut,
            String format,
            String progressId,
            long dimensiuneTotala
    ) throws IOException {

        LogParser parserSelectat;

        if ("apache".equalsIgnoreCase(format)) {
            parserSelectat = apacheParser;
        } else if ("spring".equalsIgnoreCase(format)) {
            parserSelectat = parser;
        } else {
            throw new IllegalArgumentException("Format de log necunoscut: " + format);
        }

        LogFile fisier = new LogFile(numeFisier);
        fisier.setUser(utilizatorCurent());
        fisier = fisiere.save(fisier);

        List<LogEntry> lot = new ArrayList<>();
        LogEntry ultima = null;

        long bytesCititi = 0;
        int ultimulProgres = -1;

        if (progressId != null) {
            progressService.trimiteProgres(progressId, 0, "Procesarea a început.");
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(continut, StandardCharsets.UTF_8))) {

            String linie;

            while ((linie = reader.readLine()) != null) {

                if (linie.isBlank()) {
                    continue;
                }

                Optional<ParsedLine> parsata = parserSelectat.parseaza(linie);

                if (parsata.isPresent()) {
                    ParsedLine p = parsata.get();
                    ultima = new LogEntry(
                            p.timestamp(),
                            p.level(),
                            p.message(),
                            p.originalLevel(),
                            fisier
                    );
                    lot.add(ultima);

                } else if (ultima != null) {
                    ultima.setMessage(ultima.getMessage() + "\n" + linie);

                } else {
                    ultima = new LogEntry(
                            LocalDateTime.now(),
                            LogLevel.OTHER,
                            linie,
                            null,
                            fisier
                    );
                    lot.add(ultima);
                }

                if (lot.size() >= dimensiuneLot) {
                    intrari.saveAll(lot);
                    lot.clear();
                    ultima = null;
                }

                if (progressId != null && dimensiuneTotala > 0) {
                    bytesCititi = Math.min(dimensiuneTotala, bytesCititi + linie.getBytes(StandardCharsets.UTF_8).length + 1);

                    int progres = (int) (bytesCititi * 100 / dimensiuneTotala);
                    progres = Math.min(progres, 99);

                    if (progres > ultimulProgres) {
                        progressService.trimiteProgres(
                                progressId,
                                progres,
                                "Se procesează fișierul..."
                        );
                        ultimulProgres = progres;
                    }
                }
            }
        }

        if (!lot.isEmpty()) {
            intrari.saveAll(lot);
        }

        return fisier;
    }

    public List<LogFile> toateFisierele() {
        return fisiere.findAllByUserIdOrderByUploadDateDesc(
                utilizatorCurent().getId()
        );
    }

    @Transactional
    public void stergeFisier(Long fisierId) {
        verificaFisier(fisierId);

        fisiere.deleteById(fisierId);
    }

    public long numarIntrari(Long fisierId) {
        verificaFisier(fisierId);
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

    public UserStatisticsDto statisticiUtilizator() {
        Long userId = utilizatorCurent().getId();

        long numarFisiere = fisiere.countByUserId(userId);
        long numarIntrari = intrari.countByUserId(userId);

        List<LevelStat> distributie = intrari.countByLevelForUser(userId).stream()
                .map(c -> new LevelStat(c.getLevel(), c.getTotal()))
                .toList();

        return new UserStatisticsDto(
                numarFisiere,
                numarIntrari,
                distributie
        );
    }

    public List<DailyStat> statisticiZilnice() {
        Long userId = utilizatorCurent().getId();

        return intrari.countByDayForUser(userId).stream()
                .map(c -> new DailyStat(c.getData(), c.getTotal()))
                .toList();
    }

    public List<DailyLevelStat> statisticiZilnicePeNivel() {
        Long userId = utilizatorCurent().getId();

        List<LogLevel> niveluri = List.of(LogLevel.ERROR, LogLevel.WARN);

        return intrari.countByDayAndLevelForUser(userId, niveluri).stream()
                .map(c -> new DailyLevelStat(
                        c.getData(),
                        c.getLevel().name(),
                        c.getTotal()
                ))
                .toList();
    }

    public List<FileErrorStat> statisticiEroriPeFisiere() {
        Long userId = utilizatorCurent().getId();

        return intrari.countErrorsByFileForUser(userId, LogLevel.ERROR)
                .stream()
                .map(c -> new FileErrorStat(c.getFileName(), c.getTotal()))
                .toList();
    }

    private void verificaFisier(Long fisierId) {
        if (!fisiere.existsByIdAndUserId(fisierId, utilizatorCurent().getId())) {
            throw new ResursaNegasitaException(
                    "Fișierul " + fisierId + " nu există"
            );
        }
    }

    private User utilizatorCurent() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return utilizatori.findByEmail(email)
                .orElseThrow(() -> new ResursaNegasitaException(
                        "Utilizatorul nu există"
                ));
    }
}
