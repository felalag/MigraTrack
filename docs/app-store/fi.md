# App Store metadata: Finnish

App Store Connect localization "Finnish". The English source and the field limits are in [APP_STORE.md](../APP_STORE.md). The terms follow [LOCALIZATION_GLOSSARY.md](../LOCALIZATION_GLOSSARY.md): "kohtaus" for attack and episode. The counts were made with Python `len()` and `len(text.encode("utf-8"))` on December 25, 2026.

## App information

| Field | Value | Count | Limit |
|---|---|---|---|
| Name | MigraTrack: Migraine Diary | 26 characters | 30 characters |
| Subtitle | Migreenipäiväkirja ja raportit | 30 characters | 30 characters |
| Privacy Policy URL | https://felalag.github.io/MigraTrack/privacy/ (the English page, plan section 4.2) | | |

## Version information

### Promotional text

138 characters of 170.

```text
Kirjaa migreeni sekunneissa iPhonella tai Apple Watchilla. Ei tiliä. Ei palvelinta. Ei analytiikkaa. PDF- tai Excel-raportti lääkärillesi.
```

### Description

2003 characters of 4000.

```text
Kirjaa migreeni sekunneissa iPhonella tai Apple Watchilla.
Ei tiliä. Ei palvelinta. Ei analytiikkaa. Tietosi pysyvät sinulla.

MigraTrack on migreeni- ja päänsärkypäiväkirja, joka on tehty hetkeen, jolloin kohtaus alkaa. Kun kipu on kova, vaiheita pitää olla vähemmän. Tallenna kohtaus nyt ja lisää tiedot myöhemmin.

NOPEA KIRJAUS
- iPhone: tavallinen voimakkuutesi ja tavalliset akuuttilääkkeesi täytetään valmiiksi jokaiseen uuteen kohtaukseen, joten usein yksi napautus riittää.
- Apple Watch: napauta kellotaulun komplikaatiota ”Uusi kohtaus”, säädä voimakkuus Digital Crownia kääntämällä ja tallenna.
- Siri: sano ”Kirjaa migreeni sovelluksessa MigraTrack”, niin kohtaus kirjataan tavallisella voimakkuudellasi.
- Lukittu näyttö: katso, kuinka kauan kohtaus on kestänyt, ja päätä se suoraan siitä.

KATTAVA PÄIVÄKIRJA
- Alkamisaika, kivun voimakkuus 1–10, kivun sijainti, aura, oireet, laukaisijat ja lääkkeet.
- Kirjaa aiemman päivän kohtaus kalenterista tai muokkaa kohtausta myöhemmin.
- Luvallasi MigraTrack lukee unesi Terveys-apista ja näyttää viime yön unen Yhteenvedossa. MigraTrack ei kirjoita mitään Terveys-appiin.

TUNNISTA KUVIOT
- Yhteenveto näyttää viimeiset 30 päivääsi ja viimeisimmän kohtauksesi.
- Analyysi näyttää kohtaukset viikoittain, kuukausittain, puolivuosittain ja vuosittain sekä kuukausikalenterin.

RAPORTIT LÄÄKÄRILLE
- Vie PDF-raportti tai Excel-tiedosto valitsemaltasi jaksolta.
- Valitse, mitä raportti sisältää: lääkkeet, aura ja varoitusoireet, laukaisijat sekä kipukaaviot.
- Sinä päätät, milloin jaat raportin ja kenelle.

YKSITYISYYS ALUSTA ALKAEN
- Ei tiliä, ei palvelinta, ei analytiikkaa, ei mainoksia.
- Tietosi pysyvät iPhonessasi ja Apple Watchissasi. Jos varmuuskopioit iPhonesi, päiväkirjasi sisältyy varmuuskopioon.
- Asetukset › Poista kaikki tiedot poistaa kaiken milloin tahansa.

MigraTrack ei ole lääkinnällinen laite eikä anna lääketieteellisiä neuvoja. Appi ei selvitä päänsärkysi syytä. Keskustele lääkärin kanssa ennen kuin muutat hoitoasi.
```

### Keywords

98 bytes in UTF-8 (90 characters) of 100 bytes. The name and the subtitle are searchable already, so the list does not repeat "migreeni", "päiväkirja" or "raportit".

```text
päänsärky,kohtaus,aura,kipu,laukaisija,lääke,lääkäri,kalenteri,kello,triptaani,kuukautiset
```

### What's New

For the version that adds this localization:

```text
MigraTrack on nyt suomeksi: appi, PDF- ja Excel-raportit, Apple Watch ja Siri.
```

## Siri

Siri speaks this language ([iOS feature availability](https://www.apple.com/ios/feature-availability/), Siri section, read on October 18, 2026). The description quotes the Siri phrase "Kirjaa migreeni sovelluksessa MigraTrack" from `iosApp/iosApp/AppShortcuts.xcstrings`. Check the phrase with Product › App Shortcuts Preview before the release.
