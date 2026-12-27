# TurfLogic — Design Identity & Visual System

- **App:** TurfLogic (`com.northfield.turflogic`)
- **Design Archetype:** Agronomy Field Gauge & Turf Almanac *(Tactile Instrument + Botanical Field Guide)*
- **Navigation Paradigm:** Seasonal Calendar & Spreader Dial (4 primary workspaces: `Dial`, `Almanac`, `Field Key`, `Settings`, anchored by an always-visible Active Zone & Soil-Temp Status Ribbon)

## 1. Brand Color System (WCAG AA `>= 4.5:1` Verified)

Material You dynamic color is available as an **optional toggle** in Settings (defaulting **OFF** so TurfLogic's signature field-agronomy palette defines first impressions and store screenshots).

| Token | Light Mode | Dark Mode | Role & Contrast Verification |
|---|---|---|---|
| `Surface / Background` | `#F4F7F2` | `#101913` | Sunlit turf paper / night field slate |
| `SurfaceContainerLow` | `#ECF2E9` | `#152019` | Recessed dial wells & data cards |
| `SurfaceContainer` | `#E3ECE0` | `#1B2820` | Primary elevated cards |
| `SurfaceContainerHigh` | `#D7E4D3` | `#233329` | Selected chips & bottom sheets |
| `OnSurface` | `#142117` | `#E7F2E9` | High-legibility primary ink (`>12:1` Light, `>13:1` Dark) |
| `OnSurfaceVariant` | `#3B5140` | `#AEC3B3` | Secondary labels & units (`>7.2:1` Light, `>8.1:1` Dark) |
| `Primary` | `#2B7A3E` | `#6FD185` | Turf chlorophyll accent (`#FFFFFF` on `#2B7A3E` = `5.25:1`) |
| `PrimaryContainer` | `#C7ECD0` | `#164A25` | Active pill, dial progress fill (`#0D3318` ink `>9:1`) |
| `Secondary` | `#8A5A09` | `#E3AD4F` | Harvest brass / calibration marker (`#FFFFFF` on `#8A5A09` = `5.4:1`, `#C68B2C` badge & dial needle with `#1A1405` ink = `6.8:1`) |
| `SecondaryContainer` | `#F6E3BA` | `#4E3509` | Pre-emergent alert & Best Value badge container |
| `Tertiary` | `#2D6A74` | `#74C9D6` | Soil moisture / thermal gauge cold-to-prime arc |
| `Error` | `#B3261E` | `#F2B8B5` | Nitrogen cap exceeded / herbicide turf-injury lockout |

## 2. Typography & Tabular Numerals

- **Display & Headings (`DisplayFontFamily`):** Geometric sans-serif (Outfit cadence via clean geometric weights, crisp `-0.02em` tracking on headline KPIs)
- **Body & Controls:** Clean sans-serif with generous line height (`>= 1.35x`) and `150%` `fontScale` resilience (wrapping `FlowRow` / `Column` fallbacks where side-by-side labels would clip)
- **Agronomy Metrics & Spreader Rates (`MonoFontFamily`):** `FontFamily.Monospace` with `fontFeatureSettings = "tnum"` applied to every N-P-K lbs/1000 sq ft, kg/100 m², spreader setting, soil temperature, and annual nitrogen budget readout so digits never jitter while dragging the calibration dial.

## 3. Signature Interactive Compose `Canvas` & Tactile Haptics

1. **Interactive N-P-K Bag-Ratio & Spreader Hopper Calibration Dial (`NpkSpreaderDialCanvas`):**
   - Outer calibrated arc (`0.00` to `1.50 lb N / 1,000 sq ft`) with rotary drag handle and snap ticks at `0.05 lb` increments (`HapticFeedbackType.TextHandleMove` on step transitions).
   - Inner concentric **Annual Nitrogen Budget Ring** comparing projected cumulative N (`appliedYtd + currentApp`) against the active cultivar's safe annual maximum (`2.5 – 4.0 lb N / 1,000 sq ft / yr`), shifting smoothly from Emerald (`#2B7A3E`) to Harvest Brass (`#C68B2C`) at `>= 85%` and Alert Crimson (`#B3261E`) if exceeding `100%`.
2. **Soil-Temp 55°F / 70°F Thermal Window Bar (`SoilTempGaugeCanvas`):**
   - Horizontal thermal spectrum bar marking the `55°F` spring crabgrass pre-emergent threshold and `70°F` fall Poa annua / heat-caution boundary.

## 4. Native Android Superpowers

- **Jetpack Glance Home-Screen Widget (`TurfWindowWidget`):** Resizable `2x2` / `4x2` seasonal turf window card displaying active lawn zone, cultivar mow-height band, current 55°F/70°F pre-emergent window badge, and remaining annual Nitrogen budget.
- **Static App Shortcut (`shortcuts.xml`):** `"Quick NPK Calc"` launches straight into the Spreader Calibration Dial.

## 5. Accessibility & E2E Determinism

- Minimum `48.dp` touch targets on all dial steppers, cultivar chips, herbicide safety rows, and bottom nav items.
- Full RTL (`android:supportsRtl="true"`) and 13-locale resource parity.
- `Modifier.semantics { testTagsAsResourceId = true }` on root app container AND every `ModalBottomSheet` and `AlertDialog` root content container, with `statusBarsPadding()` on custom top bars.
