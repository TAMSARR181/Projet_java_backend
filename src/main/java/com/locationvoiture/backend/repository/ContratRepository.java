package com.locationvoiture.backend.repository;

import com.locationvoiture.backend.entity.Contrat;
import com.locationvoiture.backend.entity.EtatContrat;
import com.locationvoiture.backend.entity.Utilisateur;
import com.locationvoiture.backend.entity.Vehicule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ContratRepository extends JpaRepository<Contrat, Long> {
    
    List<Contrat> findByUtilisateur(Utilisateur utilisateur);
    
    List<Contrat> findByVehicule(Vehicule vehicule);
    
    List<Contrat> findByEtatContrat(EtatContrat etatContrat);
    
    List<Contrat> findByDateDebutBetween(LocalDate dateDebut, LocalDate dateFin);
    
    List<Contrat> findByUtilisateurAndEtatContrat(Utilisateur utilisateur, EtatContrat etatContrat);
}