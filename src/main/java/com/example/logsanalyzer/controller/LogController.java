package com.example.logsanalyzer.controller;

import com.example.logsanalyzer.dto.LogFileDto;
import com.example.logsanalyzer.dto.UploadResponse;
import com.example.logsanalyzer.entity.LogFile;
import com.example.logsanalyzer.service.LogFileService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.example.logsanalyzer.dto.LevelStat;
import com.example.logsanalyzer.dto.LogEntryDto;
import com.example.logsanalyzer.entity.LogLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import com.example.logsanalyzer.dto.UserStatisticsDto;
import com.example.logsanalyzer.dto.DailyStat;
import com.example.logsanalyzer.dto.FileErrorStat;
import com.example.logsanalyzer.dto.DailyLevelStat;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import com.example.logsanalyzer.service.ProgressService;
import java.util.UUID;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/logs")
public class LogController {

    private final LogFileService service;
    private final ProgressService progressService;

    public LogController(LogFileService service, ProgressService progressService) {
        this.service = service;
        this.progressService = progressService;
    }

    @GetMapping(value = "/progress/{id}", produces = "text/event-stream")
    public SseEmitter progres(@PathVariable String id) {
        return progressService.creeazaConexiune(id);
    }

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public UploadResponse upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("progressId") String progressId
    ) throws IOException {

        try {
            LogFile salvat = service.proceseaza(
                    file.getOriginalFilename(),
                    file.getInputStream(),
                    "spring",
                    progressId,
                    file.getSize()
            );

            UploadResponse raspuns = new UploadResponse(
                    salvat.getId(),
                    salvat.getFileName(),
                    service.numarIntrari(salvat.getId())
            );

            progressService.finalizeaza(
                    progressId,
                    true,
                    "Fișierul a fost procesat cu succes."
            );

            return raspuns;

        } catch (Exception e) {
            progressService.finalizeaza(
                    progressId,
                    false,
                    "A apărut o eroare la procesarea fișierului."
            );
            throw e;
        }
    }

    @GetMapping
    public List<LogFileDto> lista() {
        return service.toateFisierele().stream().map(LogFileDto::din).toList();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sterge(@PathVariable Long id) {
        service.stergeFisier(id);
    }

    @GetMapping("/{id}/entries")
    public Page<LogEntryDto> intrari(@PathVariable Long id,
                                     @RequestParam(required = false) LogLevel level,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "50") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp", "id"));
        return service.intrari(id, level, pageable).map(LogEntryDto::din);
    }
    @GetMapping("/{id}/stats")
    public List<LevelStat> statistici(@PathVariable Long id) {
        return service.statistici(id);
    }

    @GetMapping("/statistics")
    public UserStatisticsDto statisticiUtilizator() {
        return service.statisticiUtilizator();
    }

    @GetMapping("/statistics/daily")
    public List<DailyStat> statisticiZilnice() {
        return service.statisticiZilnice();
    }

    @GetMapping("/statistics/daily-by-level")
    public List<DailyLevelStat> statisticiZilnicePeNivel() {
        return service.statisticiZilnicePeNivel();
    }

    @GetMapping("/statistics/errors-by-file")
    public List<FileErrorStat> statisticiEroriPeFisiere() {
        return service.statisticiEroriPeFisiere();
    }
}