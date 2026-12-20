<p align="center">
<img src="patches-bundle.png" width="190">
</p>

# 🗞️ NYT Games Morphe Patches
<p align="center">

![GitHub Release](https://img.shields.io/github/v/release/TimBuckrue/nyt-morphe-patches?style=for-the-badge)
![License](https://img.shields.io/github/license/TimBuckrue/nyt-morphe-patches?style=for-the-badge)
![GitHub Stars](https://img.shields.io/github/stars/TimBuckrue/nyt-morphe-patches?style=for-the-badge)
![GitHub Forks](https://img.shields.io/github/forks/TimBuckrue/nyt-morphe-patches?style=for-the-badge)
![GitHub Issues](https://img.shields.io/github/issues/TimBuckrue/nyt-morphe-patches?style=for-the-badge)

</p>
<br/>

Morphe patches for **NYT Games** (`com.nytimes.crossword`) — the New York Times
games app (Crossword, Spelling Bee, Wordle, Quizzee, and more).

A trimmed-down fork of [rushiforai/morphe-patches](https://github.com/rushiforai/morphe-patches),
keeping only what's needed to patch the NYT Games app.

## Contents

- [How to use these patches](#how-to-use-these-patches)
- [The patch](#the-patch)
- [Patches list](#-patches-list)
- [Reporting bugs](#reporting-bugs)
- [FAQ](#faq)
- [Building](#building)
- [Disclaimer](#disclaimer)
- [Credits](#credits)

## How to use these patches

Click here to add these patches to Morphe: https://morphe.software/add-source?github=TimBuckrue/nyt-morphe-patches

Or manually add this repository URL as a patch source in Morphe: https://github.com/TimBuckrue/nyt-morphe-patches

Then patch **NYT Games** with [Morphe](https://morphe.software) and install the result.

## The patch

### Unlock subscription

Forces the app's subauth entitlement gate to report an active Games subscription.

Internally, NYT Games 6.53.0 routes every entitlement check through
`SubauthEntitlementClientImpl.P()Z` (part of the `com.nytimes.games.integrations.subauth`
rewrite introduced after 6.41). The patch fingerprints that single method — disambiguated
from the `SubauthClientImpl` facade by its call-site opcodes — and replaces its body with
`return true`. Every downstream gate (archive access, Me tab, account settings, gameplay
entitlements, …) derives from it.

> **Note:** the patch deliberately does *not* force `isLoggedIn` — faking a logged-in
> user triggers a `getMe` network call that fails server-side and lands on an
> "Oops, something went wrong" screen. Subscription state is local; account state is not.

Currently targeted at **6.53.0** (versionCode `6428696`, APKM). The compatibility entry
in [`Constants.kt`](patches/src/main/kotlin/app/template/patches/shared/Constants.kt)
is the single place to bump when a new version is supported.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.24.0](https://github.com/TimBuckrue/nyt-morphe-patches/releases/tag/v1.24.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patches** across **1 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**NYT Games**](PATCHES.md#nyt-games-comnytimescrossword) | 1 | `6.53.0` | [`com.nytimes.crossword`](https://play.google.com/store/apps/details?id=com.nytimes.crossword) |
<!-- PATCHES_END -->

## Reporting bugs

See [Capture logs](#capture-logs) before opening a bug report.

Bug reports must include:

- Logs
- App version
- Patch source release used to create the patched APK, for example `v1.24.0`
- APK source/type, for example `APKMirror APKM 4arch arm64-v8a`

Useful links:

- [Bug report](https://github.com/TimBuckrue/nyt-morphe-patches/issues/new?template=bug_report.yml)
- [Patch broken after app update](https://github.com/TimBuckrue/nyt-morphe-patches/issues/new?template=patch_broken_after_update.yml)
- [Enhancement request](https://github.com/TimBuckrue/nyt-morphe-patches/issues/new?template=enhancement_request.yml)

## FAQ

### How do I use this?

Install [Morphe](https://morphe.software), add this repo as a patch source, then patch NYT Games.

### Capture logs

Refer to the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation/blob/main/docs/morphe-resources/questions.md#40-capture-logs). When opening a bug report, include the relevant logs, the patch source release you used, and the APK source/type.

### What APK version or format should I use?

Use the version listed in the [patches list](#-patches-list). Download clean APKM files from a reputable source (e.g. APKMirror), prefer `arm64-v8a` for modern phones, and avoid already-modded or repacked APKs when reporting bugs.

### Why does the patch say "Unlock subscription" but I'm still not "logged in"?

By design — see [The patch](#the-patch). The unlock is purely local entitlement state; the account/login flow still talks to NYT servers.

## Building

```sh
./gradlew :patches:generatePatchesList
```

Produces `patches/build/libs/patches-<version>.mpp` plus a regenerated
`patches-list.json`. The Morphe plugin and patcher resolve from
[MorpheApp's GitHub Packages registry](https://morphe.software) (or the Gradle
Plugin Portal); see [`settings.gradle.kts`](settings.gradle.kts) for the local
mirror setup used during development.

## Disclaimer

> **⚠️ Legal Notice**
>
> This project is provided for **educational and research purposes only**. The patches in this repository modify a third-party application and may violate its terms of service.
>
> - This project is **not affiliated** with The New York Times Company.
> - Use these patches **at your own risk**. The author is not responsible for any consequences.
> - If you are a rights holder and believe this project infringes on your rights, please [open an issue](https://github.com/TimBuckrue/nyt-morphe-patches/issues/new?template=takedown-request.yml) and the relevant patches will be **promptly removed**.
> - Users are encouraged to **support the developers** by purchasing a legitimate subscription if they find the app useful.

## Credits

Thanks to:

- [Morphe](https://github.com/MorpheApp) for the patcher, patcher API, and Manager.
- [rushiforai/morphe-patches](https://github.com/rushiforai/morphe-patches) for the upstream patches repository this fork is based on.