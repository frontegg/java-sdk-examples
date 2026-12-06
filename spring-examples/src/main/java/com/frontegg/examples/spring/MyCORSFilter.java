package com.frontegg.examples.spring;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class MyCORSFilter implements Filter
{
	private final Set<String> allowedOrigins;

	public MyCORSFilter(@Value("${cors.allowed-origins:}") String[] configuredOrigins)
	{
		this.allowedOrigins = Arrays.stream(configuredOrigins)
				.map(MyCORSFilter::normalizeOrigin)
				.filter(origin -> !origin.isEmpty())
				.collect(Collectors.toSet());

		if (allowedOrigins.contains("*") || allowedOrigins.contains("null"))
		{
			throw new IllegalArgumentException("cors.allowed-origins must list explicit origins; '*' and 'null' are not allowed");
		}
	}

	@Override
	public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
	throws IOException, ServletException
	{

		HttpServletRequest request = (HttpServletRequest) req;
		HttpServletResponse response = (HttpServletResponse) res;

		response.addHeader("Vary", "Origin");

		String requestOrigin = request.getHeader("Origin");
		if (requestOrigin != null && allowedOrigins.contains(normalizeOrigin(requestOrigin)))
		{
			response.setHeader("Access-Control-Allow-Origin", requestOrigin);
			response.setHeader("Access-Control-Allow-Credentials", "true");
			response.setHeader("Access-Control-Allow-Methods", "POST, GET, PUT, PATCH, OPTIONS, DELETE");
			response.setHeader("Access-Control-Max-Age", "3600");
			response.setHeader("Access-Control-Allow-Headers", "Content-Type, Accept, x-frontegg-source, Authorization");
		}

		chain.doFilter(req, res);
	}

	@Override
	public void init(FilterConfig filterConfig)
	{
	}

	@Override
	public void destroy()
	{
	}

	private static String normalizeOrigin(String origin)
	{
		String normalizedOrigin = origin.trim().toLowerCase(Locale.ROOT);
		if (normalizedOrigin.endsWith("/"))
		{
			normalizedOrigin = normalizedOrigin.substring(0, normalizedOrigin.length() - 1);
		}
		return normalizedOrigin;
	}
}
