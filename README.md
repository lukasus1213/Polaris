# FakeBombs

Client-side visual utility mod for **Minecraft Java 1.21.4 + Fabric**.

## Features
- Nearby-player list (up to 64 blocks), ping, armor and held items.
- Fake leak entries using the RFC 5737 documentation-only `192.0.2.0/24` range.
- Local 60-second visual marker state with a top-right HUD tracker/countdown.
- Dark premium GUI, basic accent/background toggles.
- Right Shift opens the menu.

## Important behavior
This is a client-side visual simulation only. It does not create explosives, cause damage, destroy blocks, send player-tracking packets, or access real IP addresses. The current implementation stores fake leak data locally in memory. The marker is shown in the HUD; it does not render a custom label directly above the target's 3D model.

## Requirements
- Java 21
- Minecraft 1.21.4
- Fabric Loader
- Fabric API

## Build
On Windows:
```bat
gradlew.bat build
```
On macOS/Linux:
```bash
./gradlew build
```
The mod JAR is created in `build/libs/`.

## GitHub
Create an empty repository named `FakeBombs`, then:
```bash
git init
git add .
git commit -m "Initial FakeBombs project"
git branch -M main
git remote add origin https://github.com/YOUR_NAME/FakeBombs.git
git push -u origin main
```
Replace `YOUR_NAME` with your GitHub username.

## License
MIT.
