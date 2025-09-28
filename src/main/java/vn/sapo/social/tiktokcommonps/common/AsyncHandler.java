package vn.sapo.social.tiktokcommonps.common;

import lombok.Getter;
import lombok.Setter;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

public class AsyncHandler {

    @Getter
    private static final ScheduledExecutorService heartBeatScheduler = Executors.newScheduledThreadPool(1, r -> {
        Thread t = new Thread(r, "heartbeat-pool");
        t.setDaemon(true);
        return t;
    });

    @Getter
    private static final ScheduledExecutorService reconnectScheduler = Executors.newScheduledThreadPool(0, r -> {
        Thread t = new Thread(r, "reconnect-pool");
        t.setDaemon(true);
        return t;
    });
}
