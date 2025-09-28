package vn.sapo.social.tiktokcommonps.model.badges;

import lombok.Getter;
import vn.sapo.social.tiktokcommonps.model.Picture;
import vn.sapo.social.titkokcommonps.messages.data.BadgeStruct;

@Getter
public class PictureBadge extends Badge {
    private final Picture picture;

    public PictureBadge(BadgeStruct.ImageBadge imageBadge) {
        picture = Picture.map(imageBadge.getImage());
    }

    @Override
    public String toString() {
        return "PictureBadge{picture=" + picture + "}";
    }
}