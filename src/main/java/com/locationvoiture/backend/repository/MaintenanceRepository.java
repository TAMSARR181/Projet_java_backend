package com.locationvoiture.backend.repository;

import com.locationvoiture.backend.entity.Maintenance;
import com.locationvoiture.backend.entity.Vehicule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MaintenanceRepository extends JpaRepository<Maintenance, Long> {
    
    List<Maintenance> findByVehicule(Vehicule vehicule);
    
    List<Maintenance> findByDateDebutBetween(LocalDate dateDebut, LocalDate dateFin);
    
    List<Maintenance> findByDateFinIsNull();
}