# Building on Termux

## Setup (one time)

```bash
pkg update && pkg upgrade
pkg install gradle openjdk-21
```

Check Java version:
```bash
java -version
```

## Build

```bash
chmod +x gradlew
./gradlew build --no-daemon
```

`--no-daemon` is important on Termux — the Gradle daemon tends to get killed by Android.

If you run out of memory, try:
```bash
./gradlew build --no-daemon -Dorg.gradle.jvmargs="-Xmx1G"
```

The jar will be at `build/libs/session-id-login-mod-1.2.1.jar`.

## If it crashes during remapping

Loom's remapping step is the most memory-heavy part. If it keeps dying, use GitHub Actions instead (see `.github/workflows/build.yml`) — push the project to GitHub and it builds for free in the cloud.
