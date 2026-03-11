package com.gestion.commercial.service.impl;

import com.gestion.commercial.dto.CommandeDTO;
import com.gestion.commercial.dto.FactureDTO;
import com.gestion.commercial.entity.*;
import com.gestion.commercial.exception.BusinessException;
import com.gestion.commercial.exception.ResourceNotFoundException;
import com.gestion.commercial.repository.CommandeRepository;
import com.gestion.commercial.repository.FactureRepository;
import com.gestion.commercial.service.FactureService;
import com.gestion.commercial.service.HistoriqueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FactureServiceImpl implements FactureService {

    private final FactureRepository factureRepository;
    private final CommandeRepository commandeRepository;
    private final CommandeServiceImpl commandeService;
    private final HistoriqueService historiqueService;

    @Override
    @Transactional(readOnly = true)
    public Page<FactureDTO.Response> findAll(Pageable pageable) {
        return factureRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public FactureDTO.Response findById(Long id) {
        return toResponse(getFactureOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public FactureDTO.Response findByCommande(Long commandeId) {
        return factureRepository.findByCommandeId(commandeId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Facture pour commande", commandeId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FactureDTO.Response> findByStatut(StatutFacture statut, Pageable pageable) {
        return factureRepository.findByStatut(statut, pageable).map(this::toResponse);
    }

    @Override
    public FactureDTO.Response create(FactureDTO.Request request) {
        Commande commande = commandeRepository.findById(request.getCommandeId())
                .orElseThrow(() -> new ResourceNotFoundException("Commande", request.getCommandeId()));

        if (commande.getStatut() != StatutCommande.VALIDEE && commande.getStatut() != StatutCommande.LIVREE) {
            throw new BusinessException("La commande doit être VALIDEE ou LIVREE pour générer une facture");
        }
        if (factureRepository.existsByCommandeId(request.getCommandeId())) {
            throw new BusinessException("Une facture existe déjà pour cette commande");
        }

        Facture facture = Facture.builder()
                .numero(genererNumero())
                .commande(commande)
                .dateEcheance(request.getDateEcheance())
                .montantHT(commande.getMontantHT())
                .montantTVA(commande.getMontantTVA())
                .montantTTC(commande.getMontantTTC())
                .notes(request.getNotes())
                .modePaiement(request.getModePaiement())
                .build();

        facture = factureRepository.save(facture);
        historiqueService.enregistrer("FACTURE", facture.getId(), "CREATION",
                "Facture " + facture.getNumero() + " créée");
        return toResponse(facture);
    }

    @Override
    public FactureDTO.Response enregistrerPaiement(Long id, FactureDTO.Paiement paiement) {
        Facture facture = getFactureOrThrow(id);
        if (facture.getStatut() == StatutFacture.PAYEE || facture.getStatut() == StatutFacture.ANNULEE) {
            throw new BusinessException("Cette facture ne peut plus recevoir de paiement");
        }

        BigDecimal montantRestant = facture.getMontantRestant();
        if (paiement.getMontant().compareTo(montantRestant) > 0) {
            throw new BusinessException("Le montant payé (" + paiement.getMontant() +
                    ") dépasse le montant restant (" + montantRestant + ")");
        }

        BigDecimal nouveauMontantPaye = facture.getMontantPaye().add(paiement.getMontant());
        facture.setMontantPaye(nouveauMontantPaye);
        facture.setModePaiement(paiement.getModePaiement());

        if (nouveauMontantPaye.compareTo(facture.getMontantTTC()) >= 0) {
            facture.setStatut(StatutFacture.PAYEE);
            facture.setDatePaiement(paiement.getDatePaiement() != null ? paiement.getDatePaiement() : LocalDate.now());
        }

        facture = factureRepository.save(facture);
        historiqueService.enregistrer("FACTURE", id, "PAIEMENT",
                "Paiement de " + paiement.getMontant() + " enregistré");
        return toResponse(facture);
    }

    @Override
    public FactureDTO.Response emettre(Long id) {
        Facture facture = getFactureOrThrow(id);
        if (facture.getStatut() != StatutFacture.BROUILLON) {
            throw new BusinessException("Seules les factures BROUILLON peuvent être émises");
        }
        facture.setStatut(StatutFacture.EMISE);
        facture = factureRepository.save(facture);
        historiqueService.enregistrer("FACTURE", id, "EMISSION", "Facture émise");
        return toResponse(facture);
    }

    @Override
    public void annuler(Long id) {
        Facture facture = getFactureOrThrow(id);
        if (facture.getStatut() == StatutFacture.PAYEE) {
            throw new BusinessException("Une facture payée ne peut pas être annulée");
        }
        facture.setStatut(StatutFacture.ANNULEE);
        factureRepository.save(facture);
        historiqueService.enregistrer("FACTURE", id, "ANNULATION", "Facture annulée");
    }

    @Override
    @Transactional(readOnly = true)
    public List<FactureDTO.Response> findEnRetard() {
        return factureRepository.findFacturesEnRetard(LocalDate.now())
                .stream().map(this::toResponse).toList();
    }

    private String genererNumero() {
        String prefix = "FAC-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM")) + "-";
        return factureRepository.findLastNumero(prefix)
                .map(last -> {
                    int num = Integer.parseInt(last.substring(last.lastIndexOf('-') + 1));
                    return prefix + String.format("%04d", num + 1);
                })
                .orElse(prefix + "0001");
    }

    private Facture getFactureOrThrow(Long id) {
        return factureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Facture", id));
    }

    private FactureDTO.Response toResponse(Facture f) {
        FactureDTO.Response dto = new FactureDTO.Response();
        dto.setId(f.getId());
        dto.setNumero(f.getNumero());

        CommandeDTO.Summary cmdSummary = new CommandeDTO.Summary();
        cmdSummary.setId(f.getCommande().getId());
        cmdSummary.setNumero(f.getCommande().getNumero());
        cmdSummary.setClientNom(f.getCommande().getClient().getNom() + " " + f.getCommande().getClient().getPrenom());
        cmdSummary.setDateCommande(f.getCommande().getDateCommande());
        cmdSummary.setStatut(f.getCommande().getStatut());
        cmdSummary.setMontantTTC(f.getCommande().getMontantTTC());
        dto.setCommande(cmdSummary);

        dto.setDateFacture(f.getDateFacture());
        dto.setDateEcheance(f.getDateEcheance());
        dto.setDatePaiement(f.getDatePaiement());
        dto.setStatut(f.getStatut());
        dto.setStatutLibelle(f.getStatut().getLibelle());
        dto.setMontantHT(f.getMontantHT());
        dto.setMontantTVA(f.getMontantTVA());
        dto.setMontantTTC(f.getMontantTTC());
        dto.setMontantPaye(f.getMontantPaye());
        dto.setMontantRestant(f.getMontantRestant());
        dto.setModePaiement(f.getModePaiement());
        dto.setNotes(f.getNotes());
        dto.setCreatedAt(f.getCreatedAt());
        return dto;
    }
}
