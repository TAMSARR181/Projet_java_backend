package com.locationvoiture.backend.controller;

import com.locationvoiture.backend.dto.VehiculeDTO;
import com.locationvoiture.backend.entity.StatutVehicule;
import com.locationvoiture.backend.service.VehiculeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicules")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class VehiculeController {
    
    private final VehiculeService vehiculeService;
    
    @GetMapping
    public ResponseEntity<List<VehiculeDTO>> getAllVehicules() {
        return ResponseEntity.ok(vehiculeService.getAllVehicules());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<VehiculeDTO> getVehiculeById(@PathVariable Long id) {
        return ResponseEntity.ok(vehiculeService.getVehiculeById(id));
    }
    
    @GetMapping("/immatriculation/{immatriculation}")
    public ResponseEntity<VehiculeDTO> getVehiculeByImmatriculation(@PathVariable String immatriculation) {
        return ResponseEntity.ok(vehiculeService.getVehiculeByImmatriculation(immatriculation));
    }
    
    @GetMapping("/disponibles")
    public ResponseEntity<List<VehiculeDTO>> getVehiculesDisponibles() {
        return ResponseEntity.ok(vehiculeService.getVehiculesDisponibles());
    }
    
    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<VehiculeDTO>> getVehiculesByStatut(@PathVariable StatutVehicule statut) {
        return ResponseEntity.ok(vehiculeService.getVehiculesByStatut(statut));
    }
    
    @GetMapping("/marque/{marque}")
    public ResponseEntity<List<VehiculeDTO>> getVehiculesByMarque(@PathVariable String marque) {
        return ResponseEntity.ok(vehiculeService.getVehiculesByMarque(marque));
    }
    
    @GetMapping("/prix")
    public ResponseEntity<List<VehiculeDTO>> getVehiculesByPrixRange(
            @RequestParam Double minPrix,
            @RequestParam Double maxPrix) {
        return ResponseEntity.ok(vehiculeService.getVehiculesByPrixRange(minPrix, maxPrix));
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('GESTIONNAIRE')")
    public ResponseEntity<VehiculeDTO> createVehicule(@Valid @RequestBody VehiculeDTO vehiculeDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculeService.createVehicule(vehiculeDTO));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('GESTIONNAIRE')")
    public ResponseEntity<VehiculeDTO> updateVehicule(
            @PathVariable Long id,
            @Valid @RequestBody VehiculeDTO vehiculeDTO) {
        return ResponseEntity.ok(vehiculeService.updateVehicule(id, vehiculeDTO));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteVehicule(@PathVariable Long id) {
        vehiculeService.deleteVehicule(id);
        return ResponseEntity.noContent().build();
    }
    
    @PutMapping("/{id}/statut")
    @PreAuthorize("hasRole('ADMIN') or hasRole('GESTIONNAIRE')")
    public ResponseEntity<Void> updateStatut(
            @PathVariable Long id,
            @RequestParam StatutVehicule statut) {
        vehiculeService.updateStatut(id, statut);
        return ResponseEntity.ok().build();
    }
}