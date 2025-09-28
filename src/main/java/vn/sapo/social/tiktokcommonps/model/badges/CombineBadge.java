package vn.sapo.social.tiktokcommonps.model.badges;

import lombok.Getter;
import vn.sapo.social.tiktokcommonps.model.Picture;
import vn.sapo.social.titkokcommonps.messages.data.BadgeStruct;

@Getter
public class CombineBadge extends Badge {
    private final Picture picture;
    private final String text;
    private final String subText;

    public CombineBadge(BadgeStruct.CombineBadge combineBadge) {
        picture = Picture.map(combineBadge.getIcon());
        text = combineBadge.getText().getDefaultPattern();
        subText = combineBadge.getStr();
    }

    @Override
    public String toString() {
        return "CombineBadge{picture=" + picture +", text='" + text + "', subText='" + subText + "'}";
    }
}