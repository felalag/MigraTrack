# App Store metadata: Polish

App Store Connect localization "Polish". The English source and the field limits are in [APP_STORE.md](../APP_STORE.md). The terms follow [LOCALIZATION_GLOSSARY.md](../LOCALIZATION_GLOSSARY.md): "napad" for attack and episode. The counts were made with Python `len()` and `len(text.encode("utf-8"))` on December 25, 2026.

## App information

| Field | Value | Count | Limit |
|---|---|---|---|
| Name | MigraTrack: Migraine Diary | 26 characters | 30 characters |
| Subtitle | Dziennik migreny i raporty | 26 characters | 30 characters |
| Privacy Policy URL | https://felalag.github.io/MigraTrack/privacy/ (the English page, plan section 4.2) | | |

## Version information

### Promotional text

129 characters of 170.

```text
Zapis migreny w kilka sekund na iPhonie lub Apple Watch. Bez konta. Bez serwera. Bez analityki. Raport PDF lub Excel dla lekarza.
```

### Description

1902 characters of 4000.

```text
Zapis migreny w kilka sekund na iPhonie lub Apple Watch.
Bez konta. Bez serwera. Bez analityki. Dane zostają na urządzeniach użytkownika.

MigraTrack to dziennik migreny i bólu głowy na chwilę, w której zaczyna się napad. Przy silnym bólu potrzeba mniej kroków. Napad można zapisać od razu, a szczegóły dodać później.

SZYBKI ZAPIS
- iPhone: typowe natężenie i zwykłe leki doraźne są wpisywane do każdego nowego napadu, więc często wystarczy jedno dotknięcie.
- Apple Watch: wystarczy dotknąć komplikacji „Nowy napad” na tarczy, ustawić natężenie koronką Digital Crown i zapisać.
- Czynność „Nowy napad” w aplikacji Skróty i w Spotlight zapisuje napad z typowym natężeniem.
- Ekran blokady: widać, jak długo trwa napad, i można go tam od razu zakończyć.

PEŁNY DZIENNIK
- Początek, natężenie bólu od 1 do 10, lokalizacja bólu, aura, objawy, czynniki wyzwalające i leki.
- Napad z wcześniejszego dnia można dodać z kalendarza, a każdy napad można później edytować.
- Za zgodą użytkownika MigraTrack odczytuje sen z aplikacji Zdrowie i pokazuje w Przeglądzie sen z ostatniej nocy. MigraTrack nic nie zapisuje w aplikacji Zdrowie.

WZORCE
- Przegląd pokazuje ostatnie 30 dni i ostatni napad.
- Analiza pokazuje napady w tygodniu, miesiącu, pół roku i roku oraz kalendarz miesiąca.

RAPORTY DLA LEKARZA
- Raport PDF lub plik Excel za wybrany okres.
- Wybór zawartości raportu: leki, aura i objawy ostrzegawcze, czynniki wyzwalające, wykresy bólu.
- Użytkownik decyduje, kiedy i komu udostępnić raport.

PRYWATNOŚĆ OD POCZĄTKU
- Bez konta, bez serwera, bez analityki, bez reklam.
- Dane pozostają na iPhonie i Apple Watch. Kopia zapasowa iPhone’a obejmuje także dziennik.
- Ustawienia › Usuń wszystkie dane usuwa wszystko w dowolnej chwili.

MigraTrack nie jest wyrobem medycznym i nie udziela porad medycznych. Aplikacja nie ustala przyczyny bólu głowy. Przed zmianą leczenia należy porozmawiać z lekarzem.
```

### Keywords

98 bytes in UTF-8 (94 characters) of 100 bytes. The name and the subtitle are searchable already, so the list does not repeat "migreny", "dziennik" or "raporty".

```text
ból głowy,napad,atak,aura,wyzwalacz,leki,lekarz,kalendarz,zegarek,napięciowy,miesiączka,objawy
```

### What's New

For the version that adds this localization:

```text
MigraTrack jest teraz po polsku: aplikacja, raporty PDF i Excel oraz Apple Watch.
```

## Siri

Siri does not speak Polish ([iOS feature availability](https://www.apple.com/ios/feature-availability/), Siri section, read on October 18, 2026). The description names the App Shortcut "Nowy napad" in the Shortcuts app and Spotlight instead.
