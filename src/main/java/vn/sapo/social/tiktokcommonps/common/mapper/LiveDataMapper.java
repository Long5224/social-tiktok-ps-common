package vn.sapo.social.tiktokcommonps.common.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import vn.sapo.social.controller.errors.SocialException;
import vn.sapo.social.tiktokcommonps.client.TikTokPsLiveClient;
import vn.sapo.social.tiktokcommonps.model.LiveData;
import vn.sapo.social.tiktokcommonps.model.Picture;
import vn.sapo.social.tiktokcommonps.model.user.UserAttribute;
import vn.sapo.social.tiktokcommonps.model.user.UserHost;

import java.util.ArrayList;

@Slf4j
public class LiveDataMapper {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    /**
     * 0 - Unknown
     * 1 - ?
     * 2 - Online
     * 3 - ?
     * 4 - Offline
     */
    public static LiveData.Response map(String json) {
        final LiveData.Response response = new LiveData.Response();
        response.setJson(json);

        final JsonNode root;
        try {
            root = MAPPER.readTree(json);
        } catch (JsonProcessingException e) {
            log.error("Malformed JSON for LiveData.Response: " + e.getMessage(), e);
            throw new SocialException("Malformed JSON for LiveData.Response");
        }

        if (root == null || root.isNull()) {
            throw new SocialException("Empty JSON for LiveData.Response");
        }

        final JsonNode data = root.get("data");
        if (data == null || data.isNull()) {
            throw new SocialException("Data section not found in LiveData.Response");
        }

        // ---- status / age restriction ----
        if (data.has("status")) {
            final int statusId = asInt(data.get("status"), -1);
            final LiveData.LiveStatus statusValue;
            switch (statusId) {
                case 2:
                    statusValue = LiveData.LiveStatus.HostOnline;
                    break;
                case 3:
                    statusValue = LiveData.LiveStatus.HostPaused;
                    break;
                case 4:
                    statusValue = LiveData.LiveStatus.HostOffline;
                    break;
                default:
                    statusValue = LiveData.LiveStatus.HostNotFound;
            }
            response.setLiveStatus(statusValue);
        } else if (data.has("prompts")
                && asText(data.get("prompts")).isEmpty()
                && (root.has("status_code") || root.has("statusCode"))) {
            // một số payload dùng status_code (snake_case)
            final int statusCode = root.has("status_code")
                    ? asInt(root.get("status_code"), 0)
                    : asInt(root.get("statusCode"), 0);
            response.setAgeRestricted(statusCode == TikTokPsLiveClient.Endpoints.TIKTOK_AGE_RESTRICTED_CODE);
        } else {
            response.setLiveStatus(LiveData.LiveStatus.HostNotFound);
        }

        if (data.has("age_restricted")) {
            final JsonNode age = data.get("age_restricted");
            response.setAgeRestricted(asBoolean(age.get("restricted"), response.isAgeRestricted()));
        }

        // ---- title ----
        if (data.has("title")) {
            response.setTitle(asText(data.get("title")));
        }

        // ---- stats: likes & total users ----
        if (data.has("stats") && data.get("stats").isObject()) {
            final JsonNode stats = data.get("stats");
            response.setLikes(asInt(stats.get("like_count"), 0));
            // sửa chính tả: total_user
            response.setTotalViewers(asInt(stats.get("total_user"), 0));
        }

        // ---- current viewers ----
        if (data.has("user_count")) {
            response.setViewers(asInt(data.get("user_count"), 0));
        }

        // ---- owner / host ----
        if (data.has("owner") && data.get("owner").isObject()) {
            final UserHost host = getUser(data.get("owner"));
            response.setHost(host);
        }

        // ---- link_mic / live type ----
        if (data.has("link_mic") && data.get("link_mic").isObject()) {
            final JsonNode linkMic = data.get("link_mic");
            final int multiLive = asInt(linkMic.get("multi_live_enum"), 0);
            final int rivalId = asInt(linkMic.get("rival_anchor_id"), 0);
            final JsonNode battleScores = linkMic.get("battle_scores");

            if (multiLive == 1) {
                if (battleScores != null && battleScores.isArray() && !battleScores.isEmpty()) {
                    response.setLiveType(LiveData.LiveType.BATTLE);
                } else if (rivalId != 0) {
                    response.setLiveType(LiveData.LiveType.CO_HOST);
                } else {
                    response.setLiveType(LiveData.LiveType.BOX);
                }
            } else {
                response.setLiveType(LiveData.LiveType.SOLO);
            }
        }

        return response;
    }

    public static UserHost getUser(JsonNode json) {
        if (json == null || json.isNull()) {
            throw new SocialException("Owner node is null");
        }

        final long id = asLong(json.get("id"));
        final String name = asText(json.get("display_id"));
        final String profileName = asText(json.get("nickname"));
        final String signature = asText(json.get("bio_description"));

        int followers = 0;
        int following = 0;
        final JsonNode followInfo = json.get("follow_info");
        if (followInfo != null && followInfo.isObject()) {
            followers = asInt(followInfo.get("follower_count"), 0);
            following = asInt(followInfo.get("following_count"), 0);
        }

        // avatar_large.url_list[1] nếu có, fallback [0]
        String avatarUrl = "";
        final JsonNode avatarLarge = json.get("avatar_large");
        if (avatarLarge != null && avatarLarge.isObject()) {
            final JsonNode urlList = avatarLarge.get("url_list");
            if (urlList != null && urlList.isArray()) {
                if (urlList.size() > 1) {
                    avatarUrl = asText(urlList.get(1));
                } else if (urlList.size() == 1) {
                    avatarUrl = asText(urlList.get(0));
                }
            }
        }
        final Picture picture = new Picture(avatarUrl);

        final UserHost user = new UserHost(id, name, profileName, signature, picture, following, followers, new ArrayList<>());
        user.addAttribute(UserAttribute.LiveHost);
        return user;
    }

    /* -------------------- helpers -------------------- */

    private static String asText(JsonNode n) {
        return (n == null || n.isNull()) ? "" : n.asText("");
    }

    private static int asInt(JsonNode n, int def) {
        return (n == null || n.isNull() || !n.isNumber()) ? def : n.asInt();
    }

    private static long asLong(JsonNode n) {
        return (n == null || n.isNull() || !n.isNumber()) ? -1L : n.asLong();
    }

    private static boolean asBoolean(JsonNode n, boolean def) {
        return (n == null || n.isNull() || !n.isBoolean()) ? def : n.asBoolean();
    }
}
