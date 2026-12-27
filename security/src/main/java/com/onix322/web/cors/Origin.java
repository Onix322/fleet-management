package com.onix322.web.cors;

import com.onix322.http.HttpMethod;
import lombok.Getter;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class Origin {
    private final Set<HttpMethod> methods;

    private final Set<String> allowedHeaders;
    private final Set<String> exposedHeaders;
    private final Map<String, String> responseHeaders;
    @Getter
    private final String path;

    public Origin(String path) {
        this.methods = new HashSet<>();
        this.path = path;
        this.allowedHeaders = new LinkedHashSet<>();
        this.exposedHeaders = new LinkedHashSet<>();
        this.responseHeaders = new LinkedHashMap<>();
    }

    public Origin allowAllMethods() {
        this.methods.add(HttpMethod.POST);
        this.methods.add(HttpMethod.PATCH);
        this.methods.add(HttpMethod.DELETE);
        this.methods.add(HttpMethod.PUT);
        this.methods.add(HttpMethod.GET);
        this.methods.add(HttpMethod.HEAD);
        this.methods.add(HttpMethod.OPTIONS);
        return this;
    }

    public Origin allowMethod(HttpMethod method) {
        methods.add(method);
        return this;
    }

    public boolean isAllowed(String method) {
        HttpMethod httpMethod = HttpMethod.from(method.toUpperCase(Locale.ROOT));
        return httpMethod != null && methods.contains(httpMethod);
    }

    public Origin allowHeader(String header) {
        allowedHeaders.add(header);
        return this;
    }

    public boolean isHeaderAllowed(String header) {
        return allowedHeaders.stream().anyMatch(h -> h.equalsIgnoreCase(header));
    }

    public Origin setHeader(String name, String value) {
        responseHeaders.put(name, value);
        return this;
    }

    public Map<String, String> getResponseHeaders() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(responseHeaders));
    }

    public Set<String> getAllowedHeaders() {
        return Set.copyOf(allowedHeaders);
    }

    public Origin exposeHeader(String header) {
        exposedHeaders.add(header);
        return this;
    }

    public Set<String> getExposedHeaders() {
        return Set.copyOf(exposedHeaders);
    }

    public Set<String> getMethods() {
        return methods.stream()
                .sorted()
                .map(HttpMethod::name)
                .collect(Collectors.toSet());
    }

    @Override
    public String toString() {
        return "Origin{" +
                "path='" + path + '\'' +
                ", methods=" + methods +
                ", allowedHeaders=" + allowedHeaders +
                ", exposedHeaders=" + exposedHeaders +
                ", responseHeaders=" + responseHeaders +
                '}';
    }
}
