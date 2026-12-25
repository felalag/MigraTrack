# App Store metadata: Dutch

App Store Connect localization "Dutch". The English source and the field limits are in [APP_STORE.md](../APP_STORE.md). The terms follow [LOCALIZATION_GLOSSARY.md](../LOCALIZATION_GLOSSARY.md): "aanval" for attack and episode. The counts were made with Python `len()` and `len(text.encode("utf-8"))` on December 25, 2026.

## App information

| Field | Value | Count | Limit |
|---|---|---|---|
| Name | MigraTrack: Migraine Diary | 26 characters | 30 characters |
| Subtitle | Migrainedagboek en rapporten | 28 characters | 30 characters |
| Privacy Policy URL | https://felalag.github.io/MigraTrack/privacy/ (the English page, plan section 4.2) | | |

## Version information

### Promotional text

137 characters of 170.

```text
Noteer een migraine in seconden op uw iPhone of Apple Watch. Geen account. Geen server. Geen analyse. PDF- of Excel-rapport voor uw arts.
```

### Description

2034 characters of 4000.

```text
Noteer een migraine in seconden op uw iPhone of Apple Watch.
Geen account. Geen server. Geen analyse. Uw gegevens blijven bij u.

MigraTrack is een dagboek voor migraine en hoofdpijn, gemaakt voor het moment waarop een aanval begint. Bij hevige pijn wilt u minder stappen. Bewaar de aanval nu en voeg de details later toe.

SNEL NOTEREN
- iPhone: uw gewone intensiteit en uw vaste aanvalsmedicatie staan al ingevuld bij elke nieuwe aanval, dus vaak is één tik genoeg.
- Apple Watch: tik op de complicatie 'Nieuwe aanval' op uw wijzerplaat, draai aan de Digital Crown om de intensiteit in te stellen en bewaar de aanval.
- Siri: zeg 'Migraine noteren in MigraTrack' om een aanval met uw gewone intensiteit te noteren.
- Toegangsscherm: zie hoelang de aanval al duurt en beëindig hem daar direct.

EEN VOLLEDIG DAGBOEK
- Begintijd, pijnintensiteit van 1 tot 10, plaats van de pijn, aura, klachten, triggers en medicijnen.
- Noteer een aanval op een eerdere dag via de kalender of bewerk hem later.
- Met uw toestemming leest MigraTrack uw slaap uit de Gezondheid-app en toont de slaap van vannacht in het overzicht. MigraTrack schrijft niets naar de Gezondheid-app.

UW PATRONEN
- Het overzicht toont uw laatste 30 dagen en uw laatste aanval.
- Inzichten toont aanvallen per week, maand, zes maanden en jaar, met een maandkalender.

RAPPORTEN VOOR UW ARTS
- Exporteer een PDF-rapport of een Excel-bestand voor de periode die u kiest.
- Kies wat het rapport bevat: medicatie, aura en waarschuwingsklachten, triggers, pijngrafieken.
- U bepaalt wanneer u een rapport deelt en met wie.

PRIVACY VANAF HET BEGIN
- Geen account, geen server, geen analyse, geen advertenties.
- Uw gegevens blijven op uw iPhone en uw Apple Watch. Als u een reservekopie van uw iPhone maakt, zit uw dagboek daarin.
- Instellingen › Alle gegevens verwijderen wist alles op elk moment.

MigraTrack is geen medisch hulpmiddel en geeft geen medisch advies. De app stelt niet de oorzaak van uw hoofdpijn vast. Overleg met uw arts voordat u uw behandeling verandert.
```

### Keywords

93 bytes in UTF-8 (93 characters) of 100 bytes. The name and the subtitle are searchable already, so the list does not repeat "migraine", "dagboek" or "rapporten".

```text
hoofdpijn,aanval,aura,pijn,trigger,arts,kalender,watch,medicatie,logboek,spanning,menstruatie
```

### What's New

For the version that adds this localization:

```text
MigraTrack is nu in het Nederlands: app, PDF- en Excel-rapporten, Apple Watch en Siri.
```

## Siri

The description quotes the Siri phrase "Migraine noteren in MigraTrack" from `iosApp/iosApp/AppShortcuts.xcstrings`. Siri speaks this language ([iOS feature availability](https://www.apple.com/ios/feature-availability/), Siri section, read on October 18, 2026). Check the phrase with Product › App Shortcuts Preview before the release.
