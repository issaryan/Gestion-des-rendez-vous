package com.groupe7.medica.domain;

import static com.groupe7.medica.domain.MedecinTestSamples.*;
import static com.groupe7.medica.domain.PatientTestSamples.*;
import static com.groupe7.medica.domain.RendezVousTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.groupe7.medica.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class RendezVousTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(RendezVous.class);
        RendezVous rendezVous1 = getRendezVousSample1();
        RendezVous rendezVous2 = new RendezVous();
        assertThat(rendezVous1).isNotEqualTo(rendezVous2);

        rendezVous2.setId(rendezVous1.getId());
        assertThat(rendezVous1).isEqualTo(rendezVous2);

        rendezVous2 = getRendezVousSample2();
        assertThat(rendezVous1).isNotEqualTo(rendezVous2);
    }

    @Test
    void medecinTest() {
        RendezVous rendezVous = getRendezVousRandomSampleGenerator();
        Medecin medecinBack = getMedecinRandomSampleGenerator();

        rendezVous.setMedecin(medecinBack);
        assertThat(rendezVous.getMedecin()).isEqualTo(medecinBack);

        rendezVous.medecin(null);
        assertThat(rendezVous.getMedecin()).isNull();
    }

    @Test
    void patientTest() {
        RendezVous rendezVous = getRendezVousRandomSampleGenerator();
        Patient patientBack = getPatientRandomSampleGenerator();

        rendezVous.setPatient(patientBack);
        assertThat(rendezVous.getPatient()).isEqualTo(patientBack);

        rendezVous.patient(null);
        assertThat(rendezVous.getPatient()).isNull();
    }
}
