package org.vvs.vroom.frontoffice.service;

import java.util.Map;

@SuppressWarnings("unused")
public interface ApiService {

    <T> T get(String url, Class<T> responseType, Map<String, String> headers);

    <T> T post(String url, Object body, Class<T> responseType, Map<String, String> headers);

    <T> T put(String url, Object body, Class<T> responseType, Map<String, String> headers);

    <T> T delete(String url, Class<T> responseType, Map<String, String> headers);
}

