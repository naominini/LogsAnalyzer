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

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/logs")
public class LogController {

    private final LogFileService service;

    public LogController(LogFileService service) {
        this.service = service;
    }

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public UploadResponse upload(@RequestParam("file") MultipartFile file) throws IOException {
        LogFile salvat = service.proceseaza(file.getOriginalFilename(), file.getInputStream());
        return new UploadResponse(salvat.getId(), salvat.getFileName(),
                service.numarIntrari(salvat.getId()));
    }

    @GetMapping
    public List<LogFileDto> lista() {
        return service.toateFisierele().stream().map(LogFileDto::din).toList();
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