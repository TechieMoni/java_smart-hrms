package com.smarthrms.display;

import com.smarthrms.auth.PasswordResetToken;
import com.smarthrms.auth.RefreshToken;
import com.smarthrms.common.ApiResponse;
import com.smarthrms.user.AppUser;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class DisplayIdAdvice implements ResponseBodyAdvice<Object> {
    private final DisplayIdService displayIds;

    public DisplayIdAdvice(DisplayIdService displayIds) {
        this.displayIds = displayIds;
    }

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        if (body instanceof ApiResponse<?> api) {
            return new ApiResponse<>(api.success(), api.message(), expose(api.data()), api.errors(), api.timestamp());
        }
        return body;
    }

    public Object expose(Object data) {
        return enrich(data);
    }

    private Object enrich(Object data) {
        if (data == null) return null;
        if (data instanceof Collection<?> list) {
            List<Object> out = new ArrayList<>();
            for (Object item : list) out.add(enrich(item));
            return out;
        }
        if (data instanceof Map<?, ?> map) {
            Map<String, Object> copy = new LinkedHashMap<>();
            map.forEach((k, v) -> copy.put(String.valueOf(k), enrich(v)));
            publicize(copy);
            return copy;
        }
        if (data.getClass().isArray() || data instanceof String || data instanceof Number || data instanceof Boolean
                || data instanceof Enum<?> || data instanceof java.time.temporal.Temporal) {
            return data;
        }
        if (data instanceof AppUser || data instanceof RefreshToken || data instanceof PasswordResetToken) {
            return data;
        }
        if (hasIdentity(data)) {
            return enrich(beanMap(data));
        }
        return data;
    }

    private void publicize(Map<String, Object> map) {
        Object id = map.get("id");
        if (id instanceof String entityId && !entityId.isBlank()) {
            Integer n = displayIds.get(entityId);
            if (n != null) {
                map.put("id", String.valueOf(n));
                map.put("displayId", n);
            }
        }
        map.replaceAll((key, value) -> rewriteField(key, value));
    }

    private Object rewriteField(String key, Object value) {
        if (value instanceof String text) {
            if (isIdKey(key) && displayIds.mapped(text)) return displayIds.pub(text);
            return text;
        }
        if (value instanceof Collection<?> list && (key.endsWith("Ids") || "memberIds".equals(key) || "participantIds".equals(key))) {
            List<Object> out = new ArrayList<>();
            for (Object item : list) {
                if (item instanceof String text && displayIds.mapped(text)) out.add(displayIds.pub(text));
                else out.add(item);
            }
            return out;
        }
        return value;
    }

    private boolean isIdKey(String key) {
        return "id".equals(key) || key.endsWith("Id") || "assignee".equals(key) || "assignedTo".equals(key)
                || "createdBy".equals(key) || "decidedBy".equals(key) || "preparedBy".equals(key) || "approvedBy".equals(key);
    }

    private boolean hasIdentity(Object data) {
        return hasStringGetter(data, "getId") || hasStringGetter(data, "getUserId");
    }

    private boolean hasStringGetter(Object data, String name) {
        try {
            Method m = data.getClass().getMethod(name);
            return m.getReturnType() == String.class;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private Map<String, Object> beanMap(Object data) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (Method method : data.getClass().getMethods()) {
            if (method.getParameterCount() != 0 || method.getDeclaringClass() == Object.class) continue;
            String name = method.getName();
            String key = null;
            if (name.startsWith("get") && name.length() > 3) {
                key = Character.toLowerCase(name.charAt(3)) + name.substring(4);
            } else if (name.startsWith("is") && name.length() > 2
                    && (method.getReturnType() == boolean.class || method.getReturnType() == Boolean.class)) {
                key = Character.toLowerCase(name.charAt(2)) + name.substring(3);
            }
            if (key == null || "class".equals(key)) continue;
            try {
                map.put(key, method.invoke(data));
            } catch (ReflectiveOperationException ignored) {
            }
        }
        if (!map.containsKey("id") && map.get("userId") instanceof String userId) {
            map.put("id", userId);
        }
        return map;
    }
}
