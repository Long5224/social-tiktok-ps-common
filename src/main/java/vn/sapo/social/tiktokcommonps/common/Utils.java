package vn.sapo.social.tiktokcommonps.common;

import org.apache.commons.lang3.StringUtils;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Utils {

    public static URI toUri(String baseUrl, Map<String, Object> params) {
        if (params == null || params.isEmpty()) return URI.create(baseUrl);
        String q = params.entrySet().stream()
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + "=" +
                        URLEncoder.encode(String.valueOf(e.getValue()), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        return URI.create(baseUrl + "?" + q);
    }

    public static String buildCookie(Map<String, String> cookieParams) {
        if (cookieParams == null || cookieParams.isEmpty()) return "";
        List<String> parts = new ArrayList<>();
        for (Map.Entry<String, String> e : cookieParams.entrySet()) {
            if (StringUtils.isNotBlank(e.getKey()) && StringUtils.isNotBlank(e.getValue())) {
                parts.add(e.getKey() + "=" + e.getValue());
            }
        }
        return String.join(";", parts);
    }
}
