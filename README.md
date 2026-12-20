# La Totale Architectures Micro services Spring Cloud Spring AI MCP Angular
### Auteur : Hafssa Miftah Idrissi
### Master : SDIA2
### Module : Systèmes distribués
### Année universitaire : 2026/2027

---

# Partie 1 : Micro-services Backend (Customer, EBank, Gateway, Discovery, OpenFeign, Resilience4J)

Objectifs de cette partie :
- Développer le service Customer-Service
- Développer le service EBank-Service
- Communication entre les deux services avec OpenFeign
- Fault Tolerance avec Circuit Breaker : Resilience4J
- Développer la gateway
- Développer le Discovery Service
- Tester les services Backend avec un client REST : Postman et Swagger-UI

---

#### 1.1 Création du customer Service

- Création du service Customer : un module SpringBoot avec les dépendances suivantes : SpringWeb, SpringDataJpa, H2 Database, Lombok, Eureka pour discovery, ConfigClient pour configuration, actuator pour le monitoring des micro services, MCP pour le chatbot
- Création des packages : Entites, Repository, Service, Controller
- Initialisation d'un client via CommandLineRunner annoté @Bean et exposer l'application via le port 8056 avec l'ajout de la documentation swagger.

![img.png](img.png)
![img_1.png](img_1.png)
![img_2.png](img_2.png)

---

#### 1.2 Création du ebank Service

- Création du service Ebank : un module SpringBoot avec les dépendances suivantes : SpringWeb, SpringDataJpa, H2 Database, Lombok, Eureka pour discovery, ConfigClient pour configuration, actuator pour le monitoring des micro services, MCP pour le chatbot
- Création des packages : Entites, Repository, Service, Controller, Model pour contenir les informations du customer qui seront ajoutées dans l'entité BankAccount annotée @Transient
- Initialisation des comptes via CommandLineRunner annoté @Bean et exposer l'application via le port 8057 avec l'ajout de la documentation swagger.

![img_3.png](img_3.png)
![img_4.png](img_4.png)
![img_5.png](img_5.png)

---

#### 1.3 Création du gateway Service

- Création du service gateway : un module SpringBoot avec les dépendances suivantes : Eureka pour discovery, actuator pour le monitoring des micro services, ReactiveGateway
- Création du fichier application.yml avec un routage statique des routes du customer service et ebank service

![img_6.png](img_6.png)

---

#### 1.4 Création du discovery Service

- Création du service discovery : un module SpringBoot avec les dépendances suivantes : Eureka pour discovery, actuator pour le monitoring des micro services
- Ajouter l'annotation @EnableEurekaServer
- Dans le fichier application.properties, configurer register-with-eureka et fetch-registry à false pour dire au discovery server de ne pas s'enregistrer sur lui-même
- Tester la connexion

![img_7.png](img_7.png)

---

#### 1.5 Utilisation de OpenFeign pour la communication entre services

- Configurer le routage dynamique : en créant une méthode annotée @Bean de type DiscoveryClientRouteDefinitionLocator dans ebank-serviceApplication
- Ajouter la dépendance OpenFeign
- Ajouter le package Feign dans le micro service contenant l'interface CustomerRestClient avec l'annotation @FeignClient contenant le nom du customer-service pour le trouver à l'aide du discovery service
- Dans la couche service on injecte le CustomerRestClient et on l'utilise pour accéder aux informations du customer
- Dans ebank-serviceApplication on ajoute l'annotation @EnableFeignClients
- Tester l'accès au ebank service d'après le discovery et accéder aux customers

![img_8.png](img_8.png)
![img_9.png](img_9.png)

---

#### 1.6 Utilisation de Resilience4j pour résoudre les pannes (Fault Tolerance)

- Ajouter la dépendance Resilience4j
- Dans le package Feign, dans les interfaces Rest on ajoute l'annotation @CircuitBreaker avec une méthode Fallback qui affiche un client par défaut

