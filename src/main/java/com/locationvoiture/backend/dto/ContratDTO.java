package com.locationvoiture.backend.dto;

import com.locationvoiture.backend.entity.EtatContrat;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContratDTO {
    
    private Long idContrat;
    
    @NotNull(message = "L'ID utilisateur est obligatoire")
    private Long idUser;
    
    @NotNull(message = "L'ID véhicule est obligatoire")
    private Long idVehicule;
    
    @NotNull(message = "La date de début est obligatoire")
    private LocalDate dateDebut;
    
    @NotNull(message = "La date de fin est obligatoire")
    private LocalDate dateFin;
    
    private Double montantTotal;
    private EtatContrat etatContrat;
    private LocalDateTime dateCreation;
    
    // Informations supplémentaires pour l'affichage
    private String nomUtilisateur;
    private String prenomUtilisateur;
    private String immatriculationVehicule;
    private String marqueVehicule;
    private String modeleVehicule;
}