package tn.essat.smartstock.server.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.essat.smartstock.server.model.*;

public interface CommandeRepository extends JpaRepository<CommandeFournisseur, Long> {
    Optional<CommandeFournisseur> findFirstByProduitAndStatut(Produit produit, StatutCommande statut);
}
