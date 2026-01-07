package com.groupe7.medica.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class SpecialiteTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Specialite getSpecialiteSample1() {
        return new Specialite().id(1L).nom("nom1").description("description1");
    }

    public static Specialite getSpecialiteSample2() {
        return new Specialite().id(2L).nom("nom2").description("description2");
    }

    public static Specialite getSpecialiteRandomSampleGenerator() {
        return new Specialite().id(longCount.incrementAndGet()).nom(UUID.randomUUID().toString()).description(UUID.randomUUID().toString());
    }
}
