package vn.sapo.social.tiktokcommonps.exception;

import lombok.Getter;
import vn.sapo.social.titkokcommonps.messages.webcast.ProtoMessageFetchResult;

import java.util.Base64;

public class TikTokLiveMessageException extends TikTokLiveException {

    @Getter
    private final ProtoMessageFetchResult.BaseProtoMessage webcastMessage;
    @Getter
    private final ProtoMessageFetchResult webcastResponse;


    public TikTokLiveMessageException(ProtoMessageFetchResult.BaseProtoMessage message,
                                      ProtoMessageFetchResult webcastResponse,
                                      Throwable cause) {
        super("Error while handling Message: " + message.getMethod() + ": \n", cause);
        this.webcastMessage = message;
        this.webcastResponse = webcastResponse;
    }

    public String messageMethod()
    {
        return webcastMessage.getMethod();
    }

    public String messageToBase64()
    {
        return Base64.getEncoder().encodeToString(webcastMessage.getPayload().toByteArray());
    }

    public String webcastResponseToBase64()
    {
        return  Base64.getEncoder().encodeToString(webcastResponse.toByteArray());
    }
}
