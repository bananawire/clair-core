package com.claircore.experimentation.interfaces.rest.controllers;

import com.claircore.experimentation.application.commandservices.ExperimentAssignmentCommandService;
import com.claircore.experimentation.domain.model.aggregates.ExperimentAssignment;
import com.claircore.experimentation.domain.model.commands.AssignExperimentVariantCommand;
import com.claircore.experimentation.domain.model.valueobjects.ExperimentKey;
import com.claircore.experimentation.domain.model.valueobjects.Variant;
import com.claircore.shared.interfaces.rest.GlobalExceptionHandler;
import com.claircore.shared.interfaces.rest.security.CurrentUserIdArgumentResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = ExperimentController.class,
        excludeAutoConfiguration = {SecurityAutoConfiguration.class, UserDetailsServiceAutoConfiguration.class}
)
@Import(GlobalExceptionHandler.class)
class ExperimentControllerTest {

    private static final UUID USER_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440088");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExperimentAssignmentCommandService assignmentCommandService;
    @MockitoBean
    private com.claircore.iam.application.queryservices.TokenQueryService tokenQueryService;
    @MockitoBean
    private com.claircore.iam.infrastructure.tokens.jwt.JwtAuthenticationFilter jwtAuthenticationFilter;
    @MockitoBean
    private com.claircore.iam.infrastructure.config.JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @BeforeEach
    void setUpSecurity() throws Exception {
        org.mockito.Mockito.doAnswer(invocation -> {
            jakarta.servlet.ServletRequest request = invocation.getArgument(0);
            jakarta.servlet.ServletResponse response = invocation.getArgument(1);
            jakarta.servlet.FilterChain chain = invocation.getArgument(2);
            chain.doFilter(request, response);
            return null;
        }).when(jwtAuthenticationFilter).doFilter(any(), any(), any());
    }

    @Test
    void returnsTheVariantOfTheCurrentAccount() throws Exception {
        Instant assignedAt = Instant.parse("2026-11-20T10:00:00Z");
        when(assignmentCommandService.handle(new AssignExperimentVariantCommand(USER_ID, ExperimentKey.EXP_01)))
                .thenReturn(ExperimentAssignment.reconstitute(UUID.randomUUID(), USER_ID, ExperimentKey.EXP_01,
                        Variant.B, false, assignedAt, assignedAt));

        mockMvc.perform(get("/api/v1/experiments/{experimentId}/assignment", "exp-01")
                        .requestAttr(CurrentUserIdArgumentResolver.USER_ID_ATTRIBUTE, USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.experimentId").value("EXP-01"))
                .andExpect(jsonPath("$.variant").value("B"))
                .andExpect(jsonPath("$.excluded").value(false))
                .andExpect(jsonPath("$.assignedAt").value("2026-11-20T10:00:00Z"));
    }

    @Test
    void answersNotFoundForAnUnknownExperiment() throws Exception {
        mockMvc.perform(get("/api/v1/experiments/{experimentId}/assignment", "EXP-42")
                        .requestAttr(CurrentUserIdArgumentResolver.USER_ID_ATTRIBUTE, USER_ID))
                .andExpect(status().isNotFound());
        verifyNoInteractions(assignmentCommandService);
    }
}
