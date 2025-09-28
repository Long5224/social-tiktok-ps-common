package vn.sapo.social.tiktokcommonps.client;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.java_websocket.framing.CloseFrame;
import org.springframework.stereotype.Component;
import vn.sapo.social.controller.errors.SocialException;
import vn.sapo.social.tiktokcommonps.common.TikTokHttp;
import vn.sapo.social.tiktokcommonps.common.Utils;
import vn.sapo.social.tiktokcommonps.common.mapper.LiveDataMapper;
import vn.sapo.social.tiktokcommonps.common.mapper.LiveUserDataMapper;
import vn.sapo.social.tiktokcommonps.enums.LiveClientStopType;
import vn.sapo.social.tiktokcommonps.model.LiveData;
import vn.sapo.social.tiktokcommonps.model.LiveUserData;
import vn.sapo.social.tiktokcommonps.service.WebSocketManager;
import vn.sapo.social.titkokcommonps.messages.webcast.ProtoMessageFetchResult;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class TikTokPsLiveClient {
    private final TikTokHttp tikTokHttp;
    private final WebSocketManager webSocket;

    public TikTokPsLiveClient() {
        this.tikTokHttp = new TikTokHttp(Duration.ofSeconds(10));
        this.webSocket = new WebSocketManager(Duration.ofSeconds(10));
    }

    public static final class Endpoints {
        static final String WEB = "https://www.tiktok.com/";
        static final String WEBCAST = "https://webcast.tiktok.com/webcast/";
        static final String ROOM_INFO = WEBCAST + "room/info";
        static final String USER_ROOM = WEB + "api-live/user/room";

        public static final int TIKTOK_AGE_RESTRICTED_CODE = 4003110;

    }

    public LiveUserData.Response getUserRoom(String uniqueId, String sessionId, String ttTargetIdc)
            throws IOException, InterruptedException {

        Map<String, Object> params = tikTokHttp.getParams();
        params.put("uniqueId", uniqueId);
        params.put("sourceType", "54");

        String cookie = buildCookie(sessionId, ttTargetIdc);
        URI uri = Utils.toUri(Endpoints.USER_ROOM, params);

        HttpResponse<String> res = tikTokHttp.get(uri, tikTokHttp.getHeaders(), cookie, Duration.ofSeconds(10));
        var result = tikTokHttp.handleResponse(res);
        if (result.isFailure()) {
            log.error("get user room error: unique_id: {}", uniqueId);
            throw new SocialException("get user room error: unique_id: " + uniqueId);
        }
        return LiveUserDataMapper.map(result.getContent().body());
    }

    public LiveData.Response getLiveData(String roomId, String sessionId, String ttTargetIdc)
            throws IOException, InterruptedException {

        Map<String, Object> params = tikTokHttp.getParams();
        params.put("room_id", roomId);

        String cookie = buildCookie(sessionId, ttTargetIdc);
        URI uri = Utils.toUri(Endpoints.ROOM_INFO, params);

        HttpResponse<String> res = tikTokHttp.get(uri, tikTokHttp.getHeaders(), cookie, Duration.ofSeconds(10));
        var result = tikTokHttp.handleResponse(res);
        if (result.isFailure()) {
            log.error("get live data error: roomId: {}", roomId);
            throw new SocialException("get live data error: roomId: " + roomId);
        }
        return LiveDataMapper.map(result.getContent().body());
    }

    public void startWebcast(String roomId, String sessionId, String xApiKey)
            throws IOException, InterruptedException {

        Map<String, Object> params = tikTokHttp.getParams();
        params.put("room_id", roomId);
        params.put("client", "ttlive-java");
        if (StringUtils.isNotBlank(sessionId)) {
            params.put("session_id", sessionId);   // nhận đủ comments & subscribe events
            params.put("x-api-key", xApiKey);
        }

        URI uri = Utils.toUri(Endpoints.ROOM_INFO, params);

        HttpResponse<byte[]> res = tikTokHttp.getBytes(uri, tikTokHttp.getHeaders(), null, Duration.ofSeconds(10));
        var result = tikTokHttp.handleResponse(res);

        if (result.isFailure()) {
            throw new SocialException("Failed to fetch protobuf payload");
        }

        String wsCookie = res.headers().firstValue("x-set-tt-cookie").orElse("");

        ProtoMessageFetchResult proto = ProtoMessageFetchResult.parseFrom(res.body());
        URI wsUrl = getWebSocketUrl(roomId, proto);

        Map<String, String> wsHeaders = new HashMap<>(tikTokHttp.getHeaders());
        if (StringUtils.isNotBlank(wsCookie)) {
            wsHeaders.put("Cookie", wsCookie);
        }

        webSocket.connect(wsUrl, wsHeaders, CloseFrame.NORMAL);
    }

    public void stopWebcast(LiveClientStopType type) {
        try {
            webSocket.stop(type);
        } catch (InterruptedException e) {
            log.error("stopWebcast", e);
            throw new SocialException("Failed to stop the websocket");
        }
    }

    public boolean isConnected() {
        return webSocket.isConnected();
    }


    private String buildCookie(String sessionId, String ttTargetIdc) {
        Map<String, String> cookieMap = new HashMap<>();
        if (StringUtils.isNotBlank(sessionId)) cookieMap.put("sessionid", sessionId);
        if (StringUtils.isNotBlank(ttTargetIdc)) cookieMap.put("tt-target-idc", ttTargetIdc);
        return Utils.buildCookie(cookieMap);
    }

    private URI getWebSocketUrl(String roomId, ProtoMessageFetchResult proto) {
        Map<String, Object> params = tikTokHttp.getParams();
        params.put("room_id", roomId);
        params.put("cursor", proto.getCursor());
        params.put("resp_content_type", "protobuf");
        params.put("internal_ext", proto.getInternalExt());
        Map<String, String> routes = proto.getRouteParamsMapMap();
        params.putAll(routes);
        return Utils.toUri(proto.getPushServer(), params);
    }
}
