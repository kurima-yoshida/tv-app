# tv-app

EPGStation を利用した Android / Fire TV 向けの放送中番組視聴アプリです。

## 機能

- チャンネル一覧画面
  - EPGStation の「放映中」と同じく、チャンネルと現在放送中の番組名を一覧表示
  - タップまたはリモコンの決定キーで視聴画面へ遷移
- 視聴画面
  - ExoPlayer を使ったフルスクリーン再生（アスペクト比維持、余白は黒）
  - 左右/上下カーソルキーで前後のチャンネル切り替え
  - Esc / Home / Win+Enter / アプリケーションキーでチャンネル一覧に戻る

## 対象

- Fire OS 8.3.3.8（Android 11 ベース）向けに `minSdk 25` / `targetSdk 34` / `compileSdk 34` でビルド

## サーバー設定

`app/src/main/res/values/strings.xml` の `epgstation_base_url` を実際の EPGStation URL に変更してください。

```xml
<string name="epgstation_base_url">http://192.168.10.120:8888</string>
```

## ビルド環境

- Gradle 8.7
- Android Gradle Plugin 8.5.0
- **JDK 21 が必要です**

ご利用の Android Studio にバンドルされている JDK が Java 25 の場合、ビルド時に `Unsupported class file major version 69` エラーが発生します。その場合は Android Studio の設定で Gradle JDK を JDK 21 に変更するか、環境変数 `JAVA_HOME` を JDK 21 に設定してビルドしてください。

### コマンドラインからのビルド例

```bash
export JAVA_HOME=/path/to/jdk21
./gradlew assembleDebug
```

APK は `app/build/outputs/apk/debug/app-debug.apk` に出力されます。

## 注意

- 視聴には EPGStation のライブストリーミング設定（`config.yml` の `streamConfig.live.m2ts`）が必要です。
- 使用しているストリーム URL は `/api/streams/live/{channelId}/m2ts?mode=0` です。`mode=0` が存在しない場合は `PlayerActivity` 内の URL 生成を変更してください。


## プロンプト

同一ネットワーク内にEPGStationが動作するサーバーがありhttp://192.168.10.120:8888
のURLからアクセスできます。

このネットワークに接続したAndroid端末上で動作する、EPGStationのサーバーを利用したTV番組視聴アプリを作りたいと考えています。

- アプリ名はtv-appとして、このディレクトリーに作成してください。
- Fire OS 8.3.3.8 で動作するようにしてください。
- Android Studio は `/usr/local/android-studio/bin/studio` にインストールされています。

機能的には放送中の番組の視聴に絞ってEPGStationの一部を切り出したようなものです。
画面としては「チャンネル一覧画面」「視聴画面」のみです。


### チャンネル一覧画面

- アプリを起動するとこの画面が表示されます
- EPGStationの「放映中」画面と同じ、チャンネルの一覧画面です。
- チャンネルをタップしたり、キーボードのカーソルキーで選択してEnterキーで、そのチャンネルでの視聴画面に遷移します。

### 視聴画面

- 画面いっぱいに番組を映します。ただしアスペクト比は保つようにして余白の背景は黒にします。
- Escキー、ホーム専用キー(リモコンでの操作も考えて)、Win + Enter、アプリケーションキーを押すとチャンネル一覧画面に戻ります。
- カーソルキーの→や↓で次のチャンネル、←や↑で前のチャンネルを表示します。
