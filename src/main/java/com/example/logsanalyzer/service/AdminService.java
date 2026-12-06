
package com.example.logsanalyzer.service;

import com.example.logsanalyzer.dto.UserDto;
import com.example.logsanalyzer.entity.LogFile;
import com.example.logsanalyzer.entity.User;
import com.example.logsanalyzer.entity.UserRole;
import com.example.logsanalyzer.repository.LogFileRepository;
import com.example.logsanalyzer.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.logsanalyzer.repository.LogEntryRepository;
import java.util.Map;
import java.util.HashMap;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AdminService {

    private final UserRepository utilizatori;
    private final LogFileRepository logFileRepository;
    private final LogEntryRepository logEntryRepository;

    public AdminService(UserRepository utilizatori,
                        LogFileRepository logFileRepository,
                        LogEntryRepository logEntryRepository) {
        this.utilizatori = utilizatori;
        this.logFileRepository = logFileRepository;
        this.logEntryRepository = logEntryRepository;
    }

    public List<UserDto> totiUtilizatorii() {
        return utilizatori.findAll()
                .stream()
                .map(UserDto::din)
                .toList();
    }

    @Transactional
    public UserDto schimbaStatusUtilizator(Long id) {
        User user = utilizatori.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Utilizatorul nu exista."
                ));

        user.setEnabled(!user.isEnabled());

        return UserDto.din(utilizatori.save(user));
    }

    @Transactional
    public UserDto schimbaRolUtilizator(Long id, String rol) {
        User user = utilizatori.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Utilizatorul nu exista."
                ));

        user.setRole(UserRole.valueOf(rol.toUpperCase()));

        return UserDto.din(utilizatori.save(user));
    }

    @Transactional
    public void stergeUtilizator(Long id) {
        User user = utilizatori.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Utilizatorul nu exista."
                ));

        List<LogFile> fisiere = logFileRepository.findAllByUserIdOrderByUploadDateDesc(id);
        logFileRepository.deleteAll(fisiere);

        utilizatori.delete(user);
    }

    public Map<String, Long> statisticiGenerale() {
        Map<String, Long> statistici = new HashMap<>();

        statistici.put("utilizatori", utilizatori.countByRole(UserRole.USER));
        statistici.put("fisiere", logFileRepository.count());
        statistici.put("intrari", logEntryRepository.count());

        return statistici;
    }
}
