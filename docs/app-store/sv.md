# App Store metadata: Swedish

App Store Connect localization "Swedish". The English source and the field limits are in [APP_STORE.md](../APP_STORE.md). The terms follow [LOCALIZATION_GLOSSARY.md](../LOCALIZATION_GLOSSARY.md): "anfall" for attack and episode. The counts were made with Python `len()` and `len(text.encode("utf-8"))` on December 25, 2026.

## App information

| Field | Value | Count | Limit |
|---|---|---|---|
| Name | MigraTrack: Migraine Diary | 26 characters | 30 characters |
| Subtitle | Migrändagbok och rapporter | 26 characters | 30 characters |
| Privacy Policy URL | https://felalag.github.io/MigraTrack/privacy/ (the English page, plan section 4.2) | | |

## Version information

### Promotional text

150 characters of 170.

```text
Registrera en migrän på några sekunder på iPhone eller Apple Watch. Inget konto. Ingen server. Ingen analys. PDF- eller Excel-rapport till din läkare.
```

### Description

2003 characters of 4000.

```text
Registrera en migrän på några sekunder på iPhone eller Apple Watch.
Inget konto. Ingen server. Ingen analys. Dina data stannar hos dig.

MigraTrack är en dagbok för migrän och huvudvärk, gjord för stunden då ett anfall börjar. När smärtan är stark behövs färre steg. Spara anfallet nu och lägg till detaljerna senare.

SNABB REGISTRERING
- iPhone: Din typiska intensitet och dina vanliga anfallsläkemedel fylls i automatiskt i varje nytt anfall, så ett tryck räcker ofta.
- Apple Watch: Tryck på komplikationen ”Nytt anfall” på urtavlan, vrid på Digital Crown för att ställa in intensiteten och spara.
- Siri: Säg ”Registrera migrän i MigraTrack” för att registrera ett anfall med din typiska intensitet.
- Låsskärmen: Se hur länge anfallet har pågått och avsluta det direkt där.

EN KOMPLETT DAGBOK
- Starttid, smärtintensitet från 1 till 10, smärtans placering, aura, symtom, triggrar och läkemedel.
- Registrera ett anfall på en tidigare dag från kalendern eller redigera det senare.
- Med ditt tillstånd läser MigraTrack din sömn från appen Hälsa och visar nattens sömn i Översikt. MigraTrack skriver ingenting till appen Hälsa.

SE DINA MÖNSTER
- Översikt visar dina senaste 30 dagar och ditt senaste anfall.
- Insikter visar anfall per vecka, månad, sex månader och år, med en månadskalender.

RAPPORTER TILL DIN LÄKARE
- Exportera en PDF-rapport eller en Excel-fil för den period som du väljer.
- Välj vad rapporten innehåller: läkemedel, aura och varningssymtom, triggrar samt smärtdiagram.
- Du bestämmer när du delar en rapport och med vem.

INTEGRITET FRÅN BÖRJAN
- Inget konto, ingen server, ingen analys, ingen reklam.
- Dina data stannar på din iPhone och din Apple Watch. Om du säkerhetskopierar din iPhone ingår dagboken i säkerhetskopian.
- Inställningar › Radera alla data raderar allt när som helst.

MigraTrack är inte en medicinteknisk produkt och ger inte medicinsk rådgivning. Appen fastställer inte orsaken till din huvudvärk. Prata med din läkare innan du ändrar din behandling.
```

### Keywords

96 bytes in UTF-8 (91 characters) of 100 bytes. The name and the subtitle are searchable already, so the list does not repeat "migrän", "dagbok" or "rapporter".

```text
huvudvärk,anfall,aura,smärta,trigger,läkemedel,läkare,kalender,klocka,triptan,spänning,mens
```

### What's New

For the version that adds this localization:

```text
MigraTrack finns nu på svenska: appen, PDF- och Excel-rapporter, Apple Watch och Siri.
```

## Siri

Siri speaks this language ([iOS feature availability](https://www.apple.com/ios/feature-availability/), Siri section, read on October 18, 2026). The description quotes the Siri phrase "Registrera migrän i MigraTrack" from `iosApp/iosApp/AppShortcuts.xcstrings`. Check the phrase with Product › App Shortcuts Preview before the release.
