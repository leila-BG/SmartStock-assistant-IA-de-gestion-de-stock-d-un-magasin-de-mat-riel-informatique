package tn.essat.smartstock.server.tool;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;
import tn.essat.smartstock.server.model.*;
import tn.essat.smartstock.server.service.*;

/** Façade MCP : chaque méthode = un outil découvrable par le LLM. Délègue au service. */
@Component
@RequiredArgsConstructor
public class StockTools {

    private final StockService service;

    private static String ligne(Produit p) {
        return "- %s | %s | %s | %.2f TND | stock=%d (seuil %d) | fournisseur: %s"
                .formatted(p.getReference(), p.getDesignation(), p.getCategorie(), p.getPrixVente(),
                        p.getQuantiteStock(), p.getSeuilAlerte(),
                        p.getFournisseur() != null ? p.getFournisseur().getNom() : "n/a");
    }

    @McpTool(name = "rechercherProduits",
             description = "Recherche des produits par mot-clé (désignation/référence) et/ou catégorie, et renvoie la quantité en stock.")
    public String rechercherProduits(
            @McpToolParam(description = "Mot-clé, ex : 'souris sans fil'. Vide pour tout lister.", required = false) String motCle,
            @McpToolParam(description = "Catégorie : Clavier, Souris, Écran, Stockage, Réseau, Périphérique, Câble, Composant.", required = false) String categorie) {
        List<Produit> res = service.rechercher(motCle, categorie);
        if (res.isEmpty()) return "Aucun produit trouvé.";
        return res.stream().map(StockTools::ligne).collect(Collectors.joining("\n"));
    }

    @McpTool(name = "enregistrerVente",
             description = "Enregistre une vente (sortie de stock) pour un produit identifié par sa référence. Refusée si le stock est insuffisant.")
    public String enregistrerVente(
            @McpToolParam(description = "Référence exacte du produit, ex : CLV-102") String reference,
            @McpToolParam(description = "Quantité vendue (entier > 0)") int quantite) {
        try {
            Produit p = service.vendre(reference, quantite);
            return "Vente enregistrée : %d x %s. Nouveau stock : %d.".formatted(quantite, p.getReference(), p.getQuantiteStock());
        } catch (BusinessException e) {
            return "ERREUR : " + e.getMessage();
        }
    }

    @McpTool(name = "produitsEnAlerte",
             description = "Liste les produits dont le stock est inférieur ou égal au seuil d'alerte (ruptures ou quasi-ruptures).")
    public String produitsEnAlerte() {
        List<Produit> res = service.produitsEnAlerte();
        if (res.isEmpty()) return "Aucun produit en alerte.";
        return res.stream().map(StockTools::ligne).collect(Collectors.joining("\n"));
    }

    @McpTool(name = "passerCommande",
             description = "Crée une commande fournisseur EN_ATTENTE pour un produit. Interdit s'il y a déjà une commande EN_ATTENTE pour ce produit.")
    public String passerCommande(
            @McpToolParam(description = "Référence du produit à commander") String reference,
            @McpToolParam(description = "Quantité à commander. Si absente, une quantité raisonnable est calculée.", required = false) Integer quantite) {
        try {
            CommandeFournisseur c = service.commander(reference, quantite);
            Fournisseur f = c.getProduit().getFournisseur();
            return "Commande #%d créée : %d x %s auprès de %s (livraison estimée : %d jours)."
                    .formatted(c.getId(), c.getQuantite(), c.getProduit().getReference(), f.getNom(), f.getDelaiLivraisonJours());
        } catch (BusinessException e) {
            return "ERREUR : " + e.getMessage();
        }
    }

    @McpTool(name = "receptionnerCommande",
             description = "Réceptionne la commande EN_ATTENTE d'un produit : la marque RECUE et augmente le stock.")
    public String receptionnerCommande(
            @McpToolParam(description = "Référence du produit dont la commande est livrée") String reference) {
        try {
            CommandeFournisseur c = service.receptionner(reference);
            return "Commande #%d reçue. Stock de %s : %d.".formatted(c.getId(), c.getProduit().getReference(), c.getProduit().getQuantiteStock());
        } catch (BusinessException e) {
            return "ERREUR : " + e.getMessage();
        }
    }

    @McpTool(name = "valeurStock",
             description = "Calcule la valeur totale du stock (prix de vente x quantité) et sa répartition par catégorie.")
    public String valeurStock() {
        Map<String, Double> m = service.valeurParCategorie();
        double total = m.values().stream().mapToDouble(Double::doubleValue).sum();
        String detail = m.entrySet().stream()
                .map(e -> "- %s : %.2f TND".formatted(e.getKey(), e.getValue()))
                .collect(Collectors.joining("\n"));
        return "Valeur totale du stock : %.2f TND\n%s".formatted(total, detail);
    }
}
