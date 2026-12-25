# App Store metadata: German

App Store Connect localization "German". The English source and the field limits are in [APP_STORE.md](../APP_STORE.md). The terms follow [LOCALIZATION_GLOSSARY.md](../LOCALIZATION_GLOSSARY.md): "Attacke" for attack and episode. The counts were made with Python `len()` and `len(text.encode("utf-8"))` on December 25, 2026.

## App information

| Field | Value | Count | Limit |
|---|---|---|---|
| Name | MigraTrack: Migraine Diary | 26 characters | 30 characters |
| Subtitle | Migräne-Tagebuch & Berichte | 27 characters | 30 characters |
| Privacy Policy URL | https://felalag.github.io/MigraTrack/privacy/ (the English page, plan section 4.2) | | |

## Version information

### Promotional text

157 characters of 170.

```text
Tragen Sie eine Migräne in Sekunden auf dem iPhone oder der Apple Watch ein. Kein Konto. Kein Server. Keine Analyse. PDF- oder Excel-Bericht für Ihre Praxis.
```

### Description

2280 characters of 4000.

```text
Tragen Sie eine Migräne in Sekunden auf dem iPhone oder der Apple Watch ein.
Kein Konto. Kein Server. Keine Analyse. Ihre Daten bleiben bei Ihnen.

MigraTrack ist ein Tagebuch für Migräne und Kopfschmerzen, gemacht für den Moment, in dem eine Attacke beginnt. Bei starken Schmerzen brauchen Sie weniger Schritte. Speichern Sie die Attacke sofort und ergänzen Sie die Details später.

SCHNELL EINGETRAGEN
- iPhone: Ihre typische Intensität und Ihre gewohnten Akutmedikamente sind bei jeder neuen Attacke schon ausgefüllt, oft genügt ein Tippen.
- Apple Watch: Tippen Sie auf dem Zifferblatt auf die Komplikation „Neue Attacke“, stellen Sie die Intensität mit der Digital Crown ein und sichern Sie.
- Siri: Sagen Sie „Migräne in MigraTrack eintragen“, um eine Attacke mit Ihrer typischen Intensität einzutragen.
- Sperrbildschirm: Sehen Sie, wie lange die Attacke schon dauert, und beenden Sie sie direkt dort.

EIN VOLLSTÄNDIGES TAGEBUCH
- Beginn, Schmerzintensität von 1 bis 10, Schmerzlokalisation, Aura, Symptome, Auslöser und Medikamente.
- Tragen Sie eine Attacke an einem früheren Tag im Kalender ein oder bearbeiten Sie sie später.
- Mit Ihrer Erlaubnis liest MigraTrack Ihren Schlaf aus der Health-App und zeigt den Schlaf der letzten Nacht in der Übersicht. MigraTrack schreibt nichts in die Health-App.

MUSTER ERKENNEN
- Die Übersicht zeigt Ihre letzten 30 Tage und Ihre letzte Attacke.
- Die Analyse zeigt Attacken pro Woche, Monat, sechs Monate und Jahr, mit einem Monatskalender.

BERICHTE FÜR IHRE ÄRZTIN ODER IHREN ARZT
- Exportieren Sie einen PDF-Bericht oder eine Excel-Datei für den Zeitraum, den Sie wählen.
- Wählen Sie, was der Bericht enthält: Medikamente, Aura und Warnsymptome, Auslöser, Schmerzdiagramme.
- Sie entscheiden, wann und mit wem Sie einen Bericht teilen.

DATENSCHUTZ VON ANFANG AN
- Kein Konto, kein Server, keine Analyse, keine Werbung.
- Ihre Daten bleiben auf Ihrem iPhone und Ihrer Apple Watch. Wenn Sie ein Backup Ihres iPhone erstellen, gehört Ihr Tagebuch dazu.
- „Einstellungen“ › „Alle Daten löschen“ löscht jederzeit alles.

MigraTrack ist kein Medizinprodukt und gibt keine medizinische Beratung. Es stellt nicht die Ursache Ihrer Kopfschmerzen fest. Sprechen Sie mit Ihrer Ärztin oder Ihrem Arzt, bevor Sie Ihre Behandlung ändern.
```

### Keywords

93 bytes in UTF-8 (92 characters) of 100 bytes. The name and the subtitle are searchable already, so the list does not repeat "Migräne", "Tagebuch" or "Berichte".

```text
Kopfschmerz,Attacke,Anfall,Aura,Auslöser,Arzt,Kalender,Watch,Schmerz,Tracker,Spannung,Zyklus
```

### What's New

For the version that adds this localization:

```text
MigraTrack ist jetzt auf Deutsch: App, PDF- und Excel-Berichte, Apple Watch und Siri.
```

## Siri

The description quotes the Siri phrase "Migräne in MigraTrack eintragen" from `iosApp/iosApp/AppShortcuts.xcstrings`. Siri speaks this language ([iOS feature availability](https://www.apple.com/ios/feature-availability/), Siri section, read on October 18, 2026). Check the phrase with Product › App Shortcuts Preview before the release.
