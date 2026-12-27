# プライバシーポリシー — TurfLogic (`com.northfield.turflogic`)

**発効日:** 2026年12月27日  
**開発者:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**サポート連絡先:** `maanindersinghsidhu@gmail.com`  
**オンラインポリシーURL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#turf-logic`

## 1. オフラインファーストおよび広告なしのアーキテクチャ
TurfLogicは、すべてのコアN-P-K肥料計算、散布機校正、植物学的芝生識別、選択性除草剤の安全性チェック、および単一ゾーンの季節ログにおいて100%オフラインで動作するように設計されています。このアプリには、**サードパーティの広告SDK**や**行動分析トラッカー**は含まれていません。

## 2. 権限
TurfLogicは、**機密性の高いランタイム権限を一切要求しません**（位置情報、連絡先、マイク、カメラ、または広範な外部ストレージ権限はありません）。AI雑草識用の写真選択には、権限不要のAndroidフォトピッカーを使用します。

## 3. オプションのProクラウド機能
- **Google Play Billing:** サブスクリプション（`turflogic_pro_monthly`、`turflogic_pro_yearly`、`turflogic_pro_lifetime`）はGoogle Playによって独占的に処理されます。Northfield Software LTDはお客様の支払いカードの詳細を受け取ることはありません。
- **オプションのGoogleサインインおよびCloud Firestore同期:** 設定から明示的にサインインした場合にのみ、芝生ゾーン、アプリケーションログ、雑草ログ、および設定が、Google Cloud Firestore（`fleet-03-maani` / `turf-logic`）内のテナント分離されたユーザーレコードの下に保存されます。
- **オプションのGemini 2.5 Flash AI雑草識別 (Pro):** 選択された芝生の写真送信は、オンライン状態でAIスキャンを開始し、Firebase AI Logicを介して雑草/芝生の特性を識別する場合にのみ行われ、広告のために販売または使用されることはありません。

## 4. データの書き出しと削除
アプリケーションログはいつでもサニタイズされたCSVまたはPDFファイルとして書き出すことができ、アプリ内で個々のログや芝生ゾーンを削除したり、`maanindersinghsidhu@gmail.com` にメールを送信してクラウドアカウントの完全な削除を要求したりすることができます。
