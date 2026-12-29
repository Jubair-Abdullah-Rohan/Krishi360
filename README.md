# Krishi 360

AI-enabled agricultural platform — Final Year Design Project, Department of CSE, Southeast University.

Krishi 360 connects six stakeholders — **Farmer, Officer, Consumer, Reseller, Investor and Admin** — in one installable Android app with separate dashboards and menus for each role.

## Features

- Role-based dashboards for Farmer, Officer, Consumer, Reseller, Investor and Admin
- Sign up / login with on-device data, works offline
- Live weather (Open-Meteo) shown consistently across screens
- Crop price charts with 1D / 1W / 1M candlestick views
- Krishi AI assistant in Bangla, Banglish and English — crop disease identification from symptoms with treatment guidance
- AI Daily Farm Summary, Crop Calendar with tasks and reminders
- Marketplace for consumers and resellers (wholesale minimum 100 kg)
- KYC by NID card or Krishok/Farmer card
- Bangla/English language switch and dark/light mode
- AI-first support with live-support ticket handoff

## Project structure

- `assets/index.html` — version chooser (Final / Classic)
- `assets/app1/` — Krishi 360 Final v1.0 (merged app)
- `assets/app2/` — Krishi 360 Classic v1.0
- `src/` — Android WebView shell (`MainActivity.java`)
- `AndroidManifest.xml`, `res/` — Android project files

The combined APK contains both app versions in one installable package (minSdk 24, targetSdk 36).
