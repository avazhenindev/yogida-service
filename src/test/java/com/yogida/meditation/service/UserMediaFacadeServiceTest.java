package com.yogida.meditation.service;

import com.yogida.meditation.assembler.MediaUserAssembler;
import com.yogida.meditation.entity.AppUserEntity;
import com.yogida.meditation.entity.MediaEntity;
import com.yogida.meditation.enums.MediaLanguage;
import com.yogida.meditation.enums.MediaStatus;
import com.yogida.meditation.repository.MediaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserMediaFacadeServiceTest {

    @Mock
    private MediaRepository mediaRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private MediaUserAssembler mediaUserAssembler;

    @InjectMocks
    private UserMediaFacadeService userMediaFacadeService;

    @Test
    void findAllActive_queriesActiveMediaInTheRequestedLanguage() {
        AppUserEntity user = new AppUserEntity();
        List<MediaEntity> english = List.of(new MediaEntity());
        when(currentUserService.getCurrentUserOrThrow()).thenReturn(user);
        when(mediaRepository.findAllByStatusAndLanguageOrderByIdAsc(MediaStatus.ACTIVE, MediaLanguage.en))
            .thenReturn(english);

        userMediaFacadeService.findAllActive(MediaLanguage.en);

        verify(mediaUserAssembler).toDtoListForUser(english, user);
    }
}
