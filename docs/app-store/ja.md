# App Store metadata: Japanese

App Store Connect localization "Japanese". The English source and the field limits are in [APP_STORE.md](../APP_STORE.md). The terms follow [LOCALIZATION_GLOSSARY.md](../LOCALIZATION_GLOSSARY.md): "発作" for attack and episode, as the Japanese ICHD-3 writes it ("片頭痛発作"), and "誘因" for trigger. The counts were made with Python `len()` and `len(text.encode("utf-8"))` on December 25, 2026.

## App information

| Field | Value | Count | Limit |
|---|---|---|---|
| Name | MigraTrack: Migraine Diary | 26 characters | 30 characters |
| Subtitle | 片頭痛の記録と受診用レポート | 14 characters | 30 characters |
| Privacy Policy URL | https://felalag.github.io/MigraTrack/privacy/ (the English page, plan section 4.2) | | |

## Version information

### Promotional text

69 characters of 170.

```text
iPhoneやApple Watchで片頭痛を数秒で記録。アカウントなし。サーバーなし。分析なし。医師に渡せるPDF・Excelレポート。
```

### Description

952 characters of 4000.

```text
iPhoneやApple Watchで片頭痛を数秒で記録。
アカウントなし。サーバーなし。分析なし。データはあなたの手元に。

MigraTrackは、発作が始まったその瞬間のための片頭痛・頭痛日記です。痛みが強いときこそ、手順は少ないほうが楽です。まず発作を保存し、詳細はあとから追加できます。

すばやく記録
- iPhone：通常の痛みの強さとよく使う急性期治療薬が新しい記録に自動で入力されるので、ほとんどの場合タップ1回で済みます。
- Apple Watch：文字盤の「片頭痛を記録」のコンプリケーションをタップし、Digital Crownを回して強さを設定し、保存します。
- Siri：「MigraTrackで片頭痛を記録」と話しかけると、通常の強さで発作を記録します。
- ロック画面：発作の経過時間を確認し、その場で発作を終了できます。

充実した日記
- 開始時刻、1～10の痛みの強さ、痛みの部位、前兆、症状、誘因、薬。
- カレンダーから過去の日の発作を追加したり、あとで編集したりできます。
- 許可すると、MigraTrackはヘルスケアから睡眠を読み取り、昨夜の睡眠を概要に表示します。MigraTrackはヘルスケアに何も書き込みません。

あなたのパターン
- 概要には過去30日間と前回の発作が表示されます。
- 分析では、週、月、6か月、年ごとの発作を月間カレンダーとともに表示します。

医師のためのレポート
- 選択した期間のPDFレポートまたはExcelファイルを書き出せます。
- 内容を選べます：薬、前兆と予兆症状、誘因、痛みの強さのグラフ。
- レポートをいつ、誰と共有するかはあなたが決めます。

プライバシーを最優先に
- アカウントなし、サーバーなし、分析なし、広告なし。
- データはあなたのiPhoneとApple Watchの中に保存されます。iPhoneをバックアップすると、日記もそのバックアップに含まれます。
- 「設定」›「すべてのデータを削除」で、いつでもすべてを削除できます。

MigraTrackは医療機器ではなく、医学的な助言も行いません。頭痛の原因を特定するものでもありません。治療を変更する前に医師にご相談ください。
```

### Keywords

83 bytes in UTF-8 (35 characters) of 100 bytes. A Chinese, Japanese or Korean character takes 3 bytes in UTF-8, so the list is short. The name and the subtitle are searchable already, so the list does not repeat the words of the subtitle.

```text
頭痛,前兆,誘因,発作,薬,医師,日記,緊張型,生理,月経,痛み,服薬
```

### What's New

For the version that adds this localization:

```text
MigraTrackが日本語に対応しました：App、PDFとExcelのレポート、Apple Watch、Siri。
```

## Siri

Siri speaks this language ([iOS feature availability](https://www.apple.com/ios/feature-availability/), Siri section, read on October 18, 2026). The description quotes the Siri phrase "MigraTrackで片頭痛を記録" from `iosApp/iosApp/AppShortcuts.xcstrings`. Check the phrase with Product › App Shortcuts Preview before the release.
