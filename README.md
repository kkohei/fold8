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
| `dist/android/` | ライブ壁紙とカーステレオ・ウィジェットのアプリ（`ducktail73-live.apk`）と、その確認用画像 |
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

## 動くデスクトップ（ライブ壁紙とカーステレオ・ウィジェット）

`dist/android/ducktail73-live.apk` は、このテーマ用の小さな Android アプリです。入れると次の 2 つが使えます。

- **ライブ壁紙**: 音楽を再生している間、クルマが走り出します。回転計はシフトアップのたびに針が落ちては上がり、速度計が伸び、ホイールが回り、ボディの映り込みが流れていきます。曲を止めると減速して、アイドリングに戻ります。画面をつけるたびに、エンジン始動のときのように全部の針が一度振り切って戻ります。
- **カーステレオ・ウィジェット**: 70 年代のカーステレオ風のウィジェットです。照明付きのダイヤルに曲名とアーティスト名が出て、赤い指針が曲の進み具合に合わせて左から右へ動きます。つまみとピアノキーで操作できます。

| 5 連メーター（メイン画面） | ホイール | タコメーター（カバー画面） |
|---|---|---|
| ![instrumente](dist/android/preview/wallpaper-instrumente.gif) | ![fuchs](dist/android/preview/wallpaper-fuchs.gif) | ![drehzahl](dist/android/preview/wallpaper-drehzahl-cover.gif) |

![カーステレオ・ウィジェット（再生中）](dist/android/preview/widget-playing.png)

| 一時停止中 | 待機中（何も再生していない） | ダイヤルの照明をグリーンに |
|---|---|---|
| ![paused](dist/android/preview/widget-paused.png) | ![standby](dist/android/preview/widget-standby.png) | ![phosphor](dist/android/preview/widget-phosphor.png) |

横長の 1 段サイズにすると、つまみとダイヤルだけのコンパクトな表示になります。

![wide](dist/android/preview/widget-wide.png)

> 上の画像と GIF は、アプリと同じ描画コードを PC 上で動かして作ったものです。日本語の文字だけは、スマホでは本体のフォントで表示されます。

### 1. アプリを入れる

1. `dist/android/ducktail73-live.apk` をスマホにコピーします。
2. 「設定」→「セキュリティとプライバシー」→「オートブロッカー」がオンになっていると、Play ストア以外のアプリを入れられません。インストールの間だけオフにします。終わったらオンに戻してかまいません。
3. 「マイファイル」で APK をタップします。「この提供元のアプリを許可」を求められたら、マイファイルに許可します。
4. Google Play プロテクトの確認が出たら、内容を確かめてからインストールします。

PC に USB でつなげる場合は、`adb install` でも入れられます。

```bash
adb install -r dist/android/ducktail73-live.apk
```

> Google は、開発者の本人確認が済んでいないアプリのインストールを国ごとに段階的に制限しています。日本で始まった後は、Android の「高度なフロー」（開発者向けオプションをオンにして 1 日待ち、指紋や PIN で確認する一度きりの手続き）を済ませるか、上の `adb install` で入れてください。

### 2. 通知へのアクセスを許可する

曲名の表示とウィジェットのボタン操作に使います。

1. アプリ一覧の「DUCKTAIL '73」を開き、「通知へのアクセス」の「許可する」をタップします。
2. 一覧の「DUCKTAIL '73（再生中の曲の表示）」をオンにします。
3. スイッチがグレーで押せないときは、Android の「制限付き設定」が働いています。アプリに戻って「アプリ情報を開く」をタップし、右上の **︙** →「制限付き設定を許可」を選んでから、もう一度 1 からやり直します。

通知の中身は読みません。使うのは、再生中の曲名・アーティスト・再生位置と、再生や曲送りの操作だけです。許可しなくても、音が鳴っている間はライブ壁紙が走ります。ただし、曲名は表示されません。

### 3. ライブ壁紙を設定する

