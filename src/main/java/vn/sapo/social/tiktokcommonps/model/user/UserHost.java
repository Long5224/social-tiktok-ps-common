package vn.sapo.social.tiktokcommonps.model.user;

import lombok.AccessLevel;
import lombok.Getter;
import vn.sapo.social.tiktokcommonps.model.Picture;
import vn.sapo.social.tiktokcommonps.model.badges.Badge;
import vn.sapo.social.titkokcommonps.messages.data.BattleUserArmy;
import vn.sapo.social.titkokcommonps.messages.data.User;
import vn.sapo.social.titkokcommonps.messages.data.UserIdentity;
import vn.sapo.social.titkokcommonps.messages.data.VoteUser;
import vn.sapo.social.titkokcommonps.messages.webcast.WebcastEnvelopeMessage;
import vn.sapo.social.titkokcommonps.messages.webcast.WebcastLinkMicBattle;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@Getter
public class UserHost {
    private final Long id;
    private final String name;
    private String signature;
    private String profileName;
    private Picture picture;
    private long following;
    private long followers;
    private List<Badge> badges;
    @Getter(AccessLevel.NONE)
    private final Set<UserAttribute> attributes = new HashSet<>();

    public List<UserAttribute> getAttributes() {
        return new ArrayList<>(attributes);
    }

    public boolean hasAttribute(UserAttribute attribute) {
        return attributes.contains(attribute);
    }

    public void addAttribute(UserAttribute... attributes) {
        this.attributes.addAll(List.of(attributes));
    }

    public boolean isGiftGiver() {
        return hasAttribute(UserAttribute.GiftGiver);
    }

    public boolean isSubscriber() {
        return hasAttribute(UserAttribute.Subscriber);
    }

    public boolean isMutualFollowingWithHost() {
        return hasAttribute(UserAttribute.MutualFollowingWithLiveHost);
    }

    public boolean isFollower() {
        return hasAttribute(UserAttribute.Follower);
    }

    public boolean isAdmin() {
        return hasAttribute(UserAttribute.Admin);
    }

    public boolean isMuted() {
        return hasAttribute(UserAttribute.Muted);
    }

    public boolean isBlocked() {
        return hasAttribute(UserAttribute.Blocked);
    }

    public boolean isModerator() {
        return hasAttribute(UserAttribute.Moderator);
    }

    public boolean isLiveHost() {
        return hasAttribute(UserAttribute.LiveHost);
    }

    public UserHost(Long userId,
                    String nickName,
                    Picture profilePicture,
                    Integer following,
                    Integer followers,
                    List<Badge> badges) {
        this.id = userId;
        this.name = nickName;
        this.picture = profilePicture;
        this.following = following;
        this.followers = followers;
        this.badges = badges;
    }

    public UserHost(Long id,
                    String name,
                    String profileName,
                    String signature,
                    Picture picture,
                    long following,
                    long followers,
                    List<Badge> badges) {
        this.id = id;
        this.name = name;
        this.profileName = profileName;
        this.signature = signature;
        this.picture = picture;
        this.following = following;
        this.followers = followers;
        this.badges = badges;
    }

    public UserHost(Long userId,
                    String nickName) {
        this.id = userId;
        this.name = nickName;
    }

    public UserHost(Long userId,
                    String nickName,
                    Picture picture) {
        this(userId, nickName);
        this.picture = picture;
    }

    public UserHost(long id, String name, String profileId, Picture picture) {
        this(id, name, profileId, null, picture, 0, 0, List.of(Badge.empty()));
    }

    public UserHost(WebcastLinkMicBattle.BattleUserInfo.BattleBaseUserInfo host) {
        this(host.getUserId(), host.getDisplayId(), host.getNickName(), Picture.map(host.getAvatarThumb()));
    }

    public UserHost(BattleUserArmy topViewer) {
        this(topViewer.getUserId(), topViewer.getNickname(), Picture.map(topViewer.getAvatarThumb()));
    }

    public UserHost(User user) {
        this(user.getId(), user.getUsername(), Picture.map(user.getAvatarThumb()));
        signature = user.getBioDescription();
        profileName = user.getNickname();
        following = user.getFollowInfo().getFollowingCount();
        followers = user.getFollowInfo().getFollowerCount();
        badges = user.getBadgeListList().stream().map(Badge::map).collect(Collectors.toList());
        if (user.getIsFollower()) {
            addAttribute(UserAttribute.Follower);
        }
        if (user.getSubscribeInfo() != null && user.getSubscribeInfo().getIsSubscribedToAnchor()) {
            addAttribute(UserAttribute.Subscriber);
        }
        if (user.getUserAttr().getIsAdmin()) {
            addAttribute(UserAttribute.Admin);
        }
        if (user.getUserAttr().getIsMuted()) {
            addAttribute(UserAttribute.Muted);
        }
        if (user.getIsBlock()) {
            addAttribute(UserAttribute.Blocked);
        }
    }

    public static UserHost EMPTY = new UserHost(0L,
            "",
            Picture.empty(),
            0,
            0,
            List.of(Badge.empty()));

    public static UserHost map(User user) {
        return new UserHost(user);
    }

    public static UserHost map(User user,
                           UserIdentity userIdentity) {
        var outUser = map(user);

        if (userIdentity.getIsGiftGiverOfAnchor()) {
            outUser.addAttribute(UserAttribute.GiftGiver);
        }
        if (userIdentity.getIsSubscriberOfAnchor()) {
            outUser.addAttribute(UserAttribute.Subscriber);
        }
        if (userIdentity.getIsMutualFollowingWithAnchor()) {
            outUser.addAttribute(UserAttribute.MutualFollowingWithLiveHost);
        }
        if (userIdentity.getIsFollowerOfAnchor()) {
            outUser.addAttribute(UserAttribute.Follower);
        }
        if (userIdentity.getIsModeratorOfAnchor()) {
            outUser.addAttribute(UserAttribute.Moderator);
        }
        if (userIdentity.getIsAnchor()) {
            outUser.addAttribute(UserAttribute.LiveHost);
        }
        return outUser;
    }

    public static UserHost map(VoteUser user) {
        return new UserHost(user.getUserId(), user.getNickName());
    }

    public static UserHost map(WebcastEnvelopeMessage.EnvelopeInfo envelopeInfo) {
        return new UserHost(0L,
                //envelopeInfo.getSendUserId(),
                envelopeInfo.getSendUserName(),
                Picture.map(envelopeInfo.getSendUserAvatar()),
                0,
                0,
                List.of(Badge.empty()));
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + "'" +
                ", profileName='" + profileName + "'" +
                ", picture=" + picture +
                ", following=" + following +
                ", followers=" + followers +
                ", badges=" + badges +
                ", attributes=" + attributes +
                "}";
    }
}