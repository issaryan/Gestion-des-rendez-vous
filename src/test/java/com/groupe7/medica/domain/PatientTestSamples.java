package com.groupe7.medica.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class PatientTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Patient getPatientSample1() {
        return new Patient()
            .id(1L)
            .identifiant("identifiant1")
            .nom("nom1")
            .prenom("prenom1")
            .email("email1")
            .telephone("telephone1")
            .adresse("adresse1");
    }

    public static Patient getPatientSample2() {
        return new Patient()
            .id(2L)
            .identifiant("identifiant2")
            .nom("nom2")
            .prenom("prenom2")
            .email("email2")
            .telephone("telephone2")
            .adresse("adresse2");
    }

    public static Patient getPatientRandomSampleGenerator() {
        return new Patient()
            .id(longCount.incrementAndGet())
            .identifiant(UUID.randomUUID().toString())
            .nom(UUID.randomUUID().toString())
            .prenom(UUID.randomUUID().toString())
            .email(UUID.randomUUID().toString())
            .telephone(UUID.randomUUID().toString())
            .adresse(UUID.randomUUID().toString());
    }
}
