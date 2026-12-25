# App Store metadata: Malay

App Store Connect localization "Malay". The English source and the field limits are in [APP_STORE.md](../APP_STORE.md). The terms follow [LOCALIZATION_GLOSSARY.md](../LOCALIZATION_GLOSSARY.md): "serangan" for attack and episode, as Malaysian patient texts and the Cochrane summaries in Malay say it. The counts were made with Python `len()` and `len(text.encode("utf-8"))` on December 25, 2026.

## App information

| Field | Value | Count | Limit |
|---|---|---|---|
| Name | MigraTrack: Migraine Diary | 26 characters | 30 characters |
| Subtitle | Diari migrain dan laporan | 25 characters | 30 characters |
| Privacy Policy URL | https://felalag.github.io/MigraTrack/privacy/ (the English page, plan section 4.2) | | |

## Version information

### Promotional text

149 characters of 170.

```text
Catat migrain dalam beberapa saat pada iPhone atau Apple Watch. Tiada akaun. Tiada pelayan. Tiada analitik. Laporan PDF atau Excel untuk doktor anda.
```

### Description

2118 characters of 4000.

```text
Catat migrain dalam beberapa saat pada iPhone atau Apple Watch.
Tiada akaun. Tiada pelayan. Tiada analitik. Data anda kekal bersama anda.

MigraTrack ialah diari migrain dan sakit kepala yang dibuat untuk saat serangan bermula. Apabila sakit teruk, anda memerlukan langkah yang lebih sedikit. Simpan serangan sekarang dan tambah butirannya kemudian.

CATATAN PANTAS
- iPhone: keamatan biasa dan ubat semasa serangan yang biasa anda ambil diisi terlebih dahulu dalam setiap serangan baharu, jadi selalunya cukup satu ketikan.
- Apple Watch: ketik komplikasi "Serangan baru" pada muka jam, putar Digital Crown untuk menetapkan keamatan, kemudian simpan.
- Siri: sebut "Catat migrain dalam MigraTrack" untuk mencatat serangan dengan keamatan biasa anda.
- Skrin Kunci: lihat berapa lama serangan berlangsung dan tamatkannya terus dari situ.

DIARI YANG LENGKAP
- Masa mula, keamatan sakit 1 hingga 10, lokasi sakit, aura, simptom, pencetus dan ubat.
- Tambah serangan untuk hari yang telah berlalu daripada kalendar, atau edit serangan kemudian.
- Dengan kebenaran anda, MigraTrack membaca tidur anda daripada app Kesihatan dan menunjukkan tidur malam tadi dalam Ringkasan. MigraTrack tidak menulis apa-apa ke dalam app Kesihatan.

CORAK ANDA
- Ringkasan menunjukkan 30 hari lepas dan serangan terakhir anda.
- Analisis menunjukkan serangan mengikut minggu, bulan, enam bulan dan tahun, bersama kalendar bulanan.

LAPORAN UNTUK DOKTOR ANDA
- Eksport laporan PDF atau fail Excel untuk tempoh yang anda pilih.
- Pilih kandungan laporan: ubat, aura dan simptom amaran, pencetus, carta keamatan sakit.
- Anda yang menentukan bila dan dengan siapa laporan dikongsi.

PRIVASI SEJAK AWAL
- Tiada akaun, tiada pelayan, tiada analitik, tiada iklan.
- Data anda kekal dalam iPhone dan Apple Watch anda. Jika anda menyandarkan iPhone, diari anda termasuk dalam sandaran itu.
- Seting › Padam semua data memadam segala-galanya pada bila-bila masa.

MigraTrack bukan peranti perubatan dan tidak memberikan nasihat perubatan. App ini tidak mengenal pasti punca sakit kepala anda. Berbincang dengan doktor anda sebelum mengubah rawatan.
```

### Keywords

95 bytes in UTF-8 (95 characters) of 100 bytes. The name and the subtitle are searchable already, so the list does not repeat "migrain", "diari" or "laporan".

```text
sakit kepala,sakit kepala sebelah,serangan,aura,pencetus,ubat,doktor,kalendar,jam,haid,penjejak
```

### What's New

For the version that adds this localization:

```text
MigraTrack kini dalam bahasa Melayu: app, laporan PDF dan Excel, Apple Watch dan Siri.
```

## Siri

Siri speaks this language ([iOS feature availability](https://www.apple.com/ios/feature-availability/), Siri section, read on October 18, 2026). The description quotes the Siri phrase "Catat migrain dalam MigraTrack" from `iosApp/iosApp/AppShortcuts.xcstrings`. Check the phrase with Product › App Shortcuts Preview before the release.
