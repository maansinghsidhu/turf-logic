# TurfLogic (`turf-logic`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #46 of 150 (Wave 2 · Position #16/30)
- **Package ID:** `com.northfield.turflogic`
- **Google Play Title (`<= 30` chars):** `TurfLogic: Lawn Weed & NPK`
- **Cluster & Pillar:** `B3` — Home Defect, Mechanical, Agronomy, Weld & Surface AI Visual Troubleshooters (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **90/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `turf-logic-vpray`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `turf-logic`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#turf-logic`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Identify turfgrass & weeds and dial exact seasonal N-P-K spreader rates offline.
- **Competitor Gap Verified:** Lawn-care Play apps routinely gate basic fertilizer N-P-K bag math and pre-emergent schedules behind $30-$50/year subscriptions and forced accounts, while failing to check weed-herbicide selectivity against cool-season vs. warm-season turfgrasses.
- **Primary ASO Keyword:** `lawn fertilizer npk calculator`
- **Secondary ASO Keywords:** `lawn weed identifier`, `grass spreader settings`, `crabgrass pre emergent timing`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Seasonal Calendar & Spreader Dial**
- **Design Archetype:** Agronomy Field Gauge & Turf Almanac
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F4F7F2` · Dark Surface: `#101913`
  - Primary Accent: `#2B7A3E` · Secondary Accent: `#C68B2C`
- **Typography Pairing:** Outfit (Agronomy Dashboard) + Roboto Mono (N-P-K lbs/1000 sq ft & Spreader Rates) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive N-P-K Bag-Ratio & Spreader Hopper Calibration Dial (live lawn sq-ft, N-P-K%, and target lb N/1000 sq-ft ring visualizing annual nitrogen budget)
- **Native Android Superpower:** Glance Home-Screen Seasonal Turf Window Widget (Pre-Emergent & Mow Height) & App Shortcut ('Quick NPK Calc')
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Botanical turfgrass key (ligule, auricle, vernation, seedhead traits for Bermuda, Zoysia, St. Augustine, Tall Fescue, KBG, Ryegrass) integrated with exact N-P-K bag-to-area rate calculations, annual nitrogen-budget guardrails, and 55F/70F soil-temperature pre-emergent & selective herbicide safety checks.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline N-P-K fertilizer bag calculator (lbs/1000 sq ft & kg/100 m2) with annual nitrogen cap gauge and zero ads
- Offline turfgrass cultivar & broadleaf/grassy weed botanical key with selective-herbicide turf safety warnings
- Single-lawn seasonal application log and soil-temp pre-emergent timing calculator with CSV/text export
- Interactive spreader hopper & bag-ratio dial requiring zero login and zero network access

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`turflogic_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`turflogic_pro_yearly`): `$24.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`turflogic_pro_lifetime`): `$49.99`
- **Pro Features:**
- Gemini 2.5 Flash multimodal weed & turfgrass photo identification via Android Photo Picker with turf-safe active ingredient matching
- Multi-device cloud backup & multi-zone sync via Firebase Auth (Google Sign-In) and Cloud Firestore
- Branded Lawn Care & Nutrient Plan PDF report for property owners or HOA/grounds records
- Multi-zone lawn analytics tracking cumulative N-P-K-Fe totals, custom spreader calibration presets, and year-over-year weed pressure
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash multimodal turfgrass & weed photo identifier distinguishing crabgrass, dallisgrass, nutsedge, and Poa annua from desirable lawn cultivars with turf-safe control options.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`users/{uid}/lawn_zones`, `users/{uid}/applications`, `users/{uid}/weed_logs`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-offline-npk-spreader-calculation.yaml`
- `.maestro/02-weed-turf-safety-check.yaml`
- `.maestro/03-pro-ai-weed-id-and-zone-sync.yaml`
