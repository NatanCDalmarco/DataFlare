package com.dataflare.platform.error;

import com.dataflare.platform.observability.CorrelationIdContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

@Component
public class ApiErrorResponseWriter {

	private final ObjectMapper objectMapper;

	public ApiErrorResponseWriter(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	public void write(HttpServletResponse response, HttpStatus status, String code, String message) throws IOException {
		String correlationId = MDC.get(CorrelationIdContext.MDC_KEY);
		response.setStatus(status.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		if (correlationId != null) {
			response.setHeader(CorrelationIdContext.HEADER_NAME, correlationId);
		}
		objectMapper.writeValue(
			response.getOutputStream(),
			new ApiErrorResponse(Instant.now(), status.value(), status.getReasonPhrase(), code, message, List.of())
		);
	}

	public void write(HttpServletResponse response, HttpStatus status, String code, String message, List<String> details) throws IOException {
		String correlationId = MDC.get(CorrelationIdContext.MDC_KEY);
		response.setStatus(status.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		if (correlationId != null) {
			response.setHeader(CorrelationIdContext.HEADER_NAME, correlationId);
		}
		objectMapper.writeValue(
			response.getOutputStream(),
			new ApiErrorResponse(Instant.now(), status.value(), status.getReasonPhrase(), code, message, details)
		);
	}
}
