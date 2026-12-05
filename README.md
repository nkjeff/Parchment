# Parchment

Minimal offline Android notes with direct Bluetooth Classic synchronization.

## Build
GitHub Actions builds the debug APK on every push to `main`. The APK is ARM64-v8a only.

## Requirements
- Android 15 target; minimum Android 6.0
- Java, SQLite, no cloud backend
- Bluetooth Classic RFCOMM; user-initiated sync only
- Black background and white text

## Security
Release synchronization must use authenticated application-layer encryption, first-pairing verification, peer-key pinning, replay protection, and integrity checks. Do not treat Bluetooth link encryption alone as the complete application security boundary.

## Signing
A release keystore must remain identical across upgrades. Never generate a new release key per build. Configure the repository secrets `SIGNING_KEYSTORE_BASE64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, and `SIGNING_KEY_PASSWORD` before producing a distributable signed release. Debug builds are for testing and cannot upgrade an APK signed with another key.
