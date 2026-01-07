package com.groupe7.medica.service.mapper;

import static com.groupe7.medica.domain.MedecinAsserts.*;
import static com.groupe7.medica.domain.MedecinTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MedecinMapperTest {

    private MedecinMapper medecinMapper;

    @BeforeEach
    void setUp() {
        medecinMapper = new MedecinMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getMedecinSample1();
        var actual = medecinMapper.toEntity(medecinMapper.toDto(expected));
        assertMedecinAllPropertiesEquals(expected, actual);
    }
}
