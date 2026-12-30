package com.trailblaze.backend.service.resume;

import com.trailblaze.backend.dto.resume.ResumeParseResponse;
import com.trailblaze.backend.dto.resume.ResumeParserAccessResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class ResumeParsingService {

    private static final Logger logger =
            LoggerFactory.getLogger(ResumeParsingService.class);

    private final UserResumeService userResumeService;
    private final ActivepiecesResumeParserClient parserClient;

    public ResumeParsingService(
            UserResumeService userResumeService,
            ActivepiecesResumeParserClient parserClient) {
        this.userResumeService = userResumeService;
        this.parserClient = parserClient;
    }

    public ResumeParseResponse parse(UUID userId, UUID resumeId) {
        userResumeService.validateParserResume(userId, resumeId);
        try {
            parserClient.ensureConfigured();
        } catch (ActivepiecesResumeParserException exception) {
            throw new ResponseStatusException(
                    exception.status(), "Resume parser integration is unavailable");
        }

        Optional<ResumeParseResponse> alreadyParsed =
                userResumeService.claimParsing(userId, resumeId);
        if (alreadyParsed.isPresent()) {
            return alreadyParsed.get();
        }

        try {
            ResumeParserAccessResponse access =
                    userResumeService.createParserAccess(userId, resumeId);
            Map<String, Object> parsedData = parserClient.parse(access.url());
            return userResumeService.completeParsing(resumeId, parsedData);
        } catch (ActivepiecesResumeParserException exception) {
            markFailed(resumeId, exception.failureType().name());
            throw new ResponseStatusException(
                    exception.status(), "Resume parsing failed");
        } catch (ResponseStatusException exception) {
            markFailed(resumeId, "ResumeStateOrStorageFailure");
            throw new ResponseStatusException(
                    exception.getStatusCode(), "Resume parsing could not be completed");
        } catch (RuntimeException exception) {
            markFailed(resumeId, exception.getClass().getSimpleName());
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Resume parsing failed");
        }
    }

    private void markFailed(UUID resumeId, String failureType) {
        try {
            userResumeService.markParsingFailed(resumeId);
            logger.warn(
                    "Resume parsing failed for resumeId={} failureType={}",
                    resumeId,
                    failureType);
        } catch (RuntimeException stateException) {
            logger.error(
                    "Could not persist failed parser state for resumeId={} failureType={}",
                    resumeId,
                    stateException.getClass().getSimpleName());
        }
    }
}
