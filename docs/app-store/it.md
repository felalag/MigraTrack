# App Store metadata: Italian

App Store Connect localization "Italian". The English source and the field limits are in [APP_STORE.md](../APP_STORE.md). The terms follow [LOCALIZATION_GLOSSARY.md](../LOCALIZATION_GLOSSARY.md): "attacco" for attack and episode. The counts were made with Python `len()` and `len(text.encode("utf-8"))` on December 25, 2026.

## App information

| Field | Value | Count | Limit |
|---|---|---|---|
| Name | MigraTrack: Migraine Diary | 26 characters | 30 characters |
| Subtitle | Diario dell’emicrania e report | 30 characters | 30 characters |
| Privacy Policy URL | https://felalag.github.io/MigraTrack/privacy/ (the English page, plan section 4.2) | | |

## Version information

### Promotional text

156 characters of 170.

```text
Annoti un’emicrania in pochi secondi su iPhone o Apple Watch. Nessun account. Nessun server. Nessuna analisi dei dati. Report PDF o Excel per il suo medico.
```

### Description

2130 characters of 4000.

```text
Annoti un’emicrania in pochi secondi su iPhone o Apple Watch.
Nessun account. Nessun server. Nessuna analisi dei dati. I suoi dati restano con lei.

MigraTrack è un diario dell’emicrania e del mal di testa, pensato per il momento in cui inizia un attacco. Quando il dolore è forte, servono meno passaggi. Salvi subito l’attacco e aggiunga i dettagli più tardi.

ANNOTARE IN FRETTA
- iPhone: la sua intensità abituale e i farmaci per l’attacco sono già compilati in ogni nuovo attacco, così spesso basta un tocco.
- Apple Watch: tocchi la complicazione «Nuovo attacco» sul quadrante, ruoti la Digital Crown per impostare l’intensità e salvi.
- Siri: dica «Annota un’emicrania in MigraTrack» per annotare un attacco con la sua intensità abituale.
- Schermata di blocco: veda da quanto dura l’attacco e lo termini direttamente da lì.

UN DIARIO COMPLETO
- Ora di inizio, intensità del dolore da 1 a 10, sede del dolore, aura, sintomi, fattori scatenanti e farmaci.
- Annoti un attacco di un giorno passato dal calendario o lo modifichi in seguito.
- Con il suo permesso, MigraTrack legge il sonno dall’app Salute e mostra il sonno di stanotte nel riepilogo. MigraTrack non scrive nulla nell’app Salute.

SCOPRIRE LE RICORRENZE
- Il riepilogo mostra gli ultimi 30 giorni e l’ultimo attacco.
- Le analisi mostrano gli attacchi per settimana, mese, sei mesi e anno, con un calendario mensile.

REPORT PER IL SUO MEDICO
- Esporti un report PDF o un file Excel per il periodo che sceglie.
- Scelga che cosa include il report: farmaci, aura e sintomi premonitori, fattori scatenanti, grafici del dolore.
- Decide lei quando condividere un report e con chi.

PRIVACY FIN DALL’INIZIO
- Nessun account, nessun server, nessuno strumento di analisi, nessuna pubblicità.
- I suoi dati restano sul suo iPhone e sul suo Apple Watch. Se esegue un backup del suo iPhone, il diario ne fa parte.
- Impostazioni › Elimina tutti i dati cancella tutto in qualsiasi momento.

MigraTrack non è un dispositivo medico e non fornisce consigli medici. L’app non individua la causa dei suoi mal di testa. Si rivolga al suo medico prima di modificare la terapia.
```

### Keywords

97 bytes in UTF-8 (97 characters) of 100 bytes. The name and the subtitle are searchable already, so the list does not repeat "emicrania", "diario" or "report".

```text
mal di testa,cefalea,attacco,aura,dolore,fattore scatenante,medico,orologio,tensiva,ciclo,sintomi
```

### What's New

For the version that adds this localization:

```text
MigraTrack ora è in italiano: app, report PDF ed Excel, Apple Watch e Siri.
```

## Siri

The description quotes the Siri phrase "Annota un’emicrania in MigraTrack" from `iosApp/iosApp/AppShortcuts.xcstrings`. Siri speaks this language ([iOS feature availability](https://www.apple.com/ios/feature-availability/), Siri section, read on October 18, 2026). Check the phrase with Product › App Shortcuts Preview before the release.
