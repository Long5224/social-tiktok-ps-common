package vn.sapo.social.tiktokcommonps.model;

import lombok.Value;
import vn.sapo.social.tiktokcommonps.model.user.UserHost;
import vn.sapo.social.titkokcommonps.messages.webcast.WebcastRoomUserSeqMessage;

@Value
public class RankingUser {
    int rank;
    UserHost user;
    int score;

    public RankingUser(WebcastRoomUserSeqMessage.Contributor viewer) {
        rank =  viewer.getRank();
        user = UserHost.map(viewer.getUser());
        score = viewer.getScore();
    }
}
