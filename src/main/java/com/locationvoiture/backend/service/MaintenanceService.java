package com.locationvoiture.backend.service;

import com.locationvoiture.backend.dto.MaintenanceDTO;
import com.locationvoiture.backend.entity.Maintenance;
import com.locationvoiture.backend.entity.StatutVehicule;
import com.locationvoiture.backend.entity.Vehicule;
import com.locationvoiture.backend.exception.ResourceNotFoundException;
import com.locationvoiture.backend.repository.MaintenanceRepository;
import com.locationvoiture.backend.repository.VehiculeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class MaintenanceService {
    
    private final MaintenanceRepository maintenanceRepository;
    private final VehiculeRepository vehiculeRepository;
    
    public List<MaintenanceDTO> getAllMaintenances() {
        return maintenanceRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public MaintenanceDTO getMaintenanceById(Long id) {
        Maintenance maintenance = maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance non trouvée avec l'ID: " + id));
        return convertToDTO(maintenance);
    }
    
    public List<MaintenanceDTO> getMaintenancesByVehicule(Long idVehicule) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule non trouvé"));
        return maintenanceRepository.findByVehicule(vehicule).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<MaintenanceDTO> getMaintenancesEnCours() {
        return maintenanceRepository.findByDateFinIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public MaintenanceDTO createMaintenance(MaintenanceDTO maintenanceDTO) {
        Vehicule vehicule = vehiculeRepository.findById(maintenanceDTO.getIdVehicule())
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule non trouvé"));
        
        Maintenance maintenance = new Maintenance();
        maintenance.setVehicule(vehicule);
        maintenance.setDescription(maintenanceDTO.getDescription());
        maintenance.setDateDebut(maintenanceDTO.getDateDebut());
        maintenance.setDateFin(maintenanceDTO.getDateFin());
        maintenance.setCout(maintenanceDTO.getCout());
        
        // Mettre le véhicule en maintenance
        vehicule.setStatut(StatutVehicule.EN_MAINTENANCE);
        vehiculeRepository.save(vehicule);
        
        Maintenance savedMaintenance = maintenanceRepository.save(maintenance);
        return convertToDTO(savedMaintenance);
    }
    
    public MaintenanceDTO updateMaintenance(Long id, MaintenanceDTO maintenanceDTO) {
        Maintenance maintenance = maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance non trouvée avec l'ID: " + id));
        
        maintenance.setDescription(maintenanceDTO.getDescription());
        maintenance.setDateDebut(maintenanceDTO.getDateDebut());
        maintenance.setDateFin(maintenanceDTO.getDateFin());
        maintenance.setCout(maintenanceDTO.getCout());
        
        Maintenance updatedMaintenance = maintenanceRepository.save(maintenance);
        return convertToDTO(updatedMaintenance);
    }
    
    public void terminerMaintenance(Long id) {
        Maintenance maintenance = maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance non trouvée avec l'ID: " + id));
        
        maintenance.setDateFin(java.time.LocalDate.now());
        
        // Remettre le véhicule en disponible
        Vehicule vehicule = maintenance.getVehicule();
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehiculeRepository.save(vehicule);
        
        maintenanceRepository.save(maintenance);
    }
    
    public void deleteMaintenance(Long id) {
        if (!maintenanceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Maintenance non trouvée avec l'ID: " + id);
        }
        maintenanceRepository.deleteById(id);
    }
    
    private MaintenanceDTO convertToDTO(Maintenance maintenance) {
        MaintenanceDTO dto = new MaintenanceDTO();
        dto.setIdMaintenance(maintenance.getIdMaintenance());
        dto.setIdVehicule(maintenance.getVehicule().getIdVehicule());
        dto.setDescription(maintenance.getDescription());
        dto.setDateDebut(maintenance.getDateDebut());
        dto.setDateFin(maintenance.getDateFin());
        dto.setCout(maintenance.getCout());
        
        // Informations supplémentaires
        dto.setImmatriculationVehicule(maintenance.getVehicule().getImmatriculation());
        dto.setMarqueVehicule(maintenance.getVehicule().getMarque());
        dto.setModeleVehicule(maintenance.getVehicule().getModele());
        
        return dto;
    }
}