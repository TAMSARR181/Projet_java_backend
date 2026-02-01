package com.locationvoiture.backend.repository;

import com.locationvoiture.backend.entity.Role;
import com.locationvoiture.backend.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    
    Optional<Utilisateur> findByEmail(String email);
    
    Boolean existsByEmail(String email);
    
    List<Utilisateur> findByRole(Role role);
    
    List<Utilisateur> findByActif(Boolean actif);
}