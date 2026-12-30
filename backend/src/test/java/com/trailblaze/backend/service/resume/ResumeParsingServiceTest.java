package com.trailblaze.backend.service.resume;

import com.trailblaze.backend.dto.resume.ResumeParseResponse;
import com.trailblaze.backend.dto.resume.ResumeParserAccessResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ResumeParsingServiceTest {

    private final UserResumeService resumes = mock(UserResumeService.class);
    private final ActivepiecesResumeParserClient parser =
            mock(ActivepiecesResumeParserClient.class);
    private final ResumeParsingService service = new ResumeParsingService(resumes, parser);
    private final UUID userId = UUID.randomUUID();
    private final UUID resumeId = UUID.randomUUID();

    @BeforeEach
    void resetMocks() {
        org.mockito.Mockito.reset(resumes, parser);
    }

    @Test
    void completesParsingAndPersistsFullStructuredResponseAfterProcessingClaim() {
        String signedUrl = "https://backend.example.test/signed";
        Map<String, Object> parsedData = Map.of(
                "candidate", Map.of("name", "Example"),
                "extracted_text", "Document text");
        ResumeParseResponse result = new ResumeParseResponse(
                resumeId, "PARSED", Instant.parse("2026-01-01T00:00:00Z"), parsedData);
        when(resumes.claimParsing(userId, resumeId)).thenReturn(Optional.empty());
        when(resumes.createParserAccess(userId, resumeId))
                .thenReturn(new ResumeParserAccessResponse(signedUrl, Instant.now().plusSeconds(30)));
        when(parser.parse(signedUrl)).thenReturn(parsedData);
        when(resumes.completeParsing(resumeId, parsedData)).thenReturn(result);

        assertEquals(result, service.parse(userId, resumeId));

        var order = inOrder(resumes, parser);
        order.verify(resumes).validateParserResume(userId, resumeId);
        order.verify(parser).ensureConfigured();
        order.verify(resumes).claimParsing(userId, resumeId);
        order.verify(resumes).createParserAccess(userId, resumeId);
        order.verify(parser).parse(signedUrl);
        order.verify(resumes).completeParsing(resumeId, parsedData);
        verify(resumes, never()).markParsingFailed(resumeId);
    }

    @Test
    void parserFailureMarksResumeFailedAndReturnsSanitizedError() {
        when(resumes.claimParsing(userId, resumeId)).thenReturn(Optional.empty());
        when(resumes.createParserAccess(userId, resumeId))
                .thenReturn(new ResumeParserAccessResponse(
                        "https://backend.example.test/signed", Instant.now().plusSeconds(30)));
        when(parser.parse(org.mockito.ArgumentMatchers.anyString()))
                .thenThrow(new ActivepiecesResumeParserException(
                        ActivepiecesResumeParserException.FailureType.TIMEOUT,
                        HttpStatus.GATEWAY_TIMEOUT,
                        "timeout"));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class, () -> service.parse(userId, resumeId));
        assertEquals(HttpStatus.GATEWAY_TIMEOUT, error.getStatusCode());
        assertEquals("Resume parsing failed", error.getReason());
        verify(resumes).markParsingFailed(resumeId);
        verify(resumes, never()).completeParsing(
                org.mockito.ArgumentMatchers.eq(resumeId),
                org.mockito.ArgumentMatchers.anyMap());
    }

    @Test
    void doesNotClaimOrInvokeWorkflowWhenParserIsNotConfigured() {
        org.mockito.Mockito.doThrow(new ActivepiecesResumeParserException(
                        ActivepiecesResumeParserException.FailureType.NOT_CONFIGURED,
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "not configured"))
                .when(parser).ensureConfigured();

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class, () -> service.parse(userId, resumeId));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, error.getStatusCode());
        verify(resumes, never()).claimParsing(userId, resumeId);
        verify(parser, never()).parse(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void rejectsAnotherUsersResumeBeforeConfigurationOrExternalCall() {
        org.mockito.Mockito.doThrow(
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume not found"))
                .when(resumes).validateParserResume(userId, resumeId);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class, () -> service.parse(userId, resumeId));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(parser, never()).ensureConfigured();
        verify(parser, never()).parse(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void rejectsNonPdfBeforeClaimingTheResume() {
        org.mockito.Mockito.doThrow(new ResponseStatusException(
                        HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Only PDF resumes are supported"))
                .when(resumes).validateParserResume(userId, resumeId);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class, () -> service.parse(userId, resumeId));
        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, error.getStatusCode());
        verify(resumes, never()).claimParsing(userId, resumeId);
    }

    @Test
    void returnsPreviouslyParsedResumeWithoutReprocessing() {
        ResumeParseResponse result = new ResumeParseResponse(
                resumeId, "PARSED", Instant.now(), Map.of("name", "Example"));
        when(resumes.claimParsing(userId, resumeId)).thenReturn(Optional.of(result));

        assertEquals(result, service.parse(userId, resumeId));
        verify(resumes, never()).createParserAccess(userId, resumeId);
        verify(parser, never()).parse(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void refusesDuplicateConcurrentParseWhenAtomicClaimIsAlreadyTaken() {
        when(resumes.claimParsing(userId, resumeId))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "already processing"));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class, () -> service.parse(userId, resumeId));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(resumes, never()).createParserAccess(userId, resumeId);
        verify(parser, never()).parse(org.mockito.ArgumentMatchers.anyString());
    }
}