![img_10.png](img_10.png)

---

#### 1.7 Test des services Backend

- Les services backend ont été testés avec Swagger-UI (documentation exposée sur les ports 8056 et 8057) et avec un client REST (Postman), en passant aussi par la gateway et le discovery service (voir les captures des sections précédentes)

---
---

# Partie 2 : Agent AI avec Spring AI, MCP, Telegram et Discord

Objectifs de cette partie :
- Développer l'Agent AI basé sur Spring AI
- Exposer les fonctionnalités des micro-services via MCP
- Tester les micro-services via MCP Client
- Connecter le chatbot avec les micro-services avec MCP
- Tester le chatbot avec un client REST
- Tester le chatbot avec un client Telegram
- Tester le chatbot avec un client Discord

---

#### 2.1 Configurer le service chatbot (Agent AI basé sur Spring AI)

- Créer un service chatbot avec les dépendances : SpringWeb, OpenAI, EurekaDiscoveryClient, ConfigClient, SpringBoot actuator, Swagger
- Configurer l'api key et le port 8058
- Créer un package Controller avec une classe @RestController contenant un ChatClient

---

#### 2.2 Test du chatbot avec un client REST

- Tester avec un query=Bonjour

![img_11.png](img_11.png)
![img_12.png](img_12.png)
![img_13.png](img_13.png)

---

#### 2.3 Exposition des micro-services via MCP et connexion avec le chatbot

- Utiliser le MCP pour la connexion : ajouter la dépendance Mcp Server dans les microservices en exposant les méthodes dans le service avec @MCPTool en décrivant les tools pour le LLM et configurer le mcp avec la méthode streamable qui permet la connexion bidirectionnelle
- Ajouter la dépendance MCP client dans le micro service du chatbot et configurer en spécifiant les liens pour que le service se connecte aux serveurs mcp
- Ajouter le ToolCallbackProvider et tester

![img_14.png](img_14.png)
![img_15.png](img_15.png)
![img_16.png](img_16.png)
![img_17.png](img_17.png)

- Ajouter un System message pour limiter le contexte de réponse pour l'agent

![img_18.png](img_18.png)
![img_19.png](img_19.png)
![img_20.png](img_20.png)
![img_21.png](img_21.png)
![img_22.png](img_22.png)
![img_23.png](img_23.png)

---

#### 2.4 Configurer la connexion avec Telegram

- Ajouter la dépendance du telegram dans le microservice ai agent
- Créer un package telegram dont on ajoutera une classe TelegramBot annotée @Component, Injecter le EbankAIAgent et hériter de TelegramLongPollingBot et utiliser le TelegramBotsApi
- Désactiver la création du Bean de Jersey par Eureka
- Tester

![img_25.png](img_25.png)

---

#### 2.5 Configurer la connexion avec Discord

- Ajouter la dépendance du discord dans le microservice ai agent
- Créer un package discord dont on ajoutera une classe DiscordBot annotée @DiscordController, Injecter le EbankAIAgent et ajouter une méthode de connexion avec @DiscordMapping
- Tester

![img_24.png](img_24.png)

---
---

# Partie 3 : Front-end Angular

Objectifs de cette partie :
- Créer le projet Angular et afficher la liste des comptes via la gateway
- Gérer le loading (service + intercepteur + spinner)
- Intégrer le chatbot dans le front avec affichage en streaming

---

#### 3.1 Ajouter un Front Angular

- Création du projet Angular avec bootstrap et intégrer les dépendances dans style.css
- Ajout d'une navbar d'après bootstrap avec <router-outlet> à la fin
- Création du component accounts et configurer sa route dans app.routes
- Vérification du fonctionnement du backend :

![img_26.png](img_26.png)
![img_27.png](img_27.png)

- Injection de l'HttpClient dans le fichier .ts et récupérer la liste des comptes via la gateway 9999, en faisant le subscribe dans le fichier html
- Résolution du problème du CrossOrigin dans la gateway dans le fichier properties.yml
- Création du folder model pour l'ajout des interfaces Accounts et AccountListState dans le fichier accounts.ts
- Test

