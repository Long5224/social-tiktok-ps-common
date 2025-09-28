package vn.sapo.social.tiktokcommonps.service;

import lombok.extern.slf4j.Slf4j;
import org.java_websocket.WebSocket;
import vn.sapo.social.tiktokcommonps.common.AsyncHandler;

import java.util.Base64;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;


@Slf4j
public class WebSocketHeartbeatTask {
    private ScheduledFuture<?> task;
    private Long commTime;

    private final static byte[] heartbeatBytes = Base64.getDecoder().decode("MgJwYjoCaGI="); // Used to be '3A026862' aka ':\x02hb', now is '2\x02pb:\x02hb'.

    public void run(WebSocket webSocket, long pingTaskTime) {
        stop();

        task = AsyncHandler.getHeartBeatScheduler().scheduleAtFixedRate(() -> {
            try {
                if (webSocket.isOpen()) {
                    webSocket.send(heartbeatBytes);
                    commTime = System.currentTimeMillis();
                } else if (commTime != null && System.currentTimeMillis() - commTime >= 60_000) // Stop if disconnected longer than 60s
                    stop();
            } catch (Exception e) {
                log.error("WebSocketHeartbeatTask: ", e);
                stop();
            }
        }, 0, pingTaskTime, TimeUnit.MILLISECONDS);
    }

    public void stop() {
        if (task != null)
            task.cancel(true);
    }
}
