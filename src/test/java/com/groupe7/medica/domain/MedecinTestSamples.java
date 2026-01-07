package com.groupe7.medica.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class MedecinTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Medecin getMedecinSample1() {
        return new Medecin().id(1L).matricule("matricule1").nom("nom1").prenom("prenom1").telephone("telephone1").email("email1");
    }

    public static Medecin getMedecinSample2() {
        return new Medecin().id(2L).matricule("matricule2").nom("nom2").prenom("prenom2").telephone("telephone2").email("email2");
    }

    public static Medecin getMedecinRandomSampleGenerator() {
        return new Medecin()
            .id(longCount.incrementAndGet())
            .matricule(UUID.randomUUID().toString())
            .nom(UUID.randomUUID().toString())
            .prenom(UUID.randomUUID().toString())
            .telephone(UUID.randomUUID().toString())
            .email(UUID.randomUUID().toString());
    }
}
