package com.locationvoiture.backend.dto;

import com.locationvoiture.backend.entity.ModePaiement;
import com.locationvoiture.backend.entity.StatutPaiement;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaiementDTO {
    
    private Long idPaiement;
    
    @NotNull(message = "L'ID contrat est obligatoire")
    private Long idContrat;
    
    @NotNull(message = "Le montant est obligatoire")
    private Double montant;
    
    private LocalDateTime datePaiement;
    
    @NotNull(message = "Le mode de paiement est obligatoire")
    private ModePaiement modePaiement;
    
    private StatutPaiement statut;
    
    // Informations supplémentaires
    private String nomUtilisateur;
    private String prenomUtilisateur;
}