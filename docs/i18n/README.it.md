# TurfLogic — Identificatore di Erbacce, Selettore di Fertilizzante N-P-K e Almanacco del Tappeto Erboso

**TurfLogic** (`com.northfield.turflogic`) è una stazione di lavoro agronomica per Android completamente offline, creata con Jetpack Compose e Material 3 per calcolare tassi esatti di spandimento dei fertilizzanti N-P-K, monitorare i budget annuali di azoto, programmare finestre di pre-emergenza a `55°F` / `70°F` e verificare la sicurezza degli erbicidi selettivi su prati di stagione fredda e calda.

## Funzionalità Principali
- **Selettore Interattivo del Rapporto del Sacco N-P-K e Calibrazione dello Spanditore**: Manopola rotativa personalizzata Compose `Canvas` che calcola il peso esatto del prodotto (`lbs / 1,000 sq ft` e `kg / 100 m²`), il conteggio dei sacchi, le impostazioni dello spanditore (Scotts, Echo, Lesco, EarthWay) e i limiti in tempo reale del budget annuale di azoto.
- **Almanacco della Temperatura del Suolo a 55°F / 70°F e Calendario a 12 Mesi**: Altezze di taglio adattate alle cultivar, avvisi primaverili per la digitaria pre-emergenza (`55°F`), attivatori autunnali di Poa annua (`70°F`), blocchi di volatilità degli erbicidi a `85°F+` e esportazione CSV pulita.
- **Chiave Botanica del Tappeto Erboso e Matrice di Sicurezza degli Erbicidi**: Filtra Bermuda, Zoysia, St. Augustine, Festuca arundinacea, Kentucky Bluegrass e Loglio per ligula, auricola, vernazione e abito di crescita, oltre a badge di sicurezza per erbicidi selettivi.
- **Superpoteri Nativi Android**: Widget Glance per la schermata iniziale delle finestre stagionali del prato e collegamento rapido 'Quick NPK Calc'.
- **TurfLogic Pro (Google Play Billing v8)**: Identificazione fotografica multimodale di erbacce e tappeto erboso con Gemini 2.5 Flash tramite il selettore foto Android senza autorizzazioni, tracciamento multi-zona illimitato, report PDF dei nutrienti per HOA e accesso Google opzionale e sincronizzazione Cloud Firestore.

## Privacy e Architettura
- **Zero Pubblicità · Zero Registrazione Obbligatoria · Zero Permessi Sensibili**
- Tutti i calcolatori principali, le chiavi botaniche, le regole di sicurezza degli erbicidi e i registri delle applicazioni funzionano al 100% offline.

## Compilazione dal Codice Sorgente
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Sviluppato da **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).
