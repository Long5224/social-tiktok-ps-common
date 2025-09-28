package vn.sapo.social.tiktokcommonps.common.mapper;

import com.google.protobuf.GeneratedMessage;
import vn.sapo.social.tiktokcommonps.common.TikTokGenericEventMapper;
import vn.sapo.social.tiktokcommonps.exception.TikTokMessageMappingException;

public class TikTokLiveMapperHelper implements LiveMapperHelper {

    private static final String PACKAGE_PREFIX = "io.github.jwdeveloper.tiktok.messages.webcast.";

    private final TikTokGenericEventMapper genericMapper;

    public TikTokLiveMapperHelper(TikTokGenericEventMapper genericMapper) {
        this.genericMapper = genericMapper;
    }

    @Override
    public <T extends GeneratedMessage> T bytesToWebcastObject(byte[] bytes, Class<T> messageClass) {
        try {
            var parsingMethod = genericMapper.getParsingMethod(messageClass);
            //NULL is passed, since Parsing method is Static
            var sourceObject = parsingMethod.invoke(null, bytes);
            return (T) sourceObject;
        } catch (Exception e) {
            throw new TikTokMessageMappingException(messageClass, "can't find parsing method", e);
        }
    }

    @Override
    public Object bytesToWebcastObject(byte[] bytes, String messageName) {
        try {
            var packageName = PACKAGE_PREFIX + messageName;
            var clazz = Class.forName(packageName);
            return bytesToWebcastObject(bytes, (Class<? extends GeneratedMessage>) clazz);
        } catch (Exception e) {
            throw new TikTokMessageMappingException(messageName, e);
        }
    }

    @Override
    public boolean isMessageHasProtoClass(String messageName) {
        try {
            var packageName = PACKAGE_PREFIX + messageName;
            Class.forName(packageName);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public ProtoBufferObject bytesToProtoBufferStructure(byte[] bytes) {
        return ProtocolUtils.getProtocolBufferStructure(bytes);
    }

    @Override
    public String toJson(Object obj) {
        return JsonUtil.toJson(obj);
    }


}

