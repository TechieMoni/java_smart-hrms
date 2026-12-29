package com.smarthrms.display;

import com.smarthrms.security.CurrentUser;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class PublicIdRequestAdvice extends RequestBodyAdviceAdapter {
    private final DisplayIdService displayIds;

    public PublicIdRequestAdvice(DisplayIdService displayIds) {
        this.displayIds = displayIds;
    }

    @Override
    public boolean supports(MethodParameter methodParameter, Type targetType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object afterBodyRead(Object body, HttpInputMessage inputMessage, MethodParameter parameter, Type targetType,
                                Class<? extends HttpMessageConverter<?>> converterType) {
        return rewrite(body);
    }

    private Object rewrite(Object body) {
        CurrentUser user = current();
        if (user == null || body == null) return body;
        return rewriteValue(null, body, user.companyId());
    }

    private Object rewriteValue(String field, Object value, String companyId) {
        if (value instanceof Map<?, ?> map) {
            Map<String, Object> copy = new LinkedHashMap<>();
            map.forEach((k, v) -> copy.put(String.valueOf(k), rewriteValue(String.valueOf(k), v, companyId)));
            return copy;
        }
        if (value instanceof List<?> list) {
            List<Object> out = new ArrayList<>();
            for (Object item : list) out.add(rewriteValue(field, item, companyId));
            return out;
        }
        if (field == null) return value;
        String text = value instanceof Number n ? String.valueOf(n) : value instanceof String s ? s : null;
        if (text == null) return value;
        String resolved = displayIds.resolveField(field, companyId, text);
        return value instanceof Number && resolved.equals(text) ? value : resolved.equals(text) ? value : resolved;
    }

    private CurrentUser current() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CurrentUser user) return user;
        return null;
    }
}
