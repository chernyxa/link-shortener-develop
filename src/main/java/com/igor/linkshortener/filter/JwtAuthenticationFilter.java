package com.igor.linkshortener.filter;
import com.igor.linkshortener.dto.JwtTokenParams;
import com.igor.linkshortener.util.Constant;
import com.igor.linkshortener.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String authHeader = req.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(authHeader)) {
            JwtTokenParams params = JwtUtil.decode(authHeader);
            List<GrantedAuthority> auths = params.getGroups().stream()
                    .map(name -> (GrantedAuthority) new SimpleGrantedAuthority(name))
                    .toList();
            var auth = new UsernamePasswordAuthenticationToken(
                    params.getLogin(), null, auths);
            SecurityContextHolder.getContext().setAuthentication(auth);
            MDC.put(Constant.MDC_LOGIN_KEY, params.getLogin());
        }

        chain.doFilter(req, res);
    }
}
