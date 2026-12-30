package com.trailblaze.backend.service.resume;

import com.trailblaze.backend.config.ActivepiecesResumeParserProperties;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ActivepiecesResumeParserClientTest {

    private static final String WEBHOOK = "https://parser.example.test/hook";
    private static final String AUTH_VALUE = "test-only-secret";
    private static final String SIGNED_URL =
            "https://backend.example.test/api/public/resumes/id/file?token=opaque";

    @Test
    void postsSignedFileUrlAsJsonWithConfiguredAuthenticationHeader() {
        Fixture fixture = fixture();
        fixture.server().expect(requestTo(WEBHOOK))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Content-Type", "application/json"))
                .andExpect(header("X-Workflow-Key", AUTH_VALUE))
                .andExpect(content().json("{\"file\":\"" + SIGNED_URL + "\"}"))
                .andRespond(withSuccess("{\"candidate\":{\"name\":\"Test\"}}",
                        MediaType.APPLICATION_JSON));

        assertEquals(Map.of("candidate", Map.of("name", "Test")),
                fixture.client().parse(SIGNED_URL));
        fixture.server().verify();
    }

    @Test
    void reportsMissingConfigurationWithoutMakingARequest() {
        RestClient restClient = RestClient.builder().build();
        ActivepiecesResumeParserClient client = new ActivepiecesResumeParserClient(
                restClient,
                new ActivepiecesResumeParserProperties(null, null, null, 5, 120));

        ActivepiecesResumeParserException error = assertThrows(
                ActivepiecesResumeParserException.class, client::ensureConfigured);
        assertEquals(ActivepiecesResumeParserException.FailureType.NOT_CONFIGURED,
                error.failureType());
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, error.status());
    }

    @Test
    void rejectsEmptyStructuredResponse() {
        Fixture fixture = fixture();
        fixture.server().expect(requestTo(WEBHOOK))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        ActivepiecesResumeParserException error = assertThrows(
                ActivepiecesResumeParserException.class,
                () -> fixture.client().parse(SIGNED_URL));
        assertEquals(ActivepiecesResumeParserException.FailureType.INVALID_RESPONSE,
                error.failureType());
        fixture.server().verify();
    }

    @Test
    void mapsUpstreamHttpFailureToSanitizedParserFailure() {
        Fixture fixture = fixture();
        fixture.server().expect(requestTo(WEBHOOK))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE)
                        .body("private upstream response"));

        ActivepiecesResumeParserException error = assertThrows(
                ActivepiecesResumeParserException.class,
                () -> fixture.client().parse(SIGNED_URL));
        assertEquals(ActivepiecesResumeParserException.FailureType.UPSTREAM_HTTP,
                error.failureType());
        assertEquals(HttpStatus.BAD_GATEWAY, error.status());
        assertTrue(!error.getMessage().contains(AUTH_VALUE));
        assertTrue(!error.getMessage().contains(SIGNED_URL));
        fixture.server().verify();
    }

    @Test
    void mapsInvalidJsonToInvalidResponse() {
        Fixture fixture = fixture();
        fixture.server().expect(requestTo(WEBHOOK))
                .andRespond(withSuccess("{broken", MediaType.APPLICATION_JSON));

        ActivepiecesResumeParserException error = assertThrows(
                ActivepiecesResumeParserException.class,
                () -> fixture.client().parse(SIGNED_URL));
        assertEquals(ActivepiecesResumeParserException.FailureType.INVALID_RESPONSE,
                error.failureType());
        fixture.server().verify();
    }

    private Fixture fixture() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        RestClient restClient = builder.build();
        ActivepiecesResumeParserClient client = new ActivepiecesResumeParserClient(
                restClient,
                new ActivepiecesResumeParserProperties(
                        WEBHOOK, "X-Workflow-Key", AUTH_VALUE, 5, 120));
        return new Fixture(server, client);
    }

    private record Fixture(
            MockRestServiceServer server,
            ActivepiecesResumeParserClient client) {
    }
}
