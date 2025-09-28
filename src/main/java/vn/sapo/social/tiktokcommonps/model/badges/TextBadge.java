package vn.sapo.social.tiktokcommonps.model.badges;

import lombok.Getter;
import vn.sapo.social.titkokcommonps.messages.data.BadgeStruct;

@Getter
public class TextBadge extends Badge {
    private final String text;

    public TextBadge(BadgeStruct.TextBadge textBadge) {
        this.text = textBadge.getDefaultPattern();
    }

    @Override
    public String toString() {
        return "TextBadge{text='" + text + "'}";
    }
}