package vn.sapo.social.tiktokcommonps.model.badges;

import lombok.Getter;
import vn.sapo.social.titkokcommonps.messages.data.BadgeStruct;

@Getter
public class StringBadge extends Badge {
    private final String text;

    public StringBadge(BadgeStruct.StringBadge stringBadge) {
        this.text = stringBadge.getStr();
    }

    @Override
    public String toString() {
        return "StringBadge{text='" + text + "'}";
    }
}
