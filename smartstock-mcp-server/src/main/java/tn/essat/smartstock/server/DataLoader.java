package tn.essat.smartstock.server;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.essat.smartstock.server.model.*;
import tn.essat.smartstock.server.repository.*;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final FournisseurRepository fournisseurs;
    private final ProduitRepository produits;

    @Override
    public void run(String... args) {
        List<Fournisseur> f = fournisseurs.saveAll(List.of(
                new Fournisseur(null, "TechDistrib", "contact@techdistrib.tn", 3),
                new Fournisseur(null, "InfoPlus", "ventes@infoplus.tn", 5),
                new Fournisseur(null, "GlobalIT", "sales@globalit.com", 7),
                new Fournisseur(null, "MegaComp", "commandes@megacomp.tn", 2)));

        // reference|designation|categorie|prix|stock|seuil|indexFournisseur
        String[] data = {
            "CLV-101|Clavier filaire AZERTY|Clavier|25|18|5|0",
            "CLV-102|Clavier sans fil Logitech K270|Clavier|59|12|5|0",
            "CLV-103|Clavier mécanique RGB|Clavier|129|4|5|1",
            "SRS-201|Souris filaire USB|Souris|15|30|10|0",
            "SRS-202|Souris sans fil Logitech M185|Souris|35|9|10|0",
            "SRS-203|Souris sans fil ergonomique|Souris|89|6|4|1",
            "SRS-204|Souris gaming RGB|Souris|75|0|4|1",
            "ECR-301|Écran 24 pouces Full HD|Écran|449|8|3|2",
            "ECR-302|Écran 27 pouces QHD|Écran|799|3|3|2",
            "ECR-303|Écran 32 pouces 4K|Écran|1299|2|2|2",
            "STK-401|SSD 512 Go NVMe|Stockage|139|15|5|3",
            "STK-402|SSD 1 To NVMe|Stockage|229|7|5|3",
            "STK-403|Disque dur externe 2 To|Stockage|189|0|3|3",
            "STK-404|Clé USB 64 Go|Stockage|19|40|15|0",
            "RSX-501|Routeur WiFi 6|Réseau|199|5|3|1",
            "RSX-502|Switch 8 ports Gigabit|Réseau|89|6|3|1",
            "RSX-503|Câble RJ45 Cat6 2m|Réseau|9|50|20|0",
            "PER-601|Webcam Full HD|Périphérique|99|10|4|2",
            "PER-602|Casque audio USB|Périphérique|119|3|4|2",
            "PER-603|Imprimante laser monochrome|Périphérique|549|2|2|2",
            "CAB-701|Câble HDMI 2m|Câble|15|25|10|0",
            "CAB-702|Chargeur USB-C 65W|Câble|69|8|5|3",
            "CMP-801|Barrette RAM 16 Go DDR4|Composant|99|0|4|3",
            "CMP-802|Carte graphique RTX 4060|Composant|1599|2|2|1",
            "CMP-803|Alimentation 650W|Composant|179|5|3|3"
        };
        for (String line : data) {
            String[] t = line.split("\\|");
            produits.save(new Produit(null, t[0], t[1], t[2], Double.parseDouble(t[3]),
                    Integer.parseInt(t[4]), Integer.parseInt(t[5]), f.get(Integer.parseInt(t[6]))));
        }
    }
}
