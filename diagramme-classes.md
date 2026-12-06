# Diagramme de classes (Mermaid)

```mermaid
classDiagram
  class Fournisseur { Long id; String nom; String email; int delaiLivraisonJours }
  class Produit { Long id; String reference; String designation; String categorie; double prixVente; int quantiteStock; int seuilAlerte }
  class Mouvement { Long id; TypeMouvement type; int quantite; LocalDateTime date }
  class CommandeFournisseur { Long id; int quantite; StatutCommande statut; LocalDateTime dateCommande }
  class TypeMouvement { <<enumeration>> ENTREE SORTIE }
  class StatutCommande { <<enumeration>> EN_ATTENTE RECUE }
  class StockService { rechercher() vendre() produitsEnAlerte() commander() receptionner() valeurParCategorie() }
  class StockTools { <<MCP>> rechercherProduits() enregistrerVente() produitsEnAlerte() passerCommande() receptionnerCommande() valeurStock() }
  Fournisseur "1" <-- "*" Produit
  Produit "1" <-- "*" Mouvement
  Produit "1" <-- "*" CommandeFournisseur
  Mouvement --> TypeMouvement
  CommandeFournisseur --> StatutCommande
  StockTools --> StockService
  StockService --> Produit
```

## Architecture

```mermaid
flowchart LR
  U[Navigateur] -->|POST /api/chat| C[smartstock-mcp-client :8080<br/>ChatClient + LLM + mémoire]
  C -->|API LLM| L[(LLM)]
  C -->|MCP Streamable HTTP /mcp| S[smartstock-mcp-server :8081<br/>@McpTool -> Service -> JPA]
  S --> DB[(H2)]
```
