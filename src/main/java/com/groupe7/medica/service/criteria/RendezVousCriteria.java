package com.groupe7.medica.service.criteria;

import com.groupe7.medica.domain.enumeration.StatutRendezVous;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.groupe7.medica.domain.RendezVous} entity. This class is used
 * in {@link com.groupe7.medica.web.rest.RendezVousResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /rendez-vous?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class RendezVousCriteria implements Serializable, Criteria {

    /**
     * Class for filtering StatutRendezVous
     */
    public static class StatutRendezVousFilter extends Filter<StatutRendezVous> {

        public StatutRendezVousFilter() {}

        public StatutRendezVousFilter(StatutRendezVousFilter filter) {
            super(filter);
        }

        @Override
        public StatutRendezVousFilter copy() {
            return new StatutRendezVousFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private InstantFilter dateHeure;

    private StringFilter motif;

    private StatutRendezVousFilter statut;

    private LongFilter medecinId;

    private LongFilter patientId;

    private Boolean distinct;

    public RendezVousCriteria() {}

    public RendezVousCriteria(RendezVousCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.dateHeure = other.optionalDateHeure().map(InstantFilter::copy).orElse(null);
        this.motif = other.optionalMotif().map(StringFilter::copy).orElse(null);
        this.statut = other.optionalStatut().map(StatutRendezVousFilter::copy).orElse(null);
        this.medecinId = other.optionalMedecinId().map(LongFilter::copy).orElse(null);
        this.patientId = other.optionalPatientId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public RendezVousCriteria copy() {
        return new RendezVousCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public InstantFilter getDateHeure() {
        return dateHeure;
    }

    public Optional<InstantFilter> optionalDateHeure() {
        return Optional.ofNullable(dateHeure);
    }

    public InstantFilter dateHeure() {
        if (dateHeure == null) {
            setDateHeure(new InstantFilter());
        }
        return dateHeure;
    }

    public void setDateHeure(InstantFilter dateHeure) {
        this.dateHeure = dateHeure;
    }

    public StringFilter getMotif() {
        return motif;
    }

    public Optional<StringFilter> optionalMotif() {
        return Optional.ofNullable(motif);
    }

    public StringFilter motif() {
        if (motif == null) {
            setMotif(new StringFilter());
        }
        return motif;
    }

    public void setMotif(StringFilter motif) {
        this.motif = motif;
    }

    public StatutRendezVousFilter getStatut() {
        return statut;
    }

    public Optional<StatutRendezVousFilter> optionalStatut() {
        return Optional.ofNullable(statut);
    }

    public StatutRendezVousFilter statut() {
        if (statut == null) {
            setStatut(new StatutRendezVousFilter());
        }
        return statut;
    }

    public void setStatut(StatutRendezVousFilter statut) {
        this.statut = statut;
    }

    public LongFilter getMedecinId() {
        return medecinId;
    }

    public Optional<LongFilter> optionalMedecinId() {
        return Optional.ofNullable(medecinId);
    }

    public LongFilter medecinId() {
        if (medecinId == null) {
            setMedecinId(new LongFilter());
        }
        return medecinId;
    }

    public void setMedecinId(LongFilter medecinId) {
        this.medecinId = medecinId;
    }

    public LongFilter getPatientId() {
        return patientId;
    }

    public Optional<LongFilter> optionalPatientId() {
        return Optional.ofNullable(patientId);
    }

    public LongFilter patientId() {
        if (patientId == null) {
            setPatientId(new LongFilter());
        }
        return patientId;
    }

    public void setPatientId(LongFilter patientId) {
        this.patientId = patientId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final RendezVousCriteria that = (RendezVousCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(dateHeure, that.dateHeure) &&
            Objects.equals(motif, that.motif) &&
            Objects.equals(statut, that.statut) &&
            Objects.equals(medecinId, that.medecinId) &&
            Objects.equals(patientId, that.patientId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, dateHeure, motif, statut, medecinId, patientId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "RendezVousCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalDateHeure().map(f -> "dateHeure=" + f + ", ").orElse("") +
            optionalMotif().map(f -> "motif=" + f + ", ").orElse("") +
            optionalStatut().map(f -> "statut=" + f + ", ").orElse("") +
            optionalMedecinId().map(f -> "medecinId=" + f + ", ").orElse("") +
            optionalPatientId().map(f -> "patientId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
