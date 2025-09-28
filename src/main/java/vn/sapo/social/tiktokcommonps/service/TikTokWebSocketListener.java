package vn.sapo.social.tiktokcommonps.service;

import com.google.protobuf.ByteString;
import lombok.extern.slf4j.Slf4j;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.drafts.Draft_6455;
import org.java_websocket.handshake.ServerHandshake;
import vn.sapo.social.tiktokcommonps.common.mapper.LiveMapperHelper;
import vn.sapo.social.tiktokcommonps.common.mapper.TikTokLiveMapperHelper;
import vn.sapo.social.tiktokcommonps.exception.TikTokLiveMessageException;
import vn.sapo.social.tiktokcommonps.exception.TikTokProtocolBufferException;
import vn.sapo.social.titkokcommonps.messages.webcast.ProtoMessageFetchResult;
import vn.sapo.social.titkokcommonps.messages.webcast.WebcastChatMessage;
import vn.sapo.social.titkokcommonps.messages.webcast.WebcastPushFrame;

import java.net.URI;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class TikTokWebSocketListener extends WebSocketClient {

    private final LiveMapperHelper mapperHelper;


    public TikTokWebSocketListener(URI serverUri,
                                   Map<String, String> httpHeaders,
                                   int connectTimeout,
                                   TikTokLiveMapperHelper mapperHelper) {
        super(serverUri, new Draft_6455(), httpHeaders, connectTimeout);
        this.mapperHelper = mapperHelper;
    }

    @Override
    public void onOpen(ServerHandshake serverHandshake) {

    }

    @Override
    public void onMessage(String s) {
        //TODO we are not using this method, however I wounder if there might be
        //so messages that are send as String from TikTok, for example some Jsons
    }

    @Override
    public void onMessage(ByteBuffer bytes) {
        try {
            handleBinary(bytes.array());
        } catch (Exception e) {
            log.error("Tiktok websocket listener: ", e);
        }
        if (isOpen()) {
            sendPing();
        }
    }

    @Override
    public void onClose(int i, String s, boolean b) {

    }

    @Override
    public void onError(Exception e) {

    }

    protected void handleBinary(byte[] buffer) {
        var websocketPushFrameOptional = getWebcastPushFrame(buffer);
        if (websocketPushFrameOptional.isEmpty()) {
            return;
        }
        var websocketPushFrame = websocketPushFrameOptional.get();
        var webcastResponse = getWebResponseMessage(websocketPushFrame.getPayload());

        if (webcastResponse.getNeedsAck()) {
            var pushFrameBuilder = WebcastPushFrame.newBuilder();
            pushFrameBuilder.setPayloadType("ack");
            pushFrameBuilder.setLogId(websocketPushFrame.getLogId());
            pushFrameBuilder.setPayload(webcastResponse.getInternalExtBytes());
            if (isOpen()) {
                this.send(pushFrameBuilder.build().toByteArray());
            }
        }
        for (var message : webcastResponse.getMessagesList()) {
            try {
                handleSingleMessage(message);
            } catch (Exception e) {
                var exception = new TikTokLiveMessageException(message, webcastResponse, e);
                log.error("Tiktok websocket listener handle binary: ", exception);
            }
        }
    }

    public void handleSingleMessage(ProtoMessageFetchResult.BaseProtoMessage message) {
        var messageClassName = message.getMethod();
        System.out.println(messageClassName);

        var messageObject = mapperHelper.bytesToWebcastObject(message.getPayload().toByteArray(), WebcastChatMessage.class);
//        if (!mapper.isRegistered(messageClassName)) {
//            tikTokEventHandler.publish(client, new TikTokWebsocketUnhandledMessageEvent(message));
            return;
//        }

//        var stopwatch = new Stopwatch();
//        stopwatch.start();
//        var messageObject = mapperHelper.bytesToWebcastObject(message.getPayload().toByteArray(), WebcastChatMessage.class);
//        return MappingResult.of(messageObject, new TikTokCommentEvent(messageObject));
//        var events = mapper.handleMapping(messageClassName, message.getPayload().toByteArray());
//        var handlingTimeInMs = stopwatch.stop();
//        var metadata = new MessageMetaData(Duration.ofNanos(handlingTimeInMs));
//
//        for (var event : events) {
//            tikTokEventHandler.publish(client, new TikTokWebsocketMessageEvent(message, event, metadata));
//            tikTokEventHandler.publish(client, event);
//        }
    }

    private Optional<WebcastPushFrame> getWebcastPushFrame(byte[] buffer) {
        try {
            return Optional.of(WebcastPushFrame.parseFrom(buffer)).filter(msg -> !msg.getPayload().isEmpty());
        } catch (Exception e) {
            throw new TikTokProtocolBufferException("Unable to parse WebcastPushFrame", buffer, e);
        }
    }

    private ProtoMessageFetchResult getWebResponseMessage(ByteString buffer) {
        try {
            return ProtoMessageFetchResult.parseFrom(buffer);
        } catch (Exception e) {
            throw new TikTokProtocolBufferException("Unable to parse ProtoMessageFetchResult", buffer.toByteArray(), e);
        }
    }
}
