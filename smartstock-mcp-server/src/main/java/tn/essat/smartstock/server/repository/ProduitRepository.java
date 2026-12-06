package tn.essat.smartstock.server.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.essat.smartstock.server.model.Produit;

public interface ProduitRepository extends JpaRepository<Produit, Long> {
    Optional<Produit> findByReferenceIgnoreCase(String reference);

    @Query("select p from Produit p where p.quantiteStock <= p.seuilAlerte")
    List<Produit> findEnAlerte();
}
