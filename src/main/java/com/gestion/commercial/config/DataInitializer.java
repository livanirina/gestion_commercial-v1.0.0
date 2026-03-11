package com.gestion.commercial.config;

import com.gestion.commercial.entity.*;
import com.gestion.commercial.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final ClientRepository clientRepository;
    private final ProduitRepository produitRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (utilisateurRepository.count() == 0) {
            log.info("Initialisation des données de test...");

            // Créer utilisateurs
            utilisateurRepository.save(Utilisateur.builder()
                    .username("admin").password(passwordEncoder.encode("admin123"))
                    .email("admin@gestion.com").nom("Admin").prenom("Super")
                    .role(Role.ROLE_ADMIN).build());

            utilisateurRepository.save(Utilisateur.builder()
                    .username("manager").password(passwordEncoder.encode("manager123"))
                    .email("manager@gestion.com").nom("Manager").prenom("Jean")
                    .role(Role.ROLE_MANAGER).build());

            utilisateurRepository.save(Utilisateur.builder()
                    .username("user").password(passwordEncoder.encode("user123"))
                    .email("user@gestion.com").nom("Dupont").prenom("Marie")
                    .role(Role.ROLE_USER).build());

            // Créer clients
            clientRepository.save(Client.builder()
                    .nom("Martin").prenom("Pierre").email("pierre.martin@email.com")
                    .telephone("+33612345678").adresse("12 rue de la Paix")
                    .ville("Paris").codePostal("75001").pays("France").build());

            clientRepository.save(Client.builder()
                    .nom("Dubois").prenom("Sophie").email("sophie.dubois@email.com")
                    .telephone("+33698765432").adresse("5 avenue Victor Hugo")
                    .ville("Lyon").codePostal("69001").pays("France").build());

            clientRepository.save(Client.builder()
                    .nom("Société ABC").prenom("Direction").email("contact@abc-sarl.fr")
                    .telephone("+33145678901").adresse("100 boulevard Haussmann")
                    .ville("Paris").codePostal("75008").pays("France").build());

            // Créer produits
            produitRepository.save(Produit.builder()
                    .reference("PRD-001").nom("Ordinateur portable Pro").categorie("Informatique")
                    .description("Laptop 15 pouces, 16GB RAM, 512GB SSD")
                    .prixUnitaire(new BigDecimal("1299.99")).stockDisponible(50).stockMinimum(5).build());

            produitRepository.save(Produit.builder()
                    .reference("PRD-002").nom("Souris sans fil ergonomique").categorie("Informatique")
                    .prixUnitaire(new BigDecimal("49.99")).stockDisponible(200).stockMinimum(20).build());

            produitRepository.save(Produit.builder()
                    .reference("PRD-003").nom("Clavier mécanique").categorie("Informatique")
                    .prixUnitaire(new BigDecimal("89.99")).stockDisponible(3).stockMinimum(10).build());

            produitRepository.save(Produit.builder()
                    .reference("PRD-004").nom("Écran 27 pouces 4K").categorie("Informatique")
                    .prixUnitaire(new BigDecimal("449.99")).stockDisponible(30).stockMinimum(5).build());

            produitRepository.save(Produit.builder()
                    .reference("PRD-005").nom("Chaise de bureau ergonomique").categorie("Mobilier")
                    .prixUnitaire(new BigDecimal("349.00")).stockDisponible(15).stockMinimum(3).build());

            log.info("✅ Données de test initialisées avec succès!");
            log.info("👤 Comptes: admin/admin123 | manager/manager123 | user/user123");
        }
    }
}
