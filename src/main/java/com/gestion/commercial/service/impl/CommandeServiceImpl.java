package com.gestion.commercial.service.impl;

import com.gestion.commercial.dto.ClientDTO;
import com.gestion.commercial.dto.CommandeDTO;
import com.gestion.commercial.dto.LigneCommandeDTO;
import com.gestion.commercial.dto.ProduitDTO;
import com.gestion.commercial.entity.*;
import com.gestion.commercial.exception.BusinessException;
import com.gestion.commercial.exception.ResourceNotFoundException;
import com.gestion.commercial.repository.ClientRepository;
import com.gestion.commercial.repository.CommandeRepository;
import com.gestion.commercial.service.CommandeService;
import com.gestion.commercial.service.HistoriqueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CommandeServiceImpl implements CommandeService {

    private final CommandeRepository commandeRepository;
    private final ClientRepository clientRepository;
    private final ProduitServiceImpl produitService;
    private final HistoriqueService historiqueService;

    @Override
    @Transactional(readOnly = true)
    public Page<CommandeDTO.Response> findAll(Pageable pageable) {
        return commandeRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public CommandeDTO.Response findById(Long id) {
        return toResponse(getCommandeOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CommandeDTO.Response> findByClient(Long clientId, Pageable pageable) {
        return commandeRepository.findByClientId(clientId, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CommandeDTO.Response> findByStatut(StatutCommande statut, Pageable pageable) {
        return commandeRepository.findByStatut(statut, pageable).map(this::toResponse);
    }

    @Override
    public CommandeDTO.Response create(CommandeDTO.Request request) {
        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", request.getClientId()));
        if (!client.isActif()) {
            throw new BusinessException("Le client est inactif");
        }

        Commande commande = Commande.builder()
                .numero(genererNumero())
                .client(client)
                .dateLivraisonPrevue(request.getDateLivraisonPrevue())
                .commentaire(request.getCommentaire())
                .build();

        List<LigneCommande> lignes = buildLignes(request.getLignes(), commande);
        commande.setLignesCommande(lignes);
        commande.calculerMontants();

        commande = commandeRepository.save(commande);
        historiqueService.enregistrer("COMMANDE", commande.getId(), "CREATION",
                "Commande " + commande.getNumero() + " créée pour " + client.getNom());
        return toResponse(commande);
    }

    @Override
    public CommandeDTO.Response update(Long id, CommandeDTO.Request request) {
        Commande commande = getCommandeOrThrow(id);
        if (commande.getStatut() != StatutCommande.EN_ATTENTE) {
            throw new BusinessException("Seules les commandes EN_ATTENTE peuvent être modifiées");
        }

        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", request.getClientId()));

        commande.setClient(client);
        commande.setDateLivraisonPrevue(request.getDateLivraisonPrevue());
        commande.setCommentaire(request.getCommentaire());
        commande.getLignesCommande().clear();

        List<LigneCommande> lignes = buildLignes(request.getLignes(), commande);
        commande.getLignesCommande().addAll(lignes);
        commande.calculerMontants();

        commande = commandeRepository.save(commande);
        historiqueService.enregistrer("COMMANDE", id, "MODIFICATION", "Modification de la commande");
        return toResponse(commande);
    }

    @Override
    public CommandeDTO.Response changerStatut(Long id, CommandeDTO.ChangerStatut request) {
        Commande commande = getCommandeOrThrow(id);
        validerTransitionStatut(commande.getStatut(), request.getNouveauStatut());
        commande.setStatut(request.getNouveauStatut());
        if (request.getCommentaire() != null) {
            commande.setCommentaire(commande.getCommentaire() + " | " + request.getCommentaire());
        }
        commande = commandeRepository.save(commande);
        historiqueService.enregistrer("COMMANDE", id, "CHANGEMENT_STATUT",
                "Statut changé vers: " + request.getNouveauStatut());
        return toResponse(commande);
    }

    @Override
    public CommandeDTO.Response valider(Long id) {
        Commande commande = getCommandeOrThrow(id);
        if (commande.getStatut() != StatutCommande.EN_ATTENTE && commande.getStatut() != StatutCommande.EN_COURS) {
            throw new BusinessException("Cette commande ne peut pas être validée dans son état actuel");
        }

        // Vérifier et décrémenter le stock
        for (LigneCommande ligne : commande.getLignesCommande()) {
            Produit produit = ligne.getProduit();
            if (produit.getStockDisponible() < ligne.getQuantite()) {
                throw new BusinessException("Stock insuffisant pour le produit: " + produit.getNom() +
                        " (disponible: " + produit.getStockDisponible() + ", demandé: " + ligne.getQuantite() + ")");
            }
            produit.setStockDisponible(produit.getStockDisponible() - ligne.getQuantite());
        }

        String username = getCurrentUsername();
        commande.setStatut(StatutCommande.VALIDEE);
        commande.setValidePar(username);
        commande.setDateValidation(LocalDateTime.now());
        commande = commandeRepository.save(commande);
        historiqueService.enregistrer("COMMANDE", id, "VALIDATION", "Validée par: " + username);
        return toResponse(commande);
    }

    @Override
    public void annuler(Long id, String raison) {
        Commande commande = getCommandeOrThrow(id);
        if (commande.getStatut() == StatutCommande.LIVREE || commande.getStatut() == StatutCommande.ANNULEE) {
            throw new BusinessException("Cette commande ne peut pas être annulée");
        }

        // Restituer le stock si déjà validée
        if (commande.getStatut() == StatutCommande.VALIDEE || commande.getStatut() == StatutCommande.EXPEDIEE) {
            for (LigneCommande ligne : commande.getLignesCommande()) {
                Produit produit = ligne.getProduit();
                produit.setStockDisponible(produit.getStockDisponible() + ligne.getQuantite());
            }
        }
        commande.setStatut(StatutCommande.ANNULEE);
        commande.setCommentaire("ANNULÉE: " + raison);
        commandeRepository.save(commande);
        historiqueService.enregistrer("COMMANDE", id, "ANNULATION", "Annulée: " + raison);
    }

    @Override
    public void delete(Long id) {
        Commande commande = getCommandeOrThrow(id);
        if (commande.getStatut() != StatutCommande.EN_ATTENTE && commande.getStatut() != StatutCommande.ANNULEE) {
            throw new BusinessException("Seules les commandes EN_ATTENTE ou ANNULEE peuvent être supprimées");
        }
        commandeRepository.delete(commande);
        historiqueService.enregistrer("COMMANDE", id, "SUPPRESSION", "Suppression de la commande");
    }

    private List<LigneCommande> buildLignes(List<com.gestion.commercial.dto.LigneCommandeDTO.Request> lignesReq, Commande commande) {
        return lignesReq.stream().map(req -> {
            Produit produit = produitService.getProduitOrThrow(req.getProduitId());
            if (!produit.isActif()) {
                throw new BusinessException("Le produit '" + produit.getNom() + "' n'est plus disponible");
            }
            return LigneCommande.builder()
                    .commande(commande)
                    .produit(produit)
                    .quantite(req.getQuantite())
                    .prixUnitaire(produit.getPrixUnitaire())
                    .remise(req.getRemise())
                    .tauxTva(produit.getTauxTva())
                    .build();
        }).toList();
    }

    private void validerTransitionStatut(StatutCommande actuel, StatutCommande nouveau) {
        boolean valide = switch (actuel) {
            case EN_ATTENTE -> nouveau == StatutCommande.EN_COURS || nouveau == StatutCommande.ANNULEE;
            case EN_COURS -> nouveau == StatutCommande.VALIDEE || nouveau == StatutCommande.ANNULEE;
            case VALIDEE -> nouveau == StatutCommande.EXPEDIEE || nouveau == StatutCommande.ANNULEE;
            case EXPEDIEE -> nouveau == StatutCommande.LIVREE;
            default -> false;
        };
        if (!valide) {
            throw new BusinessException("Transition de statut invalide: " + actuel + " → " + nouveau);
        }
    }

    private String genererNumero() {
        String prefix = "CMD-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM")) + "-";
        return commandeRepository.findLastNumero(prefix)
                .map(last -> {
                    int num = Integer.parseInt(last.substring(last.lastIndexOf('-') + 1));
                    return prefix + String.format("%04d", num + 1);
                })
                .orElse(prefix + "0001");
    }

    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "system";
    }

    private Commande getCommandeOrThrow(Long id) {
        return commandeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande", id));
    }

    CommandeDTO.Response toResponse(Commande c) {
        CommandeDTO.Response dto = new CommandeDTO.Response();
        dto.setId(c.getId());
        dto.setNumero(c.getNumero());

        ClientDTO.Summary clientSummary = new ClientDTO.Summary();
        clientSummary.setId(c.getClient().getId());
        clientSummary.setNom(c.getClient().getNom());
        clientSummary.setPrenom(c.getClient().getPrenom());
        clientSummary.setEmail(c.getClient().getEmail());
        dto.setClient(clientSummary);

        dto.setDateCommande(c.getDateCommande());
        dto.setDateLivraisonPrevue(c.getDateLivraisonPrevue());
        dto.setDateLivraisonEffective(c.getDateLivraisonEffective());
        dto.setStatut(c.getStatut());
        dto.setStatutLibelle(c.getStatut().getLibelle());
        dto.setMontantHT(c.getMontantHT());
        dto.setMontantTVA(c.getMontantTVA());
        dto.setMontantTTC(c.getMontantTTC());
        dto.setCommentaire(c.getCommentaire());
        dto.setValidePar(c.getValidePar());
        dto.setDateValidation(c.getDateValidation());
        dto.setCreatedAt(c.getCreatedAt());
        dto.setUpdatedAt(c.getUpdatedAt());

        dto.setLignes(c.getLignesCommande().stream().map(l -> {
            LigneCommandeDTO.Response lr = new LigneCommandeDTO.Response();
            lr.setId(l.getId());
            ProduitDTO.Summary ps = new ProduitDTO.Summary();
            ps.setId(l.getProduit().getId());
            ps.setReference(l.getProduit().getReference());
            ps.setNom(l.getProduit().getNom());
            ps.setPrixUnitaire(l.getProduit().getPrixUnitaire());
            ps.setStockDisponible(l.getProduit().getStockDisponible());
            lr.setProduit(ps);
            lr.setQuantite(l.getQuantite());
            lr.setPrixUnitaire(l.getPrixUnitaire());
            lr.setRemise(l.getRemise());
            lr.setTauxTva(l.getTauxTva());
            lr.setMontantHT(l.getMontantHT());
            lr.setMontantTVA(l.getMontantTVA());
            lr.setMontantTTC(l.getMontantTTC());
            return lr;
        }).toList());

        return dto;
    }
}
