package tn.essat.smartstock.server.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Entity @Getter @Setter @NoArgsConstructor
public class CommandeFournisseur {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private Produit produit;
    private int quantite;
    @Enumerated(EnumType.STRING)
    private StatutCommande statut = StatutCommande.EN_ATTENTE;
    private LocalDateTime dateCommande = LocalDateTime.now();

    public CommandeFournisseur(Produit produit, int quantite) {
        this.produit = produit;
        this.quantite = quantite;
    }
}
