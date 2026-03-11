package com.gestion.commercial.service.impl;

import com.gestion.commercial.dto.ClientDTO;
import com.gestion.commercial.entity.Client;
import com.gestion.commercial.exception.BusinessException;
import com.gestion.commercial.exception.ResourceNotFoundException;
import com.gestion.commercial.repository.ClientRepository;
import com.gestion.commercial.service.ClientService;
import com.gestion.commercial.service.HistoriqueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final HistoriqueService historiqueService;

    @Override
    @Transactional(readOnly = true)
    public Page<ClientDTO.Response> findAll(Pageable pageable) {
        return clientRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClientDTO.Response> findActifs(Pageable pageable) {
        return clientRepository.findByActif(true, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ClientDTO.Response findById(Long id) {
        return toResponse(getClientOrThrow(id));
    }

    @Override
    public ClientDTO.Response create(ClientDTO.Request request) {
        if (clientRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Un client avec l'email '" + request.getEmail() + "' existe déjà");
        }
        Client client = Client.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .email(request.getEmail())
                .telephone(request.getTelephone())
                .adresse(request.getAdresse())
                .ville(request.getVille())
                .codePostal(request.getCodePostal())
                .pays(request.getPays())
                .build();
        client = clientRepository.save(client);
        historiqueService.enregistrer("CLIENT", client.getId(), "CREATION",
                "Création du client: " + client.getNom() + " " + client.getPrenom());
        log.info("Client créé: id={}", client.getId());
        return toResponse(client);
    }

    @Override
    public ClientDTO.Response update(Long id, ClientDTO.Request request) {
        Client client = getClientOrThrow(id);
        if (!client.getEmail().equals(request.getEmail()) && clientRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("L'email '" + request.getEmail() + "' est déjà utilisé");
        }
        client.setNom(request.getNom());
        client.setPrenom(request.getPrenom());
        client.setEmail(request.getEmail());
        client.setTelephone(request.getTelephone());
        client.setAdresse(request.getAdresse());
        client.setVille(request.getVille());
        client.setCodePostal(request.getCodePostal());
        client.setPays(request.getPays());
        client = clientRepository.save(client);
        historiqueService.enregistrer("CLIENT", id, "MODIFICATION", "Modification du client");
        return toResponse(client);
    }

    @Override
    public void delete(Long id) {
        Client client = getClientOrThrow(id);
        long nbCommandes = clientRepository.countCommandesByClientId(id);
        if (nbCommandes > 0) {
            throw new BusinessException("Impossible de supprimer ce client: il a " + nbCommandes + " commande(s) associée(s)");
        }
        clientRepository.delete(client);
        historiqueService.enregistrer("CLIENT", id, "SUPPRESSION", "Suppression du client: " + client.getNom());
    }

    @Override
    public void desactiver(Long id) {
        Client client = getClientOrThrow(id);
        client.setActif(false);
        clientRepository.save(client);
        historiqueService.enregistrer("CLIENT", id, "DESACTIVATION", "Désactivation du client");
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClientDTO.Response> rechercher(String search, Pageable pageable) {
        return clientRepository.rechercherClients(search, pageable).map(this::toResponse);
    }

    private Client getClientOrThrow(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
    }

    private ClientDTO.Response toResponse(Client client) {
        ClientDTO.Response dto = new ClientDTO.Response();
        dto.setId(client.getId());
        dto.setNom(client.getNom());
        dto.setPrenom(client.getPrenom());
        dto.setEmail(client.getEmail());
        dto.setTelephone(client.getTelephone());
        dto.setAdresse(client.getAdresse());
        dto.setVille(client.getVille());
        dto.setCodePostal(client.getCodePostal());
        dto.setPays(client.getPays());
        dto.setActif(client.isActif());
        dto.setNombreCommandes(client.getCommandes().size());
        dto.setCreatedAt(client.getCreatedAt());
        dto.setUpdatedAt(client.getUpdatedAt());
        return dto;
    }
}
