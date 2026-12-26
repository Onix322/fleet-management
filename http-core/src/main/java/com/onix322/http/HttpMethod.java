package com.onix322.http;

public enum HttpMethod {
    GET, HEAD, POST, PUT, PATCH, DELETE, CONNECT, OPTIONS;

    public static HttpMethod from(String value) {
        if (value == null) {
            return null;
        }
        try {
            return valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