![img_28.png](img_28.png)

---

#### 3.2 Gestion du loading

- Génération d'un service loading pour centraliser cette étape entre les composants en utilisant un signal<boolean> on ajoute deux méthodes : isLoading et setLoading.
- Utiliser le service loading dans un intercepteur. Pour qu'à chaque fois qu'on envoie une requête elle passe via l'intercepteur.
- Déclaration du service loading dans les fichiers typescript des composants. Ensuite l'affichage du spinner dans le fichier html en utilisant ce service.

![img_29.png](img_29.png)

---

#### 3.3 Intégration du chatbot dans Angular (avec streaming)

- Génération d'un composant chatbot, et affichage des résultats des requêtes avec la dépendance Markdown et l'intercepteur du loading.
- Utilisation du streaming pour l'affichage des réponses en ajoutant dans le controller au backend du ebank-bot un autre endpoint chatStream qui retournera un Flux.
- Utilisation du Stream chat dans le front Angular.

![img_30.png](img_30.png)
![img_31.png](img_31.png)
![img_32.png](img_32.png)
![img_33.png](img_33.png)


---
---

# Partie 4 : Demande de crédit sécurisée (Kafka, Keycloak, MCP, Telegram)

Objectifs de cette partie :
- Microservice de demandes de crédit (base propre, référence, statut « En attente », décision du conseiller avec motif)
- Deux modes de dépôt : depuis Angular et depuis le chatbot Telegram via un outil MCP
- Tableau de bord conseiller (en attente / acceptées / refusées, délai moyen, filtre sur la période)
- Événements Kafka (création, décision) et microservice de notifications idempotent
- Sécurité Keycloak (OpenID Connect côté Angular, OAuth 2.0 + Spring Security côté API)
- Extension choisie : **suivi des demandes via Telegram** (outil MCP `list_my_credit_requests`)

## Schéma d'architecture

![Architecture](docs/architecture.png)

![Parcours de dépôt](docs/sequence-depot.png)

(Sources Mermaid : `docs/architecture.mmd` et `docs/sequence-depot.mmd`.)

## 4.1 Nouveaux modules

| Module | Port | Rôle |
|---|---|---|
| `credit-service` | 8059 | API REST des demandes, serveur MCP (`/mcp`), publication Kafka. Base PostgreSQL `creditdb` |
| `notification-service` | 8060 | Consomme `credit.decided`, enregistre une notification par événement. Base PostgreSQL `notifdb` |
| Keycloak | 8180 | Realm `ebank` (importé automatiquement), rôles `CLIENT`, `ADVISOR`, `BOT` |
| Kafka | 9092 | Topics `credit.created` et `credit.decided` (3 partitions, clé = référence) |
| PostgreSQL | 5433 | Bases `creditdb` et `notifdb` |

Les API sont exposées via la gateway existante (routage dynamique par Eureka) :
`http://localhost:9999/CREDIT-SERVICE/credits/...` et `http://localhost:9999/NOTIFICATION-SERVICE/notifications/...`

## 4.2 Lancement

1. **Infrastructure** (Kafka, PostgreSQL, Keycloak) :
   ```bash
   docker compose up -d
   ```
   Keycloak importe le realm `ebank` (`docker/keycloak/ebank-realm.json`) au premier démarrage ; console d'admin : http://localhost:8180 (admin / admin).
