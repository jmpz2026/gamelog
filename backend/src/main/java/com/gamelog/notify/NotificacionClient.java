package com.gamelog.notify;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * Envía los pedidos de correo al Worker de Cloudflare (gamelog-notify).
 * Corre en otro hilo y después del commit: si el Worker falla, la operación del
 * usuario ya está guardada y el error solo se registra (constitución §7).
 */
@Component
public class NotificacionClient {

    private static final Logger log = LoggerFactory.getLogger(NotificacionClient.class);

    private final RestClient http;
    private final String url;
    private final String secreto;

    public NotificacionClient(@Value("${gamelog.notify-url}") String url,
                              @Value("${gamelog.notify-secret}") String secreto) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(5));
        fabrica.setReadTimeout(Duration.ofSeconds(10));
        this.http = RestClient.builder().requestFactory(fabrica).build();
        this.url = url;
        this.secreto = secreto;
    }

    @Async
    @TransactionalEventListener
    public void enviar(NotificacionEvento evento) {
        if (url == null || url.isBlank()) {
            log.info("NOTIFY_URL vacía: no se envía el correo {} a {}", evento.tipo(), evento.para());
            return;
        }
        try {
            http.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("X-Notify-Secret", secreto)
                    .body(evento)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Correo {} enviado a {}", evento.tipo(), evento.para());
        } catch (Exception e) {
            log.warn("No se pudo enviar el correo {} a {}: {}", evento.tipo(), evento.para(), e.getMessage());
        }
    }
}
