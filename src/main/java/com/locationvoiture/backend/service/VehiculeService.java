package com.locationvoiture.backend.service;

import com.locationvoiture.backend.dto.VehiculeDTO;
import com.locationvoiture.backend.entity.StatutVehicule;
import com.locationvoiture.backend.entity.Vehicule;
import com.locationvoiture.backend.exception.BadRequestException;
import com.locationvoiture.backend.exception.ResourceNotFoundException;
import com.locationvoiture.backend.repository.VehiculeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class VehiculeService {
    
    private final VehiculeRepository vehiculeRepository;
    
    public List<VehiculeDTO> getAllVehicules() {
        return vehiculeRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public VehiculeDTO getVehiculeById(Long id) {
        Vehicule vehicule = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule non trouvé avec l'ID: " + id));
        return convertToDTO(vehicule);
    }
    
    public VehiculeDTO getVehiculeByImmatriculation(String immatriculation) {
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule non trouvé avec l'immatriculation: " + immatriculation));
        return convertToDTO(vehicule);
    }
    
    public List<VehiculeDTO> getVehiculesByStatut(StatutVehicule statut) {
        return vehiculeRepository.findByStatut(statut).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<VehiculeDTO> getVehiculesDisponibles() {
        return getVehiculesByStatut(StatutVehicule.DISPONIBLE);
    }
    
    public List<VehiculeDTO> getVehiculesByMarque(String marque) {
        return vehiculeRepository.findByMarque(marque).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<VehiculeDTO> getVehiculesByPrixRange(Double minPrix, Double maxPrix) {
        return vehiculeRepository.findByPrixJournalierBetween(minPrix, maxPrix).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public VehiculeDTO createVehicule(VehiculeDTO vehiculeDTO) {
        if (vehiculeRepository.existsByImmatriculation(vehiculeDTO.getImmatriculation())) {
            throw new BadRequestException("Un véhicule avec cette immatriculation existe déjà");
        }
        
        Vehicule vehicule = convertToEntity(vehiculeDTO);
        Vehicule savedVehicule = vehiculeRepository.save(vehicule);
        return convertToDTO(savedVehicule);
    }
    
    public VehiculeDTO updateVehicule(Long id, VehiculeDTO vehiculeDTO) {
        Vehicule vehicule = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule non trouvé avec l'ID: " + id));
        
        if (!vehicule.getImmatriculation().equals(vehiculeDTO.getImmatriculation()) 
                && vehiculeRepository.existsByImmatriculation(vehiculeDTO.getImmatriculation())) {
            throw new BadRequestException("Un autre véhicule avec cette immatriculation existe déjà");
        }
        
        vehicule.setImmatriculation(vehiculeDTO.getImmatriculation());
        vehicule.setMarque(vehiculeDTO.getMarque());
        vehicule.setModele(vehiculeDTO.getModele());
        vehicule.setAnnee(vehiculeDTO.getAnnee());
        vehicule.setPrixJournalier(vehiculeDTO.getPrixJournalier());
        vehicule.setStatut(vehiculeDTO.getStatut());
        
        Vehicule updatedVehicule = vehiculeRepository.save(vehicule);
        return convertToDTO(updatedVehicule);
    }
    
    public void deleteVehicule(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Véhicule non trouvé avec l'ID: " + id);
        }
        vehiculeRepository.deleteById(id);
    }
    
    public void updateStatut(Long id, StatutVehicule statut) {
        Vehicule vehicule = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule non trouvé avec l'ID: " + id));
        vehicule.setStatut(statut);
        vehiculeRepository.save(vehicule);
    }
    
    private VehiculeDTO convertToDTO(Vehicule vehicule) {
        VehiculeDTO dto = new VehiculeDTO();
        dto.setIdVehicule(vehicule.getIdVehicule());
        dto.setImmatriculation(vehicule.getImmatriculation());
        dto.setMarque(vehicule.getMarque());
        dto.setModele(vehicule.getModele());
        dto.setAnnee(vehicule.getAnnee());
        dto.setPrixJournalier(vehicule.getPrixJournalier());
        dto.setStatut(vehicule.getStatut());
        return dto;
    }
    
    private Vehicule convertToEntity(VehiculeDTO dto) {
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation(dto.getImmatriculation());
        vehicule.setMarque(dto.getMarque());
        vehicule.setModele(dto.getModele());
        vehicule.setAnnee(dto.getAnnee());
        vehicule.setPrixJournalier(dto.getPrixJournalier());
        vehicule.setStatut(dto.getStatut() != null ? dto.getStatut() : StatutVehicule.DISPONIBLE);
        return vehicule;
    }
}