package com.groupe7.medica.service.dto;

import com.groupe7.medica.domain.enumeration.StatutRendezVous;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.groupe7.medica.domain.RendezVous} entity.
 */
@Schema(description = "Entite RendezVous\nCoeur du systeme. Stocke les informations de planification.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class RendezVousDTO implements Serializable {

    private Long id;

    @NotNull
    private Instant dateHeure;

    private String motif;

    @Lob
    private String notes;

    @NotNull
    private StatutRendezVous statut;

    private MedecinDTO medecin;

    private PatientDTO patient;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(Instant dateHeure) {
        this.dateHeure = dateHeure;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public StatutRendezVous getStatut() {
        return statut;
    }

    public void setStatut(StatutRendezVous statut) {
        this.statut = statut;
    }

    public MedecinDTO getMedecin() {
        return medecin;
    }

    public void setMedecin(MedecinDTO medecin) {
        this.medecin = medecin;
    }

    public PatientDTO getPatient() {
        return patient;
    }

    public void setPatient(PatientDTO patient) {
        this.patient = patient;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RendezVousDTO)) {
            return false;
        }

        RendezVousDTO rendezVousDTO = (RendezVousDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, rendezVousDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "RendezVousDTO{" +
            "id=" + getId() +
            ", dateHeure='" + getDateHeure() + "'" +
            ", motif='" + getMotif() + "'" +
            ", notes='" + getNotes() + "'" +
            ", statut='" + getStatut() + "'" +
            ", medecin=" + getMedecin() +
            ", patient=" + getPatient() +
            "}";
    }
}
