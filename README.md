# Fédération de collectivités agricoles — PROG3

API REST d'une fédération de collectivités agricoles (TD final PROG3) : ouverture de
collectivités, admission des membres avec parrainage, cotisations, paiements, trésorerie,
statistiques, activités et assiduité (fonctionnalités A, B‑2, C, D, G, H, J, plus les
bonus E et F).

**Stack :** Java 21, Spring Boot 4.1, JDBC pur (`JdbcTemplate`), PostgreSQL, Flyway,
Spring Security (JWT HS256), JUnit 5, Docker, GitHub Actions.

## Lancer le projet

Prérequis : JDK 21 et une instance PostgreSQL (Maven est fourni par `./mvnw`).

```bash
createdb agrifed
export DB_NAME=agrifed DB_USER=postgres DB_PASSWORD=<mot de passe>
export JWT_SECRET=$(openssl rand -base64 48)
export ADMIN_USERNAME=admin ADMIN_PASSWORD=<mot de passe admin>
export DEMO_USERNAME=demo DEMO_PASSWORD=<mot de passe démo>
./mvnw spring-boot:run
```

L'API écoute sur `http://localhost:8080` (ou `PORT`). Au premier démarrage, Flyway
crée le schéma et charge le jeu de démonstration du 6 mai 2026
(`src/main/resources/db/migration`). Les données sont ensuite conservées d'un
démarrage à l'autre.

### Variables d'environnement

| Variable | Rôle |
|---|---|
| `DB_URL` | URL JDBC complète (prioritaire, ex. Neon : `jdbc:postgresql://…/agrifed?sslmode=require`) |
| `DB_HOST`, `DB_PORT`, `DB_NAME` | sinon : `localhost`, `5432`, `agrifed` |
| `DB_USER`, `DB_PASSWORD` | identifiants PostgreSQL (aucun mot de passe par défaut) |
| `JWT_SECRET` | clé HMAC d'au moins 32 octets, **obligatoire** |
| `JWT_TTL` | durée de vie d'un jeton (défaut `PT8H`) |
| `ADMIN_USERNAME`, `ADMIN_PASSWORD` | compte administrateur créé au démarrage s'il n'existe pas |
| `DEMO_USERNAME`, `DEMO_PASSWORD` | compte de démonstration en lecture seule (rôle `VIEWER`) |
| `CORS_ALLOWED_ORIGINS` | origines autorisées, séparées par des virgules (défaut `http://localhost:5173`) |
| `PORT` | port HTTP (défaut `8080`) |

### Sécurité

- Toutes les lectures (`GET`) sont publiques.
- `POST /auth/login` renvoie un jeton JWT ; `GET /auth/me` renvoie l'utilisateur connecté.
- Toute écriture (`POST`, `PUT`) exige `Authorization: Bearer <jeton>` d'un compte `ADMIN`.
  Sans jeton : `401` ; avec le compte de démonstration : `403`.
- Les mots de passe sont hachés en BCrypt ; les erreurs sortent toutes au même format
  JSON, sans détail interne.

### Tests

```bash
createdb agrifed_test
DB_NAME=agrifed_test DB_PASSWORD=<mot de passe> ./mvnw verify
```

