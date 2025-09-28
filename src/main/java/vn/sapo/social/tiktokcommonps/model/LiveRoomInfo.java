package vn.sapo.social.tiktokcommonps.model;

import vn.sapo.social.tiktokcommonps.enums.ConnectionState;
import vn.sapo.social.tiktokcommonps.model.user.UserHost;

import java.util.List;

public interface LiveRoomInfo
{
    /**
     *
     * @return get current count of viewers of live
     */
    int getViewersCount();

    /**
     *
     * @return get total current count of viewers since beginning of live
     */
    int getTotalViewersCount();
    int getLikesCount();
    long getStartTime();
    boolean isAgeRestricted();
    String getRoomId();
    String getHostName();
    String getTitle();
    UserHost getHost();
    List<RankingUser> getUsersRanking();
    String getLanguage();
    ConnectionState getConnectionState();
    void copy(LiveRoomInfo roomInfo);
}