package com.trafficguard.backend.filter;

import com.trafficguard.backend.model.TrafficLogEvent;
import com.trafficguard.backend.producer.TrafficLogProducer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class TrafficMonitorFilter extends OncePerRequestFilter {

    private final TrafficLogProducer producer;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

        String correlationId = UUID.randomUUID().toString();
        long startTime = System.currentTimeMillis();

        try {
            filterChain.doFilter(wrappedRequest, wrappedResponse);
        } finally {
            try {
                long duration = System.currentTimeMillis() - startTime;

                String reqBody = getStringValue(wrappedRequest.getContentAsByteArray());
                String resBody = getStringValue(wrappedResponse.getContentAsByteArray());

                TrafficLogEvent event = new TrafficLogEvent(
                        correlationId,
                        request.getMethod(),
                        request.getRequestURI(),
                        request.getRemoteAddr(),
                        wrappedResponse.getStatus(),
                        duration,
                        Collections.list(request.getHeaderNames()).stream()
                                .collect(Collectors.toMap(
                                        Function.identity(),
                                        h -> request.getHeader(h) != null ? request.getHeader(h) : ""
                                )),
                        reqBody,
                        resBody,
                        LocalDateTime.now()
                );

                producer.sendLog(event);

            } catch (Exception e) {
                log.error("Traffic Loglama hatası: {}", e.getMessage());
            }

            wrappedResponse.copyBodyToResponse();
        }
    }

    private String getStringValue(byte[] content) {
        if (content == null || content.length == 0) {
            return "";
        }
        return new String(content, StandardCharsets.UTF_8);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/actuator") ||
                path.startsWith("/swagger-ui") ||
                path.startsWith("/v3/api-docs");
    }
}