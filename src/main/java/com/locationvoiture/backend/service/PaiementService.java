package com.locationvoiture.backend.service;

import com.locationvoiture.backend.dto.PaiementDTO;
import com.locationvoiture.backend.entity.Contrat;
import com.locationvoiture.backend.entity.Paiement;
import com.locationvoiture.backend.entity.StatutPaiement;
import com.locationvoiture.backend.exception.ResourceNotFoundException;
import com.locationvoiture.backend.repository.ContratRepository;
import com.locationvoiture.backend.repository.PaiementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PaiementService {
    
    private final PaiementRepository paiementRepository;
    private final ContratRepository contratRepository;
    
    public List<PaiementDTO> getAllPaiements() {
        return paiementRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public PaiementDTO getPaiementById(Long id) {
        Paiement paiement = paiementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement non trouvé avec l'ID: " + id));
        return convertToDTO(paiement);
    }
    
    public List<PaiementDTO> getPaiementsByContrat(Long idContrat) {
        Contrat contrat = contratRepository.findById(idContrat)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat non trouvé"));
        return paiementRepository.findByContrat(contrat).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<PaiementDTO> getPaiementsByStatut(StatutPaiement statut) {
        return paiementRepository.findByStatut(statut).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public PaiementDTO createPaiement(PaiementDTO paiementDTO) {
        Contrat contrat = contratRepository.findById(paiementDTO.getIdContrat())
                .orElseThrow(() -> new ResourceNotFoundException("Contrat non trouvé"));
        
        Paiement paiement = new Paiement();
        paiement.setContrat(contrat);
        paiement.setMontant(paiementDTO.getMontant());
        paiement.setModePaiement(paiementDTO.getModePaiement());
        paiement.setStatut(StatutPaiement.EN_ATTENTE);
        
        Paiement savedPaiement = paiementRepository.save(paiement);
        return convertToDTO(savedPaiement);
    }
    
    public PaiementDTO updatePaiement(Long id, PaiementDTO paiementDTO) {
        Paiement paiement = paiementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement non trouvé avec l'ID: " + id));
        
        paiement.setMontant(paiementDTO.getMontant());
        paiement.setModePaiement(paiementDTO.getModePaiement());
        paiement.setStatut(paiementDTO.getStatut());
        
        Paiement updatedPaiement = paiementRepository.save(paiement);
        return convertToDTO(updatedPaiement);
    }
    
    public void validerPaiement(Long id) {
        Paiement paiement = paiementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement non trouvé avec l'ID: " + id));
        paiement.setStatut(StatutPaiement.VALIDE);
        paiementRepository.save(paiement);
    }
    
    public void refuserPaiement(Long id) {
        Paiement paiement = paiementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement non trouvé avec l'ID: " + id));
        paiement.setStatut(StatutPaiement.REFUSE);
        paiementRepository.save(paiement);
    }
    
    public void deletePaiement(Long id) {
        if (!paiementRepository.existsById(id)) {
            throw new ResourceNotFoundException("Paiement non trouvé avec l'ID: " + id);
        }
        paiementRepository.deleteById(id);
    }
    
    private PaiementDTO convertToDTO(Paiement paiement) {
        PaiementDTO dto = new PaiementDTO();
        dto.setIdPaiement(paiement.getIdPaiement());
        dto.setIdContrat(paiement.getContrat().getIdContrat());
        dto.setMontant(paiement.getMontant());
        dto.setDatePaiement(paiement.getDatePaiement());
        dto.setModePaiement(paiement.getModePaiement());
        dto.setStatut(paiement.getStatut());
        
        // Informations supplémentaires
        dto.setNomUtilisateur(paiement.getContrat().getUtilisateur().getNom());
        dto.setPrenomUtilisateur(paiement.getContrat().getUtilisateur().getPrenom());
        
        return dto;
    }
}