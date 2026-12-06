package tn.essat.smartstock.server.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Entity @Getter @Setter @NoArgsConstructor
public class Mouvement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private Produit produit;
    @Enumerated(EnumType.STRING)
    private TypeMouvement type;
    private int quantite;
    private LocalDateTime date = LocalDateTime.now();

    public Mouvement(Produit produit, TypeMouvement type, int quantite) {
        this.produit = produit;
        this.type = type;
        this.quantite = quantite;
    }
}
