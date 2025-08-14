package com.igor.linkshortener.exception;
public class ShortLinkNotFoundException extends  LinkShortenerException {
    public ShortLinkNotFoundException(String message) {
        super(message);
    }
}
