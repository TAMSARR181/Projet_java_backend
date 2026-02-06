package com.locationvoiture.backend.dto;

import com.locationvoiture.backend.entity.StatutVehicule;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehiculeDTO {
    
    private Long idVehicule;
    
    @NotBlank(message = "L'immatriculation est obligatoire")
    private String immatriculation;
    
    @NotBlank(message = "La marque est obligatoire")
    private String marque;
    
    @NotBlank(message = "Le modèle est obligatoire")
    private String modele;
    
    @NotNull(message = "L'année est obligatoire")
    @Min(value = 1900, message = "L'année doit être supérieure à 1900")
    private Integer annee;
    
    @NotNull(message = "Le prix journalier est obligatoire")
    @Min(value = 0, message = "Le prix doit être positif")
    private Double prixJournalier;
    
    private StatutVehicule statut = StatutVehicule.DISPONIBLE;
}