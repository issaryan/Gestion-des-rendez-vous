package com.groupe7.medica.domain;

import static com.groupe7.medica.domain.NotificationTestSamples.*;
import static com.groupe7.medica.domain.PatientTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.groupe7.medica.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class NotificationTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Notification.class);
        Notification notification1 = getNotificationSample1();
        Notification notification2 = new Notification();
        assertThat(notification1).isNotEqualTo(notification2);

        notification2.setId(notification1.getId());
        assertThat(notification1).isEqualTo(notification2);

        notification2 = getNotificationSample2();
        assertThat(notification1).isNotEqualTo(notification2);
    }

    @Test
    void patientTest() {
        Notification notification = getNotificationRandomSampleGenerator();
        Patient patientBack = getPatientRandomSampleGenerator();

        notification.setPatient(patientBack);
        assertThat(notification.getPatient()).isEqualTo(patientBack);

        notification.patient(null);
        assertThat(notification.getPatient()).isNull();
    }
}
