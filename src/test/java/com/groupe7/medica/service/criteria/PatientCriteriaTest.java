package com.groupe7.medica.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class PatientCriteriaTest {

    @Test
    void newPatientCriteriaHasAllFiltersNullTest() {
        var patientCriteria = new PatientCriteria();
        assertThat(patientCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void patientCriteriaFluentMethodsCreatesFiltersTest() {
        var patientCriteria = new PatientCriteria();

        setAllFilters(patientCriteria);

        assertThat(patientCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void patientCriteriaCopyCreatesNullFilterTest() {
        var patientCriteria = new PatientCriteria();
        var copy = patientCriteria.copy();

        assertThat(patientCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(patientCriteria)
        );
    }

    @Test
    void patientCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var patientCriteria = new PatientCriteria();
        setAllFilters(patientCriteria);

        var copy = patientCriteria.copy();

        assertThat(patientCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(patientCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var patientCriteria = new PatientCriteria();

        assertThat(patientCriteria).hasToString("PatientCriteria{}");
    }

    private static void setAllFilters(PatientCriteria patientCriteria) {
        patientCriteria.id();
        patientCriteria.identifiant();
        patientCriteria.nom();
        patientCriteria.prenom();
        patientCriteria.dateNaissance();
        patientCriteria.email();
        patientCriteria.telephone();
        patientCriteria.adresse();
        patientCriteria.internalUserId();
        patientCriteria.rendezVousId();
        patientCriteria.notificationId();
        patientCriteria.distinct();
    }

    private static Condition<PatientCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getIdentifiant()) &&
                condition.apply(criteria.getNom()) &&
                condition.apply(criteria.getPrenom()) &&
                condition.apply(criteria.getDateNaissance()) &&
                condition.apply(criteria.getEmail()) &&
                condition.apply(criteria.getTelephone()) &&
                condition.apply(criteria.getAdresse()) &&
                condition.apply(criteria.getInternalUserId()) &&
                condition.apply(criteria.getRendezVousId()) &&
                condition.apply(criteria.getNotificationId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<PatientCriteria> copyFiltersAre(PatientCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getIdentifiant(), copy.getIdentifiant()) &&
                condition.apply(criteria.getNom(), copy.getNom()) &&
                condition.apply(criteria.getPrenom(), copy.getPrenom()) &&
                condition.apply(criteria.getDateNaissance(), copy.getDateNaissance()) &&
                condition.apply(criteria.getEmail(), copy.getEmail()) &&
                condition.apply(criteria.getTelephone(), copy.getTelephone()) &&
                condition.apply(criteria.getAdresse(), copy.getAdresse()) &&
                condition.apply(criteria.getInternalUserId(), copy.getInternalUserId()) &&
                condition.apply(criteria.getRendezVousId(), copy.getRendezVousId()) &&
                condition.apply(criteria.getNotificationId(), copy.getNotificationId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
