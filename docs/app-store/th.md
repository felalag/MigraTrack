# App Store metadata: Thai

App Store Connect localization "Thai". The English source and the field limits are in [APP_STORE.md](../APP_STORE.md). The terms follow [LOCALIZATION_GLOSSARY.md](../LOCALIZATION_GLOSSARY.md): "อาการปวด" for attack and episode, counted with "ครั้ง", as the Thai migraine guideline of 2022 writes it. The counts were made with Python `len()` and `len(text.encode("utf-8"))` on December 25, 2026.

## App information

| Field | Value | Count | Limit |
|---|---|---|---|
| Name | MigraTrack: Migraine Diary | 26 characters | 30 characters |
| Subtitle | บันทึกไมเกรนและรายงาน | 21 characters | 30 characters |
| Privacy Policy URL | https://felalag.github.io/MigraTrack/privacy/ (the English page, plan section 4.2) | | |

## Version information

### Promotional text

136 characters of 170.

```text
บันทึกไมเกรนได้ในไม่กี่วินาทีบน iPhone หรือ Apple Watch ไม่มีบัญชี ไม่มีเซิร์ฟเวอร์ ไม่มีระบบวิเคราะห์ รายงาน PDF หรือ Excel สำหรับแพทย์
```

### Description

1756 characters of 4000.

```text
บันทึกไมเกรนได้ในไม่กี่วินาทีบน iPhone หรือ Apple Watch
ไม่มีบัญชี ไม่มีเซิร์ฟเวอร์ ไม่มีระบบวิเคราะห์ ข้อมูลของคุณอยู่กับคุณ

MigraTrack เป็นสมุดบันทึกไมเกรนและอาการปวดศีรษะที่ออกแบบมาสำหรับช่วงที่อาการปวดเริ่มขึ้น เมื่อปวดมาก ขั้นตอนควรน้อยลง บันทึกอาการปวดตอนนี้ แล้วเพิ่มรายละเอียดภายหลัง

บันทึกได้รวดเร็ว
- iPhone: ความรุนแรงโดยทั่วไปและยาบรรเทาอาการปวดที่ใช้ประจำจะใส่ไว้ล่วงหน้าในทุกครั้งที่บันทึกใหม่ ส่วนใหญ่จึงแตะเพียงครั้งเดียว
- Apple Watch: แตะคอมพลิเคชัน "บันทึกอาการ" บนหน้าปัด หมุน Digital Crown เพื่อตั้งความรุนแรง แล้วบันทึก
- Siri: พูดว่า "บันทึกไมเกรนใน MigraTrack" เพื่อบันทึกอาการปวดด้วยความรุนแรงโดยทั่วไปของคุณ
- หน้าจอล็อก: ดูว่าอาการปวดเป็นมานานเท่าใด และสิ้นสุดอาการปวดได้จากตรงนั้น

สมุดบันทึกที่ครบถ้วน
- เวลาเริ่มปวด ความรุนแรง 1 ถึง 10 ตำแหน่งที่ปวด ออร่า อาการ สิ่งกระตุ้น และยา
- เพิ่มอาการปวดของวันที่ผ่านมาจากปฏิทิน หรือแก้ไขภายหลัง
- เมื่อคุณอนุญาต MigraTrack จะอ่านข้อมูลการนอนจากแอปสุขภาพ และแสดงการนอนเมื่อคืนในหน้าสรุป MigraTrack ไม่เขียนข้อมูลใดๆ ลงในแอปสุขภาพ

รูปแบบของคุณ
- หน้าสรุปแสดง 30 วันที่ผ่านมาและอาการปวดครั้งล่าสุด
- หน้าวิเคราะห์แสดงอาการปวดรายสัปดาห์ รายเดือน หกเดือน และรายปี พร้อมปฏิทินรายเดือน

รายงานสำหรับแพทย์
- ส่งออกรายงาน PDF หรือไฟล์ Excel ตามช่วงเวลาที่คุณเลือก
- เลือกเนื้อหาในรายงาน: ยา ออร่าและอาการเตือน สิ่งกระตุ้น กราฟความรุนแรงของอาการปวด
- คุณเป็นผู้ตัดสินใจว่าจะแชร์รายงานเมื่อใดและกับใคร

ความเป็นส่วนตัวตั้งแต่แรก
- ไม่มีบัญชี ไม่มีเซิร์ฟเวอร์ ไม่มีระบบวิเคราะห์ ไม่มีโฆษณา
- ข้อมูลของคุณอยู่ใน iPhone และ Apple Watch ของคุณ หากคุณสำรองข้อมูล iPhone สมุดบันทึกของคุณจะรวมอยู่ในข้อมูลสำรองนั้น
- การตั้งค่า › ลบข้อมูลทั้งหมด ลบทุกอย่างได้ทุกเมื่อ

MigraTrack ไม่ใช่เครื่องมือแพทย์และไม่ให้คำแนะนำทางการแพทย์ แอปไม่ได้ระบุสาเหตุของอาการปวดศีรษะ โปรดปรึกษาแพทย์ก่อนเปลี่ยนการรักษา
```

### Keywords

90 bytes in UTF-8 (38 characters) of 100 bytes. A Thai character takes 3 bytes in UTF-8, so the list is short. The name and the subtitle are searchable already, so the list does not repeat "ไมเกรน", "บันทึก" or "รายงาน".

```text
ปวดหัว,ปวดศีรษะ,ออร่า,ยา,แพทย์,tracker
```

### What's New

For the version that adds this localization:

```text
MigraTrack มีภาษาไทยแล้ว ทั้งแอป รายงาน PDF และ Excel, Apple Watch และ Siri
```

## Siri

Siri speaks this language ([iOS feature availability](https://www.apple.com/ios/feature-availability/), Siri section, read on October 18, 2026). The description quotes the Siri phrase "บันทึกไมเกรนใน MigraTrack" from `iosApp/iosApp/AppShortcuts.xcstrings`. Check the phrase with Product › App Shortcuts Preview before the release.
