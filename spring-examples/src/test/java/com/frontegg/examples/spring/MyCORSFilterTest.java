package com.frontegg.examples.spring;

import org.junit.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class MyCORSFilterTest
{
	private static final String ALLOWED_ORIGIN = "https://app.example.com";
	private static final String UNLISTED_ORIGIN = "https://other.example.net";

	private final MyCORSFilter filter = new MyCORSFilter(new String[] {ALLOWED_ORIGIN, " http://localhost:3000 "});

	@Test
	public void allowedOriginReceivesCredentialedCorsHeaders() throws Exception
	{
		MockHttpServletResponse response = filterRequestFrom(filter, ALLOWED_ORIGIN);

		assertThat(response.getHeader("Access-Control-Allow-Origin")).isEqualTo(ALLOWED_ORIGIN);
		assertThat(response.getHeader("Access-Control-Allow-Credentials")).isEqualTo("true");
		assertThat(response.getHeader("Vary")).isEqualTo("Origin");
	}

	@Test
	public void unlistedOriginReceivesNoCorsHeadersAndRequestContinues() throws Exception
	{
		MockHttpServletRequest request = requestFrom(UNLISTED_ORIGIN);
		MockHttpServletResponse response = new MockHttpServletResponse();
		MockFilterChain chain = new MockFilterChain();

		filter.doFilter(request, response, chain);

		assertThat(response.getHeader("Access-Control-Allow-Origin")).isNull();
		assertThat(response.getHeader("Access-Control-Allow-Credentials")).isNull();
		assertThat(response.getHeader("Vary")).isEqualTo("Origin");
		assertThat(chain.getRequest()).isSameAs(request);
	}

	@Test
	public void requestWithoutOriginReceivesNoCorsHeaders() throws Exception
	{
		MockHttpServletResponse response = filterRequestFrom(filter, null);

		assertThat(response.getHeader("Access-Control-Allow-Origin")).isNull();
		assertThat(response.getHeader("Access-Control-Allow-Credentials")).isNull();
	}

	@Test
	public void configuredOriginMatchesRegardlessOfCaseAndTrailingSlash() throws Exception
	{
		MyCORSFilter filterWithLooseConfig = new MyCORSFilter(new String[] {"HTTPS://App.Example.com/"});

		MockHttpServletResponse response = filterRequestFrom(filterWithLooseConfig, ALLOWED_ORIGIN);

		assertThat(response.getHeader("Access-Control-Allow-Origin")).isEqualTo(ALLOWED_ORIGIN);
	}

	@Test
	public void emptyConfigurationAllowsNoOrigin() throws Exception
	{
		MyCORSFilter filterWithoutOrigins = new MyCORSFilter(new String[] {""});

		MockHttpServletResponse response = filterRequestFrom(filterWithoutOrigins, ALLOWED_ORIGIN);

		assertThat(response.getHeader("Access-Control-Allow-Origin")).isNull();
	}

	@Test
	public void wildcardOriginIsRejectedAtStartup()
	{
		assertThatThrownBy(() -> new MyCORSFilter(new String[] {ALLOWED_ORIGIN, "*"}))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	public void nullOriginIsRejectedAtStartup()
	{
		assertThatThrownBy(() -> new MyCORSFilter(new String[] {"null"}))
				.isInstanceOf(IllegalArgumentException.class);
	}

	private static MockHttpServletRequest requestFrom(String origin)
	{
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/events/some-event");
		if (origin != null)
		{
			request.addHeader("Origin", origin);
		}
		return request;
	}

	private static MockHttpServletResponse filterRequestFrom(MyCORSFilter corsFilter, String origin) throws Exception
	{
		MockHttpServletResponse response = new MockHttpServletResponse();
		corsFilter.doFilter(requestFrom(origin), response, new MockFilterChain());
		return response;
	}
}
