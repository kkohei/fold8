# DUCKTAIL '73 — Galaxy Z Fold8 オリジナルテーマ

1973 年の RS 2.7 の世界観をテーマにした、Galaxy Z Fold8 / Fold8 Ultra 向けのオリジナル壁紙・アイコン・AOD のセットです。

- **白いボディとサイドストライプ**: グランプリホワイト風の塗装に「RS 2.7」のサイドデカール（赤・青・緑の 3 色）
- **5 本スポークのホイール**: スポークの間を塗り分けた 15 インチホイールと、側面に文字の入ったタイヤ
- **ダッシュボード**: 編み目模様の黒いダッシュに、5 連メーター（燃料・時計・油温/油圧・速度・回転計）
- **メーター風アイコン**: 黒いメーター盤と白いメーター盤の 2 種類

![overview](preview/overview.jpg)

| メイン画面 | カバー画面 |
|---|---|
| ![main](preview/fold8_main.jpg) | ![cover](preview/fold8_cover.jpg) |

> 動く壁紙と、音楽の再生中に点灯するカーステレオ風ウィジェットは [「動くデスクトップ」](#動くデスクトップライブ壁紙とカーステレオウィジェット) の章で説明します。

---

## 中身

| フォルダ | 内容 |
|---|---|
| `dist/fold8/main/` | Fold8 メイン画面用の壁紙（2448×1848） |
| `dist/fold8/cover/` | Fold8 カバー画面用の壁紙（1248×1972） |
| `dist/fold8-ultra/main/`, `cover/` | Fold8 Ultra 用の壁紙（2256×2504 / 1080×2520） |
| `dist/icons/cockpit/` | 黒いメーター盤のアイコン 73 種＋文字 A–Z・0–9（512×512、背景透過） |
| `dist/icons/weiss/` | 白いメーター盤のアイコン（同じ構成） |
| `dist/aod/` | Always On Display 用の画像（PNG）とアニメーション（GIF） |
| `preview/` | 仕上がりの確認用画像 |

### 壁紙

| ファイル名 | 絵柄 | おすすめの場所 |
|---|---|---|
| `home_seitenstreifen_<ボディ>-<色>.jpg` | ボディ側面と「RS 2.7」のデカール | ホーム画面 |
| `home_fuchs_<ボディ>-<色>.jpg` | ホイールとフェンダー | ホーム画面 |
| `lock_instrumente.jpg` | 5 連メーター（メイン画面のみ） | ロック画面 |
| `lock_drehzahl.jpg` | 大きな回転計 | ロック画面 |

- ボディ: `weiss`（白）/ `schwarz`（黒）
- 色: `rot`（赤）/ `blau`（青）/ `gruen`（緑）
- 時計や通知と重ならないように、絵柄の中心はメイン画面の中央寄り、カバー画面の下寄りに置いています。メイン画面を縦向きにしても絵柄が切れません。

### カラーパレット

| 名前 | HEX | 使いどころ |
|---|---|---|
| Weiss | `#F1EFE8` | ボディの白 |
| Schwarz | `#121314` | ダッシュボードの黒 |
| Rot | `#C8202B`（暗い背景では `#DC3139`） | デカール・アクセント |
| Blau | `#1F4E9E`（暗い背景では `#3A6CCB`） | デカール・アクセント |
| Grün | `#1E7A45`（暗い背景では `#2E9C5B`） | デカール・アクセント |
| Phosphor | `#DCE8CD` | メーターの文字・ロック画面の時計 |
| Redline | `#E0362C` | レッドゾーン |
| Tech Gray | `#9C978C` | 補助テキスト |

---

## 適用手順

### 1. ファイルをスマホに入れる

GitHub の「Code → Download ZIP」でまとめてダウンロードし、必要なファイルをスマホの「ダウンロード」や「Pictures」フォルダにコピーします。スマホのブラウザで GitHub にログインし、各ファイルを個別に保存してもかまいません。

### 2. 壁紙

1. 「設定」→「壁紙とスタイル」→「壁紙を変更」→「ギャラリー」
2. 適用先（メイン画面 / カバー画面、ロック画面 / ホーム画面）を選んで画像を指定します。
   - メイン画面には `dist/fold8/main/`、カバー画面には `dist/fold8/cover/` の画像を使います。
   - おすすめの組み合わせ: ロック画面は `lock_drehzahl.jpg`（メインは `lock_instrumente.jpg`）、ホーム画面は `home_seitenstreifen_schwarz-rot.jpg` か `home_fuchs_weiss-rot.jpg`
3. 位置調整の画面が出たら、拡大せずにそのまま適用します（画面サイズぴったりで作ってあります）。

### 3. アイコン（Good Lock → Theme Park）

1. Galaxy Store から「Good Lock」を入れ、その中のモジュール「Theme Park」を追加します。
2. Theme Park →「アイコン」→「新規作成」
3. アプリを 1 つずつ選び、「ギャラリー」から `dist/icons/cockpit/`（または `weiss/`）の画像を指定します。どのファイルをどのアプリに当てるかは、下の [アイコン対応表](#アイコン対応表) を参考にしてください。
4. アイコンの形は「円形（Circle）」にします。画像自体が丸く切り抜いてあるので、形のマスクをかけないか、円形にするときれいに収まります。
5. 保存して適用します。対応表にないアプリは `letters/` の頭文字アイコン（例: `letters/N.png`）か `_blank.png` を使ってください。

### 4. テーマカラー（Theme Park → テーマ）

Theme Park の「テーマ」→「新規作成」で、クイックパネル・キーボード・音量パネルなどの色を指定できます。壁紙から色を拾う方法と、HEX で指定する方法があります。

| 部分 | おすすめの色 |
|---|---|
| 背景 | Schwarz `#121314`（明るくしたいときは Weiss `#F1EFE8`） |
| アクセント（スイッチのオン、スライダー） | 壁紙に合わせて Rot `#C8202B` / Blau `#1F4E9E` / Grün `#1E7A45` |
| 文字 | Phosphor `#DCE8CD`（暗い背景のとき） |

### 5. Always On Display

1. 「設定」→「ロック画面と AOD」→「Always On Display」→ 時計のスタイル →「画像」
2. `dist/aod/aod_drehzahl.png`（静止画）か `aod_drehzahl_blip.gif`（空ぶかしで針が跳ね上がるアニメーション）を選びます。背景は純粋な黒なので、有機 EL でも電池をあまり使いません。

### 6. ロック画面の時計

ロック画面を長押しして編集画面を開き、時計の色を Phosphor `#DCE8CD` にすると、メーターの文字と色がそろいます。細めの数字フォントが似合います。

---

## アイコン対応表

文字アイコンは `letters/A.png` 〜 `letters/Z.png`、`letters/0.png` 〜 `letters/9.png`、空白の盤面は `letters/_blank.png` です。

| ファイル | 想定アプリ | ファイル | 想定アプリ |
|---|---|---|---|
| `phone.png` | 電話 | `translate.png` | 翻訳 |
| `messages.png` | メッセージ | `search.png` | Google 検索 |
| `contacts.png` | 連絡先 | `ai.png` | Gemini / AI |
| `camera.png` | カメラ | `bot.png` | Claude / チャット AI |
| `gallery.png` | ギャラリー | `chat.png` | LINE などのチャット |
| `internet.png` | Samsung Internet | `social.png` | Threads / SNS |
| `browser.png` | Chrome / ブラウザ | `bird.png` | X (旧 Twitter) |
| `settings.png` | 設定 | `aperture.png` | Instagram / 写真 SNS |
| `clock.png` | 時計 | `team.png` | Slack / Discord |
| `calendar.png` | カレンダー | `videocall.png` | Zoom / ビデオ通話 |
| `calculator.png` | 電卓 | `music.png` | 音楽 (Spotify など) |
| `files.png` | マイファイル | `podcast.png` | ポッドキャスト |
| `store.png` | Galaxy Store | `radio.png` | radiko / ラジオ |
| `play.png` | Play ストア | `tv.png` | TVer / テレビ |
| `mail.png` | Gmail / メール | `movie.png` | Netflix / Prime Video |
| `maps.png` | マップ | `books.png` | Kindle / 電子書籍 |
| `video.png` | YouTube | `news.png` | ニュース |
| `photos.png` | フォト | `games.png` | ゲーム |
| `drive.png` | ドライブ | `trophy.png` | スポーツ |
| `cloud.png` | OneDrive / クラウド | `wallet.png` | Samsung Wallet |
| `notes.png` | Samsung Notes | `pay.png` | PayPay / 決済 |
| `keep.png` | Keep メモ | `card.png` | 銀行 / カード |
| `weather.png` | 天気 | `shopping.png` | Amazon / 楽天 |
| `health.png` | Samsung Health | `parcel.png` | 配送 / フリマ |
| `wearable.png` | Galaxy Wearable | `ticket.png` | チケット |
| `buds.png` | イヤホン / Buds | `car.png` | Android Auto / 車 |
| `devicecare.png` | デバイスケア | `steering.png` | カーナビ / 運転記録 |
| `battery.png` | バッテリー | `fuel.png` | ガソリン / EV 充電 |
| `security.png` | セキュリティ | `train.png` | 乗換案内 / Suica |
| `password.png` | パスワード管理 | `route.png` | ナビ / ルート |
| `theme.png` | テーマ / Good Lock | `taxi.png` | GO / タクシー |
| `draw.png` | PENUP / お絵描き | `travel.png` | 旅行 / 航空 |
| `recorder.png` | ボイスレコーダー | `food.png` | 食べログ / Uber Eats |
| `smarthome.png` | SmartThings | `coffee.png` | カフェ |
| `download.png` | ダウンロード | `fitness.png` | フィットネス |
| `flashlight.png` | ライト | `timer.png` | ストップウォッチ |
| `qr.png` | QR コード |  |  |

---

## Fold8 Ultra を使う場合

`dist/fold8-ultra/` の画像を使います。メイン画面がほぼ正方形（2256×2504）、カバー画面が細長い（1080×2520）ため、絵柄の配置を Ultra 用に組み直してあります。アイコンと AOD は共通です。

---

## 自分で作り直す

デカールの文字や色を変えて、作り直すことができます。

```bash
npm install
```

```bash
npm run build
```

- 描画には Playwright の Chromium を使います。手元の PC で動かすときは、先に `npm i -D playwright` と `npx playwright install chromium` を実行してください。
- デカールの文字（`decal`）、仕様の文字（`tech`）、各色、画面サイズは `config/theme.json` で変えられます。
- 一部だけ作り直すときは `npm run build:wallpapers`、`npm run build:icons`、`npm run build:aod`、`npm run build:preview` を使います。
- 出力先は `dist/` と `preview/` です。`dist/manifest.json` に全ファイルの一覧が入ります。

---

## 商標などについて

- 絵はすべてこのリポジトリのスクリプトで描いたオリジナルです。実在のメーカーのロゴ・エンブレム・車名ロゴは使っていません。
- 個人で楽しむためのテーマです。配布や販売はしないでください。
- 使っているフォントとアイコン素材のライセンスは [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) にあります。

## 出典

画面サイズと設定手順は、次のページを参考にしました。

- Samsung「Galaxy Z Fold8 Ultra release date & specs」 https://www.samsung.com/my/mobile/mobile-phone-buying-guide/galaxy-z-fold8-ultra-release-date-specs/
- Samsung「Galaxy Z Fold8 compare」 https://www.samsung.com/za/smartphones/galaxy-z-fold8/compare/
- SoftBank「Galaxy Z Fold8」 https://www.softbank.jp/en/mobile/products/samsung-galaxy/samsung-galaxy-z-fold8/
- Vodafone UK「Galaxy Z Fold8 Ultra specifications」 https://deviceguides.vodafone.co.uk/samsung/galaxy-z-fold8-ultra-android-17/specifications
- Impress Watch https://www.watch.impress.co.jp/docs/news/2125732.html
- SamMobile「Good Lock Theme Park update」 https://www.sammobile.com/news/update-good-lock-theme-park-six-new-features/
- Android Authority「Good Lock Theme Park update」 https://www.androidauthority.com/samsung-good-lock-theme-park-update-3626643
- SammyGuru「How to enable custom icon packs (Theme Park)」 https://sammyguru.com/how-to-enable-custom-icon-packs-on-galaxy-devices-theme-park/
- Samsung Community「Theme Park App Update」 https://r2.community.samsung.com/t5/Galaxy-S/Theme-Park-App-Update-Enhanced-Customization-for-Samsung-Users/td-p/20128819
