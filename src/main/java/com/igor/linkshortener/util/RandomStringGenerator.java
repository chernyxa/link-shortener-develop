package com.igor.linkshortener.util;

import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.stereotype.Component;

@Component
public class RandomStringGenerator {

    public String generate(int length) {
        return RandomStringUtils.randomAlphanumeric(length);
    }
}
