package com.example.bookstore.support;

public final class PageHelper {

    private PageHelper() {
    }

    public static int clampPage(Integer page) {
        return page == null || page < 1 ? 1 : page;
    }

    public static int clampSize(Integer size) {
        if (size == null || size < 1) {
            return 20;
        }
        return Math.min(size, 100);
    }

    public static int offset(int page, int size) {
        return (page - 1) * size;
    }
}