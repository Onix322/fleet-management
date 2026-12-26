package com.onix322.web.cors;

import com.onix322.http.HttpMethod;
import lombok.Getter;

import java.util.*;

public class Origin {
    private final Set<HttpMethod> methods;

    private final Map<String, String> headers;
    @Getter
    private final String path;

    public Origin(String path) {
        this.methods = new HashSet<>();
        this.path = path;
        this.headers = new LinkedHashMap<>();
    }

    public Origin allowAll() {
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

    public Map<String, String> getHeaders() {
        return Map.copyOf(headers);
    }

    @Override
    public String toString() {
        return "Origin{" +
                "path='" + path + '\'' +
                ", methods=" + methods +
                ", headers=" + headers +
                '}';
    }
}
