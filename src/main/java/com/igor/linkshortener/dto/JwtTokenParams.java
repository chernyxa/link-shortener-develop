package com.igor.linkshortener.dto;
import lombok.Builder;
import lombok.Getter;

import java.util.Set;

@Getter
@Builder
public class JwtTokenParams {

    private String login;
    private Set<String> groups;
}