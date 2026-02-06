package com.locationvoiture.backend.repository;

import com.locationvoiture.backend.entity.Contrat;
import com.locationvoiture.backend.entity.ModePaiement;
import com.locationvoiture.backend.entity.Paiement;
import com.locationvoiture.backend.entity.StatutPaiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {
    
    List<Paiement> findByContrat(Contrat contrat);
    
    List<Paiement> findByStatut(StatutPaiement statut);
    
    List<Paiement> findByModePaiement(ModePaiement modePaiement);
    
    List<Paiement> findByDatePaiementBetween(LocalDateTime dateDebut, LocalDateTime dateFin);
}