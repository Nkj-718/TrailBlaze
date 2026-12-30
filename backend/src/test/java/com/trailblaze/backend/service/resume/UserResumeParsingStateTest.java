package com.trailblaze.backend.service.resume;

import com.trailblaze.backend.entity.UserResume;
import com.trailblaze.backend.repository.UserRepository;
import com.trailblaze.backend.repository.UserResumeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserResumeParsingStateTest {

    private final UserResumeRepository repository = mock(UserResumeRepository.class);
    private final UserResumeService service = new UserResumeService(
            repository,
            mock(UserRepository.class),
            mock(ResumeStorageService.class),
            mock(SignedResumeUrlService.class));
    private final UUID resumeId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();

    @Test
    void completeParsingPersistsEntireResponseAndOnlyExplicitExtractedText() {
        UserResume resume = resume("PROCESSING", "PDF");
        when(repository.findByResumeIdForUpdate(resumeId)).thenReturn(Optional.of(resume));
        when(repository.saveAndFlush(resume)).thenReturn(resume);
        Map<String, Object> data = Map.of(
                "candidate", Map.of("name", "Example"),
                "extracted_text", "Explicit text");

        var result = service.completeParsing(resumeId, data);

        assertEquals("PARSED", resume.getStatus());
        assertEquals(data, resume.getParsedData());
        assertEquals("Explicit text", resume.getExtractedText());
        assertEquals("PARSED", result.status());
        assertEquals(data, result.parsedData());
        verify(repository).saveAndFlush(resume);
    }

    @Test
    void doesNotInferExtractedTextFromUnrelatedParserFields() {
        UserResume resume = resume("PROCESSING", "PDF");
        resume.setExtractedText("older content");
        when(repository.findByResumeIdForUpdate(resumeId)).thenReturn(Optional.of(resume));
        when(repository.saveAndFlush(resume)).thenReturn(resume);

        service.completeParsing(resumeId, Map.of("text", "not the documented field"));

        assertNull(resume.getExtractedText());
    }

    @Test
    void rejectsNonPdfResumeAndResumeOwnedByAnotherUser() {
        when(repository.findByResumeIdAndUserUserId(resumeId, userId))
                .thenReturn(Optional.of(resume("UPLOADED", "DOCX")));
        ResponseStatusException wrongFormat = assertThrows(
                ResponseStatusException.class,
                () -> service.validateParserResume(userId, resumeId));
        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, wrongFormat.getStatusCode());

        when(repository.findByResumeIdAndUserUserId(resumeId, userId))
                .thenReturn(Optional.empty());
        ResponseStatusException notOwned = assertThrows(
                ResponseStatusException.class,
                () -> service.validateParserResume(userId, resumeId));
        assertEquals(HttpStatus.NOT_FOUND, notOwned.getStatusCode());
    }

    @Test
    void atomicClaimRejectsAnAlreadyProcessingResume() {
        UserResume resume = resume("PROCESSING", "PDF");
        when(repository.findByResumeIdAndUserUserId(resumeId, userId))
                .thenReturn(Optional.of(resume));
        when(repository.claimForParsing(resumeId, userId)).thenReturn(0);

        ResponseStatusException conflict = assertThrows(
                ResponseStatusException.class,
                () -> service.claimParsing(userId, resumeId));
        assertEquals(HttpStatus.CONFLICT, conflict.getStatusCode());
        verify(repository).claimForParsing(resumeId, userId);
    }

    @Test
    void successfulExistingResultIsNotClaimedAgain() {
        UserResume resume = resume("PARSED", "PDF");
        when(repository.findByResumeIdAndUserUserId(resumeId, userId))
                .thenReturn(Optional.of(resume));

        var result = service.claimParsing(userId, resumeId);

        assertEquals("PARSED", result.orElseThrow().status());
        verify(repository, never()).claimForParsing(resumeId, userId);
    }

    private UserResume resume(String status, String fileType) {
        UserResume resume = new UserResume();
        resume.setStatus(status);
        resume.setFileType(fileType);
        resume.setTitle("Resume");
        resume.setOriginalFilename("resume." + fileType.toLowerCase());
        return resume;
    }
}
