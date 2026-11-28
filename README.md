# Red & Black Impact Frame Mod (Minecraft 1.21.11 Fabric)

メイス（Mace）で攻撃した瞬間に、赤と黒の集中線・二重枠・フラッシュのインパクトフレームを表示するFabricクライアントModです。

## 自分のPCでビルドせずに .jar を手に入れる方法（GitHub Actions）
このZIPには `.github/workflows/build.yml` が含まれています。
1. GitHub で新しいリポジトリを作成し、このZIPの中身をアップロードします。
2. リポジトリの「Actions」タブを開き、「Build Mod Jar」を実行します。
3. 完了後、画面下部の Artifacts から `red-black-impactframe-1.21.11`（完成済みの `.jar`）をダウンロードして `mods` フォルダに入れるだけです。

## ローカルでビルドする場合
Java 21 と Gradle を入れた状態で `gradle build` を実行すると `build/libs/red-black-impactframe-1.0.0.jar` が生成されます。
