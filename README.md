# SmartStock

## Lancer
1. Serveur : `cd smartstock-mcp-server && mvn spring-boot:run`   (port 8081, MCP sur /mcp)
2. Inspector : `npx @modelcontextprotocol/inspector` -> Transport "Streamable HTTP", URL `http://localhost:8081/mcp` -> Connect -> Tools > List Tools (captures à rendre)
3. Client : `export OPENAI_API_KEY=sk-...` puis `cd smartstock-mcp-client && mvn spring-boot:run`
4. Chat : http://localhost:8080  — ou :
   `curl -X POST localhost:8080/api/chat -H "Content-Type: application/json" -d '{"message":"Combien de souris sans fil ?","conversationId":"c1"}'`

## Scénarios de démonstration
1. « Combien de souris sans fil reste-t-il ? »
2. « J'ai vendu 3 claviers réf. CLV-102. »
3. « Quels produits sont en rupture ? Commande-les. »
4. « J'ai vendu 500 claviers réf. CLV-101. » (refus)
5. « Quelle est la valeur de mon stock ? »

Base H2 : http://localhost:8081/h2-console  (jdbc:h2:mem:smartstock)
# SmartStock-assistant-IA-de-gestion-de-stock-d-un-magasin-de-mat-riel-informatique
