package com.yogida.meditation.controller;

import com.yogida.meditation.advice.GlobalExceptionHandler;
import com.yogida.meditation.enums.MediaLanguage;
import com.yogida.meditation.service.SecureStreamService;
import com.yogida.meditation.service.UserMediaFacadeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Standalone MockMvc tests for the catalogue listing's {@code language} parameter.
 */
@ExtendWith(MockitoExtension.class)
class MediaControllerListTest {

    private MockMvc mockMvc;

    @Mock
    private SecureStreamService secureStreamService;

    @Mock
    private UserMediaFacadeService userMediaFacadeService;

    @InjectMocks
    private MediaController mediaController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(mediaController)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
    }

    /** App builds released before the parameter existed send none and must keep the Russian catalogue. */
    @Test
    void getAll_withoutLanguage_servesRussian() throws Exception {
        when(userMediaFacadeService.findAllActive(MediaLanguage.ru)).thenReturn(List.of());

        mockMvc.perform(get("/media")).andExpect(status().isOk());

        verify(userMediaFacadeService).findAllActive(MediaLanguage.ru);
    }

    @Test
    void getAll_withLanguage_passesItThrough() throws Exception {
        when(userMediaFacadeService.findAllActive(MediaLanguage.en)).thenReturn(List.of());

        mockMvc.perform(get("/media").param("language", "en")).andExpect(status().isOk());

        verify(userMediaFacadeService).findAllActive(MediaLanguage.en);
    }

    @Test
    void getAll_withUnsupportedLanguage_returns400() throws Exception {
        mockMvc.perform(get("/media").param("language", "kk"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.title").value("Invalid Parameter"));

        verifyNoInteractions(userMediaFacadeService);
    }
}
