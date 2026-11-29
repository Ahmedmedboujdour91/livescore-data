# Live Score (projet Android neuf)

Java 17 uniquement, XML + ViewBinding, package `com.livescore.app`, AGP 8.7.0, Gradle 8.10.2,
compileSdk/targetSdk 36, minSdk 24. Aucun Kotlin dans le code.

## Démarrage
1. Ouvrir le dossier dans Android Studio (JDK 17). Android Studio télécharge Gradle 8.10.2 (voir `gradle/wrapper`).
2. Ajouter votre clé dans `local.properties` (non versionné) : `API_FOOTBALL_KEY=...` (voir `local.properties.example`).
3. Lancer sur un appareil ou un émulateur.

La clé n'est pas dans le code source. Elle est cependant embarquée dans l'APK (extractible) :
pour une publication, passer par un petit serveur proxy et renseigner `API_FOOTBALL_BASE_URL`.

## Architecture
API-Football -> `api/` (OkHttp + Gson) -> `mapping/FixtureMapper` -> Room (`db/`) -> `FixtureRepository` -> LiveData -> `ui/`
- `model/json/` : classes miroir EXACTES du JSON existant (`assets/livescore.json`), noms conservés via `@SerializedName`.
- `mapping/JsonExporter` : reconstruit la section `FootballFixtures` de la structure JSON existante depuis le cache.
- Les champs supplémentaires (identifiants, scores, minute, événements) vivent uniquement dans les entités Room :
  le JSON existant n'est pas modifié.
- Anti-doublon : clé primaire = `fixture.id` de l'API ; valeurs absentes = anciennes valeurs conservées ; aucun match supprimé.
- Quotas (formule gratuite) : `QuotaManager` (réserve, intervalle adaptatif), TTL par jour, un seul appel `live=all`,
  direct interrogé seulement si un match est en cours/imminent, rapprochement des matchs restés « en cours » par `ids=`.
- Synchro : WorkManager toutes les 6 h (aujourd'hui, demain, hier) + `ForegroundRefresher` quand l'appli est visible.
- Erreurs : réseau, délai, HTTP, clé, limite, plan, JSON invalide, liste vide -> messages FR (bandeau) et logs `LiveScore/*`.

## État de vérification (honnête)
- Vérifié par exécution locale (JUnit, hors Android) : lecture/réécriture du JSON existant sans perte de champ,
  mapping API -> entités (doublons, rejets, mi-temps, événements), catégories de statut, classification des erreurs, export JSON.
- NON vérifié : compilation Gradle/Room/ViewBinding, interface sur appareil, WorkManager, et TOUT appel réel à API-Football
  (clé non testée, aucun accès réseau dans l'environnement de développement). Le fonctionnement du direct n'est pas confirmé.
- Hypothèses à confirmer sur une vraie réponse : noms de champs, identifiants des ligues (`AppConfig.TRACKED_LEAGUE_IDS`),
  messages d'erreur (`ApiErrorInterpreter`), accès aux dates courantes avec la formule gratuite.

## Hors de cette première livraison
Championnats, Favoris, écran de détail du match (les événements sont déjà stockés), statistiques, classements.
