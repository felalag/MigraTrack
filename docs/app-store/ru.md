# App Store metadata: Russian

App Store Connect localization "Russian". The English source and the field limits are in [APP_STORE.md](../APP_STORE.md). The terms follow [LOCALIZATION_GLOSSARY.md](../LOCALIZATION_GLOSSARY.md): "приступ" for attack and episode. The counts were made with Python `len()` and `len(text.encode("utf-8"))` on December 25, 2026.

Belarusian has no App Store metadata: the App Store in Belarus shows English (U.K.) only ([LOCALIZATION_PLAN.md](../LOCALIZATION_PLAN.md), section 1.1).

## App information

| Field | Value | Count | Limit |
|---|---|---|---|
| Name | MigraTrack: Migraine Diary | 26 characters | 30 characters |
| Subtitle | Дневник мигрени и отчёты | 24 characters | 30 characters |
| Privacy Policy URL | https://felalag.github.io/MigraTrack/privacy/ (the English page, plan section 4.2) | | |

## Version information

### Promotional text

137 characters of 170.

```text
Запишите мигрень за пару секунд на iPhone или Apple Watch. Без учётной записи. Без сервера. Без аналитики. Отчёт PDF или Excel для врача.
```

### Description

2046 characters of 4000.

```text
Запишите мигрень за пару секунд на iPhone или Apple Watch.
Без учётной записи. Без сервера. Без аналитики. Ваши данные остаются у вас.

MigraTrack — дневник мигрени и головной боли, созданный для момента, когда начинается приступ. Когда боль сильная, шагов должно быть меньше. Сохраните приступ сейчас, а подробности добавьте позже.

БЫСТРАЯ ЗАПИСЬ
- iPhone: ваша обычная интенсивность и привычные лекарства для купирования приступа заполняются в каждой новой записи, поэтому часто хватает одного касания.
- Apple Watch: коснитесь усложнения «Новый приступ» на циферблате, поверните колёсико Digital Crown, чтобы задать интенсивность, и сохраните.
- Siri: скажите «Записать мигрень в MigraTrack», чтобы записать приступ с обычной интенсивностью.
- Экран блокировки: смотрите, сколько длится приступ, и завершайте его прямо там.

ПОЛНЫЙ ДНЕВНИК
- Время начала, интенсивность боли от 1 до 10, локализация боли, аура, симптомы, триггеры и лекарства.
- Записывайте приступ за прошедший день из календаря или изменяйте запись позже.
- С вашего разрешения MigraTrack считывает данные о сне из приложения «Здоровье» и показывает в сводке сон прошлой ночи. MigraTrack ничего не записывает в приложение «Здоровье».

ЗАКОНОМЕРНОСТИ
- Сводка показывает последние 30 дней и последний приступ.
- Аналитика показывает приступы за неделю, месяц, полгода и год, а также календарь месяца.

ОТЧЁТЫ ДЛЯ ВРАЧА
- Экспортируйте отчёт в PDF или файл Excel за выбранный период.
- Выберите, что включить в отчёт: лекарства, ауру и предупреждающие симптомы, триггеры, графики боли.
- Вы сами решаете, когда и кому показать отчёт.

КОНФИДЕНЦИАЛЬНОСТЬ ПО УМОЛЧАНИЮ
- Без учётной записи, сервера, аналитики и рекламы.
- Ваши данные остаются на вашем iPhone и Apple Watch. Если вы делаете резервную копию iPhone, дневник входит в неё.
- «Настройки» › «Удалить все данные» удаляет всё в любой момент.

MigraTrack не является медицинским изделием и не даёт медицинских рекомендаций. Приложение не определяет причину головной боли. Поговорите с врачом, прежде чем менять лечение.
```

### Keywords

91 bytes in UTF-8 (49 characters) of 100 bytes. A Cyrillic letter takes 2 bytes. The name and the subtitle are searchable already, so the list does not repeat "мигрень", "дневник" or "отчёт".

```text
головная боль,приступ,аура,триггер,врач,часы,цикл
```

### What's New

For the version that adds the Russian localization:

```text
MigraTrack теперь на русском языке: интерфейс, отчёты PDF и Excel, Apple Watch и Siri.
```

## Siri

The description quotes the Russian Siri phrase "Записать мигрень в MigraTrack" from `iosApp/iosApp/AppShortcuts.xcstrings`. Siri speaks Russian ([iOS feature availability](https://www.apple.com/ios/feature-availability/), Siri section, read on October 18, 2026). Check the phrase with Product › App Shortcuts Preview before the release.
