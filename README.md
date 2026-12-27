# TurfLogic — Lawn Weed Identifier, N-P-K Spreader Dial & Turf Almanac

**TurfLogic** (`com.northfield.turflogic`) is an offline-first Android agronomy workstation built with Jetpack Compose and Material 3 for dialing exact N-P-K fertilizer spreader rates, tracking annual nitrogen budgets, timing `55°F` / `70°F` pre-emergent windows, and checking selective-herbicide safety across cool-season and warm-season turfgrasses.

## Key Capabilities
- **Interactive N-P-K Bag-Ratio & Spreader Calibration Dial**: Custom Compose `Canvas` rotary dial calculating exact product weight (`lbs / 1,000 sq ft` & `kg / 100 m²`), bag counts, spreader settings (Scotts, Echo, Lesco, EarthWay), and live annual nitrogen budget caps.
- **55°F / 70°F Soil-Temp Almanac & 12-Month Calendar**: Cultivar-tailored mow height bands, spring crabgrass pre-emergent alerts (`55°F`), fall Poa annua triggers (`70°F`), `85°F+` herbicide volatility lockouts, and sanitized CSV export.
- **Botanical Turfgrass Key & Weed Herbicide Safety Matrix**: Filter Bermuda, Zoysia, St. Augustine, Tall Fescue, Kentucky Bluegrass, and Perennial Ryegrass by ligule, auricle, vernation, and growth habit, plus selective-herbicide safety badges.
- **Native Android Superpowers**: Jetpack Glance Home-Screen Seasonal Turf Window Widget & `'Quick NPK Calc'` App Shortcut.
- **TurfLogic Pro (Google Play Billing v8)**: Gemini 2.5 Flash multimodal weed & turfgrass photo identification via zero-permission Android Photo Picker, unlimited multi-zone tracking, branded HOA PDF nutrient reports, and optional Google Sign-In + Cloud Firestore sync.

## Privacy & Architecture
- **Zero Ads · Zero Forced Sign-Up · Zero Sensitive Permissions**
- All core calculators, botanical keys, herbicide safety rules, and application logs run 100% offline.

## Build From Source
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Developed by **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).
