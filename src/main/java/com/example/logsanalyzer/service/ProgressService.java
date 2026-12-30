
package com.example.logsanalyzer.service;

import com.example.logsanalyzer.dto.ProcessingProgress;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class ProgressService {

    private final ConcurrentMap<String, SseEmitter> emitters =
            new ConcurrentHashMap<>();

    public SseEmitter creeazaConexiune(String id) {
        SseEmitter emitter = new SseEmitter(300_000L);

        emitters.put(id, emitter);

        emitter.onCompletion(() -> emitters.remove(id, emitter));
        emitter.onTimeout(() -> emitters.remove(id, emitter));
        emitter.onError(error -> emitters.remove(id, emitter));

        try {
            emitter.send(SseEmitter.event()
                    .name("progress")
                    .data(new ProcessingProgress(
                            "PROCESSING",
                            0,
                            "Conexiune stabilită. Se așteaptă încărcarea fișierului."
                    )));
        } catch (IOException e) {
            emitters.remove(id, emitter);
            emitter.completeWithError(e);
        }

        return emitter;
    }

    public void trimiteProgres(String id, int progress, String message) {
        SseEmitter emitter = emitters.get(id);


        if (emitter == null) {
            return;
        }

        try {
            emitter.send(SseEmitter.event()
                    .name("progress")
                    .data(new ProcessingProgress(
                            "PROCESSING",
                            progress,
                            message
                    )));

        } catch (IOException e) {
            emitters.remove(id);
            emitter.completeWithError(e);
        }
    }
    public void finalizeaza(String id, boolean succes, String message) {
        SseEmitter emitter = emitters.remove(id);

        if (emitter == null) {
            return;
        }

        try {
            emitter.send(SseEmitter.event()
                    .name("progress")
                    .data(new ProcessingProgress(
                            succes ? "COMPLETED" : "ERROR",
                            succes ? 100 : 0,
                            message
                    )));
            emitter.complete();
        } catch (IOException e) {
            emitter.completeWithError(e);
        }
    }
}
