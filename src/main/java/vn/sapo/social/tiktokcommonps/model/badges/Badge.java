package vn.sapo.social.tiktokcommonps.model.badges;

import vn.sapo.social.titkokcommonps.messages.data.BadgeStruct;

public class Badge {

    public static Badge map(BadgeStruct badge) {
         switch (badge.getBadgeDisplayType()) {
            case BADGEDISPLAYTYPE_TEXT:
                return new TextBadge(badge.getText());
            case BADGEDISPLAYTYPE_IMAGE:
                return new PictureBadge(badge.getImage());
            case BADGEDISPLAYTYPE_STRING:
                return new StringBadge(badge.getStr());
            case BADGEDISPLAYTYPE_COMBINE:
                return new CombineBadge(badge.getCombine());
            default:
                return empty();
        }
    }

    public static Badge empty() {
        return new Badge();
    }
}
