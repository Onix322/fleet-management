package com.onix322.web.cors;

import java.util.LinkedHashMap;
import java.util.Optional;

public class CorsRegistry extends LinkedHashMap<String, Origin> {

    public CorsRegistry() {
    }

    public Origin allowMapping(String path) {
        Origin origin = new Origin(path);
        this.put(path, origin);
        return origin;
    }

    public Origin allowAllOrigins() {
        Origin origin = new Origin("*").allowAllMethods();
        this.put("*", origin);
        return origin;
    }

    public Origin allowOrigin(Origin origin) {
        this.put(origin.getPath(), origin);
        return origin;
    }

    public Origin allowAllMethods(Origin origin) {
        return origin.allowAllMethods();
    }

    public boolean isAllowed(Origin origin, String method) {
        return this.containsKey(origin.getPath()) && origin.isAllowed(method);
    }

    public Optional<Origin> getOrigin(String path) {
        if (path == null || "null".equals(path)) {
            return Optional.empty();
        }
        return Optional.ofNullable(this.get(path))
                .or(() -> Optional.ofNullable(this.get("*")));
    }
}
