package vn.sapo.social.tiktokcommonps.model;

import lombok.Getter;
import vn.sapo.social.tiktokcommonps.exception.TikTokLiveException;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URL;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public class Picture {

    @Getter
    private final String link;

    private Image image;

    public Picture(String link) {
        this.link = link;
    }

    public static Picture map(vn.sapo.social.titkokcommonps.messages.data.Image profilePicture) {
        var index = profilePicture.getUrlCount() - 1;
        if (index < 0) {
            return new Picture("");
        }
        var url = profilePicture.getUrl(index);
        return new Picture(url);
    }

    public boolean isDownloaded() {
        return image != null;
    }

    public Image downloadImage() {
        if (isDownloaded()) {
            return image;
        }
        image = download(link);
        return image;
    }

    public CompletableFuture<Image> downloadImageAsync() {
        return CompletableFuture.supplyAsync(this::downloadImage);
    }

    private BufferedImage download(String urlString) {
        if (urlString.isEmpty()) {
            return null;
        }

        var baos = new ByteArrayOutputStream();
        try (var is = new URL(urlString).openStream()) {
            var byteChunk = new byte[4096];
            int n;

            while ((n = is.read(byteChunk)) > 0) {
                baos.write(byteChunk, 0, n);
            }
        } catch (IOException e) {
            throw new TikTokLiveException("Unable map downloaded image", e);
        }

        try (var bais = new ByteArrayInputStream(baos.toByteArray())) {
            return ImageIO.read(bais);
        } catch (IOException e) {
            throw new TikTokLiveException("Unable map downloaded image bytes to Image", e);
        }
    }

    public static Picture empty() {
        return new Picture("");
    }

    public Picture asUnsigned() {
        if (link == null || link.isEmpty())
            return this;
        // p16-sign-va.tiktokcdn.com -> p16-va.tiktokcdn.com || p16-sign.tiktokcdn.com -> p16.tiktokcdn.com
        return new Picture(link.replace("-sign-", "-").replace("-sign.", "."));
    }

    @Override
    public String toString() {
        return "Picture{link='" + link + "', image=" + image + "}";
    }

    @Override
    public final boolean equals(Object o) {
        return o == this
                || (o instanceof Picture && ((Picture) o).getLink() != null && ((Picture) o).getLink().equals(link));
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(link);
    }
}
