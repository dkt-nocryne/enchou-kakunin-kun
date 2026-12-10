# 延長確認くん

延長料金を確認するための Android アプリです。

- 現在のお会計と、30分・60分延長したときのお会計を表示します
- 延長カードをタップすると赤く光り、現在のお会計をタップするとスポットライトで強調されます
- 起動時にこのリポジトリの最新リリースを確認し、新しい版があればアプリ内から更新できます

## インストール

1. 端末のブラウザで [最新リリース](https://github.com/dkt-nocryne/enchou-kakunin-kun/releases/latest) を開き、APK をダウンロードします
2. 「提供元不明のアプリ」の許可を求められたら、ブラウザに許可を出してインストールします
3. 以降はアプリ内の「アップデート」から更新できます

更新時に Google Play プロテクトの確認画面が出ることがあります。

## ビルド

Android Studio（JDK 17）で開くか、次のコマンドでデバッグ版をビルドします。

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

## リリース手順

注釈付きタグを push すると、GitHub Actions が署名済み APK をビルドしてこのリポジトリの Releases に公開します。
タグのメッセージがリリースノートになり、アプリの更新ダイアログに表示されます。

```bash
git tag -a v1.0.1 -m "変更内容"
git push origin v1.0.1
```

- タグは `v<major>.<minor>.<patch>`（各 0〜99）形式で、前回より大きい番号にします
- versionCode はタグから自動で決まります（`v1.0.0` → 110000）

### 署名鍵の設定（初回のみ）

Settings → Secrets and variables → Actions に次の Secrets を登録します。

| 名前 | 内容 |
|---|---|
| `BIX_KEYSTORE_BASE64` | キーストアファイルを Base64 化した文字列 |
| `BIX_KEYSTORE_PASSWORD` | キーストアのパスワード |
| `BIX_KEY_ALIAS` | キーのエイリアス |
| `BIX_KEY_PASSWORD` | キーのパスワード |

署名鍵は常に同じものを使います。鍵が変わると、端末で上書き更新できなくなります。

## ライセンス

アプリ内で使用しているフォント LINE Seed JP は SIL Open Font License 1.1 で提供されています（[licenses/LINE-Seed-JP-OFL.txt](licenses/LINE-Seed-JP-OFL.txt)）。
