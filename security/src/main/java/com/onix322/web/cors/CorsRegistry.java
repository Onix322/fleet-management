package com.onix322.web.cors;

import java.util.LinkedHashMap;

public class CorsRegistry extends LinkedHashMap<String, Origin> {

    public CorsRegistry() {
    }

    public Origin allowMapping(String path) {
        Origin origin = new Origin(path);
        this.put(path, origin);
        return origin;
    }

    public Origin allowAllOrigins() {
        Origin origin = new Origin("*").allowAll();
        this.put("*", origin);
        return origin;
    }

    public Origin allowOrigin(Origin origin) {
        this.put(origin.getPath(), origin);
        return origin;
    }

    public Origin allowAllMethods(Origin origin) {
        return origin.allowAll();
    }

    public boolean isAllowed(Origin origin, String method) {
        return this.containsKey(origin.getPath()) && origin.isAllowed(method);
    }

    public boolean hasOrigin(Origin origin) {
        return this.containsKey(origin.getPath());
    }

    public Origin getOrigin(String path) {
        Origin exact = this.get(path);
        return exact != null ? exact : this.get("*");
    }
}
