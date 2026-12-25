# App Store metadata: Chinese (Simplified)

App Store Connect localization "Chinese (Simplified)". The English source and the field limits are in [APP_STORE.md](../APP_STORE.md). The terms follow [LOCALIZATION_GLOSSARY.md](../LOCALIZATION_GLOSSARY.md): "发作" for attack and episode, as the Chinese ICHD-3 writes it ("偏头痛发作"); "诱因" for trigger, as the Chinese migraine guideline of 2022 writes it. The counts were made with Python `len()` and `len(text.encode("utf-8"))` on December 25, 2026.

## App information

| Field | Value | Count | Limit |
|---|---|---|---|
| Name | MigraTrack: Migraine Diary | 26 characters | 30 characters |
| Subtitle | 偏头痛日记与就医报告 | 10 characters | 30 characters |
| Privacy Policy URL | https://felalag.github.io/MigraTrack/privacy/ (the English page, plan section 4.2) | | |

## Version information

### Promotional text

72 characters of 170.

```text
用 iPhone 或 Apple Watch，几秒钟记录一次偏头痛。没有账户。没有服务器。没有分析。为医生准备的 PDF 或 Excel 报告。
```

### Description

766 characters of 4000.

```text
用 iPhone 或 Apple Watch，几秒钟记录一次偏头痛。
没有账户。没有服务器。没有分析。您的数据由您掌握。

MigraTrack 是一本偏头痛和头痛日记，专为发作开始的那一刻而设计。疼痛剧烈时，步骤越少越好。先保存这次发作，稍后再补充细节。

快速记录
- iPhone：您的通常强度和常用的急性期药物会预先填入每次新的记录，大多数时候只需轻点一下。
- Apple Watch：轻点表盘上的“记录偏头痛”复杂功能，转动数码表冠设置强度，然后保存。
- Siri：说“在 MigraTrack 中记录偏头痛”，即可用您的通常强度记录一次发作。
- 锁定屏幕：查看发作持续了多久，并可直接在那里结束发作。

完整的日记
- 开始时间、1 到 10 的强度、疼痛部位、先兆、症状、诱因和药物。
- 可以在日历中补记之前某一天的发作，也可以稍后编辑。
- 经您许可，MigraTrack 会从“健康”读取睡眠数据，并在概览中显示昨晚的睡眠。MigraTrack 不会向“健康”写入任何数据。

您的规律
- 概览显示最近 30 天和上次发作。
- 分析按周、月、6 个月和年显示发作，并附有月历。

给医生的报告
- 按您选择的时间范围导出 PDF 报告或 Excel 文件。
- 选择报告内容：药物、先兆和预警症状、诱因、疼痛强度图表。
- 何时分享报告、与谁分享，由您决定。

隐私优先
- 没有账户，没有服务器，没有分析，没有广告。
- 您的数据保存在您的 iPhone 和 Apple Watch 上。如果您备份 iPhone，日记也会包含在备份中。
- 在“设置”›“删除所有数据”中可随时删除全部数据。

MigraTrack 不是医疗器械，也不提供医疗建议。它也不能确定您头痛的原因。更改治疗前，请咨询医生。
```

### Keywords

79 bytes in UTF-8 (33 characters) of 100 bytes. A Chinese, Japanese or Korean character takes 3 bytes in UTF-8, so the list is short. The name and the subtitle are searchable already, so the list does not repeat the words of the subtitle.

```text
头痛,先兆,诱因,发作,药物,医生,日志,紧张型,月经,疼痛,追踪
```

### What's New

For the version that adds this localization:

```text
MigraTrack 现已支持简体中文：App、PDF 和 Excel 报告、Apple Watch 和 Siri。
```

## Siri

Siri speaks this language ([iOS feature availability](https://www.apple.com/ios/feature-availability/), Siri section, read on October 18, 2026). The description quotes the Siri phrase "在 MigraTrack 中记录偏头痛" from `iosApp/iosApp/AppShortcuts.xcstrings`. Check the phrase with Product › App Shortcuts Preview before the release.

## China mainland

The App Store in China mainland needs an ICP filing number for some apps ([App information](https://developer.apple.com/help/app-store-connect/reference/app-information/)). Without a valid number, App Store Connect shows "ICP Filing Number Missing" and the app is not available there. MigraTrack has no server and sends no data, but Apple does not say which apps are exempt. The project owner decided on October 20, 2026: the Simplified Chinese localization ships, and the China mainland availability is decided at the submission. If a filing number comes later, the name and the metadata of this localization must match the filing.
