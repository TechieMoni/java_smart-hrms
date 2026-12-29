package com.smarthrms.display;

import com.smarthrms.security.CurrentUser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class PublicIdFilter extends OncePerRequestFilter {
    private final DisplayIdService displayIds;

    public PublicIdFilter(DisplayIdService displayIds) {
        this.displayIds = displayIds;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        CurrentUser user = current();
        if (user == null) {
            chain.doFilter(request, response);
            return;
        }
        String companyId = user.companyId();
        String uri = rewritePath(request.getRequestURI(), companyId);
        Map<String, String[]> params = rewriteParams(request.getParameterMap(), companyId);
        if (uri.equals(request.getRequestURI()) && params == request.getParameterMap()) {
            chain.doFilter(request, response);
            return;
        }
        chain.doFilter(new RewrittenRequest(request, uri, params), response);
    }

    private String rewritePath(String uri, String companyId) {
        if (uri == null || !uri.startsWith("/api/")) return uri;
        String[] parts = uri.split("/", -1);
        boolean changed = false;
        for (int i = 0; i < parts.length; i++) {
            if (!numeric(parts[i])) continue;
            String type = null;
            for (int j = i - 1; j >= 0; j--) {
                type = DisplayIdService.typeForPath(parts[j]);
                if (type != null) break;
            }
            if (type == null) continue;
            String scope = "company".equals(type) ? DisplayIdService.GLOBAL : companyId;
            String resolved = displayIds.resolve(type, scope, parts[i]);
            if (!resolved.equals(parts[i])) {
                parts[i] = resolved;
                changed = true;
            }
        }
        return changed ? String.join("/", parts) : uri;
    }

    private Map<String, String[]> rewriteParams(Map<String, String[]> original, String companyId) {
        if (original == null || original.isEmpty()) return original;
        Map<String, String[]> copy = new LinkedHashMap<>();
        boolean changed = false;
        for (Map.Entry<String, String[]> entry : original.entrySet()) {
            String[] values = entry.getValue();
            if (values == null) {
                copy.put(entry.getKey(), null);
                continue;
            }
            String[] next = new String[values.length];
            for (int i = 0; i < values.length; i++) {
                next[i] = displayIds.resolveField(entry.getKey(), companyId, values[i]);
                if (values[i] != null && !values[i].equals(next[i])) changed = true;
            }
            copy.put(entry.getKey(), next);
        }
        return changed ? copy : original;
    }

    private CurrentUser current() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CurrentUser user) return user;
        return null;
    }

    private boolean numeric(String value) {
        return value != null && !value.isBlank() && value.chars().allMatch(Character::isDigit);
    }

    private static final class RewrittenRequest extends HttpServletRequestWrapper {
        private final String uri;
        private final Map<String, String[]> params;

        private RewrittenRequest(HttpServletRequest request, String uri, Map<String, String[]> params) {
            super(request);
            this.uri = uri;
            this.params = params;
        }

        @Override
        public String getRequestURI() {
            return uri;
        }

        @Override
        public StringBuffer getRequestURL() {
            StringBuffer url = new StringBuffer();
            url.append(getScheme()).append("://").append(getServerName());
            int port = getServerPort();
            if (port > 0 && port != 80 && port != 443) url.append(':').append(port);
            url.append(uri);
            return url;
        }

        @Override
        public String getServletPath() {
            String context = getContextPath();
            if (context != null && !context.isEmpty() && uri.startsWith(context)) return uri.substring(context.length());
            return uri;
        }

        @Override
        public String getParameter(String name) {
            String[] values = params.get(name);
            return values == null || values.length == 0 ? null : values[0];
        }

        @Override
        public Map<String, String[]> getParameterMap() {
            return Collections.unmodifiableMap(params);
        }

        @Override
        public Enumeration<String> getParameterNames() {
            return Collections.enumeration(params.keySet());
        }

        @Override
        public String[] getParameterValues(String name) {
            return params.get(name);
        }

        @Override
        public String getQueryString() {
            if (params.isEmpty()) return super.getQueryString();
            List<String> pairs = new ArrayList<>();
            params.forEach((key, values) -> {
                if (values == null) return;
                for (String value : values) pairs.add(key + "=" + (value == null ? "" : value));
            });
            return String.join("&", pairs);
        }
    }
}
