package tn.essat.smartstock.server.model;

import jakarta.persistence.*;
import lombok.*;

@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Produit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String reference;
    private String designation;
    private String categorie;
    private double prixVente;
    private int quantiteStock;
    private int seuilAlerte;
    @ManyToOne
    private Fournisseur fournisseur;
}
