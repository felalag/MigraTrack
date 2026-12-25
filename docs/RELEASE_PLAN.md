# Release plan for MigraTrack 1.0

| | |
|---|---|
| Analysis date | December 12, 2026. Earlier analyses: November 8, 2026, at `822ec9f`, November 14, 2026, at `bfbeed2`, December 6, 2026, at `f4c19d9`, and December 11, 2026, at `f5422a4`. On December 24, 2026, at `b9ef3ce`, only the store screenshots, the builds and the tests were checked again. On December 25, 2026, at `bff0c2f`, the same three were checked again. |
| Commit | `5b8327e84130bb09c928700889fde8a8b9423080` (`origin/main`, merge of PR #96). PR #96 changes only the build number. PRs #97–#111 merged after it. Section 6 gives the commit of each check. |
| Toolchain on the build Mac | Xcode 27.2 (27B52), installed on November 4, 2026. iOS 27.2 and watchOS 27.2 SDKs. Simulator runtimes iOS 27.0, iOS 27.1 and watchOS 27.0. |
| Earlier reports | [REVIEW_READINESS.md](REVIEW_READINESS.md) (October 14, 2026), [APP_STORE.md](APP_STORE.md), [LOCALIZATION_PLAN.md](LOCALIZATION_PLAN.md) |

This file is the only list of the work that remains before the release. [REVIEW_READINESS.md](REVIEW_READINESS.md) keeps the analysis of October 14, 2026 and links here. [APP_STORE.md](APP_STORE.md) keeps the text that you enter in App Store Connect.

Each step has an owner:

- **Code** is a Claude session in this repository. It ends in a pull request.
- **Owner** is the account holder. The step is in Apple Developer, in App Store Connect, or is a legal decision.

Each status gives its date. A status from before December 12, 2026 has a note that says why nobody checked it again.

## 1. Conclusion

The code is ready for the submission. Since November 14, 2026, PRs #50–#96 added the Apple Watch changes W1–W6, the end of an episode with a Live Activity, fixes from two walks through every iPhone and watch flow, four fixes from a review against the Apple Human Interface Guidelines, one path for an episode on the watch (PRs #87, #88), and a new design of the iPhone Live Activity (PR #95). `./gradlew check` passes on `5b8327e` on December 12, 2026. The signed archive of build 11 comes from `5bde6fe`, which has the same files as `5b8327e`. The unsigned Release archive passed on `54b90e3`, before PRs #80–#96 (section 6).

Builds 1–10 of version 1.0.0 are in App Store Connect. PRs #61–#84 say so for builds 1–8, and the archives of builds 9 and 10 record their uploads. Build 11 (PR #96) adds PRs #93–#95: a fix of the Log Migraine complication, the whole time in the compact Dynamic Island, and the new Live Activity. On December 12, 2026, a Code session archived `5bde6fe`, signed it with team `V3D2X838L7` and uploaded it with `xcodebuild -exportArchive`. The result was "Upload succeeded". The processing in App Store Connect was not complete when the session ended. The TestFlight state of builds 9–11: not known. Build 12 (PR #100) adds PRs #98 and #99, and its archive records the upload of December 24, 2026.

Build 13 (PR #105) adds PRs #101–#103. A Code session archived `c3abcf1`, which differs from `34e10b5` (PR #105) only in this plan, and uploaded it on December 24, 2026. The result was "Upload succeeded". The processing in App Store Connect was not complete when this plan was updated. The new store screenshots show changes of PRs #102 and #103, so the submission needs build 13 or later (N21). `./gradlew check` passes on the files of `b9ef3ce` on December 24, 2026.

Build 14 adds PRs #107–#109. A Code session archived `bff0c2f` (PR #109) with only the build number changed, and uploaded it on December 25, 2026. The result was "Upload succeeded". The processing in App Store Connect was not complete when this plan was updated. The new screenshot 01 of the iPhone shows the Summary of PR #108, so the submission needs build 14 or later (N21). `./gradlew check` passes on `bff0c2f` with the new build number.

Build 15 adds PR #111 (N23). A Code session archived `429b33d` (PR #111) with only the build number changed, and uploaded it on December 25, 2026. The result was "Upload succeeded".

On December 25, 2026, the owner submitted version 1.0.0 with build 15. The state is "Waiting for Review" (step 20).

The work that remains:

1. **Wait for App Review.** If App Review asks a question or refuses the version, answer it before other work.
2. **Release the version after the approval (step 21).** Nobody reported which release option the owner selected.
3. **Add the localizations that version 1.0 does not have (step 12).** Nobody reported which ones the owner added.

## 2. Current state

### 2.1 Pull requests

On December 12, 2026, `origin/main` contains all pull requests from #1 to #96, except #5, #62, #86 and #89. Number #67 is not a pull request: the GitHub API returns 404 for it. PR #88 merged into the branch of PR #87, so it reached `main` with PR #87.

| PR | State | What is necessary to merge it | Conflicts |
|---|---|---|---|
| #47–#49 Release documents, N12 and N6, signing team | Merged on November 8 and November 14, 2026 | — | — |
| #50–#96, except #62, #67, #86 and #89 | Merged from November 14 to December 12, 2026. Section 2.2 lists them. | — | — |
| #86 End Episode control opens the app | Closed on December 11, 2026, without a merge | — | PR #88 removes the control. |
| #89 Version 1.0.1 and build 10 | Closed on December 11, 2026, when its branch got a new name | — | PR #90 replaces it. The version stays 1.0.0. |
| #5 Decision on accounts and cloud storage | Open, draft, since October 14, 2026 | Mark it ready for review, then merge it. It adds only `docs/AUTH_AND_SYNC_PROPOSAL.md`. It does not block the release. | None. GitHub reports it as mergeable on December 12, 2026. |
| #62 Apple Watch proposals W1–W12 | Open, draft, since December 5, 2026 | Mark it ready for review, then merge it. It adds only `docs/WATCH_APP_PROPOSALS.md` and an `exclude` entry in [_config.yml](_config.yml). W1–W6 are merged (PRs #63–#66). W7–W12 do not block the release. | None. GitHub reports it as mergeable on December 12, 2026. |

### 2.2 Work merged since October 16, 2026

| Area | Pull requests | Effect on the release |
|---|---|---|
| Clinical texts (ICHD-3), developer name in the Privacy Policy | #16 | Closes D6 and D8 |
| iPhone Duo layouts | #17 | Closes N1 |
| New app icon, website favicon, dot-grid mark in the header | #18, #19 | The icon has no Activity rings. The screenshots must show the new icon and mark. |
| User journey report, four small fixes | #20, #21 | No open finding |
| Localization stage 1 (strings, catalogs, dates, report, tools, scripts and direction) | #22–#35 | Closes D10. The app uses the region format for dates and numbers. |
| Translations, batches 2–9: 47 languages | #36, #38–#45 | 46 App Store metadata files in [app-store](app-store/). Translated Terms and Privacy Policy in the app. |
| Navigation guards, Siri medication names, list separator | #31, #33, #34, #37, #46 | No open finding |
| Release documents: new age rating questions, iPhone Duo sizes, decision on the languages | #47 | Closes step 3 and step 5 |
| User Defaults read only in Debug, Pages `exclude` entries end with `/` | #48 | Closes N12 and N6 |
| Signing team | #49 | Closes B1 in the code. Automatic signing registered the App IDs and the App Group. |
| This file, store name "MigraTrack: Migraine Diary" | #50, #53 | Closes N13 and step 22. #53 records step 7. |
| iPhone Duo proposals and adaptation: tab rail, two panes, fold avoidance, popovers, landscape | #51, #52 | No open finding. The iPhone Duo screenshots are in the store set of 1.0 (N20). |
| Health update purpose string, `verifyPurposeStrings` in `check` | #54 | The first upload of build 1 failed without `NSHealthUpdateUsageDescription`. With it, build 1 reached App Store Connect. |
| iPhone UI: onboarding back chevron only, "Today" under the Summary strip, Export tiles, calendar day count and month swipes, tab swipe | #55–#60 | The store screenshots of November 15 are older (N20). |
| Apple Watch W1–W6: privacy on a lowered wrist, Double Tap, Siri on the watch, medications and Edit Episode, end of an episode | #63–#66 | #66 adds the Live Activity extension (N19) and closes J1. |
| Episode end time, one ongoing episode, end and log flows on the watch | #69, #71, #73 | The Summary shows an "Episode in progress" card (N20). |
| Bug fixes from walks through every watch and iPhone flow | #75, #77 | #77 adds the end and the duration of each episode to the PDF and XLSX reports (J6). |
| Fixes from the review against the Apple Human Interface Guidelines of December 6, 2026: the chips of the Last Episode card below the label and the date, a shape for each day state, touch areas of at least 44 × 44 pt, Save Episode in a bar above the tab bar | #80–#83 | The Summary, Log Episode and Insights screens look different from the store screenshots (N20). |
| One path for an episode on the watch: the iPhone Live Activity is the one display and the one stop outside the app. No Log Migraine control and no End Episode control. The complication has no "Episode in progress" state. End Episode stays on the watch Summary. | #87, #88 | PR #92 removes the control from the localized descriptions (N22). |
| Fixes after a walk through every flow of build 10 on simulators | #93, #94 | #93: after the iPhone ends an episode, a tap on the watch complication opens the logger again. #94: the compact Dynamic Island shows the whole time after one hour. |
| New design of the iPhone Live Activity: a round stop button, the app icon, and the time below the title. The card in the watch Smart Stack does not change. | #95 | No store screenshot shows the Live Activity (N20). |
| Calendar day count, the summary flash after a complication tap, and the glow removed | #98, #99 | In build 12. |
| Undo for End Episode, a question before unsaved edits are lost, a calendar that follows the finger, numbers on the whole pain scale, text to 200% on three screens, and plain words in the form | #101, #102 | In build 13 (N21). The store screenshots show the new form. |
| Watch: Undo for End Episode, optional details after "Episode logged", no medication marked in advance, the ongoing episode in the complication, and one look for End Episode | #103 | In build 13 (N21). The watch screenshot 01 shows the new screen. |
| The iPhone wakes the watch app when an episode changes, so that the complication does not show an ended one | #107 | In build 14 (N21). It needs a test on a real watch (step 9). |
| Summary: fewer captions, the medical disclaimer at the end of the page, the sleep hint only when the app can read no sleep, and the sleep of the night before until the sleep of today arrives | #108, #109 | In build 14 (N21). The iPhone screenshot 01 shows the new page. |
| Siri and Shortcuts save no medications, plain words in the trigger descriptions, the report title "Migraine Diary Report", and a plain export error | #111 | In build 15 (N23). |
| Build numbers 2–15 for TestFlight | #61, #68, #70, #72, #74, #76, #78, #84, #90, #96, #100, #105, #110, and the PR that sets build 15 | Section 2.3, B1 |

### 2.3 Status of each finding

The section "Remaining before release" of October 16, 2026 was never committed. This table replaces it. A row without a date has the state of December 6, 2026. The rows B4, J5 and N22 have the state of December 11, 2026. The row N18 has the state of December 12, 2026. The row N10 has the state of December 24, 2026. The rows B1, B2, B3, N8, N15, N19, N20, N21 and N23 have the state of December 25, 2026.

| ID | Status | Evidence |
|---|---|---|
| B1 | Closed on December 25, 2026 | [Config.xcconfig:3](../iosApp/Configuration/Config.xcconfig#L3) has `TEAM_ID = V3D2X838L7` (PR #49). [Config.xcconfig:14](../iosApp/Configuration/Config.xcconfig#L14) has build 15. The PRs that set each build number say that builds 1–8 are in App Store Connect, and the archives of builds 9 and 10 record their uploads. Build 11 has PRs #93–#95. On December 12, 2026, a Code session archived `5bde6fe`, signed it with team `V3D2X838L7` and uploaded it with `xcodebuild -exportArchive`. The result was "Upload succeeded", and the archive on the build Mac records the upload (section 6). The processing in App Store Connect was not complete when the session ended. The archives of builds 12 and 13 record their uploads on December 24, 2026. Build 13 has PRs #101–#103. The archive of build 14 records its upload on December 25, 2026, and build 14 has PRs #107–#109 (N21). The archive of build 15 records its upload on the same day, and build 15 has PR #111 (N23). On December 25, 2026, the owner reported that the device test of build 15 passed. |
| B2 | Closed on December 25, 2026 | The owner reported the upload (step 13). |
| B3 | Closed on December 25, 2026 | App Store Connect accepted the submission (step 20). |
| B4 | Closed by PR #92 | The 46 localized descriptions in [app-store](app-store/) name only the complication (N22). |
| R1 | Closed by PRs #13, #18 | The icon is a 5 × 5 day-dot grid. The Summary uses a day strip, and the watch uses a gauge. |
| R2 | Closed by PR #15 | [Info.plist:31](../iosApp/iosApp/Info.plist#L31) promises only last night's sleep on the Summary. [Info.plist:33](../iosApp/iosApp/Info.plist#L33) says that the app saves nothing to Health (PR #54). |
| R3 | Closed by PRs #13, #15 | No code contains "Biometric". The Summary and the last onboarding step show the doctor reminder. |
| D1 | Open, accepted for 1.0 | [Theme.kt:95](../composeApp/src/commonMain/kotlin/com/migratrack/app/ui/theme/Theme.kt#L95) caps the text at 135%. Do not declare Larger Text. |
| D2 | Open | VoiceOver is not tested on a device. Do not declare VoiceOver. |
| D3 | Closed by PR #13 | [SummaryView.swift:75](../iosApp/watchApp/SummaryView.swift#L75) shows the caption "Pain-free days". |
| D4 | Closed by PR #15 | The complication shows "–" when the read fails. |
| D5 | Superseded by PR #77 | The report shows the start, the end and the duration of an episode. |
| D6 | Closed by PR #16 | [strings.xml:529](../composeApp/src/commonMain/composeResources/values/strings.xml#L529) says "15 or more headache days a month". The ranges are "5–7" and "8+" ([strings.xml:547](../composeApp/src/commonMain/composeResources/values/strings.xml#L547)). |
| D7 | Open, low risk | Guideline 5.1.1(ix) asks for a legal entity that provides the services in healthcare. The review notes say that the app provides no healthcare service. |
| D8 | Closed by PR #16 | [privacy-policy.md:15](legal/files/privacy-policy.md#L15) names the developer. Line 21 gives the retention. |
| D9 | Closed by PR #15 | The Delete All Data dialog names the watch copy and the backups. |
| D10 | Closed by PR #29 | [SystemFormats.kt](../composeApp/src/iosMain/kotlin/com/migratrack/app/ui/SystemFormats.kt) uses the region format. PR #47 updated the D10 row in REVIEW_READINESS.md. |
| D11 | Closed by PR #15 | Settings has no online dot. |
| J1 | Closed by PR #66 | [Episode.kt](../shared/domain/src/commonMain/kotlin/com/migratrack/domain/model/Episode.kt) has `endedAt`. The user ends an episode on the iPhone, in a Live Activity and on the watch. |
| J2 | Open, for 1.1 | [EpisodeLogging.kt:62](../shared/domain/src/commonMain/kotlin/com/migratrack/domain/usecase/EpisodeLogging.kt#L62) gives each medication the start time. [EpisodeLogging.kt:98](../shared/domain/src/commonMain/kotlin/com/migratrack/domain/usecase/EpisodeLogging.kt#L98) keys intakes by medication ID. |
| J3 | Open, for 1.1 | [ClinicalReport.kt](../shared/export/src/commonMain/kotlin/com/migratrack/export/report/ClinicalReport.kt) has no table by month. |
| J4 | Open, for 1.1 | The project does not use `UserNotifications`. |
| J5 | Open, for 1.1 | The watch has the Log Migraine widget and no control since PRs #87 and #88 ([Complications.swift](../iosApp/watchComplications/Complications.swift)). The iPhone has only the Live Activity ([MigraineLiveActivity.swift](../iosApp/widgets/MigraineLiveActivity.swift), PR #66), with no Home Screen widget and no control. |
| J6 | Open, for 1.1 | The report has no monthly migraine days. PR #77 added the end and the duration of each episode. |
| J7 | Open, for 1.1 | The app cannot import data. |
| J8 | Open, for 1.1 | The schema in [shared/data](../shared/data/src/commonMain/sqldelight) stores no UTC offset. |
| J9 | Open, for 1.1 | [HealthKitSleepDataSource.kt:39](../composeApp/src/iosMain/kotlin/com/migratrack/app/platform/HealthKitSleepDataSource.kt#L39) reads only sleep analysis. |
| J10 | Open, for 1.1 | The watch cannot set a past time. Since PR #65, Edit Episode on the watch sets the medications, the region, the symptoms and the triggers. |
| J11 | Open, low | The delete dialog tells the user to export first, but has no Export button. |
| J12 | No gap | Migrations `1.sqm`–`3.sqm` and the schemas `1.db`–`4.db` are in [shared/data](../shared/data/src/commonMain/sqldelight). `MigrationTest` and `verifyCommonMainMigraTrackDatabaseMigration` pass. |
| N1 | Closed by PRs #17, #52 | The layouts keep out of the side status bar and show a tab rail on the inner display ([iphone-duo](iphone-duo/)). |
| N2 | Closed | [APP_STORE.md](APP_STORE.md#review-risks-found-on-october-14-2026) no longer has the stale line about pain-free days before the first launch. |
| N3 | No gap | From April 2027, uploads need the iOS 27 and watchOS 27 SDKs and iOS 15 as the lowest target. Xcode 27.2 and the targets (iOS 18.5, watchOS 11) agree. |
| N4 | Recurs as N7 | — |
| N5 | Closed | PR #17 tested iPhone Duo with the iOS 27.1 runtime. |
| N6 | Closed by PR #48 | `/terms/` returns HTTP 200 on December 6, 2026. |
| N7 | Closed | `xcrun simctl list runtimes` answers in 0.4 s on December 6, 2026. |
| N8 | Closed on December 25, 2026 | Step 14 |
| N9 | Closed | Step 2 |
| N10 | Closed | The set of December 24, 2026 does not show the Settings screen. |
| N11 | Accepted for 1.0 | Step 3 |
| N12 | Closed by PR #48 | [MainViewController.kt:68](../composeApp/src/iosMain/kotlin/com/migratrack/app/MainViewController.kt#L68) reads the key only when `Platform.isDebugBinary` is true. Section 6 has the `nm` result. |
| N13 | Closed by PR #50 | `RELEASE_PLAN.md` is in `main`. |
| N14 | Changed by PR #66 | Section 2.5 |
| N15 | Closed on December 25, 2026 | Step 14 |
| N16 | Closed | The app record uses "MigraTrack: Migraine Diary" (step 10). |
| N17 | Closed | The website is at `https://felalag.github.io/MigraTrack/`. |
| N18 | Closed by PR #50 | PR #50 merged before build 1, so builds 1–11 contain the legal name "Iryna Babayed". |
| N19 | Closed on December 25, 2026 | Section 2.6, step 8 |
| N20 | Closed on December 25, 2026 | Section 2.6 |
| N21 | Closed on December 25, 2026 | The owner submitted build 15 (step 20). Section 2.6 |
| N22 | Closed by PR #92 | Step 12 |
| N23 | Closed on December 25, 2026: build 15 is uploaded | Section 2.8 |

### 2.4 Findings of November 8, 2026

- **N6. The Terms page returns 404.** Batch 9 (PR #45) added `legal/files/te` (Telugu) to `exclude` in [_config.yml](_config.yml). Jekyll compares an `exclude` entry as a prefix of the path, so the entry also excludes `legal/files/terms-of-service.md`. The same rule makes `legal/files/pt` match `pt-PT`, but that folder is excluded anyway. PR #48 ends each folder entry with `/`. `TranslationCheck` now reports an entry that hides a file outside its folder.
- **N7. Xcode 27.2 needs its first-launch step.** Run `sudo xcodebuild -runFirstLaunch` once on the build Mac. This is the same problem as N4 after the update to Xcode 27.1. Closed: the owner ran it before November 14, 2026.
- **N8. New age rating questions.** From November 16, 2026, the questionnaire asks about Shared Location and about Dating and Relationships. All apps must answer them by January 12, 2027 ([Apple Developer News](https://developer.apple.com/news/), November 2, 2026). The answer for MigraTrack is "No" for both. PR #47 added them to [APP_STORE.md](APP_STORE.md#age-rating).
- **N9. New agreements.** Apple updated the Apple Developer Program License Agreement on October 13 and on October 29, 2026. App Store Connect blocks new submissions until the account holder accepts the latest version.
- **N10. App Review Guidelines of October 16, 2026.** The new guideline 2.5.19 is about hidden features. Only Debug builds read the `-MigraTrackScreen` launch argument and show the Developer section, so the Release build has no hidden feature. Do not take store screenshots of the Settings screen from a Debug build, because it shows the Developer section.
- **N11. Translations without a native reader.** Nobody who speaks the language read 45 of the 47 translations. The owner reads only Russian and Belarusian (README, "Known limits"). The owner decided on November 8, 2026 that all 47 languages ship in 1.0 (step 3). PRs #66 and #77 added new strings in all languages, and nobody who speaks them read these either.
- **N12. A required-reason API without a reason.** PR #32 added the screenshot launch argument. Before PR #48, `MainViewController.kt` read `NSUserDefaults` in every build, and `takeIf` dropped the value only after the read. `nm -u` on the Release binary found `_OBJC_CLASS_$_NSUserDefaults` next to `_stat` and `_fstat`. The manifest declares only `NSPrivacyAccessedAPICategoryFileTimestamp` (`C617.1`). Since May 1, 2024, App Store Connect refuses such an upload ([Describing use of required reason API](https://developer.apple.com/documentation/bundleresources/describing-use-of-required-reason-api)). PR #48 reads the key only in a Debug build. Kotlin/Native removes the Debug branch from the Release binary, so the binary does not import `NSUserDefaults`, and the manifest needs no new reason.

### 2.5 Findings of November 14, 2026

- **N13. Broken links on `main`.** [APP_STORE.md](APP_STORE.md) and [REVIEW_READINESS.md](REVIEW_READINESS.md) linked to `RELEASE_PLAN.md` before the file was in `main`. Closed by PR #50.
- **N14. The iPhone app has no App Group.** Only the watch app and the complications share the database ([MigraTrackWatch.entitlements](../iosApp/watchApp/MigraTrackWatch.entitlements)). The iPhone App ID needs HealthKit, and no App Group. This is still true on December 6, 2026. The new widget extension (N19) has no entitlements file, so its App ID needs no capability.
- **N15. The new age rating questions are not in App Store Connect before November 16, 2026.** The owner answered the questionnaire on November 14, 2026, before that date. On December 25, 2026, the owner opened it again, answered the two new questions and saved it. The rating is 4+.
- **N16. The name "MigraTrack" is reserved.** On November 14, 2026, App Store Connect refused the name "MigraTrack", because another developer has an app record with it. No storefront of 24 that the iTunes Search API checked has a published app with this name. The owner created the record as "MigraTrack: Migraine Diary". [APP_STORE.md](APP_STORE.md#app-information) and the 46 files in [app-store](app-store/) use this name. The Home Screen still shows "MigraTrack".
- **N17. The repository name had a typo.** The repository was `felalag/MirgaTrack`, so the website was `felalag.github.io/MirgaTrack/`. On November 14, 2026, the repository became `felalag/MigraTrack`. The website is now `https://felalag.github.io/MigraTrack/`, and the old address returns HTTP 404. The app binary contains no website address. Git and the GitHub API redirect the old repository name.
- **N18. The developer name.** The legal name on the account is "Iryna Babayed". The Privacy Policy, its 47 translations and the copyright said "Ira Babayed". On November 15, 2026, all of them changed to "Iryna Babayed", so that they agree with the seller name on the product page.

### 2.6 New findings on December 6, 2026

- **N19. A fourth App ID.** PR #66 added the widget extension `MigraTrackWidgets` with the bundle ID `com.migratrack.app.widgets` ([project.pbxproj](../iosApp/iosApp.xcodeproj/project.pbxproj)). It shows the Live Activity on the Lock Screen, in the Dynamic Island and in the Apple Watch Smart Stack. The iPhone app embeds it, and it has its own privacy manifest ([widgets/PrivacyInfo.xcprivacy](../iosApp/widgets/PrivacyInfo.xcprivacy)). It has no entitlements file, so its App ID needs no capability. Builds 3–11 contain it and reached App Store Connect, so automatic signing registered the App ID. On December 25, 2026, the owner saw it in the Identifiers list of Apple Developer, with the name "XC com migratrack app widgets". The upload of build 15 signed the extension with an App Store profile for this App ID.
- **N20. The store screenshots showed an older UI.** The set of November 15, 2026 came from `9afb055`, and PRs #55–#103 changed its screens. On December 24, 2026, a Code session took a new set of 16 screenshots from Debug builds. The watch screenshot 01 comes from `b9ef3ce`, after PR #103 changed its screen. PR #108 then moved the medical disclaimer on the Summary. So on December 25, 2026, a Code session took the iPhone screenshot 01 again in both sizes, with the Summary code of `bff0c2f`. The iPhone screenshots 04 and 06 are from later that day (N23). The other 9 come from `1ddb981`:
  - **iPhone, 1206 × 2622 and 1320 × 2868:** 01 Summary, 02 Log Episode, 03 Insights, 04 PDF report, 05 Export, 06 onboarding (Your Triggers).
  - **Apple Watch, 416 × 496:** 01 Episode logged with Add Details, 02 the corner complication, 03 Summary, 04 Pain Intensity.

  The files are in `app-store-screenshots/` in the project folder on the build Mac, outside Git. They are plain screenshots with sample data and no alpha channel. The set does not show the "Episode in progress" card, the Live Activity, or End Episode on the watch.

  The owner uploads the designed set in `app-store-screenshots/final-b2`. Each image has a short headline, a light background, and the app screen in a plain frame. `iphone-6.3`, `iphone-6.9` and `watch-b2` use the plain screenshots above. `iphone-duo-outer` (1398 × 2034) and `iphone-duo-inner` (2853 × 2007) use new screenshots of December 25, 2026, from a Debug build of `27c7aed` on an iPhone Duo simulator with iOS 27.1. `creative-assets` has the product page header (3840 × 1646) and the search results image (3840 × 2560). `watch` has the plain watch screenshots as a reserve.
- **N21. Builds 7–13 lack later changes.** PR #76 set build 7 before PR #77 merged. So build 7 does not have the six iPhone fixes of PR #77, among them the duration in the reports and the Live Activity after an edit of the start. PR #78 set build 8 for them. Build 8 does not have the four fixes of PRs #80–#83, and the new screenshots show these fixes (N20). PR #84 set build 9 for them, and build 9 was uploaded on December 6, 2026. Build 9 does not have PRs #87 and #88. PR #90 set build 10 for them, and build 10 was uploaded on December 11, 2026. Build 10 does not have PRs #93–#95. PR #88 caused the error that PR #93 fixes, so build 10 has this error. PR #96 sets build 11, and build 11 was uploaded on December 12, 2026. Build 11 does not have PRs #98 and #99. PR #100 sets build 12 for them, and build 12 was uploaded on December 24, 2026. Build 12 does not have PRs #101–#103. PR #105 sets build 13 for them, and build 13 was uploaded on December 24, 2026. Build 13 does not have PRs #107–#109. Build 14 has them, and it was uploaded on December 25, 2026. The store screenshots show the form of PR #102, the "Episode logged" screen of PR #103 and the Summary of PR #108. Build 14 does not have PR #111 (N23). Submit build 15 or later (step 20).

### 2.7 New finding on December 11, 2026

- **N22. The localized descriptions name the removed control.** PRs #87 and #88 removed the Log Migraine and End Episode controls from the watch, and the English description in [APP_STORE.md](APP_STORE.md) no longer names a control. The third APPLE WATCH line of the 46 files in [app-store](app-store/) offered a control in Control Center, for example in [de.md:46](app-store/de.md#L46). A description that promises a feature the app does not have can fail App Review (guideline 2.3, Accurate Metadata). PR #92 removes that part of the line in each language, so step 12 can copy the fields.

### 2.8 New finding on December 25, 2026

- **N23. An App Review audit of build 14.** The audit read the code, the metadata and the archive. Build 14 does not have these changes, so the submission needs build 15 or later:
  - Siri and Shortcuts save no medications, on the iPhone and on the watch. Before, they saved each acute medication of the profile as taken, and the report counted it (guideline 1.4.1).
  - Twelve trigger descriptions use plain words. Before, some named a mechanism without a source, for example "Adenosine receptor shifts".
  - The report has the title "Migraine Diary Report" in place of "Clinical Migraine Report".
  - A failed export shows one plain message and no technical text.
  - The notes for App Review in [APP_STORE.md](APP_STORE.md#app-review-information) now describe the Live Activity, the reports, and Siri on the watch.

  The store screenshots 04 (PDF report) and 06 (Your Triggers) showed the old texts. On December 25, 2026, a Code session took them again in both iPhone sizes, from a Debug build of `27c7aed` with the same sample data.

#### Device test for step 9

Use an iPhone with a paired Apple Watch and the build from TestFlight. Nobody reported a device test before December 25, 2026.

| # | Do this | Expected result |
|---|---|---|
| 1 | Delete the app, install the build, and complete the setup with two acute medications. | The Summary opens. No permission dialog shows before you ask for one. |
| 2 | Say "Log a migraine in MigraTrack" to the iPhone. | Siri names the intensity and no medication. The episode in Edit Episode has no medications. |
| 3 | Lock the iPhone. Look at the Lock Screen, the Dynamic Island and the watch Smart Stack. | Each one shows the elapsed time. |
| 4 | Tap the stop button on the Lock Screen. | The episode ends on the iPhone and on the watch. The complication stops its timer in a few seconds. |
| 5 | Say the same phrase to the watch. | The watch names the intensity and no medication. The episode shows on the iPhone. |
| 6 | End the episode. Turn on airplane mode on the iPhone, and log and end an episode on the watch. Turn airplane mode off. | The iPhone gets the episode with its end. |
| 7 | Tap Connect Apple Health and allow Sleep. Then repeat on a clean install and do not allow it. | The Summary shows the sleep, or "Not recorded" with a hint. The app continues to work. |
| 8 | Export the PDF and the Excel file. Share one of them. | Both open. The title is "Migraine Diary Report", and the PDF counts no medication from steps 2 and 5. |
| 9 | Tap Delete All Data. | The welcome screen shows. The watch deletes its copy at the next sync. |

## 3. Apple requirements on November 8, 2026

Nobody read these pages again after November 8, 2026. Read the Apple Developer News page again before the submission (step 20).

| Topic | Requirement | Effect on MigraTrack | Source |
|---|---|---|---|
| Xcode and SDK | Now: Xcode 26 or later with the iOS 26 and watchOS 26 SDKs (since April 28, 2026), and iOS 13 or later as the target (since September 9, 2026). From April 2027: the iOS 27 and watchOS 27 SDKs, and iOS 15 or later. | Xcode 27.2 meets both. | [Upcoming requirements](https://developer.apple.com/news/upcoming-requirements/), [Submit your apps](https://developer.apple.com/app-store/submissions/) |
| iPhone screenshots | Required: at least one screenshot for "iPhone with Dynamic Island (medium display)", 1206 × 2622 or 1179 × 2556. Without a set for the large display (1320 × 2868, 1290 × 2796 or 1260 × 2736), App Store Connect requires the older Face ID set. App Store Connect scales the largest set down to smaller sizes. | iPhone 18 Pro gives 1206 × 2622. iPhone 18 Pro Max gives 1320 × 2868. Upload both. | [Screenshot specifications](https://developer.apple.com/help/app-store-connect/reference/app-information/screenshot-specifications) |
| iPhone Duo screenshots | Outer display 1398 × 2034, inner display 2007 × 2853. Optional now. From April 2027, required for apps built with the iOS 27.1 SDK or later. With them, the product page shows a "made for iPhone Duo" badge. | Optional for 1.0, and the store set has both displays (N20). Required for the first update after April 2027, because Xcode 27.2 builds with a later SDK than 27.1. | Same page; [Prepare for iPhone Duo](https://developer.apple.com/iphone-duo/prepare/); Apple Developer News, October 5, 2026 |
| Apple Watch screenshots | One of six sizes, for example 416 × 496 (Series 10–12). Use the same size in all localizations. | Use the Series 12 (46 mm) simulator. | Screenshot specifications |
| Localized metadata | 50 localizations. Each has its own name, subtitle, description, keywords, promotional text and Privacy Policy URL. A new localization takes the screenshots of the primary language until you upload others. A storefront without a matching localization shows the primary language. | 46 files in [app-store](app-store/) + English (U.S.). English (U.K.), (Australia) and (Canada) are optional; without them these storefronts show English (U.S.). | [App Store localizations](https://developer.apple.com/help/app-store-connect/reference/app-store-localizations), [Localize app information](https://developer.apple.com/help/app-store-connect/manage-app-information/localize-app-information) |
| Languages of the binary | Apple separates the metadata languages from the languages of the binary. The product page lists the languages of the binary. | The archive has 51 `.lproj` folders (section 6). | Localize app information |
| Age rating | The questionnaire of 2026 gives 4+, 9+, 13+, 16+ or 18+. "Medical or Treatment Information": Infrequent gives 13+, Frequent gives 16+. "Health or Wellness Topics" gives 9+. New questions from November 16, 2026 (N8). | Expected 4+. The answers are in [APP_STORE.md](APP_STORE.md#age-rating). | [Age ratings values and definitions](https://developer.apple.com/help/app-store-connect/reference/app-information/age-ratings-values-and-definitions) |
| App Privacy | "Collect" means to send data off the device so that the developer or a partner can access it longer than the request takes. Data that the app processes only on the device is not collected. | "Data Not Collected". The transfer between the user's iPhone and watch gives nobody else access. | [App privacy details](https://developer.apple.com/app-store/app-privacy-details/) |
| Accessibility Nutrition Labels | Voluntary now. Apple says that they become mandatory later, with no date. Larger Text needs 200% or the largest system size. | Declare Dark Interface only. Do not declare Larger Text (D1) or VoiceOver (D2). | [Overview of Accessibility Nutrition Labels](https://developer.apple.com/help/app-store-connect/manage-app-accessibility/overview-of-accessibility-nutrition-labels) |
| EU Digital Services Act | Every account declares a trader status, also without EU distribution. A non-trader gives no contact data. EU users then see that consumer law does not apply. | The owner declared "not a trader" (step 6). | [Manage DSA trader requirements](https://developer.apple.com/help/app-store-connect/manage-compliance-information/manage-european-union-digital-services-act-trader-requirements) |
| Regulated medical device | Necessary for apps in the EU/EEA, UK or US with the category Health & Fitness or Medical. | Answer "No". The app has no clearance and no CE or UKCA mark. | [Declare regulated medical device status](https://developer.apple.com/help/app-store-connect/manage-app-information/declare-regulated-medical-device-status/) |
| China mainland | "Some apps" need an ICP filing number from the MIIT. Apple does not say which apps. | No China mainland in 1.0 (step 3). | [App information](https://developer.apple.com/help/app-store-connect/reference/app-information/app-information) |
| App Review Guidelines | Last updated October 16, 2026. 1.4.1 (doctor reminder), 5.1.1(ix) (regulated fields), 5.1.3 (no health data in iCloud). | No new gap (N10, D7). | [App Review Guidelines](https://developer.apple.com/app-store/review/guidelines/) |

## 4. What blocks the release

No open blocker. The version waits for App Review (step 20).

## 5. Step-by-step plan

Do the steps in this order. A step can start when the steps in its "Needs" column are done. The "Status" column gives the state on December 12, 2026. Steps 7–9, 11–14, 19 and 20 have the state of December 25, 2026. "Not known" means that the owner did not report the state. A status of November 14, 2026 is the last state that the owner reported.

| # | Step | Owner | Needs | Status | Done when |
|---|---|---|---|---|---|
| 1 | Run `sudo xcodebuild -runFirstLaunch` on the build Mac. | Owner | — | Done | `xcrun simctl list runtimes` answers in a few seconds. |
| 2 | **Membership and agreements.** Make sure that the Individual membership is active. In Business › Agreements, accept the latest Apple Developer Program License Agreement (N9). A free app needs no Paid Apps Agreement, no tax forms and no bank account. | Owner | — | Done. The Free Apps Agreement is Active from November 8, 2026 to October 19, 2027. The Paid Apps Agreement stays "New", because the app is free. | — |
| 3 | **Decide the scope of 1.0.** | Owner | — | Done on November 8, 2026: all 47 languages, no China mainland ([APP_STORE.md](APP_STORE.md#localizations)) | — |
| 4 | **Fix the two code blockers** N12 and N6. | Code | — | Done, PR #48 | — |
| 5 | **Refresh the release documents.** | Code | 3 | Done, PR #47 | — |
| 6 | **DSA.** In Business › Agreements › Compliance, declare "I'm not a trader under the DSA". Change it if the app later earns money. | Owner | 2 | Done. Business › Compliance shows the Digital Services Act as Active for 27 countries or regions, updated on November 8, 2026. | — |
| 7 | **Simulator check and store screenshots.** Do a clean install on iPhone 18 Pro, a run with data on iPhone 18 Pro Max, the watch on Series 12 (46 mm), and one Arabic and one Japanese run. Then take the English screenshots: iPhone 18 Pro (1206 × 2622), iPhone 18 Pro Max (1320 × 2868), and the watch (416 × 496). Use a Release build, or a Debug build without the Settings screen (N10). Use the data and the order of the set of November 15, 2026 (its README in the session notes). | Code | 1, 4 | Done on December 24, 2026 for the screenshots, and on December 25, 2026 for the iPhone screenshot 01 (N20). The new set replaces the set of November 15, 2026 (PR #53). The other simulator checks are from November 15, 2026. | `app-store-screenshots/` has six files for each iPhone size and four for the watch. |
| 8 | **Identifiers.** The App Group `group.com.migratrack.app`, and the App IDs `com.migratrack.app` (HealthKit), `com.migratrack.app.widgets` (no capability, N19), `com.migratrack.app.watchkitapp` (App Groups) and `com.migratrack.app.watchkitapp.complications` (App Groups). | Owner | 2 | Done. On December 25, 2026, the Identifiers list showed the four App IDs (N19). | Certificates, Identifiers & Profiles lists the four App IDs. |
| 9 | **Signing and TestFlight.** Archive `main` in Xcode. Open **Generate Privacy Report**. In Organizer, select Distribute App › App Store Connect. Install the build from TestFlight on an iPhone with a paired Apple Watch. Do the review notes of APP_STORE.md as a test. Also test what the simulator cannot: Double Tap, the Live Activity on the Lock Screen and in the Smart Stack, sleep from Health, and the sync between the watch and the iPhone. PR #84 names three more checks for a device. They are the Save Episode bar with the keyboard, the touch areas with a finger, and the day marks on the display. PR #88 adds two: during an episode, the Live Activity shows in the watch Smart Stack and as an icon on the watch face, and its End Episode ends the episode on the iPhone and on the watch. With the iPhone away, End Episode on the watch Summary ends it, and the iPhone gets the end when it comes back. PR #95 adds two: VoiceOver reads the round stop button as "End Episode", and the minimal Dynamic Island shows the app icon next to a second Live Activity. PR #103 adds three: Undo on "Episode ended" reaches the iPhone, the complication shows an ongoing episode and stops when it ends, and the Smart Stack card shows the stop button. PR #107 adds one: after End Episode in the Smart Stack, the complication on the watch face stops its timer in a few seconds. PR #109 adds one: after midnight, the Summary shows the sleep of the night before with its date. If you restart the iPhone during an episode, the Live Activity can take up to three minutes to come back. | Owner | 2, 8, 10 | Builds 1–10 are in App Store Connect. PRs #61, #68, #70, #72, #74, #76, #78 and #84 say so for builds 1–8, and the archives of builds 9 and 10 record their uploads. Build 11 (PR #96) was uploaded on December 12, 2026: a Code session archived `5bde6fe` with team `V3D2X838L7`, and `xcodebuild -exportArchive` reported "Upload succeeded". The archive of build 12 (PR #100) records its upload on December 24, 2026. Build 13 (PR #105) has PRs #101–#103 (N21). A Code session archived `c3abcf1`, which differs from `34e10b5` (PR #105) only in this plan, and uploaded it on December 24, 2026. The result was "Upload succeeded". Build 14 has PRs #107–#109. A Code session archived `bff0c2f` with only the build number changed, and uploaded it on December 25, 2026. The result was "Upload succeeded". Build 15 has PR #111. A Code session archived `429b33d` with only the build number changed, and uploaded it on December 25, 2026. The result was "Upload succeeded". Done on December 25, 2026: the owner tested build 15 and reported that all is correct. The report does not list each check. | TestFlight shows build 15 or later as "Ready to Test", and the device test passes. |
| 10 | **App record.** Add a new iOS app: primary language English (U.S.), bundle ID `com.migratrack.app`, a SKU. | Owner | 8 | Done on November 14, 2026, with the name "MigraTrack: Migraine Diary" (N16). | — |
| 11 | **App information.** Subtitle "Headache Log & Doctor Reports", categories (Health & Fitness, Medical), Privacy Policy URL, Support URL, copyright, description, keywords, promotional text from [APP_STORE.md](APP_STORE.md). | Owner | 10 | Done. App Information on November 14, 2026, and the fields of version 1.0 on December 25, 2026, before the submission. | The English (U.S.) page is complete. |
| 12 | **Localizations.** Add the 46 localizations that have a file in [app-store](app-store/). Copy the fields from the file. The name is "MigraTrack: Migraine Diary" in each localization. | Owner | 11 | Not known. On December 25, 2026, the 46 files got the new promotional text, description and keywords of APP_STORE.md. No native reader checked them. A localization that is not in version 1.0 can go into the next version. | Each added localization has a name, subtitle, description and keywords. |
| 13 | **Screenshots.** Upload the English sets of step 7. The other localizations take them. | Owner | 7, 10 | Done on December 25, 2026. The owner reported the upload of the set in `app-store-screenshots/final-b2` (N20), and confirmed the set for the large iPhone display. | The iPhone and watch sets show no warning. |
| 14 | **Age rating.** Answer the questionnaire from APP_STORE.md, with "No" for Social Media, Shared Location, and Dating and Relationships (N8, N15). | Owner | 10 | Done on December 25, 2026, with the two questions of November 16, 2026. The owner reported the result 4+. | The two new questions have the answer "No", and the result is 4+. |
| 15 | **App Privacy.** Answer "No, we do not collect data from this app". | Owner | 10 | Done on November 14, 2026 | The page shows "Data Not Collected". |
| 16 | **Regulated medical device.** Answer "No". | Owner | 10 | Done on November 14, 2026 | The declaration is saved. |
| 17 | **App Accessibility.** Moved after step 21: App Store Connect publishes the labels only for an app with a version on the App Store. | Owner | 21 | Waits for the release | — |
| 18 | **Price and availability.** Free. All countries and regions except China mainland. Clear Apple Vision Pro and Apple silicon Macs, because nobody tested the app there and the watch and the sleep data are not available. | Owner | 10 | Done on November 14, 2026 | — |
| 19 | **App Review information.** Contact data and the notes from APP_STORE.md. Sign-in is not necessary. Export compliance asks nothing, because `ITSAppUsesNonExemptEncryption` is `false` ([Info.plist:25](../iosApp/iosApp/Info.plist#L25)). | Owner | 10 | Done on December 25, 2026, before the submission | The section is complete. |
| 20 | **Submit.** Read the Apple Developer News page again (section 3). Add build 15 or later to version 1.0 (N23). Select manual release, so that you can check the product page before the release. Submit for review. | Owner | 9, 11–16, 18, 19 | Done on December 25, 2026. The owner submitted build 15 and reported the state "Waiting for Review". | The state is "Waiting for Review". |
| 21 | **After the approval.** Check the product page in two storefronts, for example the US and Germany. Release the version. Declare Dark Interface for iPhone and Apple Watch in App Accessibility (step 17). Merge or close PRs #5 and #62. | Owner | 20 | Open | The app is on the App Store. |
| 22 | **Merge this file** (N13). | Code, then the owner merges | — | Done, PR #50 | — |

## 6. Test record on December 12 and 24, 2026

On December 12, 2026, `origin/main` was at `5b8327e` (PR #96), and the tests ran on it. On December 24, 2026, the tests ran on the files of `b9ef3ce` (PR #103), and the screenshots come from `1ddb981` and `b9ef3ce`. On December 25, 2026, the tests ran on `bff0c2f` (PR #109) with the build number 14. The rows "Release archive, signed, build 13" and "Release archive, signed, build 14" read the archives of these builds. The other rows about the signed archive read the archive of build 11, which a Code session made from `5bde6fe`. That commit has the same files as `5b8327e`. The unsigned archive ran on `54b90e3` (PR #77), before PRs #80–#96, and nobody ran it again. Each row names its commit.

| Check | Command or source | Result |
|---|---|---|
| All tests, with the iOS and watchOS simulators, `verifyPurposeStrings` and the translation check | `./gradlew check --continue --rerun-tasks` on `5b8327e` | BUILD SUCCESSFUL in 54 s. 328 test cases, 0 failures, 0 skipped: 115 on the JVM, 162 on the iOS simulator, 51 on the watchOS simulator. PRs #87, #88 and #93–#95 added no case, because they changed only Swift code, and the project has no Swift test target. The project has no linter. |
| All tests, December 24, 2026 | `./gradlew check --continue` on the files of `238141e`, which are the same as in `b9ef3ce` | BUILD SUCCESSFUL. 356 test cases, 0 failures. |
| All tests, December 25, 2026 | `./gradlew check --continue` on `bff0c2f` with the build number 14 | BUILD SUCCESSFUL. 363 test cases, 0 failures. |
| Release archive, unsigned | `xcodebuild -scheme iosApp -configuration Release -destination 'generic/platform=iOS' archive CODE_SIGNING_ALLOWED=NO` on `54b90e3`, into a temporary folder | ARCHIVE SUCCEEDED, 0 warnings. SDKs `iphoneos27.2` and `watchos27.2`. Version 1.0.0 (7) in all four bundles. Not signed and not uploaded. |
| Release archive, signed | `xcodebuild -scheme iosApp -configuration Release -destination 'generic/platform=iOS' -allowProvisioningUpdates archive` on `5bde6fe`, then `xcodebuild -exportArchive` with the method `app-store-connect` and the destination `upload` | ARCHIVE SUCCEEDED, 0 warnings. Team `V3D2X838L7`. SDKs `iphoneos27.2` and `watchos27.2`. Version 1.0.0 (11) in all four bundles. "Upload succeeded" on December 12, 2026. `MigraTrack 1.0.0 (11).xcarchive` is in the Xcode archives folder of the build Mac, and its `Info.plist` records the upload of build 11 with the state "success". |
| Release archive, signed, build 13 | The same commands on `c3abcf1`, and `codesign --verify --strict` on each bundle | ARCHIVE SUCCEEDED, 0 warnings. Team `V3D2X838L7`. SDKs `iphoneos27.3` and `watchos27.3`. Version 1.0.0 (13) and a valid signature in all four bundles. "Upload succeeded" on December 24, 2026. `MigraTrack 1.0.0 (13).xcarchive` is in the Xcode archives folder of the build Mac. The API scan was not run again. |
| Release archive, signed, build 14 | The same commands on `bff0c2f` with the build number 14, and `codesign --verify --strict` on each bundle | ARCHIVE SUCCEEDED, 0 warnings. Team `V3D2X838L7`. SDKs `iphoneos27.3` and `watchos27.3`. Version 1.0.0 (14) and a valid signature in all four bundles. "Upload succeeded" on December 25, 2026. `MigraTrack 1.0.0 (14).xcarchive` is in the Xcode archives folder of the build Mac. The API scan was not run again. |
| All tests, build 15 | `./gradlew check --continue` on `429b33d` with the build number 15 | BUILD SUCCESSFUL. 362 test cases, 0 failures. Gradle took unchanged results from its earlier run on the same files. |
| Release archive, signed, build 15 | The same commands on `429b33d` with the build number 15 | ARCHIVE SUCCEEDED, 0 warnings. Team `V3D2X838L7`. SDKs `iphoneos27.3` and `watchos27.3`. Version 1.0.0 (15) and a valid signature in all four bundles. "Upload succeeded" on December 25, 2026. The API scan was not run again. |
| Bundles in the signed archive | `Info.plist` of each bundle | `com.migratrack.app`, `com.migratrack.app.widgets` (in `PlugIns`), `com.migratrack.app.watchkitapp`, `com.migratrack.app.watchkitapp.complications` |
| Privacy manifests | `find` in the signed archive | Four manifests: the app, the widget extension, the watch app, the complications. |
| Required-reason API scan | `nm -u` and `strings` on the four binaries of the signed archive | The iPhone app imports `stat` and `fstat`, which `C617.1` covers. It also imports the classes `NSProcessInfo` and `UIDevice`, but contains no selector for the system boot time, the disk space or the active keyboards. It does not import `NSUserDefaults`. The selector name `standardUserDefaults` is in the binary, as in builds 8–10, but nothing refers to the class. No `MigraTrackScreen` string. The widget extension, the watch app and the complications import none of these. No binary contains `EndEpisodeControl` or `EndOngoingEpisodeIntent`. |
| Languages of the binary | `.lproj` folders in the signed archive | 51 in each of the four bundles, with `en.lproj`. |
| Public URLs | `curl` on `/`, `/privacy/`, `/support/`, `/terms/`, on December 12, 2026 | 200, 200, 200, 200 |
| GitHub Pages build | GitHub API | Built from `5b8327e` on December 12, 2026. |
| Simulator runtimes | `xcrun simctl list runtimes` | Answers in 0.2 s on December 12, 2026. |
| Live Activity of PRs #94 and #95 | Debug build on an iPhone 18 Pro simulator, iOS 27.0 | The Lock Screen, the Always On screen, and the expanded and compact Dynamic Island show the new design. The stop button ends the episode. English and Russian fit at the largest text size, and Arabic mirrors. Nobody tested the minimal view or VoiceOver. |
| Store screenshots, December 24, 2026 | Debug builds of `1ddb981` and, for the watch screenshot 01, of `b9ef3ce`, on iPhone 18 Pro, iPhone 18 Pro Max and Apple Watch Series 12 (46 mm) simulators. `sips` for the size and the alpha channel | 16 files: 6 of 1206 × 2622, 6 of 1320 × 2868, and 4 of 416 × 496. No alpha channel. |
| iPhone screenshot 01, December 25, 2026 | A Debug build with the Summary code of `bff0c2f`, on iPhone 18 Pro and iPhone 18 Pro Max simulators. `sips` for the size and the alpha channel | 2 files, 1206 × 2622 and 1320 × 2868. No alpha channel. They replace the files of December 24, 2026. |
| Designed store set, December 25, 2026 | `sips` for the size and the alpha channel of the files in `app-store-screenshots/final-b2` | 6 files each of 1206 × 2622, 1320 × 2868, 1398 × 2034 and 2853 × 2007, 4 designed files of 416 × 496, the header and the search results image. No alpha channel. |

## 7. Postpone to version 1.1

- **The journeys J2–J11.** PR #66 closed J1. Start with J2 (medication times), then J3 and J6 (month table for the doctor). J6 keeps only the monthly migraine days, because PR #77 added the end and the duration of each episode. They change the database and the report.
- **Apple Watch proposals W7–W12** of PR #62.
- **Larger Text (D1) and VoiceOver (D2).** Summary, Log Episode and Edit Episode grow to 200%. Let the other screens grow too. On a 40 mm watch at the largest text size, the title "Edit Episode" is cut. Test VoiceOver on a device. Then declare both labels.
- **Localized screenshots.** `scripts/l10n-screenshots.sh` makes them. They are optional on the store.
- **A native reader for each language.** Correct the translations from the feedback of users.
- **Siri phrases** in more languages. [AppShortcuts.xcstrings](../iosApp/iosApp/AppShortcuts.xcstrings) has 25 Siri languages now.
- **China mainland**, if the owner starts an ICP filing.
- **Exclude the database from device backups**, only if the owner wants it. A new iPhone then starts without data.

## Sources

All pages were read on November 8, 2026. The updates of November 14 and December 6, 2026 did not read them again.

- [Upcoming requirements](https://developer.apple.com/news/upcoming-requirements/) and [Submit your apps](https://developer.apple.com/app-store/submissions/).
- [Apple Developer News](https://developer.apple.com/news/): iPhone Duo (October 5, 2026), License Agreement (October 13 and 29, 2026), App Review Guidelines (October 16, 2026), age rating descriptors (November 2, 2026).
- [Screenshot specifications](https://developer.apple.com/help/app-store-connect/reference/app-information/screenshot-specifications) and [Prepare for iPhone Duo](https://developer.apple.com/iphone-duo/prepare/).
- [Age ratings values and definitions](https://developer.apple.com/help/app-store-connect/reference/app-information/age-ratings-values-and-definitions).
- [App privacy details on the App Store](https://developer.apple.com/app-store/app-privacy-details/).
- [Overview of Accessibility Nutrition Labels](https://developer.apple.com/help/app-store-connect/manage-app-accessibility/overview-of-accessibility-nutrition-labels) and [Larger Text evaluation criteria](https://developer.apple.com/help/app-store-connect/manage-app-accessibility/larger-text-evaluation-criteria).
- [Manage EU Digital Services Act trader requirements](https://developer.apple.com/help/app-store-connect/manage-compliance-information/manage-european-union-digital-services-act-trader-requirements).
- [Declare regulated medical device status](https://developer.apple.com/help/app-store-connect/manage-app-information/declare-regulated-medical-device-status/).
- [App Store localizations](https://developer.apple.com/help/app-store-connect/reference/app-store-localizations) and [Localize app information](https://developer.apple.com/help/app-store-connect/manage-app-information/localize-app-information).
- [App information](https://developer.apple.com/help/app-store-connect/reference/app-information/app-information): ICP filing number.
- [App Review Guidelines](https://developer.apple.com/app-store/review/guidelines/), last updated October 16, 2026.
