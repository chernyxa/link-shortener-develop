package com.igor.linkshortener.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.igor.linkshortener.dto.JwtTokenParams;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Optional;
import java.util.Set;

import static com.igor.linkshortener.util.Constant.UNDEFINED;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class JwtUtil {

    public static final JwtTokenParams exceptionTokenParams = JwtTokenParams.builder()
            .login(UNDEFINED)
            .groups(Set.of())
            .build();

    public static JwtTokenParams decode(String token) {
        try {
            String clearedToken = token.replace("Bearer ", "");

            DecodedJWT decodedJWT = JWT.decode(clearedToken);

            String login = Optional.ofNullable(decodedJWT.getClaim("login"))
                    .map(Claim::asString)
                    .orElse(UNDEFINED);

            Set<String> groups = Optional.ofNullable(decodedJWT.getClaim("groups"))
                    .map(Claim::asString)
                    .map(it -> Set.of(it.split(",")))
                    .orElse(Set.of());

            return JwtTokenParams.builder()
                    .login(login)
                    .groups(groups)
                    .build();
        } catch (Exception e) {
            return exceptionTokenParams;
        }
    }
}
