package vn.sapo.social.tiktokcommonps.common;

import vn.sapo.social.tiktokcommonps.exception.TikTokMessageMappingException;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 *  Goal of this class is to map ProtocolBuffer objects to TikTok Event in generic way
 *  <ul>
 *      <li>First parameter is ProtocolBuffer class type</li>
 *      <li>Second parameters is TikTokEvent class type</li>
 *      <li>Third parameters is bytes payload</li>
 *  </ul>
 *  <p>mapToEvent(WebcastGiftMessage.class, TikTokGiftEvent.class, payload)</p>
 *  <p>How does it work?</p>
 *  <ol>
 *      <li>Finds method `parseFrom(byte[] bytes)` inside ProtocolBuffer class</li>
 *      <li>Put payload to the method methods and create new instance of ProtcolBuffer object</li>
 *      <li>Finds in TikTokEvent constructor that takes ProtocolBuffer type as parameter</li>
 *      <li>Create new Instance in TikTokEvents using object from step 2 and constructor from step 3</li>
 *  </ol>
 *   methodCache and constructorCache are used to boost performance
 */
public class TikTokGenericEventMapper {

    private record TypePair(Class<?> a, Class<?> b) {
    }

    private final Map<Class<?>, Method> methodCache;
    private final Map<TypePair, Constructor<?>> constructorCache;
    private static final String PARSE_FIELD = "parseFrom";
    public TikTokGenericEventMapper() {
        this.methodCache = new HashMap<>();
        this.constructorCache = new HashMap<>();
    }



    public Method getParsingMethod(Class<?> input) throws RuntimeException {
        return methodCache.computeIfAbsent(input, aClass -> {
            try {
                return aClass.getDeclaredMethod(PARSE_FIELD, byte[].class);
            } catch (NoSuchMethodException e) {
                throw new RuntimeException(e);
            }
        });
    }

    private Constructor<?> getParsingConstructor(Class<?> input, Class<?> output) {
        return constructorCache.computeIfAbsent(new TypePair(input, output), pair -> {
            var optional = Arrays.stream(output.getConstructors())
                    .filter(ea -> Arrays.stream(ea.getParameterTypes())
                            .toList()
                            .contains(input))
                    .findFirst();

            if (optional.isEmpty())
                throw new TikTokMessageMappingException(input, output, "Unable to find constructor with input class type");
            return optional.get();
        });
    }
}