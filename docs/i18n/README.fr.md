# TurfLogic — Identificateur de Mauvaises Herbes, Cadran d'Engrais N-P-K & Almanach du Gazon

**TurfLogic** (`com.northfield.turflogic`) est une station de travail agronomique Android fonctionnant entièrement hors ligne, conçue avec Jetpack Compose et Material 3 pour calculer les taux d'épandage d'engrais N-P-K exacts, suivre les budgets annuels d'azote, planifier les fenêtres de pré-levée à `55°F` / `70°F` et vérifier la sécurité des herbicides sélectifs sur les gazons de saison fraîche et chaude.

## Fonctionnalités Clés
- **Cadran Interactif de Ratio de Sac N-P-K & Calibrage d'Épandeur** : Cadran rotatif personnalisé Compose `Canvas` calculant le poids exact du produit (`lbs / 1,000 sq ft` et `kg / 100 m²`), le nombre de sacs, les réglages d'épandeur (Scotts, Echo, Lesco, EarthWay) et les plafonds du budget annuel d'azote en direct.
- **Almanach de Température du Sol 55°F / 70°F & Calendrier sur 12 Mois** : Hauteurs de coupe adaptées aux cultivars, alertes de pré-levée de digitaire au printemps (`55°F`), déclencheurs de Pâturin annuel en automne (`70°F`), verrouillages de volatilité des herbicides à `85°F+` et exportation CSV nettoyée.
- **Clé Botanique des Gazons & Matrice de Sécurité des Herbicides** : Filtrez Bermuda, Zoysia, St. Augustine, Fétuque élevée, Pâturin des prés et Ray-grass pérenne par ligule, oreillette, vernation et port de croissance, ainsi que des badges de sécurité d'herbicides sélectifs.
- **Superpouvoirs Natifs Android** : Widget d'écran d'accueil Glance pour les fenêtres saisonnières de gazon et raccourci d'application 'Quick NPK Calc'.
- **TurfLogic Pro (Google Play Billing v8)** : Identification photo multimode des mauvaises herbes et du gazon par Gemini 2.5 Flash via le sélecteur de photos Android sans permission, suivi multi-zones illimité, rapports de nutriments PDF de copropriété (HOA) et connexion Google & synchronisation Cloud Firestore optionnelles.

## Confidentialité & Architecture
- **Zéro Publicité · Zéro Inscription Forcée · Zéro Permission Sensible**
- Toutes les calculatrices principales, clés botaniques, règles de sécurité des herbicides et journaux d'application fonctionnent à 100 % hors ligne.

## Compiler à Partir du Code Source
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Développé par **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).
