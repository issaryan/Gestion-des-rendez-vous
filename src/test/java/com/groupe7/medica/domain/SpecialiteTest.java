package com.groupe7.medica.domain;

import static com.groupe7.medica.domain.MedecinTestSamples.*;
import static com.groupe7.medica.domain.SpecialiteTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.groupe7.medica.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SpecialiteTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Specialite.class);
        Specialite specialite1 = getSpecialiteSample1();
        Specialite specialite2 = new Specialite();
        assertThat(specialite1).isNotEqualTo(specialite2);

        specialite2.setId(specialite1.getId());
        assertThat(specialite1).isEqualTo(specialite2);

        specialite2 = getSpecialiteSample2();
        assertThat(specialite1).isNotEqualTo(specialite2);
    }

    @Test
    void medecinTest() {
        Specialite specialite = getSpecialiteRandomSampleGenerator();
        Medecin medecinBack = getMedecinRandomSampleGenerator();

        specialite.addMedecin(medecinBack);
        assertThat(specialite.getMedecins()).containsOnly(medecinBack);
        assertThat(medecinBack.getSpecialite()).isEqualTo(specialite);

        specialite.removeMedecin(medecinBack);
        assertThat(specialite.getMedecins()).doesNotContain(medecinBack);
        assertThat(medecinBack.getSpecialite()).isNull();

        specialite.medecins(new HashSet<>(Set.of(medecinBack)));
        assertThat(specialite.getMedecins()).containsOnly(medecinBack);
        assertThat(medecinBack.getSpecialite()).isEqualTo(specialite);

        specialite.setMedecins(new HashSet<>());
        assertThat(specialite.getMedecins()).doesNotContain(medecinBack);
        assertThat(medecinBack.getSpecialite()).isNull();
    }
}
