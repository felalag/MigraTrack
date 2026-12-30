# App Store submission

This file holds the App Store Connect metadata, the privacy and age rating answers, the notes for App Review, and the screenshot plan for MigraTrack 1.0.
The requirements were checked against the Apple sources in [Sources](#sources) on November 8, 2026.
[RELEASE_PLAN.md](RELEASE_PLAN.md) has the steps that remain before the release.

## Before you submit

- [x] Put the contact email address in `docs/support.md` and in the legal texts in `docs/legal/files/`.
- [x] Turn on GitHub Pages: Settings › Pages › Deploy from a branch › `main` › `/docs`. Pages from a private repository needs GitHub Pro, or make the repository public.
- [x] Open the three URLs below in a browser and make sure that they load.
- [ ] Set `TEAM_ID` and `APP_BUNDLE_ID` in `iosApp/Configuration/Config.xcconfig`, archive, and open **Product › Archive › Generate Privacy Report** to see the three privacy manifests.
- [ ] Complete the declaration in App Information › App Store Regulations & Permits › Declare Regulated Medical Device. The answer is **No**.

## URLs

| Field | URL |
|---|---|
| Privacy Policy URL (required) | https://felalag.github.io/MigraTrack/privacy/ |
| Support URL (required) | https://felalag.github.io/MigraTrack/support/ |
| Marketing URL (optional) | https://felalag.github.io/MigraTrack/ |

The app and the website show the same legal text. The Markdown files in `docs/legal/files/` are the only copy: the app bundles them as Compose resources, and GitHub Pages publishes them.
The Support URL must lead to contact information, so the support page shows an email address.

## Localizations

English is the primary language. Each other localization has its own file in [app-store](app-store/) ([LOCALIZATION_PLAN.md](LOCALIZATION_PLAN.md), section 5.4): [Russian](app-store/ru.md), [German](app-store/de.md), [French](app-store/fr.md), [French (Canada)](app-store/fr-CA.md), [Spanish (Mexico)](app-store/es.md), [Spanish (Spain)](app-store/es-ES.md), [Portuguese (Brazil)](app-store/pt.md), [Portuguese (Portugal)](app-store/pt-PT.md), [Italian](app-store/it.md), [Dutch](app-store/nl.md), [Catalan](app-store/ca.md), [Polish](app-store/pl.md), [Czech](app-store/cs.md), [Slovak](app-store/sk.md), [Croatian](app-store/hr.md), [Slovenian](app-store/sl.md), [Romanian](app-store/ro.md), [Hungarian](app-store/hu.md), [Danish](app-store/da.md), [Norwegian](app-store/nb.md), [Swedish](app-store/sv.md), [Finnish](app-store/fi.md), [Turkish](app-store/tr.md), [Ukrainian](app-store/uk.md), [Greek](app-store/el.md), [Vietnamese](app-store/vi.md), [Indonesian](app-store/id.md), [Malay](app-store/ms.md), [Thai](app-store/th.md), [Chinese (Simplified)](app-store/zh-Hans.md), [Chinese (Traditional)](app-store/zh-Hant.md), [Japanese](app-store/ja.md), [Korean](app-store/ko.md), [Arabic](app-store/ar.md), [Hebrew](app-store/he.md), [Urdu](app-store/ur.md), [Hindi](app-store/hi.md), [Marathi](app-store/mr.md), [Bangla](app-store/bn.md), [Gujarati](app-store/gu.md), [Punjabi](app-store/pa.md), [Odia](app-store/or.md), [Kannada](app-store/kn.md), [Malayalam](app-store/ml.md), [Tamil](app-store/ta.md), [Telugu](app-store/te.md). Lithuanian, Bulgarian and Kazakh have no App Store metadata: the App Store in Lithuania, Bulgaria and Kazakhstan shows English (U.K.) only ([LOCALIZATION_PLAN.md](LOCALIZATION_PLAN.md), section 1.1).

**Decision for 1.0 (November 8, 2026, [RELEASE_PLAN.md](RELEASE_PLAN.md) step 3).** All 47 translations ship. Add each localization above in App Store Connect. No native speaker read 45 of them; the owner reads only Russian and Belarusian ([README.md](../README.md#known-limits)). Correct the translations from the feedback of users.

A new localization takes the screenshots of the primary language until you upload others ([Localize app information](https://developer.apple.com/help/app-store-connect/manage-app-information/localize-app-information)). So the English screenshots are sufficient for 1.0.

**China mainland is not in the availability of 1.0.** MIIT requires an ICP Filing Number from "some apps", and Apple does not say which apps ([App information](https://developer.apple.com/help/app-store-connect/reference/app-information/app-information)). MigraTrack has no filing. In Pricing and Availability, clear China mainland. Keep the Chinese (Simplified) localization. The language that a customer sees also depends on the device language ([App Store localizations](https://developer.apple.com/help/app-store-connect/reference/app-store-localizations)).

## App information

| Field | Value | Limit |
|---|---|---|
| Name | MigraTrack: Migraine Diary | 30 characters |
| Subtitle | Headache Log & Doctor Reports | 30 characters |
| Primary category | Health & Fitness | |
| Secondary category | Medical | |
| Price | Free | |
| Copyright | 2026 Iryna Babayed | |

The name "MigraTrack" alone is reserved by an app record of another developer. App Store Connect refused it on November 14, 2026, and accepted "MigraTrack: Migraine Diary". All localizations use this English name, so the files in [app-store](app-store/) need no new translation. The Home Screen still shows "MigraTrack", because `PRODUCT_NAME` sets the name of the binary.

## Version information

### Promotional text (170 characters)

Log a migraine from your iPhone or Apple Watch in seconds. No account. No server. No analytics. Share a PDF or Excel report with your doctor when you choose.

### Description (4000 characters)

```text
Log a migraine from your iPhone or Apple Watch in seconds.
No account. No server. No analytics. Your data stays with you.

MigraTrack is a migraine and headache diary for the moment an attack starts. When the pain is bad, you need fewer steps. Save the episode now and add the details later.

FAST LOGGING
- iPhone: your typical intensity and your usual acute medications fill in each new log, so one tap is often enough.
- Apple Watch: tap the Log Migraine complication on your watch face, turn the Digital Crown to set the intensity, and save.
- Siri: say "Log a migraine in MigraTrack" to log an attack with your typical intensity.
- Live Activity: see how long the attack lasts on the Lock Screen, and end the episode there.

A COMPLETE DIARY
- Record the start time, the pain intensity from 1 to 10, the pain location, the aura, the symptoms, the triggers, and the medications.
- Log an attack on a past day from the calendar, or edit an episode later.
- With your permission, see last night's sleep from the Health app on the Summary. MigraTrack does not write to the Health app.

SEE YOUR PATTERNS
- The Summary shows your last 30 days and your last episode.
- Insights shows your episodes per week, month, six months, and year, with a month calendar.

REPORTS FOR YOUR DOCTOR
- Export a PDF report or an Excel file for the period that you choose.
- Select what the report includes: medications, aura and warning symptoms, triggers, and pain charts.
- You decide when to share a report and with whom.

PRIVATE BY DESIGN
- No account and no sign-up.
- No server, no analytics, no advertising.
- Your diary stays on your iPhone and your Apple Watch. If you back up your iPhone, your diary is part of that backup.
- Settings › Delete All Data deletes everything at any time.

MigraTrack is a diary, not a medical device. It does not give medical advice, and it does not identify the cause of your headaches. Speak with your doctor before you change your treatment.
```

### Keywords (100 bytes)

```text
tracker,pain,symptom,trigger,medication,attack,aura,journal,calendar,chronic,tension,watch,menstrual
```

100 bytes. The name and the subtitle are searchable already, so the list does not repeat "migraine", "diary", "headache", "log", "doctor" or "reports".

### What's New

Not shown for the first version.

## App privacy

Answer **No, we do not collect data from this app**. App Store Connect then shows **Data Not Collected**.

Apple defines "collect" as sending data off the device so that the developer or a partner can access it for longer than the request takes. Data that the app processes only on the device is not collected. MigraTrack has no server, no analytics, and no advertising, and these facts make the answer correct:

| Data | Where it goes | Collected? |
|---|---|---|
| Episodes, baseline profile, name | The app database on the iPhone | No |
| Sleep and menstruation from HealthKit | Read on the iPhone for the Summary and for each report. Not stored, and never sent to a server | No |
| Episodes between iPhone and Apple Watch | WatchConnectivity, directly between the user's own devices | No |
| PDF and Excel reports | Leave the device only when the user shares them | No |

The privacy manifests agree: `NSPrivacyTracking` is false and `NSPrivacyCollectedDataTypes` is empty in all three targets.

## Age rating

The expected result is **4+**.

| Section | Question | Answer |
|---|---|---|
| In-App Controls | Parental Controls | No |
| In-App Controls | Age Assurance | No |
| Capabilities | Unrestricted Web Access | No |
| Capabilities | User-Generated Content | No |
| Capabilities | Social Media | No |
| Capabilities | Messaging and Chat | No |
| Capabilities | Advertising | No |
| Capabilities | Shared Location | No |
| Capabilities | Dating and Relationships | No |
| Mature Themes | Profanity or Crude Humor | None |
| Mature Themes | Horror/Fear Themes | None |
| Mature Themes | Alcohol, Tobacco, or Drug Use or References | None |
| Medical or Wellness | Medical or Treatment Information | None (see the note below) |
| Medical or Wellness | Health or Wellness Topics | No |
| Sexuality or Nudity | All questions | None |
| Violence | All questions | None |
| Chance-Based Activities | Gambling, Simulated Gambling, Contests, Loot Boxes | None / No |

**Medical or Treatment Information** means content that gives diagnoses or guidance for the management of medical conditions, for example medication guidance or treatment information. MigraTrack records what the user enters. It gives no diagnosis, no dosage advice, and no treatment advice, so the answer is **None**. Onboarding offers a list of common medications with a dose, such as "Propranolol 40mg", so that the user can select what they already take. If you think that this list is medication information, answer **Infrequent**, and the rating becomes 13+. **Infrequent** gives 13+, and **Frequent** gives 16+ and makes the medical device declaration necessary.

**Shared Location** and **Dating and Relationships** are in the questionnaire from November 16, 2026. All apps must answer them by January 12, 2027 ([Apple Developer News](https://developer.apple.com/news/), November 2, 2026). Shared Location means "sharing of real-world location with another person or group". MigraTrack reads no location, so the answer is **No**. Dating and Relationships means features that connect real people, or a person and a virtual companion, for dating or relationships. A **Yes** gives at least 18+. MigraTrack has no such feature, so the answer is **No**. The [Age ratings values and definitions](https://developer.apple.com/help/app-store-connect/reference/app-information/age-ratings-values-and-definitions) page does not list the two questions yet on November 8, 2026, so the section names in the table are an estimate.

**Health or Wellness Topics** means self-care or lifestyle recommendations, for example calorie tracking or exercise advice. MigraTrack makes no recommendations, so the answer is **No**. If a later version adds tips, the answer becomes **Yes** and the rating becomes 9+.

## Regulated medical device

Apps in the EU/EEA, UK, or US with the Health & Fitness or Medical category must declare whether they are a regulated medical device. MigraTrack has no clearance and no CE or UKCA mark, and the Terms of Service say that it is not a medical device. Answer **No**.

## App Review information

| Field | Value |
|---|---|
| Sign-in required | No. The app has no accounts. |
| Contact | Your name, email, and phone number in international format (+country code) |
| Notes | The text below. The limit is 4000 bytes. |

```text
MigraTrack is a personal migraine diary. It has no account, no server, no purchases, no analytics, and no advertising. No sign-in or demo account is necessary. All data stays on the device: a local SQLite database on the iPhone and the App Group container on the Apple Watch.

The app provides no healthcare service. It gives no diagnosis, no dosage advice, and no treatment advice, and it is not a medical device. The user records their own data for their own use. The Summary, the last setup step, and the Terms of Service tell the user to speak with a doctor.

SETUP (iPhone)
1. Tap Get Started. The Terms of Service and the Privacy Policy links are on this screen.
2. Step 1: select a diagnosis and set the typical pain intensity. Tap Continue to Triggers.
3. Step 2: select some triggers. Tap Continue to Medications.
4. Step 3: select an acute medication. Tap Finish Setup.

LOG AND END AN EPISODE
On the Summary, tap Log Migraine Episode, change any field, and tap Save Episode. The form starts with the acute medications of the setup. Remove a medication that was not taken.
A new episode is in progress until the user ends it. Tap End Episode on the Summary. A new episode cannot start before that.

LIVE ACTIVITY
After the user logs an episode that starts now, a Live Activity shows the elapsed time on the Lock Screen, in the Dynamic Island, and in the Apple Watch Smart Stack. Its stop button ends the episode. It shows no other content.

HISTORY AND REPORTS
In Insights, tap the month button (for example "Dec 2026") to open the calendar, then tap a day to add or edit an episode.
In Export, select a period and tap Export PDF Report or Export as Excel. A report leaves the device only when the user shares it.

HEALTHKIT (OPTIONAL)
On the Summary, tap Connect Apple Health and allow Sleep. The app shows last night's sleep on the Summary.
In Export, turn on Sleep or Menstrual Cycle. The app then asks for that permission, and the report compares the sleep or the cycle days with the migraine days. Both options are off by default.
The app reads only sleep analysis and menstrual flow. It does not store them, and it writes nothing to HealthKit. The data leaves the iPhone only in a report that the user shares. All other features work without these permissions.

APPLE WATCH
Open the iPhone app once after the setup. On the watch, tap Log Migraine, turn the Digital Crown to set the intensity, and tap Save Episode. Add Details adds medications and symptoms. The episode shows on the iPhone.
Complication: touch and hold the watch face, tap Edit, and add MigraTrack > Log Migraine. A tap opens the intensity screen, or the first screen with End Episode during an episode.

SIRI AND SHORTCUTS (iPhone and Apple Watch)
Say "Log a migraine in MigraTrack", or run Log Migraine from the Shortcuts app. This saves an episode with the typical intensity and no medications, and confirms it in a dialog. The user adds details later.

DELETE DATA
Tap the gear icon, then Delete All Data. This deletes all data on the iPhone. The watch deletes its copy at the next sync.
```

## Screenshots

Upload PNG or JPEG files without transparency, 1 to 10 for each size. Screenshots must show the app in use.

| Size class | Simulator | Pixels (portrait) | Status |
|---|---|---|---|
| iPhone with Dynamic Island, medium display | iPhone 18 Pro | 1206 × 2622 | Required |
| iPhone with Dynamic Island, large display | iPhone 18 Pro Max | 1320 × 2868 | Recommended: without it, App Store Connect requires the 6.5-inch Face ID set (1284 × 2778 or 1242 × 2688) |
| iPad 13-inch | — | — | Not needed: the app is for iPhone only |
| Apple Watch | Apple Watch Series 12 (46mm) | 416 × 496 | Required for a watch app; use this size in all localizations |
| iPhone Duo, outer display | iPhone Duo (iOS 27.1 or later), closed | 1398 × 2034 | Optional now. Required for every submission from April 2027 |
| iPhone Duo, inner display | iPhone Duo (iOS 27.1 or later), open | 2853 × 2007 (landscape) or 2007 × 2853 | Optional now. Required for every submission from April 2027 |

With iPhone Duo screenshots, the product page shows a badge that says that the app is optimized for iPhone Duo ([Prepare for iPhone Duo](https://developer.apple.com/iphone-duo/prepare/)). They are optional for 1.0. From April 2027, "any apps or games submitted" need them ([Prepare and submit your apps for iPhone Duo](https://developer.apple.com/news/?id=kkphp5qo), October 5, 2026). The open device shows the app in landscape, so use the landscape size for the inner display. `scripts/l10n-screenshots.sh` captures one display when `SIM_DISPLAY` names it.

The Apple Watch Series 12 (42mm) simulator makes 374 × 446 pixels, which App Store Connect does not accept. Use the 46mm watch, or the Ultra 4 at 422 × 514.

Use the same set of screens on each iPhone size. Load Settings › Developer › Load Sample Data in a Debug build first, so the charts have data.

Do not take a screenshot of Settings from a Debug build. A Debug build shows the Developer section in Settings ([SettingsScreen.kt:204](../composeApp/src/commonMain/kotlin/com/migratrack/app/feature/settings/SettingsScreen.kt#L204)), and the Release build does not. Screenshots must show the app that users get (guideline 2.3.3). In a store image, the Developer section looks like a hidden feature, which guideline 2.5.19 forbids.

| # | iPhone screen | What it shows |
|---|---|---|
| 1 | Summary | The Last 30 days card with the day strip and last night's sleep |
| 2 | Log Episode | Intensity, aura, symptoms, triggers, and medications |
| 3 | Insights, Month | The attack chart and the month calendar |
| 4 | Insights calendar day | An episode on a day, with Edit Episode |
| 5 | Export | The report options and the PDF button |
| 6 | Siri dialog | "Logged a migraine episode" after the App Shortcut |

| # | Apple Watch screen | What it shows |
|---|---|---|
| 1 | Summary | The pain-free days, the bar, and the Log Migraine button |
| 2 | Pain Intensity | The Digital Crown value and Save Episode |
| 3 | Episode logged | The checkmark and Add Details |

To take a screenshot from the simulator:

```bash
xcrun simctl io booted screenshot --type=png summary.png
```

## Review risks found on October 14, 2026

These items do not block the submission, but App Review or a user can ask about them.

- **Guideline 5.1.3(ii)** says that apps "may not store personal health information in iCloud". MigraTrack does not use iCloud storage, but an iCloud backup of the iPhone includes the database. The Privacy Policy says this openly. To remove the doubt, exclude the database from backup (`isExcludedFromBackup`); then a new iPhone starts without the data.
- **Guideline 1.4.1** asks medical apps to remind users to check with a doctor. The reminder is in the Terms of Service, in the App Store description, in a short line at the end of the Summary, and under the button of the last onboarding step.

## Checks on the simulator

- **iPad.** The app is for iPhone only (`TARGETED_DEVICE_FAMILY = 1`), so App Review can run it on an iPad in compatibility mode. On iPad Pro 13-inch (iPadOS 27) it opens in a window with the iPhone shape. The window controls stay in the status bar area and cover no content.
- **Dynamic Type.** In Summary, Log Episode and Edit Episode, text grows to 200%. On the other screens, text follows the iOS text size up to the largest standard size (XXXL). The accessibility sizes above it show the XXXL size there, because larger text overflows the fixed chips and bars. The page header and the tab bar keep their design size, as UIKit bars do. Titles of rows and chips wrap to two lines instead of being cut.
- **Empty state.** With zero episodes, the Summary, Insights, Export, and the PDF report show zero values and "None yet" or "No episodes recorded" messages. Nothing breaks.

## Release checklist

- [ ] `./gradlew check` passes.
- [ ] The Release archive builds with all three targets and a real team.
- [ ] TestFlight build installs on an iPhone and on a paired watch.
- [ ] Privacy Policy and Support URLs load.
- [ ] Metadata, privacy answers, age rating, and medical device declaration are complete.
- [ ] Screenshots are uploaded for the required sizes.

## Sources

All pages were read on November 8, 2026. The Apple pages show no date of their own unless the list gives one.

- [App Review Guidelines](https://developer.apple.com/app-store/review/guidelines/), last updated October 16, 2026: 1.4.1, 2.1, 2.3.3, 2.4.1, 2.5.1, 2.5.19, 5.1.1, 5.1.3.
- [Apple Developer News](https://developer.apple.com/news/): "Prepare and submit your apps for iPhone Duo" (October 5, 2026), "Updated App Review Guidelines are now available" (October 16, 2026), "Upcoming: New age rating content descriptors in App Store Connect" (November 2, 2026).
- [Screenshot specifications](https://developer.apple.com/help/app-store-connect/reference/app-information/screenshot-specifications), App Store Connect Help: the iPhone, iPhone Duo and Apple Watch sizes.
- [Prepare for iPhone Duo](https://developer.apple.com/iphone-duo/prepare/): the iOS 27.1 SDK and the product page badge.
- [Submit your apps](https://developer.apple.com/app-store/submissions/) and [Upcoming requirements](https://developer.apple.com/news/upcoming-requirements/): the SDK and the lowest target, now and from April 2027.
- [Platform version information](https://developer.apple.com/help/app-store-connect/reference/app-information/platform-version-information): description, keywords, promotional text, Support URL, review notes.
- [App information](https://developer.apple.com/help/app-store-connect/reference/app-information/app-information): name, subtitle, Privacy Policy URL, ICP Filing Number for China mainland.
- [App Store localizations](https://developer.apple.com/help/app-store-connect/reference/app-store-localizations) and [Localize app information](https://developer.apple.com/help/app-store-connect/manage-app-information/localize-app-information): the 50 localizations, and the screenshots of a new localization.
- [Age ratings values and definitions](https://developer.apple.com/help/app-store-connect/reference/app-information/age-ratings-values-and-definitions).
- [Declare regulated medical device status](https://developer.apple.com/help/app-store-connect/manage-app-information/declare-regulated-medical-device-status/).
- [App privacy details on the App Store](https://developer.apple.com/app-store/app-privacy-details/).
- [Describing use of required reason API](https://developer.apple.com/documentation/bundleresources/describing-use-of-required-reason-api) and [privacy manifest files](https://developer.apple.com/documentation/bundleresources/privacy-manifest-files).
- [Privacy manifest for iOS apps](https://kotlinlang.org/docs/multiplatform/multiplatform-privacy-manifest.html), Kotlin Multiplatform docs, May 16, 2025.
- [What is GitHub Pages?](https://docs.github.com/en/pages/getting-started-with-github-pages/what-is-github-pages), read on October 14, 2026: Pages for private repositories needs GitHub Pro, Team, or Enterprise. On November 8, 2026, the page no longer names the plans. The repository is public, so the rule does not apply.
