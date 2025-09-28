package vn.sapo.social.tiktokcommonps.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

public class LiveUserData {

    @Getter
    public static class Request {
        private final String userName;

        public Request(String userName) {
            if (userName == null || userName.isBlank())
                throw new IllegalArgumentException("Invalid empty username!");
            this.userName = userName;
        }
    }

    @Data
    @AllArgsConstructor
    public static class Response {
        private final String json;
        private final UserStatus userStatus;
        private final LiveRoomInfo roomInfo;

        public boolean isLiveOnline() {
            return userStatus == LiveUserData.UserStatus.Live || userStatus == LiveUserData.UserStatus.LivePaused;
        }

        public boolean isHostNameValid() {
            return userStatus != LiveUserData.UserStatus.NotFound;
        }
    }

    public enum UserStatus {
        NotFound,
        Offline,
        LivePaused,
        Live,
    }
}