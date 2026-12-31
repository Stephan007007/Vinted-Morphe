# Vinted 26.50.1 Build Notes

## Implemented (uncompiled)
- `COMPATIBILITY_VINTED` (`fr.vinted`, `26.50.1`, `ApkFileType.XAPK`, `minSdk = 32`, cert SHA-256)
- `sharedExtensionPatch` hooking `/MDActivity;`
- `Remove ads` (VintedAdManager, CatalogAdLoader, OfferAdManager, VanManager, ApplovinManager, GamManager, BannerAdLoader, BlockedAdBackfillBannerAd, RoktManager, RoktSdkInitializer, AdsInteractor, InboxAnchoredAdManagerImpl, VungleBannerAd, VungleMediationAdapter)
- `Unlock developer options` (`Installation.godWasHere()` + `MDActivity.dispatchTouchEvent` `DEBUG` field read only)
- `Search brand blacklist` (in-app `AlertDialog` manager persisted in `SharedPreferences`; open via stationary 2-finger hold or app-icon shortcut "Brand blacklist"; reflection-based recursive filter)
- `Allow screenshots` (`Ln9d;->b` and `Lrc6;->c` `Window.setFlags` -> `AllowScreenshotsPatch.setFlags`)
- `Block forced updates` (`AppUpdateNotificationHelperImpl.showForceUpdateNotification`)

## Build blocker
Cannot compile/verify with Gradle here:
1. Missing Android SDK platform (`platforms/android-XX/android.jar`) and `ANDROID_HOME`.
2. Missing GitHub Packages token (`GITHUB_TOKEN` / `gpr.key` with `read:packages`) and Gradle cache (`/root/.gradle`).

## Build commands once fixed
```bash
export ANDROID_HOME=/path/to/android-sdk
export GITHUB_TOKEN=<token-with-read:packages>
cd /root/Morphy-Patches-Creator/morphy-output/project
./gradlew :patches:build :patches:generatePatchesList :extensions:extension:assembleRelease
```

## Runtime checks / open items
- Confirm `VanManager.loadAdWithPlacement` (takes `Function2` callback) does not hang callers when returning `null` early.
- Confirm `SearchBrandBlacklistPatch` dialog opens cleanly via both 2-finger hold and app shortcut, persists across restarts, and filters nested `ListFilterOptionGroup` entries.
- Optional unpatched defense-in-depth targets: `VanMultiOfferAdProvider`, `RoktSdkWrapper.loadOffer`, `AppLovinInitProvider`, `ApplovinSdkWrapper.startInitialization`, `VintedAdManager.isProgrammaticDisabledFor`.
