package com.groupe7.medica.service.mapper;

import static com.groupe7.medica.domain.SpecialiteAsserts.*;
import static com.groupe7.medica.domain.SpecialiteTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SpecialiteMapperTest {

    private SpecialiteMapper specialiteMapper;

    @BeforeEach
    void setUp() {
        specialiteMapper = new SpecialiteMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getSpecialiteSample1();
        var actual = specialiteMapper.toEntity(specialiteMapper.toDto(expected));
        assertSpecialiteAllPropertiesEquals(expected, actual);
    }
}