1. アプリの「ライブ壁紙」の「壁紙に設定」をタップします。
2. プレビュー画面で「壁紙に設定」を選び、ホーム画面・ロック画面のどちらに使うかを選びます。
3. 絵柄はアプリで選べます。

   | シーン | 動き |
   |---|---|
   | タコメーター | 大きな回転計。シフトアップしながら針が上下します |
   | 5 連メーター | 燃料・油温/油圧・回転・速度・ストップウォッチ。ストップウォッチは曲の経過時間を指します。カバー画面ではタコメーターになります |
   | ホイール | 5 本スポークのホイールが回り、ボディに映り込みが流れます |
   | サイドストライプ | サイドのレタリング。走行中はボディに映り込みが流れます |

   - 「ボディカラー」（ホワイト／ブラック）と「アクセントカラー」（レッド／ブルー／グリーン）は、ホイールとサイドストライプに反映されます。
   - 「画面オンでメーターのテストスイープ」をオフにすると、画面をつけたときの針の振り切りがなくなります。
   - 「なめらか表示」をオフにすると 30fps になり、電池の減りが少なくなります。省電力モードの間は、オンでも 30fps になります。

メイン画面とカバー画面では、画面の形に合った絵柄が自動で選ばれます。カバー画面に別の壁紙が出ている場合は、本体を閉じた状態で 1 からやり直してください。

壁紙が動くのは、音楽の再生中と画面をつけた直後だけです。それ以外は止まっているので、電池はほとんど使いません。

### 4. ウィジェットを置く

アプリの「ホーム画面に追加」をタップします。または、ホーム画面の何もない所を長押しして、「ウィジェット」→「DUCKTAIL '73」から追加します。標準の大きさは 4×2 です。横長の 1 段にもできます。正方形や縦長にした場合は、本体の形を保ったまま上下に余白が入ります。

| 場所 | 操作 |
|---|---|
| 左のつまみ | 再生／一時停止 |
| 右のつまみ | 次の曲 |
| ダイヤル | いま再生している音楽アプリを開く |
| ピアノキー | 前の曲・再生／一時停止・次の曲・音量−・音量＋ |
| 左下のプレート（STEREO） | このアプリの設定画面 |
| 右下のプレート（QUELLE） | 音楽アプリを開く |

- 左のつまみの向きは音量を、右下のプレートは再生中のアプリ名を表します。STEREO ランプは再生中に点灯します。
- ダイヤルの照明は、アプリの「ダイヤルの照明」でアンバーとグリーンから選べます。

### このアプリについて

- インターネットへのアクセス権限を持っていません。データの収集や送信はしません。
- マイクは使いません。メーターの動きは、再生と停止に合わせたシミュレーションです。
- 自分のスマホで上書きインストールできるように、署名用の鍵（`android/keystore/ducktail73-debug.jks`、パスワード `android`）をリポジトリに入れてあります。個人用の鍵なので、ほかのアプリには使わないでください。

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

### ライブ壁紙のアプリを作り直す

Android Studio と Gradle は使いません。JDK と Android のビルドツール（`aapt2`・`d8` または `dx`・`zipalign`・`apksigner`）でビルドします。`ANDROID_HOME` があればその中のものを使います。ない場合は、Debian / Ubuntu のパッケージ（`aapt`、`dalvik-exchange`、`zipalign`、`apksigner`）を使い、コンパイル用の `android.jar` を 1 回だけダウンロードして `.cache/` に置きます。

```bash
npm run build:android-assets
```

```bash
npm run build:apk
```

```bash
npm run preview:android
```

- `build:android-assets` は、壁紙の各レイヤー、ウィジェットの部品、フォント、アイコンを `android/app/src/main/` に書き出します。フォントの変換には Python の `fonttools` と `brotli` を使います。
- `build:apk` は `dist/android/ducktail73-live.apk` を作ります。バージョンは `android/app/version.json` で変えます。上書きインストールするときは `code` を 1 つ増やしてください。
- `preview:android` は、ウィジェットの画像と壁紙の GIF を `dist/android/preview/` に作り直します。ウィジェット追加画面のプレビュー画像も更新します。JDK と `ffmpeg` が必要です。日本語の表示には IPA ゴシック（`fonts-ipafont-gothic`）を使います。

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
