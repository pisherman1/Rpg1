# Dungeon Delver on the web

The Kotlin game can be built as a static site. The Android app is unchanged in how you play it; both frontends share the rules, renderer, audio synth and UI.

## Build

You need JDK 17+ and Node (the Kotlin/Wasm toolchain downloads the rest):

```sh
./gradlew -PcoreOnly=true :web:wasmJsBrowserDistribution
```

The site is written to `web/build/dist/wasmJs/productionExecutable/`. Serve that folder with any static host. Opening `index.html` as a `file://` URL will not work, because the browser has to fetch the `.wasm` file.

Local preview:

```sh
python3 -m http.server 8080 --directory web/build/dist/wasmJs/productionExecutable
```

Then open http://127.0.0.1:8080/.

## Hosting

`vercel.json` points a static deploy at the Gradle output above. GitHub Actions workflow **Build web** uploads the same folder as the `dungeon-delver-web` artifact. Nothing in this repo deploys automatically.

Any static host works (the files are HTML, JS, WASM and a small bridge script). Serve `.wasm` as `application/wasm`.

## Play

- Click or tap to use the same controls as Android.
- WASD or arrow keys step the active hero. Space starts the adventure on the party screen and ends a turn in the dungeon. Esc closes menus. `M` opens the menu, `B` opens the bag, `1`–`4` select a hero.
- Saves live in the browser's `localStorage` (autosave plus three slots). Clearing site data deletes them.

## Android

```sh
./gradlew :app:assembleDebug
./gradlew :core:jvmTest :render:jvmTest :audio:jvmTest
```
