package vn.sapo.social.tiktokcommonps.common.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import vn.sapo.social.controller.errors.SocialException;
import vn.sapo.social.tiktokcommonps.client.TikTokPsLiveClient;
import vn.sapo.social.tiktokcommonps.model.LiveUserData;
import vn.sapo.social.tiktokcommonps.model.Picture;
import vn.sapo.social.tiktokcommonps.model.TikTokRoomInfo;
import vn.sapo.social.tiktokcommonps.model.user.UserHost;

import java.util.Collections;
import java.util.logging.Logger;

@Slf4j
public class LiveUserDataMapper {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static LiveUserData.Response map(String json) {
        try {
            final JsonNode root = MAPPER.readTree(json);
            if (root == null || root.isNull()) {
                log.warn("JSON root is null");
                return new LiveUserData.Response(json, LiveUserData.UserStatus.NotFound, null);
            }

            // message
            final String message = getText(root, "message");
            if ("params_error".equals(message)) {
                throw new SocialException("fetchRoomIdFromTiktokApi -> Unable to fetch roomID, contact the developer");
            }
            if ("user_not_found".equals(message)) {
                return new LiveUserData.Response(json, LiveUserData.UserStatus.NotFound, null);
            }

            // data
            final JsonNode data = root.get("data");
            if (data == null || data.isNull()) {
                return new LiveUserData.Response(json, LiveUserData.UserStatus.NotFound, null);
            }

            final JsonNode user = data.get("user");
            final JsonNode stats = data.get("stats");
            if (user == null || user.isNull() || stats == null || stats.isNull()) {
                log.warn("Missing 'user' or 'stats' in payload");
                return new LiveUserData.Response(json, LiveUserData.UserStatus.NotFound, null);
            }

            final String roomId = getText(user, "roomId");
            final int status = getInt(user, "status", -1);

            TikTokRoomInfo roomInfo = new TikTokRoomInfo();
            roomInfo.setRoomId(roomId);

            // liveRoom
            final JsonNode liveRoom = data.get("liveRoom");
            if (liveRoom != null && !liveRoom.isNull()) {
                roomInfo.setTitle(getText(liveRoom, "title"));
                roomInfo.setStartTime(getLong(liveRoom, "startTime", 0L));

                final JsonNode liveRoomStats = liveRoom.get("liveRoomStats");
                if (liveRoomStats != null && !liveRoomStats.isNull()) {
                    roomInfo.setViewersCount(getInt(liveRoomStats, "userCount", 0));
                    roomInfo.setTotalViewersCount(getInt(liveRoomStats, "enterCount", 0));
                }
            }

            // age restricted
            int statusCode = getInt(root, "statusCode", 0);
            roomInfo.setAgeRestricted(statusCode == TikTokPsLiveClient.Endpoints.TIKTOK_AGE_RESTRICTED_CODE);

            // map status -> enum (JDK 11 style)
            LiveUserData.UserStatus statusEnum;
            switch (status) {
                case 2:
                    statusEnum = LiveUserData.UserStatus.Live;
                    break;
                case 3:
                    statusEnum = LiveUserData.UserStatus.LivePaused;
                    break;
                case 4:
                    statusEnum = LiveUserData.UserStatus.Offline;
                    break;
                default:
                    statusEnum = LiveUserData.UserStatus.NotFound;
            }

            // host user
            UserHost foundUser = new UserHost(
                    parseLongSafely(getText(user, "id"), -1L),
                    getText(user, "uniqueId"),
                    getText(user, "nickname"),
                    getText(user, "signature"),
                    new Picture(getText(user, "avatarLarger")),
                    getLong(stats, "followingCount", 0L),
                    getLong(stats, "followerCount", 0L),
                    // giữ List rỗng như code gốc
                    Collections.emptyList()
            );

            roomInfo.setHost(foundUser);
            roomInfo.setHostName(foundUser.getName());

            return new LiveUserData.Response(json, statusEnum, roomInfo);

        } catch (JsonProcessingException e) {
            log.warn("Malformed Json: '" + json + "' - Error Message: " + e.getMessage());
            return new LiveUserData.Response(json, LiveUserData.UserStatus.NotFound, null);
        } catch (RuntimeException e) {
            // phòng khi có NPE hoặc lỗi parse lẻ tẻ khác
            log.warn("Error parsing JSON: '" + json + "' - " + e.getClass().getSimpleName() + ": " + e.getMessage());
            return new LiveUserData.Response(json, LiveUserData.UserStatus.NotFound, null);
        }
    }

    /* -------------------- Helpers -------------------- */

    private static String getText(JsonNode node, String field) {
        if (node == null) return "";
        JsonNode v = node.get(field);
        return (v != null && !v.isNull()) ? v.asText("") : "";
    }

    private static int getInt(JsonNode node, String field, int defaultVal) {
        if (node == null) return defaultVal;
        JsonNode v = node.get(field);
        return (v != null && v.isInt()) ? v.asInt() : (v != null && v.isNumber() ? v.asInt() : defaultVal);
    }

    private static long getLong(JsonNode node, String field, long defaultVal) {
        if (node == null) return defaultVal;
        JsonNode v = node.get(field);
        return (v != null && v.isLong()) ? v.asLong() : (v != null && v.isNumber() ? v.asLong() : defaultVal);
    }

    private static long parseLongSafely(String text, long defaultVal) {
        if (text == null || text.isEmpty()) return defaultVal;
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }
}
