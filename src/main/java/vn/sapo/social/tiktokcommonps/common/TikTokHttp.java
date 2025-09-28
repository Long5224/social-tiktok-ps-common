package vn.sapo.social.tiktokcommonps.common;

import lombok.Getter;
import lombok.Setter;

import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Getter
@Setter
public class TikTokHttp {


    private final HttpClient client;

    private final Map<String, String> headers;

    private final Map<String, Object> params;

    public TikTokHttp(Duration connectTimeout) {
        this.client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .cookieHandler(new CookieManager())
                .connectTimeout(connectTimeout)
                .build();
        this.headers = new DefaultTikTokHeaders().defaultHeaders();
        this.params = new DefaultTikTokParams().defaults();
    }

    public HttpResponse<String> get(URI uri, Map<String, String> headers, String cookie, Duration timeout)
            throws IOException, InterruptedException {
        HttpRequest.Builder b = HttpRequest.newBuilder(uri).GET().timeout(timeout);
        headers.forEach(b::setHeader);
        if (cookie != null && !cookie.isEmpty()) b.header("Cookie", cookie);
        return client.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    public HttpResponse<byte[]> getBytes(URI uri, Map<String, String> headers, String cookie, Duration timeout)
            throws IOException, InterruptedException {
        HttpRequest.Builder b = HttpRequest.newBuilder(uri).GET().timeout(timeout);
        headers.forEach(b::setHeader);
        if (cookie != null && !cookie.isEmpty()) b.header("Cookie", cookie);
        return client.send(b.build(), HttpResponse.BodyHandlers.ofByteArray());
    }

    public <T> ActionResult<HttpResponse<T>> handleResponse(HttpResponse<T> response) {
        var result = ActionResult.of(response);
        switch (response.statusCode()) {
            case 420:
                return result.message("HttpResponse Code:", response.statusCode(), "| IP Cloudflare Blocked.").failure();
            case 429:
                var wait = response.headers().firstValue("ratelimit-reset");
                if (wait.isEmpty())
                    return result.message("HttpResponse Code:", response.statusCode(), "| Sign server rate limit reached. Try again later.").failure();
                Duration duration = Duration.ofSeconds(Long.parseLong(wait.get()));
                result.message("HttpResponse Code:", response.statusCode(),
                        String.format("| Sign server rate limit reached. Try again in %02d:%02d.", duration.toMinutesPart(), duration.toSecondsPart())).failure();
            case 500:
            case 501:
            case 502:
            case 503:
                return result.message("HttpResponse Code:", response.statusCode(), "| Sign server Error. Try again later.").failure();
            case 504:
                return result.message("HttpResponse Code:", response.statusCode(), "| Sign server Timeout. Try again later.").failure();
            case 200:
                return result.success();
            default:
                return result.message("HttpResponse Code:", response.statusCode()).failure();
        }
    }

    public static class DefaultTikTokHeaders {
        public Map<String, String> defaultHeaders() {
            Map<String, String> h = new HashMap<>();
            h.put("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/96.0.4664.45 Safari/537.36");
            h.put("authority", "www.tiktok.com");
            h.put("Accept", "text/html,application/json,application/protobuf");
            h.put("Referer", "https://www.tiktok.com/");
            h.put("Origin", "https://www.tiktok.com");
            h.put("Accept-Language", "en-US,en;q=0.9");
            return h;
        }
    }

    public static class DefaultTikTokParams  {

        public Map<String, Object> defaults() {
            Map<String, Object> p = new LinkedHashMap<>();
            p.put("aid", "1988");
            p.put("app_language", "en-US");
            p.put("app_name", "tiktok_web");
            p.put("browser_language", "en");
            p.put("browser_name", "Mozilla");
            p.put("browser_online", "true");
            p.put("browser_platform", "Win32");
            p.put("browser_version", "5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/102.0.5005.63 Safari/537.36");
            p.put("cookie_enabled", "true");
            p.put("cursor", "");
            p.put("internal_ext", "");
            p.put("device_platform", "web");
            p.put("focus_state", "true");
            p.put("from_page", "user");
            p.put("history_len", "4");
            p.put("is_fullscreen", "false");
            p.put("is_page_visible", "true");
            p.put("did_rule", "3");
            p.put("fetch_rule", "1");
            p.put("identity", "audience");
            p.put("last_rtt", "0");
            p.put("live_id", "12");
            p.put("resp_content_type", "protobuf");
            p.put("screen_height", "1152");
            p.put("screen_width", "2048");
            p.put("tz_name", "Europe/Berlin");
            p.put("referer", "https://www.tiktok.com/");
            p.put("root_referer", "https://www.tiktok.com/");
            p.put("version_code", "180800");
            p.put("webcast_sdk_version", "1.3.0");
            p.put("update_version_code", "1.3.0");
            p.put("webcast_language", "en");
            return p;
        }
    }
}
