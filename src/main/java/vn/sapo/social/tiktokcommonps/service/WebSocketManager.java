package vn.sapo.social.tiktokcommonps.service;

import lombok.extern.slf4j.Slf4j;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.framing.CloseFrame;
import vn.sapo.social.tiktokcommonps.enums.LiveClientStopType;
import vn.sapo.social.tiktokcommonps.exception.TikTokLiveException;

import java.net.URI;
import java.time.Duration;
import java.util.Map;
@Slf4j
public class WebSocketManager {

    private final Duration connectTimeout;
    private WebSocketClient client;
    private final WebSocketHeartbeatTask heartbeatTask = new WebSocketHeartbeatTask();

    private final T

    public WebSocketManager(Duration connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    public void connect(URI url, Map<String, String> headers, int normalCloseCode) {
        stopSilently();

        this.client = new TikTokWebSocketListener(url, headers, connectTimeout.toMillisPart());
        try {
            client.connect();
            heartbeatTask.run(client, 10_000);
        } catch (Exception e) {
            throw new TikTokLiveException("Failed to connect to the websocket", e);
        }
    }

    public void stop(LiveClientStopType type) throws InterruptedException {
        if (client == null) return;

        switch (type) {
            case CLOSE_BLOCKING:
                client.closeBlocking();
                break;
            case DISCONNECT:
                client.closeConnection(CloseFrame.NORMAL, "");
                break;
            default:
                client.close();
                break;
        }
        client = null;
        heartbeatTask.stop();
    }

    public boolean isConnected() {
        return client != null && client.isOpen();
    }

    private void stopSilently() {
        try {
            stop(LiveClientStopType.NORMAL);
        } catch (InterruptedException ignore) {
        }
    }
}
