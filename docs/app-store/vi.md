# App Store metadata: Vietnamese

App Store Connect localization "Vietnamese". The English source and the field limits are in [APP_STORE.md](../APP_STORE.md). The terms follow [LOCALIZATION_GLOSSARY.md](../LOCALIZATION_GLOSSARY.md): "cơn" and "cơn migraine" for attack and episode, as in the Vietnamese ICHD-3. The counts were made with Python `len()` and `len(text.encode("utf-8"))` on December 25, 2026.

## App information

| Field | Value | Count | Limit |
|---|---|---|---|
| Name | MigraTrack: Migraine Diary | 26 characters | 30 characters |
| Subtitle | Nhật ký migraine và báo cáo | 27 characters | 30 characters |
| Privacy Policy URL | https://felalag.github.io/MigraTrack/privacy/ (the English page, plan section 4.2) | | |

## Version information

### Promotional text

157 characters of 170.

```text
Ghi lại cơn migraine trong vài giây trên iPhone hoặc Apple Watch. Không tài khoản. Không máy chủ. Không công cụ phân tích. Báo cáo PDF hoặc Excel cho bác sĩ.
```

### Description

1939 characters of 4000.

```text
Ghi lại cơn migraine trong vài giây trên iPhone hoặc Apple Watch.
Không tài khoản. Không máy chủ. Không công cụ phân tích. Dữ liệu của bạn luôn ở bên bạn.

MigraTrack là nhật ký migraine và đau đầu, được làm cho lúc cơn đau bắt đầu. Khi đau nặng, bạn cần ít bước hơn. Hãy lưu cơn ngay bây giờ và thêm chi tiết sau.

GHI NHANH
- iPhone: cường độ thường gặp và thuốc cắt cơn quen dùng được điền sẵn vào mỗi cơn mới, nên thường chỉ cần một lần chạm.
- Apple Watch: chạm vào tiện ích "Ghi cơn mới" trên mặt đồng hồ, xoay Digital Crown để đặt cường độ rồi lưu.
- Siri: nói "Ghi migraine trong MigraTrack" để ghi lại một cơn với cường độ thường gặp của bạn.
- Màn hình khóa: xem cơn đã kéo dài bao lâu và kết thúc cơn ngay tại đó.

NHẬT KÝ ĐẦY ĐỦ
- Thời điểm bắt đầu, cường độ đau từ 1 đến 10, vị trí đau, thoáng báo (aura), triệu chứng, yếu tố kích thích và thuốc.
- Thêm cơn cho một ngày đã qua từ lịch hoặc sửa cơn sau.
- Khi bạn cho phép, MigraTrack đọc giấc ngủ từ ứng dụng Sức khỏe và hiển thị giấc ngủ đêm qua trong Tổng quan. MigraTrack không ghi gì vào ứng dụng Sức khỏe.

QUY LUẬT CỦA BẠN
- Tổng quan hiển thị 30 ngày qua và cơn gần nhất.
- Phân tích hiển thị các cơn theo tuần, tháng, sáu tháng và năm, cùng lịch tháng.

BÁO CÁO CHO BÁC SĨ
- Xuất báo cáo PDF hoặc tệp Excel cho khoảng thời gian bạn chọn.
- Chọn nội dung báo cáo: thuốc, thoáng báo và triệu chứng báo trước, yếu tố kích thích, biểu đồ cường độ đau.
- Bạn quyết định khi nào chia sẻ báo cáo và chia sẻ với ai.

QUYỀN RIÊNG TƯ LÀ MẶC ĐỊNH
- Không tài khoản, không máy chủ, không công cụ phân tích, không quảng cáo.
- Dữ liệu của bạn ở trên iPhone và Apple Watch của bạn. Nếu bạn sao lưu iPhone, nhật ký sẽ nằm trong bản sao lưu đó.
- Cài đặt › Xóa toàn bộ dữ liệu xóa mọi thứ bất cứ lúc nào.

MigraTrack không phải là thiết bị y tế và không đưa ra lời khuyên y tế. Ứng dụng không xác định nguyên nhân gây đau đầu của bạn. Hãy hỏi bác sĩ trước khi thay đổi việc điều trị.
```

### Keywords

99 bytes in UTF-8 (75 characters) of 100 bytes. The name and the subtitle are searchable already, so the list does not repeat "migraine", "nhật ký" or "báo cáo". "đau nửa đầu" is the common word for migraine.

```text
đau đầu,đau nửa đầu,nhức đầu,cơn đau,aura,thuốc,bác sĩ,theo dõi,kinh nguyệt
```

### What's New

For the version that adds this localization:

```text
MigraTrack giờ đã có tiếng Việt: ứng dụng, báo cáo PDF và Excel, Apple Watch và Siri.
```

## Siri

Siri speaks this language ([iOS feature availability](https://www.apple.com/ios/feature-availability/), Siri section, read on October 18, 2026). The description quotes the Siri phrase "Ghi migraine trong MigraTrack" from `iosApp/iosApp/AppShortcuts.xcstrings`. Check the phrase with Product › App Shortcuts Preview before the release.
