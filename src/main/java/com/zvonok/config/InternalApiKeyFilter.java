package com.zvonok.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class InternalApiKeyFilter extends OncePerRequestFilter {

	private static final String INTERNAL_HEADER = "X-Internal-Api-Key";

	@Value("${internal.api-key}")
	private String internalApiKey;

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return !request.getRequestURI().startsWith("/internal/");
	}

	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain
	) throws ServletException, IOException {
		String providedKey = request.getHeader(INTERNAL_HEADER);

		if (!Objects.equals(internalApiKey, providedKey)) {
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			response.setCharacterEncoding(StandardCharsets.UTF_8.name());
			response.setContentType("application/json");

			response.getWriter().write("""
					{
					  "status": "UNAUTHORIZED",
					  "message": "Invalid internal API key"
					}
					""");
			return;
		}

		filterChain.doFilter(request, response);
	}
}
