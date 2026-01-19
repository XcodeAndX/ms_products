package com.test.technical.ms_products.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.test.technical.ms_products.api.dto.JsonApiError;
import com.test.technical.ms_products.api.dto.JsonApiErrorResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class ApiKeyFilter extends OncePerRequestFilter {

    private final String headerName;
    private final String expectedApiKey;
    private final ObjectMapper objectMapper;

    public ApiKeyFilter(
            @Value("${security.api-key.header}") String headerName,
            @Value("${security.api-key.value}") String expectedApiKey,
            ObjectMapper objectMapper
    ) {
        this.headerName = headerName;
        this.expectedApiKey = expectedApiKey;
        this.objectMapper = objectMapper;
    }



    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/actuator")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger-ui");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String provided = request.getHeader(headerName);

        if (provided == null || provided.isBlank() || !provided.equals(expectedApiKey)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);

            JsonApiError error = new JsonApiError("401", "Unauthorized", "Missing or invalid API key");
            JsonApiErrorResponse body = new JsonApiErrorResponse(List.of(error));

            response.getWriter().write(objectMapper.writeValueAsString(body));
            return;
        }

        //authenticate the request
        var auth = new UsernamePasswordAuthenticationToken(
                "service-client",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_SERVICE"))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        filterChain.doFilter(request, response);
    }
}
