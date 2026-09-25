package com.yogida.meditation.service;

import com.yogida.meditation.dto.MediaUpdateRequest;
import com.yogida.meditation.entity.MediaEntity;
import com.yogida.meditation.entity.S3ObjectEntity;
import com.yogida.meditation.enums.MediaLanguage;
import com.yogida.meditation.enums.MediaStatus;
import com.yogida.meditation.mapper.MediaMapper;
import com.yogida.meditation.repository.MediaCategoryRepository;
import com.yogida.meditation.repository.MediaRepository;
import com.yogida.meditation.repository.S3ObjectRepository;
import com.yogida.meditation.repository.TagRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** How {@link MediaService} treats the {@code language} a writer does or does not send. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MediaServiceTest {

    @Mock
    private MediaRepository mediaRepository;

    @Mock
    private MediaCategoryRepository mediaCategoryRepository;

    @Mock
    private S3ObjectRepository s3ObjectRepository;

    @Mock
    private TagRepository tagRepository;

    @Mock
    private MediaMapper mediaMapper;

    @InjectMocks
    private MediaService mediaService;

    @Captor
    private ArgumentCaptor<MediaEntity> savedCaptor;

    @BeforeEach
    void setUp() {
        when(s3ObjectRepository.findById(1L)).thenReturn(Optional.of(new S3ObjectEntity()));
        when(mediaRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void create_withoutLanguage_defaultsToRussian() {
        mediaService.create(request(null));

        verify(mediaRepository).save(savedCaptor.capture());
        assertThat(savedCaptor.getValue().getLanguage()).isEqualTo(MediaLanguage.ru);
    }

    @Test
    void create_withLanguage_storesIt() {
        mediaService.create(request(MediaLanguage.en));

        verify(mediaRepository).save(savedCaptor.capture());
        assertThat(savedCaptor.getValue().getLanguage()).isEqualTo(MediaLanguage.en);
    }

    /** An admin build that predates the field sends no language; the item must not silently turn Russian. */
    @Test
    void update_withoutLanguage_keepsTheExistingOne() {
        MediaEntity existing = new MediaEntity();
        existing.setLanguage(MediaLanguage.en);
        when(mediaRepository.findById(5L)).thenReturn(Optional.of(existing));

        mediaService.update(5L, request(null));

        assertThat(existing.getLanguage()).isEqualTo(MediaLanguage.en);
    }

    @Test
    void update_withLanguage_changesIt() {
        MediaEntity existing = new MediaEntity();
        when(mediaRepository.findById(5L)).thenReturn(Optional.of(existing));

        mediaService.update(5L, request(MediaLanguage.en));

        assertThat(existing.getLanguage()).isEqualTo(MediaLanguage.en);
    }

    private static MediaUpdateRequest request(MediaLanguage language) {
        return new MediaUpdateRequest("Focus", 1L, null, "desc", null, MediaStatus.ACTIVE, 180, null, false, language);
    }
}
