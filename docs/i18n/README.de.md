# TurfLogic — Unkrauterkennung, N-P-K-Düngerregler & Rasen-Almanach

**TurfLogic** (`com.northfield.turflogic`) ist eine vollständig offline funktionierende Android-Agronomie-Arbeitsstation, entwickelt mit Jetpack Compose und Material 3. Sie dient der Berechnung exakter N-P-K-Düngerstreumengen, der Verfolgung jährlicher Stickstoffbudgets, der zeitlichen Abstimmung von Vorauflauf-Fenstern bei `55°F` / `70°F` sowie der Überprüfung der Selektivherbizid-Sicherheit auf Kalt- und Warmklimarasen.

## Hauptfunktionen
- **Interaktiver N-P-K-Sackverhältnis- & Streuerkalibrierungsregler**: Benutzerdefinierter Compose `Canvas`-Drehregler zur Berechnung des exakten Produktgewichts (`lbs / 1,000 sq ft` & `kg / 100 m²`), der Sackanzahl, der Streuereinstellungen (Scotts, Echo, Lesco, EarthWay) und des Live-Jahresstickstoffbudgets.
- **55°F / 70°F Bodentemperatur-Almanach & 12-Monats-Kalender**: Kultivarspezifische Schnitthöhen, Frühlings-Fingerhirse-Vorauflaufeinkürzungen (`55°F`), Herbst-Einjährige-Rispen-Auslöser (`70°F`), `85°F+`-Herbizid-Volatilitätssperren und bereinigter CSV-Export.
- **Botanischer Rasenschlüssel & Unkraut-Herbizid-Sicherheitsmatrix**: Filtern Sie Bermuda, Zoysia, St. Augustine, Rohrschwingel, Wiesenrispe und Englisches Raygras nach Blatthäutchen, Öhrchen, Knlagen-Vernation und Wuchsform sowie mit Selektivherbizid-Sicherheitssiegeln.
- **Native Android-Superkräfte**: Jetpack Glance Startbildschirm-Widget für saisonale Rasenfenster & App-Verknüpfung 'Quick NPK Calc'.
- **TurfLogic Pro (Google Play Billing v8)**: Multimodale KI-Unkraut- und Rasenerkennung mit Gemini 2.5 Flash über den berechtigungsfreien Android-Fotoauswahl, unbegrenztes Mehrzonen-Tracking, gebrandete HOA-PDF-Nährstoffberichte sowie optionaler Google-Anmeldung und Cloud Firestore-Synchronisierung.

## Datenschutz & Architektur
- **Keine Werbung · Keine Zwangsanmeldung · Keine Sensiblen Berechtigungen**
- Alle Kernrechner, botanischen Schlüssel, Herbizid-Sicherheitsregeln und Anwendungsprotokolle laufen zu 100 % offline.

## Aus dem Quellcode Bauen
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Entwickelt von **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).
