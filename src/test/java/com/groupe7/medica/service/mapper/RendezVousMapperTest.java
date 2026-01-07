package com.groupe7.medica.service.mapper;

import static com.groupe7.medica.domain.RendezVousAsserts.*;
import static com.groupe7.medica.domain.RendezVousTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RendezVousMapperTest {

    private RendezVousMapper rendezVousMapper;

    @BeforeEach
    void setUp() {
        rendezVousMapper = new RendezVousMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getRendezVousSample1();
        var actual = rendezVousMapper.toEntity(rendezVousMapper.toDto(expected));
        assertRendezVousAllPropertiesEquals(expected, actual);
    }
}
