package com.ttn.ecommerce.modules.notification.application;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class SseEmitterManager {

  // Map userId → SseEmitter
  private final Map<UUID, SseEmitter> emitters = new ConcurrentHashMap<>();

  // Timeout 30 phút — client tự reconnect
  private static final long TIMEOUT = 30 * 60 * 1000L;

  public SseEmitter subscribe(UUID userId) {
    // Xóa emitter cũ nếu có
    SseEmitter oldEmitter = emitters.get(userId);
    if (oldEmitter != null) {
        oldEmitter.complete();
    }

    SseEmitter emitter = new SseEmitter(TIMEOUT);

    // Cleanup khi connection đóng
    emitter.onCompletion(() -> {
      emitters.remove(userId);
      log.debug("SSE completed for user: {}", userId);
    });

    emitter.onTimeout(() -> {
      emitters.remove(userId);
      log.debug("SSE timeout for user: {}", userId);
    });

    emitter.onError(e -> {
      emitters.remove(userId);
      log.debug("SSE error for user: {}", userId);
    });

    emitters.put(userId, emitter);
    log.info("SSE subscribed for user: {}", userId);

    // Gửi event connected ngay khi subscribe
    sendToUser(userId, "CONNECTED",
        Map.of("message", "Connected successfully"));

    return emitter;
  }

  public void sendToUser(UUID userId, String eventType, Object data) {
    SseEmitter emitter = emitters.get(userId);
    if (emitter == null) return;

    try {
      emitter.send(SseEmitter.event()
          .name(eventType)
          .data(data)
          .id(UUID.randomUUID().toString())
          .reconnectTime(3000));  // client reconnect sau 3 giây
    } catch (IOException e) {
        emitters.remove(userId);
        log.warn("Failed to send SSE to user: {}", userId);
    }
  }

  public int getActiveConnections() {
    return emitters.size();
  }
}