2. **Configuration du chatbot** : ajouter à la fin de `ebank-bot/src/main/resources/application.properties` le contenu de `docs/ebank-bot-properties-to-add.properties` (URL du MCP credit + compte de service).
3. **Microservices**, dans cet ordre (un terminal par service avec `mvn spring-boot:run` dans le dossier du module, ou depuis IntelliJ) :
   `discovery-service` → `customer-service` → `ebank-service` → `credit-service` → `notification-service` → `gateway-service` → `ebank-bot`
   (le `credit-service` doit être démarré avant `ebank-bot`, qui s'y connecte en MCP au démarrage).
4. **Angular** :
   ```bash
   cd angular-front
   npm install
   npm start        # http://localhost:4200
   ```

### Configuration de Kafka

- Broker unique en mode KRaft (sans ZooKeeper), accessible sur `localhost:9092`.
- Les topics sont créés au démarrage du `credit-service` (`KafkaTopics`).
- Producteur : `acks=all`, clé `String` = référence de la demande, valeur JSON (`CreditEvent`). La publication se fait **après le commit** de la transaction (`@TransactionalEventListener(AFTER_COMMIT)`).
- Consommateur (`notification-service`) : groupe `notification-service`, `auto-offset-reset=earliest`. Si le service est arrêté, les événements restent dans Kafka et sont livrés au redémarrage.
- Chaque événement porte un `eventId` unique (UUID, stocké avec la demande) ; la table `notification` a une contrainte d'unicité sur `eventId`.

## 4.3 Comptes de démonstration (données fictives)

| Utilisateur | Mot de passe | Rôle |
|---|---|---|
| `client1` | `client1` | CLIENT |
| `client2` | `client2` | CLIENT |
| `conseiller1` | `conseiller1` | ADVISOR |

Compte de service du chatbot : client Keycloak `ebank-bot` (secret `ebank-bot-secret`), rôle `BOT`. Ces secrets sont destinés à la démonstration locale uniquement.

## 4.4 Droits appliqués côté serveur

| Endpoint | Client | Conseiller | Bot |
|---|---|---|---|
| `POST /credits`, `GET /credits/mine`, `POST /credits/telegram/link-code` | oui | non (403) | non |
| `GET /credits/{ref}` | uniquement ses demandes (sinon 403) | oui | non |
| `GET /credits`, `GET /credits/stats`, `PUT /credits/{ref}/decision` | non (403) | oui | non |
| `/mcp` (outils MCP) | non | non | oui |
| `GET /notifications/mine` | ses notifications | — | — |

Le rôle est lu dans le claim `realm_access.roles` du jeton ; l'identité du client est toujours le claim `sub` du jeton (jamais une valeur envoyée dans le corps de la requête).

## 4.5 Dépôt depuis Telegram via MCP

1. Le client se connecte à Angular, ouvre **Mon espace** et clique sur **Générer un code** (valable 10 minutes, usage unique).
2. Dans Telegram : `/link CODE` → outil MCP `link_telegram_account` : le chat Telegram est associé à l'identité Keycloak vérifiée.
3. `/credit` → le bot demande le montant, puis la durée, affiche un récapitulatif avec les boutons **Confirmer / Annuler**.
4. Seule la confirmation explicite déclenche l'appel de l'outil MCP `submit_credit_request`, qui renvoie la référence.

Choix de conception :
- Le flux de dépôt est une machine à états dans le code du bot, pas une décision du LLM : la confirmation ne peut pas être « devinée » par le modèle.
- Les outils de crédit sont **retirés** de la liste d'outils proposée au LLM (`EbankAIAgent`) ; le chat id vient de Telegram, jamais du modèle.
- L'état de la conversation est en mémoire : si l'échange est interrompu (ou expire après 10 minutes), rien n'a été envoyé au `credit-service`, donc aucune demande n'est créée.
- Si le `credit-service` est indisponible au moment de la confirmation, le bot l'indique et précise qu'aucune demande n'a été enregistrée.

## 4.6 Extension : suivi des demandes via Telegram

`/mesdemandes` appelle l'outil MCP `list_my_credit_requests`, qui ne renvoie que les demandes du client associé au chat Telegram (statut, montant, durée, motif de la décision).

## 4.7 Captures
![img34](image.png)
![img35](image-1.png)
![img36](image-2.png)
![img37](image-3.png)
![img38](image-4.png)
