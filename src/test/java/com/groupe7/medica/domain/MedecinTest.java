package com.groupe7.medica.domain;

import static com.groupe7.medica.domain.MedecinTestSamples.*;
import static com.groupe7.medica.domain.RendezVousTestSamples.*;
import static com.groupe7.medica.domain.SpecialiteTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.groupe7.medica.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class MedecinTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Medecin.class);
        Medecin medecin1 = getMedecinSample1();
        Medecin medecin2 = new Medecin();
        assertThat(medecin1).isNotEqualTo(medecin2);

        medecin2.setId(medecin1.getId());
        assertThat(medecin1).isEqualTo(medecin2);

        medecin2 = getMedecinSample2();
        assertThat(medecin1).isNotEqualTo(medecin2);
    }

    @Test
    void rendezVousTest() {
        Medecin medecin = getMedecinRandomSampleGenerator();
        RendezVous rendezVousBack = getRendezVousRandomSampleGenerator();

        medecin.addRendezVous(rendezVousBack);
        assertThat(medecin.getRendezVous()).containsOnly(rendezVousBack);
        assertThat(rendezVousBack.getMedecin()).isEqualTo(medecin);

        medecin.removeRendezVous(rendezVousBack);
        assertThat(medecin.getRendezVous()).doesNotContain(rendezVousBack);
        assertThat(rendezVousBack.getMedecin()).isNull();

        medecin.rendezVous(new HashSet<>(Set.of(rendezVousBack)));
        assertThat(medecin.getRendezVous()).containsOnly(rendezVousBack);
        assertThat(rendezVousBack.getMedecin()).isEqualTo(medecin);

        medecin.setRendezVous(new HashSet<>());
        assertThat(medecin.getRendezVous()).doesNotContain(rendezVousBack);
        assertThat(rendezVousBack.getMedecin()).isNull();
    }

    @Test
    void specialiteTest() {
        Medecin medecin = getMedecinRandomSampleGenerator();
        Specialite specialiteBack = getSpecialiteRandomSampleGenerator();

        medecin.setSpecialite(specialiteBack);
        assertThat(medecin.getSpecialite()).isEqualTo(specialiteBack);

        medecin.specialite(null);
        assertThat(medecin.getSpecialite()).isNull();
    }
}
