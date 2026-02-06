package com.locationvoiture.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceDTO {
    
    private Long idMaintenance;
    
    @NotNull(message = "L'ID véhicule est obligatoire")
    private Long idVehicule;
    
    @NotBlank(message = "La description est obligatoire")
    private String description;
    
    @NotNull(message = "La date de début est obligatoire")
    private LocalDate dateDebut;
    
    private LocalDate dateFin;
    
    @NotNull(message = "Le coût est obligatoire")
    private Double cout;
    
    // Informations supplémentaires
    private String immatriculationVehicule;
    private String marqueVehicule;
    private String modeleVehicule;
}