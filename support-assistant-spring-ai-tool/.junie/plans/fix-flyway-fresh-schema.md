---
sessionId: session-261116-143747-1ede
---

# Cerințe

### Obiectiv
Aplicația pornește și Flyway aplică scripturile existente într-o schemă PostgreSQL nouă, conform opțiunii alese.

- Folosim schema `support_app` în baza `support_rag`.
- Păstrăm schema existentă, istoricul ei Flyway și datele pgvector.
- Prima pornire aplică V1 și V2; următoarele porniri validează istoricul fără reaplicare.
- Nu folosim `clean`, ștergeri, `repair` sau dezactivarea validării pentru a ascunde conflictul.

# Soluție tehnică

### Situația identificată
`pom.xml` conține deja `spring-boot-starter-flyway` și `flyway-database-postgresql`. Scripturile din `src/main/resources/db/migration/` au denumiri valide.

`MANUAL_CHECK.md` documentează o V2 veche aplicată local cu ID-uri UUID, incompatibilă cu V2 actuală și cu `RefundReviewRequest.reviewId`, de tip `Long`. Aceasta este cauza probabilă; starea actuală a bazei trebuie confirmată înainte de implementare.

### Configurare
Modificăm `src/main/resources/application.properties`, fără schimbarea arhitecturii sau a entităților:
- Configurăm `spring.flyway.schemas` și `spring.flyway.default-schema` la `support_app`, cu crearea schemei activată și `baseline-on-migrate=false`. Istoricul nou va fi `support_app.flyway_schema_history`.
- Aliniem `spring.jpa.properties.hibernate.default_schema` și parametrul JDBC `currentSchema` la schema nouă. Păstrăm `public` ca fallback pentru extensiile PostgreSQL, după verificarea amplasării lor.
- Păstrăm `spring.jpa.hibernate.ddl-auto=validate`.
- Menținem pgvector în schema sa existentă, explicit în configurație dacă este necesar, pentru a evita crearea accidentală a unui nou `vector_store`.

`RefundReviewRequestRepository.insertIfAbsent()` folosește SQL nativ necalificat; configurarea JDBC este necesară, nu doar schema Hibernate. V1 și V2 rămân nemodificate, iar ordonarea inițializării rămâne gestionată de Spring Boot.

### Instrucțiuni de pornire
Actualizăm `MANUAL_CHECK.md` cu noua schemă, comanda PowerShell de pornire și interogările de verificare. Menționăm cerințele PostgreSQL, permisiunea de creare a schemei și serviciile Ollama folosite de aplicație. Schema veche nu este migrată sau eliminată.

# Validare

### Verificări
- Inspectăm read-only schemele, istoricul Flyway existent și locația `vector_store`/extensiilor; confirmăm că `support_app` este liberă înainte de utilizare.
- Compilăm proiectul după modificări și pornim aplicația pe PostgreSQL local.
- Verificăm în `support_app.flyway_schema_history` aplicarea cu succes a V1 și V2, tabelele `refunds` și `refund_review_requests`, ID-ul `BIGINT` generat și cele două rambursări inițiale.
- Confirmăm finalizarea validării Hibernate și pornirea serverului HTTP.
- Repornim aplicația și verificăm că migrațiile sunt deja la zi și datele inițiale nu se dublează.
- Verificăm că istoricul, structura și datele schemei vechi nu au fost modificate de remediere. Orice blocaj separat legat de PostgreSQL, pgvector sau Ollama este raportat distinct.

# Delivery Steps

### ✓ Step 1: Izolarea migrațiilor și accesului JPA într-o schemă nouă
Flyway și accesul relațional folosesc coerent schema `support_app`, fără modificarea schemei vechi.
- Confirmăm read-only conflictul documentat, disponibilitatea numelui noii scheme și locația pgvector.
- Actualizăm `src/main/resources/application.properties` pentru Flyway, schema implicită Hibernate și calea de căutare JDBC.
- Dezactivăm baselining-ul automat și păstrăm validarea Hibernate și scripturile V1/V2 existente.
- Păstrăm pgvector în schema existentă și compilăm proiectul pentru verificarea modificărilor.

### ✓ Step 2: Documentarea și verificarea pornirii repetabile
Instrucțiunile din `MANUAL_CHECK.md` permit pornirea pe schema nouă, verificată inclusiv la repornire.
- Documentăm comanda de pornire, serviciile necesare, permisiunile și separarea față de schema veche.
- Pornim aplicația și verificăm istoricul V1/V2, structura tabelelor, datele inițiale și validarea Hibernate.
- Repornim și confirmăm că migrațiile nu se reaplică și că serverul pornește normal.
- Includem interogări SQL de diagnostic și consemnăm rezultatele, fără ștergerea datelor existente.