Tests unitaires du calcul des cotisations, et tests d'intégration de bout en bout sur
PostgreSQL (statistiques attendues, soldes, droits d'accès, erreurs 4xx). La base de
test est vidée puis migrée à chaque lancement : ne pas pointer vers une base utile.

### Déploiement

- `Dockerfile` multi-étapes (JDK 21 pour construire, JRE 21 pour exécuter, utilisateur
  non root). Santé : `GET /actuator/health`.
- La CI GitHub Actions (`.github/workflows/ci.yml`) lance les tests sur un service
  PostgreSQL, construit l'image Docker, puis déclenche le déploiement Render via le
  secret `RENDER_DEPLOY_HOOK_URL` à chaque push sur `main`.
- Flux Git : le travail se fait sur `dev` ; `main` ne reçoit que des pull requests
  venant de `dev`, après passage de la CI (pas de push direct sur `main`).
- Base conseillée : PostgreSQL managé gratuit (Neon), renseigné via `DB_URL`,
  `DB_USER`, `DB_PASSWORD`.

**Accès aux données.** Le projet n'utilise pas JPA/Hibernate : chaque repository
(`src/main/java/.../repository`) est écrit en JDBC pur au moyen de `JdbcTemplate` /
`NamedParameterJdbcTemplate` (module `spring-boot-starter-jdbc`), avec un `RowMapper`
par entité et une petite classe de base commune (`AbstractJdbcRepository`) pour le
CRUD générique (`findById`, `save`, `findAll`, `existsById`). Les entités ne portent
donc que des identifiants pour leurs relations (ex. `Payment.collectivityId`), pas de
graphe d'objets ni de lazy-loading ; les services résolvent l'entité liée quand ils en
ont besoin (ex. `RestMapper.toRest(Attendance, Member)`).

## Points d'entrée

| Méthode | Chemin | Fonctionnalité |
|---|---|---|
| POST | `/auth/login` | connexion, renvoie un JWT |
| GET | `/auth/me` | utilisateur connecté |
| POST | `/collectivities` | A — ouverture d'une collectivité |
| GET | `/collectivities` | liste |
| GET | `/collectivities/{id}` | détail, avec `members` |
| PUT | `/collectivities/{id}/informations` | J — attribution numéro + nom |
| POST | `/collectivities/{id}/membershipFees` | C — cotisations |
| GET | `/collectivities/{id}/membershipFees` | C |
| GET | `/collectivities/{id}/financialAccounts?at=` | D — soldes à une date |
| GET | `/collectivities/{id}/transactions?from=&to=` | C/D |
| GET | `/collectivities/{id}/statistics?from=&to=` | G |
| GET | `/collectivities/statistics?from=&to=` | H |
| POST | `/members` | B‑2 — admission |
| POST | `/members/{id}/payments` | C — paiements |
| GET | `/members/{id}/payments` | C |
| POST | `/collectivities/{id}/activities` | E (bonus) |
| GET | `/collectivities/{id}/activities` | E (bonus) |
| POST | `/collectivities/{id}/activities/{activityId}/attendance` | F (bonus) |
| GET | `/collectivities/{id}/activities/{activityId}/attendance` | F (bonus) |

Les POST métier acceptent tous une **liste** et renvoient `201`.

## Décisions de modélisation

**Un membre appartient à la fédération, pas à une collectivité.** Le jeu de test
précise que `C1-M1` et `C2-M1` sont la même personne. L'appartenance est donc portée
par une entité `Membership` (membre × collectivité × poste × date d'adhésion), et non
par une clé étrangère sur `Member`. Sans cela, le jeu du 6 mai ne peut pas être chargé.

**Paiement ≠ transaction.** Chaque `Payment` génère automatiquement une écriture
`FinancialTransaction` de type `CREDIT`. Le solde d'un compte à une date `at` vaut
`initialBalance + Σ transactions dont createdAt ≤ at`.

**Règle de parrainage (B‑2).** Au moins deux parrains non juniors, et
`parrains internes ≥ parrains externes`. Les quatre cas du sujet sont couverts : 2/0 ✓,
1/1 ✓, 3/2 ✓, 0/2 ✗.

**Montant dû à l'admission.** `50 000 Ar` + somme des cotisations `ACTIVE` de fréquence
`ANNUALLY` de la collectivité visée.

**Occurrences de cotisation.** Une occurrence tombant à la date `d` couvre
`[d, occurrence suivante[`. Elle est due si cet intervalle chevauche à la fois la
période demandée et la période d'appartenance du membre. Conséquences : un adhérent
du 01/04/2026 doit l'intégralité de la cotisation annuelle 2026 (conforme à B‑2),
mais pas les mensualités antérieures à son adhésion.

**Statut des cotisations.** Seules les cotisations `ACTIVE` entrent dans le calcul des
impayés et du pourcentage de membres à jour. `cot-4` (INACTIVE) est ignorée.

**Immuabilité.** Un numéro ou un nom de collectivité déjà attribué ne peut plus être
modifié → `409 Conflict`. Idem pour une ligne de présence déjà enregistrée.

**Taux d'assiduité.** `présences / (présences + absences non excusées)`. Les présences
enregistrées en tant que visiteur (membre d'une autre collectivité) sont exclues,
conformément à la section F. Vaut `null` si aucune activité n'a été relevée.

## Résultats attendus sur le jeu du 6 mai

`GET /collectivities/statistics?from=2026-01-01&to=2026-05-31` :

| Collectivité | Membres actifs | À jour | % | Nouveaux adhérents |
|---|---|---|---|---|
| col-1 | 12 | 1 | 8,33 | 11 |
| col-2 | 11 | 4 | 36,36 | 11 |
| col-3 | 14 | 3 | 21,43 | 14 |

Deux points à noter. Pour `col-1`, aucun membre historique n'est à jour car la
cotisation ponctuelle *Famangiana* (20 000 Ar au 30/04/2026) n'a été réglée par
personne ; le seul membre « à jour » est le junior entré le 01/06/2026, qui ne doit
encore rien sur la période. Et le nombre de nouveaux adhérents inclut les membres
historiques, puisque la consigne impose de ramener leur date d'adhésion au 01/01/2026,
qui tombe dans la période. Interroger à partir du 01/02/2026 isole les vrais nouveaux.

## Écarts assumés par rapport au sujet

- Table 1 place `col-3` à Brickaville alors que les adresses de ses membres indiquent
  Antsirabe. La table fait foi ici.
- Les numéros de compte bancaire du sujet font 10 chiffres au lieu des 11 annoncés.
  Ils sont stockés tels quels, sans rembourrage.
- Le tableau 17 indique le moyen de paiement `BANK` sur le compte mobile
  `C3-A-MOBILE-1` ; corrigé en `MOBILE_MONEY`, incohérent autrement.
- Les emails `member.3@fed-agrimg` et `member.11@fed-agrimg` sont repris avec leur
  faute de frappe d'origine.

## Réglages utiles pour les tests

Créer une collectivité exige 10 membres fondateurs. Pour tester `POST /collectivities`
sans construire un payload de 10 membres, abaisser le seuil dans `application.yml` :

```yaml
agrifed:
  collectivity:
    min-members: 4
    min-senior-members: 0
```

## Statut

Vérifié de bout en bout sur PostgreSQL : les 19 scénarios de `requests.http` donnent
les codes attendus (201, 200, 400, 409) et les statistiques de la section précédente
sont reproduites à l'identique, y compris par les tests automatisés.
