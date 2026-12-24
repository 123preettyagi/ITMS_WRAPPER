package ITMS_WRAPPER.ITMS_WRAPPER.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class ApiKeyAuthFilter extends OncePerRequestFilter {

	@Value("${itms.wrapper.x.api-key}")
	private String configuredApiKey;

	private static final String API_KEY_HEADER = "X-API-KEY";

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {

		// Apply authentication only to Vahan API
		return !request.getServletPath().startsWith("/api/vahan/");
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String apiKey = request.getHeader(API_KEY_HEADER);

		if (apiKey == null || !MessageDigest.isEqual(configuredApiKey.getBytes(StandardCharsets.UTF_8),
				apiKey.getBytes(StandardCharsets.UTF_8))) {

			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");

			response.getWriter().write("{\"success\":false,\"message\":\"Invalid or missing API key\"}");

			return;
		}

		// API key is valid, continue request
		filterChain.doFilter(request, response);
	}
}
