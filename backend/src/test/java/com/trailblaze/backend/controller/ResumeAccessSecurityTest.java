package com.trailblaze.backend.controller;

import com.trailblaze.backend.config.SecurityConfig;
import com.trailblaze.backend.entity.UserResume;
import com.trailblaze.backend.repository.UserRepository;
import com.trailblaze.backend.service.JwtService;
import com.trailblaze.backend.service.resume.UserResumeService;
import com.trailblaze.backend.service.resume.ResumeParsingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Path;
import java.nio.file.Files;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.mockito.Mockito.when;

@WebMvcTest(controllers = {ResumeController.class, PublicResumeController.class})
@Import(SecurityConfig.class)
class ResumeAccessSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserResumeService userResumeService;

    @MockitoBean
    private ResumeParsingService resumeParsingService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @TempDir
    private Path tempDirectory;

    @Test
    void unauthenticatedRequestToExistingResumeDownloadRemainsDenied()
            throws Exception {
        mockMvc.perform(get("/api/users/me/resumes/{resumeId}/file", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void parserAccessIssuanceRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/users/me/resumes/{resumeId}/parser-access",
                        UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void parserInvocationRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/users/me/resumes/{resumeId}/parse",
                        UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void signedPublicRouteIsTheOnlyResumeFileRoutePermittedWithoutJwt()
            throws Exception {
        UUID resumeId = UUID.randomUUID();
        Path pdfPath = tempDirectory.resolve("resume.pdf");
        byte[] pdf = "%PDF-1.7 test".getBytes();
        Files.write(pdfPath, pdf);
        UserResume resume = new UserResume();
        resume.setOriginalFilename("resume.pdf");
        resume.setFileSizeBytes(pdf.length);
        when(userResumeService.getParserResumeFile(resumeId, "test-token"))
                .thenReturn(new UserResumeService.StoredResumeFile(resume, pdfPath));

        mockMvc.perform(get("/api/public/resumes/{resumeId}/file", resumeId)
                        .queryParam("token", "test-token")
                        .accept(MediaType.APPLICATION_PDF))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(content().bytes(pdf));
    }

    @Test
    void otherPublicResumePathsAreNotPermittedWithoutJwt() throws Exception {
        mockMvc.perform(get("/api/public/resumes/{resumeId}/metadata", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }
}
