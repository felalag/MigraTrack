# App Store metadata: Ukrainian

App Store Connect localization "Ukrainian". The English source and the field limits are in [APP_STORE.md](../APP_STORE.md). The terms follow [LOCALIZATION_GLOSSARY.md](../LOCALIZATION_GLOSSARY.md): "напад" for attack and episode. The counts were made with Python `len()` and `len(text.encode("utf-8"))` on December 25, 2026.

## App information

| Field | Value | Count | Limit |
|---|---|---|---|
| Name | MigraTrack: Migraine Diary | 26 characters | 30 characters |
| Subtitle | Щоденник мігрені та звіти | 25 characters | 30 characters |
| Privacy Policy URL | https://felalag.github.io/MigraTrack/privacy/ (the English page, plan section 4.2) | | |

## Version information

### Promotional text

142 characters of 170.

```text
Запишіть мігрень за кілька секунд на iPhone або Apple Watch. Без облікового запису. Без сервера. Без аналітики. Звіт PDF або Excel для лікаря.
```

### Description

1966 characters of 4000.

```text
Запишіть мігрень за кілька секунд на iPhone або Apple Watch.
Без облікового запису. Без сервера. Без аналітики. Ваші дані залишаються у вас.

MigraTrack — щоденник мігрені й головного болю, створений для моменту, коли починається напад. Коли біль сильний, кроків має бути менше. Збережіть напад зараз, а подробиці додайте пізніше.

ШВИДКИЙ ЗАПИС
- iPhone: ваша звичайна інтенсивність і звичні ліки для купірування нападу заповнюються в кожному новому записі, тому часто вистачає одного дотику.
- Apple Watch: торкніться ускладнення «Новий напад» на циферблаті, обертайте Digital Crown, щоб задати інтенсивність, і збережіть.
- Дія «Новий напад» у програмі «Швидкі команди» та в Spotlight записує напад зі звичайною інтенсивністю.
- Замкнений екран: дивіться, скільки триває напад, і завершуйте його просто там.

ПОВНИЙ ЩОДЕННИК
- Час початку, інтенсивність болю від 1 до 10, локалізація болю, аура, симптоми, тригери та ліки.
- Записуйте напад за минулий день із календаря або змінюйте запис пізніше.
- З вашого дозволу MigraTrack зчитує дані про сон із програми «Здоровʼя» і показує у зведенні сон минулої ночі. MigraTrack нічого не записує в програму «Здоровʼя».

ЗАКОНОМІРНОСТІ
- Зведення показує останні 30 днів і останній напад.
- Аналітика показує напади за тиждень, місяць, пів року й рік, а також календар місяця.

ЗВІТИ ДЛЯ ЛІКАРЯ
- Експортуйте звіт у PDF або файл Excel за вибраний період.
- Виберіть, що додати до звіту: ліки, ауру й попереджувальні симптоми, тригери, графіки болю.
- Ви самі вирішуєте, коли й кому показати звіт.

КОНФІДЕНЦІЙНІСТЬ ЗА ЗАМОВЧУВАННЯМ
- Без облікового запису, сервера, аналітики й реклами.
- Ваші дані залишаються на вашому iPhone і Apple Watch. Якщо ви робите резервну копію iPhone, щоденник входить до неї.
- «Параметри» › «Видалити всі дані» видаляє все будь-коли.

MigraTrack не є медичним виробом і не дає медичних порад. Програма не визначає причину головного болю. Поговоріть із лікарем, перш ніж змінювати лікування.
```

### Keywords

95 bytes in UTF-8 (51 characters) of 100 bytes. A Cyrillic letter takes 2 bytes. The name and the subtitle are searchable already, so the list does not repeat "мігрень", "щоденник" or "звіт".

```text
головний біль,напад,аура,тригер,лікар,годинник,цикл
```

### What's New

For the version that adds this localization:

```text
MigraTrack тепер українською: програма, звіти PDF і Excel та Apple Watch.
```

## Siri

Siri does not speak Ukrainian ([iOS feature availability](https://www.apple.com/ios/feature-availability/), Siri section, read on October 18, 2026). The description names the App Shortcut "Новий напад" in the Shortcuts app and Spotlight instead.
