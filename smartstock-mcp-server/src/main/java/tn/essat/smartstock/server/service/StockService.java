package tn.essat.smartstock.server.service;

import java.text.Normalizer;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.essat.smartstock.server.model.*;
import tn.essat.smartstock.server.repository.*;

/** Couche métier : toutes les règles de gestion sont ici, jamais dans les outils MCP. */
@Service
@Transactional
@RequiredArgsConstructor
public class StockService {

    private final ProduitRepository produits;
    private final MouvementRepository mouvements;
    private final CommandeRepository commandes;

    private static String norm(String s) {
        if (s == null) return "";
        String t = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase().trim();
        return t.replaceAll("(?<=\\w)s\\b", ""); // "claviers" -> "clavier"
    }

    public List<Produit> rechercher(String motCle, String categorie) {
        String[] mots = norm(motCle).split("\\s+");
        String cat = norm(categorie);
        return produits.findAll().stream().filter(p -> {
            String texte = norm(p.getReference() + " " + p.getDesignation() + " " + p.getCategorie());
            boolean okMots = Arrays.stream(mots).filter(m -> !m.isBlank()).allMatch(texte::contains);
            boolean okCat = cat.isBlank() || norm(p.getCategorie()).contains(cat);
            return okMots && okCat;
        }).toList();
    }

    private Produit trouver(String reference) {
        return produits.findByReferenceIgnoreCase(reference == null ? "" : reference.trim())
                .orElseThrow(() -> new BusinessException("Produit introuvable : référence '" + reference + "'."));
    }

    public Produit vendre(String reference, int quantite) {
        if (quantite <= 0) throw new BusinessException("La quantité doit être strictement positive.");
        Produit p = trouver(reference);
        if (quantite > p.getQuantiteStock())
            throw new BusinessException("Vente refusée : " + quantite + " demandé(s) pour "
                    + p.getReference() + " mais seulement " + p.getQuantiteStock() + " en stock.");
        p.setQuantiteStock(p.getQuantiteStock() - quantite);
        mouvements.save(new Mouvement(p, TypeMouvement.SORTIE, quantite));
        return p;
    }

    public List<Produit> produitsEnAlerte() { return produits.findEnAlerte(); }

    public CommandeFournisseur commander(String reference, Integer quantite) {
        Produit p = trouver(reference);
        if (commandes.findFirstByProduitAndStatut(p, StatutCommande.EN_ATTENTE).isPresent())
            throw new BusinessException("Une commande EN_ATTENTE existe déjà pour " + p.getReference() + ".");
        int q = (quantite != null) ? quantite : Math.max(p.getSeuilAlerte() * 2 - p.getQuantiteStock(), p.getSeuilAlerte());
        if (q <= 0) throw new BusinessException("La quantité commandée doit être strictement positive.");
        return commandes.save(new CommandeFournisseur(p, q));
    }

    public CommandeFournisseur receptionner(String reference) {
        Produit p = trouver(reference);
        CommandeFournisseur c = commandes.findFirstByProduitAndStatut(p, StatutCommande.EN_ATTENTE)
                .orElseThrow(() -> new BusinessException("Aucune commande EN_ATTENTE pour " + p.getReference() + "."));
        c.setStatut(StatutCommande.RECUE);
        p.setQuantiteStock(p.getQuantiteStock() + c.getQuantite());
        mouvements.save(new Mouvement(p, TypeMouvement.ENTREE, c.getQuantite()));
        return c;
    }

    /** Valeur par catégorie (prixVente x quantité). */
    public Map<String, Double> valeurParCategorie() {
        return produits.findAll().stream().collect(Collectors.groupingBy(
                Produit::getCategorie, TreeMap::new,
                Collectors.summingDouble(p -> p.getPrixVente() * p.getQuantiteStock())));
    }
}
