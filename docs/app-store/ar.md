# App Store metadata: Arabic

App Store Connect localization "Arabic". The English source and the field limits are in [APP_STORE.md](../APP_STORE.md). The terms follow [LOCALIZATION_GLOSSARY.md](../LOCALIZATION_GLOSSARY.md): "نوبة" for attack and episode, as Mayo Clinic in Arabic writes "نوبات الشقيقة", and "محفز" for trigger. The counts were made with Python `len()` and `len(text.encode("utf-8"))` on December 25, 2026.

## App information

| Field | Value | Count | Limit |
|---|---|---|---|
| Name | MigraTrack: Migraine Diary | 26 characters | 30 characters |
| Subtitle | مذكرات الصداع النصفي وتقاريره | 29 characters | 30 characters |
| Privacy Policy URL | https://felalag.github.io/MigraTrack/privacy/ (the English page, plan section 4.2) | | |

## Version information

### Promotional text

115 characters of 170.

```text
سجّل الصداع النصفي في ثوانٍ على iPhone أو Apple Watch. لا حساب. لا خادم. لا أدوات تحليل. تقرير PDF أو Excel لطبيبك.
```

### Description

1563 characters of 4000.

```text
سجّل الصداع النصفي في ثوانٍ على iPhone أو Apple Watch.
لا حساب. لا خادم. لا أدوات تحليل. بياناتك تبقى معك.

MigraTrack مذكرات للصداع النصفي وآلام الرأس، صُممت للحظة التي تبدأ فيها النوبة. عندما يشتد الألم، تحتاج إلى خطوات أقل. احفظ النوبة الآن وأضف التفاصيل لاحقًا.

تسجيل سريع
- iPhone: تُملأ شدتك المعتادة وأدوية النوبة الحادة المعتادة مسبقًا في كل تسجيل جديد، فتكفي لمسة واحدة غالبًا.
- Apple Watch: اضغط على الإضافة «تسجيل نوبة» على واجهة الساعة، وأدر Digital Crown لتحديد الشدة، ثم احفظ.
- Siri: قل «سجّل صداعًا نصفيًا في MigraTrack» لتسجيل نوبة بشدتك المعتادة.
- شاشة القفل: شاهد مدة استمرار النوبة وأنهِها من هناك مباشرة.

مذكرات كاملة
- سجّل وقت البداية، وشدة الألم من 1 إلى 10، وموضع الألم، والأورة، والأعراض، والمحفزات، والأدوية.
- سجّل نوبة في يوم سابق من التقويم، أو عدّل النوبة لاحقًا.
- بإذنك، يقرأ MigraTrack نومك من تطبيق صحتي ويعرض نوم الليلة الماضية في الملخص. لا يكتب MigraTrack أي شيء في تطبيق صحتي.

اكتشف أنماطك
- يعرض الملخص آخر 30 يومًا وآخر نوبة.
- تعرض التحليلات النوبات لكل أسبوع وشهر وستة أشهر وسنة، مع تقويم شهري.

تقارير لطبيبك
- صدّر تقرير PDF أو ملف Excel للفترة التي تختارها.
- اختر محتوى التقرير: الأدوية، والأورة والأعراض التحذيرية، والمحفزات، ورسوم شدة الألم.
- أنت تقرر متى تشارك التقرير ومع من.

الخصوصية أولًا
- لا حساب، ولا خادم، ولا أدوات تحليل، ولا إعلانات.
- تبقى بياناتك على iPhone وApple Watch. إذا أنشأت نسخة احتياطية من iPhone، فستكون مذكراتك جزءًا منها.
- الإعدادات › حذف كل البيانات يحذف كل شيء في أي وقت.

MigraTrack ليس جهازًا طبيًا ولا يقدّم نصيحة طبية. ولا يحدد سبب الصداع لديك. استشر طبيبك قبل أن تغيّر علاجك.
```

### Keywords

100 bytes in UTF-8 (55 characters) of 100 bytes. An Arabic, Hebrew or Urdu letter takes 2 bytes in UTF-8. The name and the subtitle are searchable already, so the list does not repeat "الصداع النصفي", "مذكرات" or "تقارير". "شقيقة" is the second word for migraine that Mayo Clinic in Arabic uses.

```text
صداع,شقيقة,أورة,نوبة,ألم,محفز,دواء,طبيب,تقويم,توتر,دورة
```

### What's New

For the version that adds this localization:

```text
أصبح MigraTrack متاحًا بالعربية: التطبيق، وتقارير PDF وExcel، وApple Watch، وSiri.
```

## Siri

Siri speaks this language ([iOS feature availability](https://www.apple.com/ios/feature-availability/), Siri section, read on October 18, 2026). The description quotes the Siri phrase "سجّل صداعًا نصفيًا في MigraTrack" from `iosApp/iosApp/AppShortcuts.xcstrings`. Check the phrase with Product › App Shortcuts Preview before the release.
