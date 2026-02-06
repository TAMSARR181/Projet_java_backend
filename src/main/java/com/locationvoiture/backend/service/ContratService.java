package com.locationvoiture.backend.service;

import com.locationvoiture.backend.dto.ContratDTO;
import com.locationvoiture.backend.entity.*;
import com.locationvoiture.backend.exception.BadRequestException;
import com.locationvoiture.backend.exception.ResourceNotFoundException;
import com.locationvoiture.backend.repository.ContratRepository;
import com.locationvoiture.backend.repository.UtilisateurRepository;
import com.locationvoiture.backend.repository.VehiculeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ContratService {
    
    private final ContratRepository contratRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final VehiculeRepository vehiculeRepository;
    
    public List<ContratDTO> getAllContrats() {
        return contratRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public ContratDTO getContratById(Long id) {
        Contrat contrat = contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat non trouvé avec l'ID: " + id));
        return convertToDTO(contrat);
    }
    
    public List<ContratDTO> getContratsByUtilisateur(Long idUtilisateur) {
        Utilisateur utilisateur = utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));
        return contratRepository.findByUtilisateur(utilisateur).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<ContratDTO> getContratsByVehicule(Long idVehicule) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule non trouvé"));
        return contratRepository.findByVehicule(vehicule).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<ContratDTO> getContratsByEtat(EtatContrat etat) {
        return contratRepository.findByEtatContrat(etat).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public ContratDTO createContrat(ContratDTO contratDTO) {
        // Vérifier l'utilisateur
        Utilisateur utilisateur = utilisateurRepository.findById(contratDTO.getIdUser())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));
        
        // Vérifier le véhicule
        Vehicule vehicule = vehiculeRepository.findById(contratDTO.getIdVehicule())
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule non trouvé"));
        
        // Vérifier la disponibilité du véhicule
        if (vehicule.getStatut() != StatutVehicule.DISPONIBLE) {
            throw new BadRequestException("Le véhicule n'est pas disponible");
        }
        
        // Vérifier les dates
        if (contratDTO.getDateDebut().isAfter(contratDTO.getDateFin())) {
            throw new BadRequestException("La date de début doit être avant la date de fin");
        }
        
        // Calculer le montant total
        long nombreJours = ChronoUnit.DAYS.between(contratDTO.getDateDebut(), contratDTO.getDateFin()) + 1;
        double montantTotal = nombreJours * vehicule.getPrixJournalier();
        
        // Créer le contrat
        Contrat contrat = new Contrat();
        contrat.setUtilisateur(utilisateur);
        contrat.setVehicule(vehicule);
        contrat.setDateDebut(contratDTO.getDateDebut());
        contrat.setDateFin(contratDTO.getDateFin());
        contrat.setMontantTotal(montantTotal);
        contrat.setEtatContrat(EtatContrat.EN_COURS);
        
        // Mettre à jour le statut du véhicule
        vehicule.setStatut(StatutVehicule.LOUE);
        vehiculeRepository.save(vehicule);
        
        Contrat savedContrat = contratRepository.save(contrat);
        return convertToDTO(savedContrat);
    }
    
    public ContratDTO updateContrat(Long id, ContratDTO contratDTO) {
        Contrat contrat = contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat non trouvé avec l'ID: " + id));
        
        contrat.setDateDebut(contratDTO.getDateDebut());
        contrat.setDateFin(contratDTO.getDateFin());
        contrat.setMontantTotal(contratDTO.getMontantTotal());
        contrat.setEtatContrat(contratDTO.getEtatContrat());
        
        Contrat updatedContrat = contratRepository.save(contrat);
        return convertToDTO(updatedContrat);
    }
    
    public void terminerContrat(Long id) {
        Contrat contrat = contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat non trouvé avec l'ID: " + id));
        
        contrat.setEtatContrat(EtatContrat.TERMINE);
        
        // Remettre le véhicule en disponible
        Vehicule vehicule = contrat.getVehicule();
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehiculeRepository.save(vehicule);
        
        contratRepository.save(contrat);
    }
    
    public void annulerContrat(Long id) {
        Contrat contrat = contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat non trouvé avec l'ID: " + id));
        
        contrat.setEtatContrat(EtatContrat.ANNULE);
        
        // Remettre le véhicule en disponible
        Vehicule vehicule = contrat.getVehicule();
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehiculeRepository.save(vehicule);
        
        contratRepository.save(contrat);
    }
    
    public void deleteContrat(Long id) {
        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contrat non trouvé avec l'ID: " + id);
        }
        contratRepository.deleteById(id);
    }
    
    private ContratDTO convertToDTO(Contrat contrat) {
        ContratDTO dto = new ContratDTO();
        dto.setIdContrat(contrat.getIdContrat());
        dto.setIdUser(contrat.getUtilisateur().getIdUser());
        dto.setIdVehicule(contrat.getVehicule().getIdVehicule());
        dto.setDateDebut(contrat.getDateDebut());
        dto.setDateFin(contrat.getDateFin());
        dto.setMontantTotal(contrat.getMontantTotal());
        dto.setEtatContrat(contrat.getEtatContrat());
        dto.setDateCreation(contrat.getDateCreation());
        
        // Informations supplémentaires
        dto.setNomUtilisateur(contrat.getUtilisateur().getNom());
        dto.setPrenomUtilisateur(contrat.getUtilisateur().getPrenom());
        dto.setImmatriculationVehicule(contrat.getVehicule().getImmatriculation());
        dto.setMarqueVehicule(contrat.getVehicule().getMarque());
        dto.setModeleVehicule(contrat.getVehicule().getModele());
        
        return dto;
    }
}