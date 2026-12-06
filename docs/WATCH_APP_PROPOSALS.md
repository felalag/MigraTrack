# Apple Watch app proposals

| | |
|---|---|
| Analysis date | December 5, 2026 |
| Commit | `72f5f63` (`origin/main`, merge of PR #61, build 1.0.0 (2)) |
| Code read | `iosApp/watchApp/*.swift`, `iosApp/watchComplications/Complications.swift`, `shared/watchcore/.../WatchCore.kt` |
| Screens | The App Store set of November 15, 2026 (Series 12, 46 mm). The simulator pair on December 1 could not sync (see [Limits](#limits-of-this-analysis)). |
| Deployment target | watchOS 11. The control needs watchOS 26. |

This document compares the MigraTrack watch app with Apple's guidance and with Apple's own watch apps that log health data. Each proposal has a number (W1, W2, …). Approve, change, or reject them by number.

## Summary

The watch app already follows the main rules. It has one screen and one sheet, the Digital Crown sets the pain intensity, a tap on the complication opens the logger, and the app logs without the iPhone and sends the episodes later. No proposal is necessary for App Review.

The gaps are in four areas:

1. **Privacy on the wrist.** The summary and the rectangular complication show pain-free days in Always On and on a locked watch. Apple tells apps to hide health data there (W1).
2. **One-hand use.** Double Tap and Siri cannot log a migraine on the watch now (W2, W3).
3. **What a watch log records.** A watch log adds the acute medications of the preset without a question, and it cannot add symptoms. Apple's own logging apps ask, or let people add details after the first tap (W4, W5).
4. **The episode after the first tap.** An episode has no end, and nothing reminds the user to check in. A Live Activity is Apple's pattern for an event with a start and an end (W6).

Do these before 1.0, or in 1.0.1 if no build 3 is planned. They are small and need no new data:

- **W1.** Hide health data in Always On and on a locked watch.
- **W2.** Make Save Episode and Log Migraine the Double Tap action.

Do these in 1.1, together with journeys J1 and J2 of [RELEASE_PLAN.md](RELEASE_PLAN.md#7-postpone-to-version-11), because they change the episode data and the sync:

- **W3.** Siri and the Shortcuts app on the watch.
- **W4.** Ask which medications the user took.
- **W5.** Add Details after the save.
- **W6.** The end of an episode, with a Live Activity.

W7–W10 are optional design work. W11 and W12 are decisions not to do something.

## How Apple builds its watch apps

### The rules in the guidelines

| Area | What Apple says | Source |
|---|---|---|
| Interaction | "Support quick, glanceable, single-screen interactions" that take "a simple gesture or two". | [Designing for watchOS][hig-watch] |
| Navigation | "Minimize the depth of hierarchy in your app's navigation." Use the Digital Crown for vertical movement. | [Designing for watchOS][hig-watch], [Digital Crown][hig-crown] |
| Digital Crown | The Crown is "the primary input for navigation" from watchOS 10. It can also inspect or set a value, with visual feedback. Apps do not get Crown presses. | [Digital Crown][hig-crown] |
| Double Tap | From watchOS 11, a button or toggle can be the primary action. "Avoid setting a primary action in views with lists, scroll views, or vertical tabs." "Choose the button that people use most commonly." | [Gestures][hig-gestures], [WWDC24 10205][wwdc24] |
| Toolbars | Toolbar buttons go in the top corners or along the bottom. "Only specify one primary action." | [Toolbars][hig-toolbars] |
| Always On | "Hide sensitive information", for example "bank balances or health data". "Maintain a consistent layout" and make controls unavailable rather than remove them. | [Always On][hig-aod] |
| Complications | "Identify essential, dynamic content." "Support all complication families when possible." "Define a different deep link for each complication." "Keep privacy in mind." | [Complications][hig-comp] |
| Smart Stack | A control when "the primary purpose is to perform an action". A widget for information "throughout the day". A Live Activity for an event with "a clear start and end". | [WWDC25 334][wwdc25] |
| watchOS 26 design | "Toolbar and control styles have been updated for watchOS 26." Apps built for watchOS 10 or later get them automatically. "If you have custom styles, audit them." | [WWDC25 334][wwdc25] |
| Independence | "Design your app to function independently." Complications and notifications complement the app. | [Designing for watchOS][hig-watch] |
| watchOS 27 | New for developers: the Foundation Models and Vision frameworks on the watch, HealthKit workout zones, and a menopause API. Nothing new is specific to logging apps. | [WWDC26 watchOS guide][wwdc26] |

### Apple's own logging apps

Three Apple apps log a health event on the watch. MigraTrack does the same job.

| App | The flow | What MigraTrack can take from it |
|---|---|---|
| **Mindfulness, State of Mind** | Turn the Digital Crown to set the mood, tap Done. Then optionally add words that describe it and what has the biggest impact. ([Apple Support][sup-mind]) | One required value on the Crown, then optional details. MigraTrack has the first part. W5 adds the second. |
| **Medications** | Reminders come from the iPhone schedule. Tap a schedule and **Log All as Taken**, or log each medication. As-needed medications are logged from the list. ([Apple Support][sup-meds]) | The user confirms each medication. MigraTrack adds the preset medications without a question (W4). |
| **Cycle Tracking** | Go to the day in the timeline, tap **Log**, choose a category such as headache or cramps, choose an option, tap **Done**. The log shows in the Health app on iPhone. ([Apple Support][sup-cycle]) | Symptoms are a short list of categories, picked by tap. W5 uses the same pattern. |

What the three apps share:

- **One screen to start.** The first value takes one gesture. Details come after it and are optional.
- **System controls.** The Crown, system lists, toolbar buttons and the system Done button, not custom controls.
- **The iPhone owns the setup.** Schedules and categories come from the iPhone. The watch only logs.
- **Health data stays in Health.** Each log goes to the Health app.

## What the watch app does well

| Rule | MigraTrack now |
|---|---|
| Single screen, shallow navigation | The summary and one sheet: Pain Intensity, then Episode logged. |
| Crown for the main value | The intensity gauge is on the Digital Crown, with detents and haptics, and it starts at the typical intensity from the iPhone. |
| Launch straight into the action | The complication, the control and the Action button open the logger at once (`migratrack://log`, `OpenLoggerIntent`). |
| Works without the iPhone | The watch saves the episode to its own database and sends it later through the outbox. |
| All complication families | Circular, corner, rectangular and inline. |
| Smart Stack | The rectangular complication shows there, and the control is in Control Center and the Smart Stack. |
| Accessibility | VoiceOver labels, an adjustable action on the gauge, and text that shrinks or wraps at the largest sizes on the 40 mm watch. |
| Feedback | A success haptic and a checkmark after the save. |
| The next visit starts on the summary | The logger closes when the app goes to the background. |

## Proposals

### W1. Hide health data in Always On and on a locked watch

**Apple.** Always On: "Hide sensitive information", with "health data" as the example. Complications: "Keep privacy in mind", because the face can be visible to others.

**MigraTrack now.** The app does not read `isLuminanceReduced`. After a wrist drop, the summary stays visible with "27 / 30" pain-free days and "Last episode Nov 13". The rectangular complication shows "27 of 30 days pain-free" on a locked watch too.

**Proposal.**

- Mark the pain-free numbers and the last-episode date `.privacySensitive()` in the summary and in the rectangular complication. WidgetKit then redacts them on a locked watch and in Always On.
- In the app, read `@Environment(\.isLuminanceReduced)`. Replace the numbers with "–" and dim the gauge, but keep the layout, as Apple asks.
- Keep the Log Migraine label visible. It shows no health data.

**Size and risk.** S. Low. Check it on the simulator with the wrist down and with the watch locked.

### W2. Double Tap saves the episode

**Apple.** From watchOS 11, `.handGestureShortcut(.primaryAction)` makes a button the Double Tap action. Use it in a view without a list or a scroll view, for the button that people use most.

**MigraTrack now.** No view sets a primary action. A user in pain must tap the screen with the other hand.

**Proposal.** Add `.handGestureShortcut(.primaryAction)` to these buttons:

- **Save Episode** in the logger.
- **Log Migraine** on the summary.
- **Done** on the Episode logged screen.

All three screens do not scroll. With W2, the user can log with one hand: a tap on the complication, the Crown, and then Double Tap. Double Tap works on Series 9 and later and on Ultra 2 and later.

**Size and risk.** S. Low. The modifier needs watchOS 11, which is already the deployment target.

### W3. Siri and the Shortcuts app on the watch

**Apple.** App Intents and App Shortcuts work on watchOS. A control is for "an action".

**MigraTrack now.** The iPhone has `LogMigraineIntent` and the phrases "Log a migraine in MigraTrack". These do not run on the watch. The watch has only `OpenLoggerIntent`, which opens the logger and is not discoverable.

**Proposal.**

- Add a watch `LogMigraineIntent` that calls `WatchCore.log(intensity:)` with an optional intensity parameter, and an `AppShortcutsProvider` with the same phrases as the iPhone.
- Siri can then log on the watch with the typical intensity, as on the iPhone. The Shortcuts app can set the intensity.
- The Shortcuts app and the Action button of Apple Watch Ultra can then run it too.
- Keep the control as it is: it opens the logger, so the user sets the intensity on the Crown.

**Size and risk.** M. Medium. The intent runs in the app process, where `WatchCore` and the outbox already work. Siri phrases need the same translations as the iPhone `AppShortcuts.xcstrings`.

### W4. Ask which medications the user took

**Apple.** The Medications app logs each dose explicitly: **Log All as Taken**, or one medication at a time.

**MigraTrack now.** `WatchCore.log` saves the acute medications of the preset with every watch log ("Ibuprofen 400mg, Sumatriptan 50mg"). The user never sees them. If the user did not take them, the report for the doctor is wrong. The iPhone quick log (Siri) has the same behavior, but it says the medications in its reply.

**Proposal.** On the Episode logged screen, list the preset medications as toggles, all on, with a "Took" heading. A change updates the episode before it leaves the outbox. Do the same on the iPhone for the quick log. This belongs with journey J2 (medication times).

**Size and risk.** M. Medium. The watch must edit an episode that may already be sent, so the sync needs an update message as well as a new-episode message.

### W5. Add Details after the save

**Apple.** State of Mind asks for one value on the Crown, then offers optional details. Cycle Tracking logs symptoms from a short list of categories.

**MigraTrack now.** A watch log records the intensity, the time and the preset medications. Region, symptoms (aura, nausea, light sensitivity) and triggers are only on the iPhone. The user must remember them later.

**Proposal.**

- On the Episode logged screen, add an **Add Details** button under Done.
- It opens a system `List` with three sections: Region, Symptoms and Possible triggers. Each section shows the most common choices from the iPhone baseline as rows with checkmarks.
- Save stays one step. The details are optional, as in State of Mind.

**Size and risk.** L. Medium. It needs the update sync of W4, the baseline lists in the phone context, and translations of the watch catalog.

### W6. The end of an episode, with a Live Activity

**Apple.** A Live Activity is for an event with "a clear start and end". Live Activities from the iPhone show in the Smart Stack of the watch.

**MigraTrack now.** An episode has a start and no end (`Episode` has `startedAt` only). Journey J1 (end of an attack) is planned for 1.1.

**Proposal.** When J1 adds an end time:

- Start a Live Activity on the iPhone when the user logs an episode, on the phone or on the watch. It shows the time since the start and an **Episode Ended** button.
- The watch Smart Stack shows the Live Activity, and Double Tap ends the episode there.
- Optionally, a check-in notification 2 hours after the start asks "Has it eased?", with actions for the watch.

**Size and risk.** L. Medium. It needs J1 in the data model, ActivityKit on the iPhone, and push or local updates.

### W7. Adopt the watchOS 26 styles

**Apple.** "Toolbar and control styles have been updated for watchOS 26." "If you have custom styles, audit them."

**MigraTrack now.** Log Migraine, Save Episode and Done use `.borderedProminent` in a custom `bottomAction` inset, not a toolbar. The comment in `SummaryView.swift` says the system bottom bar put the button 3 pt from the bottom edge of the 40 mm SE display. The backgrounds are plain black, and the logger has a custom `Glow`.

**Proposal.**

- Try `.toolbar { ToolbarItem(placement: .bottomBar) }` again on watchOS 26 and 27, on the 40 mm SE 3. If the button fits, move the three buttons there.
- Give the summary a brand background with `.containerBackground(Color.migraPink.gradient, for: .navigation)`, as Apple's own apps tint their first screen.
- Keep `bottomAction` only where the toolbar still clips.

**Size and risk.** S–M. Low. It is visual only. Retake the watch screenshots after it.

### W8. The 30-day dot grid on the summary

**MigraTrack now.** The watch shows a linear gauge. The iPhone Summary, the welcome screen, the app icon and the brand mark all use a grid of day dots.

**Proposal.** Show the last 30 days as a 10 × 3 grid of dots, green for pain-free, pink for a migraine, grey for not tracked, as on the iPhone. The rectangular complication keeps the gauge, which reads better at its size.

**Size and risk.** S–M. Low. The watch context must carry the 30 day states, not only the count.

### W9. Smart Stack relevance after a log

**Apple.** RelevanceKit and the Relevant widget (watchOS 26) let the system show a widget when it is relevant. `associatedKind` replaces the timeline widget with the relevant card.

**Proposal.** For 2 hours after a log, raise the relevance of the rectangular widget and show "Logged 10:42 · Add details" (with W5) or "Ended?" (with W6). Do this only with W5 or W6, because without them the card has nothing new to offer.

**Size and risk.** S. Low.

### W10. Write episodes to Apple Health as Headache

**Apple.** The Health app has a Headache symptom with a severity, and Cycle Tracking shows headaches next to the cycle. Apple's own logging apps write to Health.

**MigraTrack now.** The app reads sleep from Health and writes nothing. The new purpose string says "MigraTrack does not save anything to Apple Health."

**Proposal.** Optionally, in Settings on the iPhone, let the user save each episode to Health as a Headache sample with a severity from the intensity (1–3 mild, 4–7 moderate, 8–10 severe).

**Size and risk.** M. Medium. It changes the purpose string in 50 languages, the privacy policy and the App Review notes. The data stays on the device, so "Data Not Collected" stays true. Decide this as a product question first.

### W11. Not recommended: a second page on the watch

Apple tells apps to minimize the depth of navigation. A vertical `TabView` with an Insights page (a chart or a calendar) would duplicate the iPhone and would not fit the "less than a minute" use of the watch. Keep one screen, and put more information in the complication and the Smart Stack.

### W12. Not recommended: Foundation Models summaries

watchOS 27 brings the Foundation Models framework to the watch for "glanceable summaries". On the watch it needs a network connection. A summary of migraine data would send health context through Private Cloud Compute, and the app promises that the data stays on the device. The value is low for one number and one date.

## Small findings in the code

- `PhoneConnection.swift` says "The Smart Stack widget and the control log in the extension". They do not: the widget opens the app with `widgetURL`, and the control runs `OpenLoggerIntent` in the app. Correct the comment.
- The summary disables Log Migraine before the iPhone finishes onboarding, but the complication still opens the logger, which then shows "Open MigraTrack on your iPhone to sync." This is consistent. W1 must not hide this text, because it is not health data.

## Order of work

| # | Proposal | Size | Risk | When |
|---|---|---|---|---|
| W1 | Hide health data in Always On and on a locked watch | S | Low | Before 1.0 or in 1.0.1 |
| W2 | Double Tap saves the episode | S | Low | Before 1.0 or in 1.0.1 |
| W3 | Siri and Shortcuts on the watch | M | Medium | 1.1 |
| W4 | Ask which medications the user took | M | Medium | 1.1, with J2 |
| W5 | Add Details after the save | L | Medium | 1.1 |
| W6 | End of an episode, Live Activity | L | Medium | 1.1, with J1 |
| W7 | watchOS 26 styles | S–M | Low | Optional |
| W8 | 30-day dot grid | S–M | Low | Optional |
| W9 | Smart Stack relevance | S | Low | With W5 or W6 |
| W10 | Write to Apple Health | M | Medium | Product decision |
| W11 | Second page | — | — | Not recommended |
| W12 | Foundation Models | — | — | Not recommended |

W1 and W2 change only Swift view code. They need a new build, so they fit if build 3 is made for the new screenshots anyway.

## Limits of this analysis

- **No live sync test.** On December 1, 2026, the iPhone 18 Pro Max and Series 12 (46 mm) simulator pair reported "WCSession counterpart app not installed" after a reinstall, a reboot and a reinstall from the iPhone bundle. Test the sync on a device with build 1.0.0 (2) through TestFlight.
- **Apple's own apps.** The flows of Mindfulness, Medications and Cycle Tracking come from Apple Support pages, not from a device.
- **Partial pages.** The Widgets page of the HIG was cut at about 40 of 54 thousand characters, so its watchOS details are from a summary.

## Sources

- [Designing for watchOS][hig-watch], [Digital Crown][hig-crown], [Gestures][hig-gestures], [Toolbars][hig-toolbars], [Always On][hig-aod], [Complications][hig-comp], [Widgets][hig-widgets], [Tab views][hig-tabs]: Human Interface Guidelines, read December 5, 2026.
- [WWDC25: What's new in watchOS 26][wwdc25], [WWDC24: What's new in watchOS 11][wwdc24], [WWDC26 watchOS guide][wwdc26].
- [RelevanceKit: RelevantContext][relevance].
- Apple Support: [Log your state of mind on Apple Watch][sup-mind], [Track your medications on Apple Watch][sup-meds], [Use Cycle Tracking on Apple Watch][sup-cycle].

[hig-watch]: https://developer.apple.com/design/human-interface-guidelines/designing-for-watchos
[hig-crown]: https://developer.apple.com/design/human-interface-guidelines/digital-crown
[hig-gestures]: https://developer.apple.com/design/human-interface-guidelines/gestures
[hig-toolbars]: https://developer.apple.com/design/human-interface-guidelines/toolbars
[hig-aod]: https://developer.apple.com/design/human-interface-guidelines/always-on
[hig-comp]: https://developer.apple.com/design/human-interface-guidelines/complications
[hig-widgets]: https://developer.apple.com/design/human-interface-guidelines/widgets
[hig-tabs]: https://developer.apple.com/design/human-interface-guidelines/tab-views
[wwdc25]: https://developer.apple.com/videos/play/wwdc2025/334/
[wwdc24]: https://developer.apple.com/videos/play/wwdc2024/10205/
[wwdc26]: https://developer.apple.com/wwdc26/guides/watchos/
[relevance]: https://developer.apple.com/documentation/RelevanceKit/RelevantContext
[sup-mind]: https://support.apple.com/guide/watch/log-your-state-of-mind-apd7de0f5610/watchos
[sup-meds]: https://support.apple.com/guide/watch/medications-apd3dd24d78b/watchos
[sup-cycle]: https://support.apple.com/guide/watch/use-cycle-tracking-apd26429adf0/watchos
