package com.olga.topurls;

/* Ключ — метод и путь, например GET /api/users/5, — и сколько раз он встретился в логе */
public record UrlCount(String url, long count) {
}
