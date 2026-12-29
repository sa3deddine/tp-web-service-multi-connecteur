# Web Service Multi Connecteur – TP de synthèse

**Sara Berrada**

Microservice bancaire avec une seule couche métier et une seule base H2, exposés par REST, GraphQL, SOAP et gRPC. Projet reconstruit à partir du sujet du TP, sans dépendance au dépôt Git initial. Données fictives et service local d'apprentissage, sans authentification : ne pas utiliser en production.

## 1. Démarrage dans IntelliJ

- JDK 17 ou 21, Maven, connexion Internet. Pas besoin de Docker.
- Décompresser le ZIP et ouvrir le dossier bank-service-multi-connector contenant pom.xml.
- Attendre la synchronisation Maven. Dans la fenêtre Maven, lancer Lifecycle > clean puis install (ou compile). **Obligatoire** pour générer les classes Java gRPC depuis src/main/proto/bank.proto. Si elles apparaissent en rouge, recharger Maven après le build.
- Lancer MultiConnectorApplication.java (src/main/java).
- Serveur HTTP : 8095, gRPC : 4444. Si un port est occupé, changer server.port ou grpc.server.port dans application.properties (adapter les URL des tests).

Spring Boot 3.2.12, Java 17, Spring Data JPA, Spring GraphQL, springdoc 2.5.0, Apache CXF 4.0.5, gRPC Java 1.63.0, Protobuf 3.25.3. Le serveur gRPC est enregistré comme bean natif plutôt que le starter net.devh de l'énoncé. Maven génère les stubs sous target/generated-sources (ne pas les copier dans src). Les noms des RPC et le proto sont ceux du sujet.

## 2. Données initiales

| Identité | Username | RIB | Solde | Statut |
|---|---|---|---:|---|
| CIN001 | amina | RIB001 | 5000 | OPENED |
| CIN002 | youssef | RIB002 | 2000 | OPENED |
| CIN002 | youssef | RIB003 | 1000 | BLOCKED |

Utilisateur supplémentaire : agent (agent guichet). Les données sont réinitialisées à chaque redémarrage.

H2 : http://localhost:8095/h2
JDBC URL : jdbc:h2:mem:bankdb ; User : sa ; Password : vide.
Exécuter les requêtes de tests/verification.sql. USER est entre guillemets car c'est un mot réservé SQL.

## 3. Tester REST

Swagger : http://localhost:8095/api/rest/docs-ui
OpenAPI : http://localhost:8095/api/rest/docs

Importer postman/TP_Multi_Connecteur.postman_collection.json dans Postman.
Tester GET http://localhost:8095/api/rest/customer/all puis GET /api/rest/bank/all.
Pour le virement, POST http://localhost:8095/api/rest/transaction/create :

```json
{"ribFrom":"RIB001","ribTo":"RIB002","amount":100,"username":"agent"}
```

Attendu : HTTP 201, message Virement effectué, deux transactions DEBIT/CREDIT, soldes 4900 et 2100 si le virement est le premier. Tester GET /api/rest/transaction?rib=RIB001. Un virement vers RIB003 doit échouer (HTTP 400).
On peut également tester création/modification/suppression de clients, lecture/création de comptes et historique filtré par dates ISO.

## 4. Tester GraphQL

http://localhost:8095/graphiql?path=/graphql
Copier dans GraphiQL :

```graphql
{ customers { identityRef firstname lastname }
  bankAccounts { rib amount accountStatus } }
```

Le fichier tests/graphql.graphql contient aussi la mutation de virement et l'historique.

## 5. Tester SOAP

WSDL : http://localhost:8095/api/soap/BankService?wsdl
Dans SoapUI, créer un projet SOAP avec cette URL puis exécuter customers.
Alternative : importer la collection Postman, requête SOAP - customers.
Le fichier tests/soap-customers.xml contient l'enveloppe XML d'exemple.

## 6. Tester gRPC

Dans Postman : New > gRPC. Serveur localhost:4444 (sans TLS), activer la découverte via Server Reflection, ou importer src/main/proto/bank.proto. Choisir BankService/customers et envoyer {}.
Les dix RPC sont définis dans bank.proto. Pour une CLI grpcurl installée localement :

```powershell
grpcurl -plaintext localhost:4444 list
grpcurl -plaintext -d '{}' localhost:4444 BankService/customers
```

Le gRPC expose les mêmes données métier que les autres connecteurs.

## 7. Architecture et règles métier

- DAO : Spring Data JPA, quatre tables (USER, CUSTOMER, BANK_ACCOUNT, BANK_ACCOUNT_TRANSACTION).
- Métier : interfaces ICustomerService, IBankAccountService, ITransactionService et BankService, communs aux quatre APIs.
- Présentation : contrôleurs GraphQL, REST, SOAP, gRPC.
- RIB, identité et username uniques ; comptes fermés ou bloqués interdits pour les virements ; solde strictement supérieur au montant ; montant positif ; débit/crédit dans une transaction SQL atomique ; verrouillage des deux comptes pour éviter les mises à jour concurrentes.
- La suppression est refusée si le client a encore un compte ou des transactions, afin de préserver les références.

## 8. Remise GitHub

Dans IntelliJ : VCS > Share Project on GitHub, nom du dépôt bank-service-multi-connector. Ne pas inclure target, déjà ignoré. Envoyer le lien au professeur après vérification des quatre connecteurs.
