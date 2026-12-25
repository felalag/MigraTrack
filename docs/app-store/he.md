# App Store metadata: Hebrew

App Store Connect localization "Hebrew". The English source and the field limits are in [APP_STORE.md](../APP_STORE.md). The terms follow [LOCALIZATION_GLOSSARY.md](../LOCALIZATION_GLOSSARY.md): "התקף" for attack and episode, as Maccabi writes "התקף מיגרנה", and "גורם מעורר" for trigger. The counts were made with Python `len()` and `len(text.encode("utf-8"))` on December 25, 2026.

## App information

| Field | Value | Count | Limit |
|---|---|---|---|
| Name | MigraTrack: Migraine Diary | 26 characters | 30 characters |
| Subtitle | יומן מיגרנה ודוחות | 18 characters | 30 characters |
| Privacy Policy URL | https://felalag.github.io/MigraTrack/privacy/ (the English page, plan section 4.2) | | |

## Version information

### Promotional text

105 characters of 170.

```text
תיעוד מיגרנה בשניות ב־iPhone או ב־Apple Watch. בלי חשבון. בלי שרת. בלי כלי ניתוח. דוח PDF או Excel לרופא.
```

### Description

1570 characters of 4000.

```text
תיעוד מיגרנה בשניות ב־iPhone או ב־Apple Watch.
בלי חשבון. בלי שרת. בלי כלי ניתוח. הנתונים נשארים אצלך.

MigraTrack הוא יומן מיגרנה וכאבי ראש שנוצר לרגע שבו מתחיל התקף. כשהכאב חזק, צריך פחות שלבים. אפשר לשמור את ההתקף עכשיו ולהוסיף את הפרטים אחר כך.

תיעוד מהיר
- iPhone: העוצמה הטיפוסית והתרופות הרגילות להתקף חד ממולאות מראש בכל תיעוד חדש, ולכן לרוב מספיקה הקשה אחת.
- Apple Watch: מקישים על הסיבוך ״תיעוד מיגרנה״ בפני השעון, מסובבים את ה־Digital Crown כדי לקבוע את העוצמה ושומרים.
- Siri: אפשר לומר ״תעד מיגרנה ב־MigraTrack״ כדי לתעד התקף בעוצמה הטיפוסית.
- מסך הנעילה: אפשר לראות כמה זמן נמשך ההתקף ולסיים אותו ישירות משם.

יומן מלא
- שעת ההתחלה, עוצמת הכאב מ־1 עד 10, מיקום הכאב, אאורה, תסמינים, גורמים מעוררים ותרופות.
- אפשר לתעד התקף ביום קודם מלוח השנה, או לערוך התקף מאוחר יותר.
- בהרשאתך, MigraTrack קורא את השינה מהיישום ״בריאות״ ומציג בסיכום את השינה של הלילה האחרון. MigraTrack לא כותב דבר ליישום ״בריאות״.

הדפוסים שלך
- הסיכום מציג את 30 הימים האחרונים ואת ההתקף האחרון.
- התובנות מציגות התקפים לפי שבוע, חודש, שישה חודשים ושנה, עם לוח שנה חודשי.

דוחות לרופא
- ייצוא דוח PDF או קובץ Excel לתקופה שנבחרה.
- בחירת תוכן הדוח: תרופות, אאורה ותסמינים מקדימים, גורמים מעוררים, תרשימי עוצמת כאב.
- ההחלטה מתי לשתף דוח ועם מי היא שלך.

פרטיות מהיסוד
- בלי חשבון, בלי שרת, בלי כלי ניתוח ובלי פרסומות.
- הנתונים נשארים ב־iPhone וב־Apple Watch. אם מגבים את ה־iPhone, היומן נכלל בגיבוי.
- ״הגדרות״ › ״מחיקת כל הנתונים״ מוחק הכול בכל עת.

MigraTrack אינו אביזר רפואי ואינו מספק ייעוץ רפואי. היישום אינו קובע את הסיבה לכאבי הראש. לפני שינוי הטיפול יש להתייעץ עם הרופא.
```

### Keywords

98 bytes in UTF-8 (54 characters) of 100 bytes. An Arabic, Hebrew or Urdu letter takes 2 bytes in UTF-8. The name and the subtitle are searchable already, so the list does not repeat "מיגרנה", "יומן" or "דוחות". "טריגר" is the common word that Maccabi uses next to the glossary term "גורם מעורר".

```text
כאב ראש,אאורה,התקף,כאב,טריגר,תרופה,רופא,מעקב,מתח,מחזור
```

### What's New

For the version that adds this localization:

```text
MigraTrack זמין עכשיו בעברית: היישום, דוחות PDF ו־Excel, Apple Watch ו־Siri.
```

## Siri

Siri speaks this language ([iOS feature availability](https://www.apple.com/ios/feature-availability/), Siri section, read on October 18, 2026). The description quotes the Siri phrase "תעד מיגרנה ב־MigraTrack" from `iosApp/iosApp/AppShortcuts.xcstrings`. Check the phrase with Product › App Shortcuts Preview before the release.
