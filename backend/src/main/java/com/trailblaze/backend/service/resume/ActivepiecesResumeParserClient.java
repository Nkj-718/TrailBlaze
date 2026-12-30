package com.trailblaze.backend.service.resume;

import com.trailblaze.backend.config.ActivepiecesResumeParserProperties;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.Map;

@Service
public class ActivepiecesResumeParserClient {

    private static final ParameterizedTypeReference<Map<String, Object>> RESPONSE_TYPE =
            new ParameterizedTypeReference<>() {};

    private final RestClient restClient;
    private final ActivepiecesResumeParserProperties properties;

    public ActivepiecesResumeParserClient(
            RestClient activepiecesResumeParserRestClient,
            ActivepiecesResumeParserProperties properties) {
        this.restClient = activepiecesResumeParserRestClient;
        this.properties = properties;
    }

    public void ensureConfigured() {
        if (!properties.enabled()) {
            throw new ActivepiecesResumeParserException(
                    ActivepiecesResumeParserException.FailureType.NOT_CONFIGURED,
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Resume parser integration is not configured");
        }
    }

    public Map<String, Object> parse(String signedPdfUrl) {
        ensureConfigured();

        try {
            Map<String, Object> response = restClient.post()
                    .uri(properties.webhookUrl())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(properties.authHeaderName(), properties.authHeaderValue())
                    .body(Map.of("file", signedPdfUrl))
                    .retrieve()
                    .body(RESPONSE_TYPE);

            if (response == null || response.isEmpty()) {
                throw invalidResponse("Activepieces returned an empty JSON object");
            }
            return response;
        } catch (ActivepiecesResumeParserException exception) {
            throw exception;
        } catch (RestClientResponseException exception) {
            throw new ActivepiecesResumeParserException(
                    ActivepiecesResumeParserException.FailureType.UPSTREAM_HTTP,
                    HttpStatus.BAD_GATEWAY,
                    "Activepieces returned HTTP status " + exception.getStatusCode().value(),
                    exception);
        } catch (ResourceAccessException exception) {
            if (hasCause(exception, SocketTimeoutException.class)
                    || hasCause(exception, HttpTimeoutException.class)) {
                throw new ActivepiecesResumeParserException(
                        ActivepiecesResumeParserException.FailureType.TIMEOUT,
                        HttpStatus.GATEWAY_TIMEOUT,
                        "Activepieces parser request timed out",
                        exception);
            }
            throw new ActivepiecesResumeParserException(
                    ActivepiecesResumeParserException.FailureType.CONNECTION,
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Activepieces parser could not be reached",
                    exception);
        } catch (RestClientException exception) {
            throw new ActivepiecesResumeParserException(
                    ActivepiecesResumeParserException.FailureType.INVALID_RESPONSE,
                    HttpStatus.BAD_GATEWAY,
                    "Activepieces returned an invalid parser response",
                    exception);
        }
    }

    private ActivepiecesResumeParserException invalidResponse(String message) {
        return new ActivepiecesResumeParserException(
                ActivepiecesResumeParserException.FailureType.INVALID_RESPONSE,
                HttpStatus.BAD_GATEWAY,
                message);
    }

    private boolean hasCause(Throwable exception, Class<? extends Throwable> type) {
        Throwable current = exception;
        while (current != null) {
            if (type.isInstance(current)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
