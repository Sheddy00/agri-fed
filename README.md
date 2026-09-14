# Fédération de collectivités agricoles — PROG3

Implémentation Spring Boot du TD final PROG3 (fonctionnalités A, B‑2, C, D, G, H, J,
plus les bonus E et F).

## Lancer le projet

Prérequis : JDK 17 ou plus, Maven 3.8+, une instance PostgreSQL accessible.

```bash
createdb agrifed
mvn spring-boot:run
```

L'API écoute sur `http://localhost:8080`. Le schéma (`src/main/resources/schema.sql`)
est recréé (`DROP` puis `CREATE`) et repeuplé (`src/main/resources/data.sql`, jeu de
test du 6 mai 2026) à chaque démarrage.

Connexion par défaut : `jdbc:postgresql://localhost:5432/agrifed`, utilisateur/mot de
passe `postgres`/`postgres`. Surchargeable par variables d'environnement :
`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`.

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

Les POST acceptent tous une **liste** et renvoient `201`.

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

Compile (`mvn clean compile`) et a été vérifié bout en bout sur une base PostgreSQL
réelle (lecture, écriture, contraintes 409, jeu de test du 6 mai) : les résultats de
la section précédente sont reproduits à l'identique.
