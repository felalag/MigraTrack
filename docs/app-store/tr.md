# App Store metadata: Turkish

App Store Connect localization "Turkish". The English source and the field limits are in [APP_STORE.md](../APP_STORE.md). The terms follow [LOCALIZATION_GLOSSARY.md](../LOCALIZATION_GLOSSARY.md): "atak" for attack and episode, as in the Turkish ICHD-3. The counts were made with Python `len()` and `len(text.encode("utf-8"))` on December 25, 2026.

## App information

| Field | Value | Count | Limit |
|---|---|---|---|
| Name | MigraTrack: Migraine Diary | 26 characters | 30 characters |
| Subtitle | Migren günlüğü ve raporlar | 26 characters | 30 characters |
| Privacy Policy URL | https://felalag.github.io/MigraTrack/privacy/ (the English page, plan section 4.2) | | |

## Version information

### Promotional text

138 characters of 170.

```text
Migreni iPhone’da veya Apple Watch’ta saniyeler içinde kaydedin. Hesap yok. Sunucu yok. Analiz yok. Doktorunuz için PDF veya Excel raporu.
```

### Description

1928 characters of 4000.

```text
Migreni iPhone’da veya Apple Watch’ta saniyeler içinde kaydedin.
Hesap yok. Sunucu yok. Analiz yok. Verileriniz sizde kalır.

MigraTrack, atağın başladığı an için hazırlanmış bir migren ve baş ağrısı günlüğüdür. Ağrı şiddetliyken daha az adım gerekir. Atağı şimdi kaydedin, ayrıntıları sonra ekleyin.

HIZLI KAYIT
- iPhone: Olağan şiddetiniz ve her zamanki akut ilaçlarınız her yeni atağa önceden eklenir; çoğu zaman tek dokunuş yeterlidir.
- Apple Watch: Saat kadranındaki “Yeni atak” komplikasyonuna dokunun, Digital Crown’u çevirerek şiddeti ayarlayın ve kaydedin.
- Siri: Olağan şiddetinizle bir atak kaydetmek için “MigraTrack ile migren kaydet” deyin.
- Kilitli Ekran: Atağın ne kadar sürdüğünü görün ve atağı doğrudan oradan bitirin.

EKSİKSİZ BİR GÜNLÜK
- Başlangıç saati, 1’den 10’a ağrı şiddeti, ağrının yeri, aura, belirtiler, tetikleyiciler ve ilaçlar.
- Takvimden geçmiş bir güne atak ekleyin veya atağı daha sonra düzenleyin.
- İzninizle MigraTrack uykunuzu Sağlık uygulamasından okur ve dün geceki uykuyu Özet’te gösterir. MigraTrack, Sağlık uygulamasına hiçbir şey yazmaz.

ÖRÜNTÜLERİNİZ
- Özet, son 30 gününüzü ve son atağınızı gösterir.
- Analiz, atakları haftalık, aylık, altı aylık ve yıllık olarak bir ay takvimiyle birlikte gösterir.

DOKTORUNUZ İÇİN RAPORLAR
- Seçtiğiniz dönem için PDF raporu veya Excel dosyası dışa aktarın.
- Raporun neleri içereceğini seçin: ilaçlar, aura ve uyarıcı belirtiler, tetikleyiciler, ağrı grafikleri.
- Raporu ne zaman ve kiminle paylaşacağınıza siz karar verirsiniz.

BAŞTAN GİZLİLİK
- Hesap yok, sunucu yok, analiz yok, reklam yok.
- Verileriniz iPhone’unuzda ve Apple Watch’unuzda kalır. iPhone’unuzu yedeklerseniz günlüğünüz de o yedekte yer alır.
- Ayarlar › Tüm verileri sil her şeyi istediğiniz zaman siler.

MigraTrack bir tıbbi cihaz değildir ve tıbbi tavsiye vermez. Uygulama, baş ağrınızın nedenini belirlemez. Tedavinizi değiştirmeden önce doktorunuzla konuşun.
```

### Keywords

94 bytes in UTF-8 (85 characters) of 100 bytes. The name and the subtitle are searchable already, so the list does not repeat "migren", "günlüğü" or "raporlar".

```text
baş ağrısı,başağrısı,atak,aura,tetikleyici,ilaç,doktor,takvim,saat,gerilim,regl,takip
```

### What's New

For the version that adds this localization:

```text
MigraTrack artık Türkçe: uygulama, PDF ve Excel raporları, Apple Watch ve Siri.
```

## Siri

Siri speaks this language ([iOS feature availability](https://www.apple.com/ios/feature-availability/), Siri section, read on October 18, 2026). The description quotes the Siri phrase "MigraTrack ile migren kaydet" from `iosApp/iosApp/AppShortcuts.xcstrings`. Check the phrase with Product › App Shortcuts Preview before the release.
