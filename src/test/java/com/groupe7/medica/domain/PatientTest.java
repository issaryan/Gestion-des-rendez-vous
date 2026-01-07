package com.groupe7.medica.domain;

import static com.groupe7.medica.domain.NotificationTestSamples.*;
import static com.groupe7.medica.domain.PatientTestSamples.*;
import static com.groupe7.medica.domain.RendezVousTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.groupe7.medica.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PatientTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Patient.class);
        Patient patient1 = getPatientSample1();
        Patient patient2 = new Patient();
        assertThat(patient1).isNotEqualTo(patient2);

        patient2.setId(patient1.getId());
        assertThat(patient1).isEqualTo(patient2);

        patient2 = getPatientSample2();
        assertThat(patient1).isNotEqualTo(patient2);
    }

    @Test
    void rendezVousTest() {
        Patient patient = getPatientRandomSampleGenerator();
        RendezVous rendezVousBack = getRendezVousRandomSampleGenerator();

        patient.addRendezVous(rendezVousBack);
        assertThat(patient.getRendezVous()).containsOnly(rendezVousBack);
        assertThat(rendezVousBack.getPatient()).isEqualTo(patient);

        patient.removeRendezVous(rendezVousBack);
        assertThat(patient.getRendezVous()).doesNotContain(rendezVousBack);
        assertThat(rendezVousBack.getPatient()).isNull();

        patient.rendezVous(new HashSet<>(Set.of(rendezVousBack)));
        assertThat(patient.getRendezVous()).containsOnly(rendezVousBack);
        assertThat(rendezVousBack.getPatient()).isEqualTo(patient);

        patient.setRendezVous(new HashSet<>());
        assertThat(patient.getRendezVous()).doesNotContain(rendezVousBack);
        assertThat(rendezVousBack.getPatient()).isNull();
    }

    @Test
    void notificationTest() {
        Patient patient = getPatientRandomSampleGenerator();
        Notification notificationBack = getNotificationRandomSampleGenerator();

        patient.addNotification(notificationBack);
        assertThat(patient.getNotifications()).containsOnly(notificationBack);
        assertThat(notificationBack.getPatient()).isEqualTo(patient);

        patient.removeNotification(notificationBack);
        assertThat(patient.getNotifications()).doesNotContain(notificationBack);
        assertThat(notificationBack.getPatient()).isNull();

        patient.notifications(new HashSet<>(Set.of(notificationBack)));
        assertThat(patient.getNotifications()).containsOnly(notificationBack);
        assertThat(notificationBack.getPatient()).isEqualTo(patient);

        patient.setNotifications(new HashSet<>());
        assertThat(patient.getNotifications()).doesNotContain(notificationBack);
        assertThat(notificationBack.getPatient()).isNull();
    }
}
