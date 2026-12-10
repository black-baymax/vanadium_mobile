# Vanadium

Vanadium for Android & Android TV (`io.github.blackbaymax.vanadium`) — a fast, modern Xray proxy client forked from [2dust/v2rayNG](https://github.com/2dust/v2rayNG) and restyled natively in Jetpack Compose with the clean geometry, typography, and color system of [black-baymax/vanadium](https://github.com/black-baymax/vanadium) and [yappologistic/CUI](https://github.com/yappologistic/CUI).

## Highlights

- **Curated Themes**: Defaults to **Flux Clean** (light) and **Flux Clean Dark** (dark), with 7 built-in high-contrast palettes (**Flux Clean**, **Cream & Ember**, **Mist & Emerald**, **Flux Clean Dark**, **Obsidian Emerald**, **Carbon & Amber**, **Midnight Violet**).
- **Typography & Micro-interactions**: Bundled **Geist**, **Inter**, and **Geist Mono** (tabular numerals for latencies, endpoints, logs, and JSON config), hairline card borders, concentric corner radii, reduced-motion-aware springs, and toggleable ambient gradient wash.
- **Simple Mode (Elderly-Friendly)**: First-launch mode chooser (and instant toggle in Drawer / Settings with no PIN) offering large touch targets, plain-language status cards, location picker, and one-tap **Fix Connection** (automatic fastest-server selection).
- **Android TV Support**: Full D-pad focus choreography across Standard TV mode and **TV Simple Mode** with country badges, protocol tags, latency pills, and live speed sparkbar.
- **Performance**: R8 full-mode shrinking + resource shrinking for release APKs, bundled ART `baseline-prof.txt` + `androidx.profileinstaller`, precomputed server country/protocol metadata off the main thread, and isolated speed-telemetry state to prevent server-list recompositions.

## Building from Source

Follow the exact toolchain declared in [.github/workflows/build.yml](.github/workflows/build.yml) and `V2rayNG/gradle/libs.versions.toml`:

1. Initialize submodules recursively:
   ```sh
   git submodule update --init --recursive
   ```
2. Install Android SDK `platforms;android-37.1`, `build-tools;37.0.0`, and NDK `30.0.16248370`.
3. Build `libhevtun` for all declared ABIs (`NDK_HOME` pointing to NDK `30.0.16248370`) and stage `libv2ray.aar` matching the `AndroidLibXrayLite` gitlink into `V2rayNG/app/libs/`.
4. Run unit tests and assemble APKs from `V2rayNG/`:
   ```sh
   ./gradlew :app:testPlaystoreDebugUnitTest
   ./gradlew :app:assemblePlaystoreDebug :app:assembleFdroidDebug :app:assemblePlaystoreRelease
   ```

## Routing Data & Attribution

- Routing asset files (`geoip.dat`, `geosite.dat`) use standard paths under `Android/data/io.github.blackbaymax.vanadium/files/assets` (varies by device).
- Built upon [2dust/v2rayNG](https://github.com/2dust/v2rayNG), [Xray-core](https://github.com/XTLS/Xray-core), [hev-socks5-tunnel](https://github.com/heiher/hev-socks5-tunnel), [black-baymax/vanadium](https://github.com/black-baymax/vanadium), and [yappologistic/CUI](https://github.com/yappologistic/CUI). See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for font and upstream notices.
