package com.locationvoiture.backend.repository;

import com.locationvoiture.backend.entity.StatutVehicule;
import com.locationvoiture.backend.entity.Vehicule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {
    
    Optional<Vehicule> findByImmatriculation(String immatriculation);
    
    Boolean existsByImmatriculation(String immatriculation);
    
    List<Vehicule> findByStatut(StatutVehicule statut);
    
    List<Vehicule> findByMarque(String marque);
    
    List<Vehicule> findByMarqueAndModele(String marque, String modele);
    
    List<Vehicule> findByPrixJournalierBetween(Double minPrix, Double maxPrix);
}