# samuraitravel

民宿の検索から予約とStripe決済までを行うWebアプリです。利用者向けにレビュー、お気に入り、予約履歴を提供し、管理者は民宿と会員情報を管理できます。このリポジトリの初期データは、画面と機能を試すための架空データです。

## 制作背景

侍テラコヤの教材「Spring Bootで民宿予約アプリを作ろう」をベースとした学習用ポートフォリオです。元の学習プロジェクトの画面・機能構成を引き継ぎ、公開用に環境変数による設定、専用ローカルDBの設定、架空の初期データ、デモアカウントの初期化、アップロード先の分離、H2を使うテスト設定を整備しています。教材のコード・画像・ロゴは、インストラクターに確認したGitHub公開許可の範囲で使用しています。

教材名の参照先は[侍テラコヤの公開Q&A](https://terakoya.sejuku.net/question/detail/58012)です。

## 使用技術

| 用途 | 技術 |
| --- | --- |
| サーバー | Java 21、Spring Boot 3.2.5、Spring MVC |
| 認証と権限 | Spring Security、bcrypt |
| データベース | MySQL、Spring Data JPA、Hibernate |
| 画面 | Thymeleaf、Bootstrap、JavaScript、flatpickr、Swiper |
| 外部連携 | Stripe Checkout、Stripe Webhook、Spring Boot Mail |
| ビルドとテスト | Maven Wrapper、JUnit 5、MockMvc、H2 |

## 機能一覧

| 利用者 | 機能 |
| --- | --- |
| ゲスト | 民宿一覧・詳細、キーワード・エリア・料金での検索、新着順・料金順の並べ替え、レビュー閲覧、会員登録、メール認証、ログイン |
| 会員 | 予約内容確認、Stripe Checkout、予約履歴、お気に入りの追加・解除、レビューの投稿・編集・削除、会員情報編集、FAQ |
| 管理者 | 民宿の登録・閲覧・編集・削除、会員一覧・詳細 |

## システム構成

```mermaid
flowchart LR
    B[ブラウザ] --> C[Spring MVC / Thymeleaf]
    C --> S[サービス層]
    S --> R[Spring Data JPA]
    R --> D[(MySQL)]
    S --> P[Stripe Checkout]
    P -->|署名付き Webhook| C
    S --> M[SMTP]
```

Javaコードは `src/main/java`、HTMLと静的素材は `src/main/resources`、テストは `src/test` にあります。

## 工夫した点

- Spring Securityで会員と管理者のアクセス権を分け、会員登録時のパスワードをbcryptで保存します。メール認証には会員と紐づく確認トークンを使います。
- 予約確認ページでStripe Checkoutへ案内します。予約はStripeから受け取った通知の署名を検証し、決済情報を取得した後に保存します。
- 初期データのデモアカウントは無効状態で作成します。ローカルで明示的に有効化した場合に限り、指定したパスワードのbcryptハッシュを保存します。
- 自動テストはMySQL互換モードのメモリ内H2を使います。予約確認テストではStripeをモックし、外部通信なしで画面に渡すURLを検証します。

## ローカルでの起動

1. Java 21とMySQLを用意します。MySQLに空の `samuraitravel_portfolio_dev` データベースを作成し、そのデータベースだけに権限を持つ専用ユーザーを用意します。既存アプリと別のDBとユーザーを使用してください。
2. 下表の環境変数を起動するシェルに設定します。`config/application-local.properties.example` で設定と環境変数の対応を確認できます。`.env` ファイルを使う場合は、起動前に利用するシェルへ環境変数として読み込んでください。
3. 公開用フォルダーのルートで、Windowsなら `.\mvnw.cmd spring-boot:run`、macOS/Linuxなら `./mvnw spring-boot:run` を実行し、ブラウザで `http://localhost:8080` を開きます。既定の `local` プロファイルは起動時に専用DBへテーブルと初期データを作成します。

| 環境変数 | 用途 |
| --- | --- |
| `PORTFOLIO_DB_USER`、`PORTFOLIO_DB_PASSWORD` | 公開用MySQLユーザーの認証情報 |
| `PORTFOLIO_DB_HOST`、`PORTFOLIO_DB_PORT` | ローカルDBの接続先。既定は `127.0.0.1:3306` |
| `PORTFOLIO_MAIL_HOST`、`PORTFOLIO_MAIL_PORT` | メール認証に使うSMTPサーバー |
| `PORTFOLIO_MAIL_USER`、`PORTFOLIO_MAIL_PASSWORD`、`PORTFOLIO_MAIL_FROM` | SMTP認証と送信元 |
| `PORTFOLIO_MAIL_AUTH`、`PORTFOLIO_MAIL_STARTTLS` | SMTP認証とSTARTTLSの有無。既定はどちらも `true` |
| `PORTFOLIO_STRIPE_SECRET_KEY`、`PORTFOLIO_STRIPE_WEBHOOK_SECRET` | Stripe APIとWebhookの署名検証。動作確認にはテスト環境の値を使います |
| `PORTFOLIO_STRIPE_SUCCESS_URL`、`PORTFOLIO_STRIPE_CANCEL_URL` | 決済後の戻り先。既定はローカルの予約一覧と民宿一覧です |
| `PORTFOLIO_UPLOAD_DIR` | 民宿のアップロード画像の保存先。既定は `uploads` |
| `PORTFOLIO_DEMO_ENABLED` | `true` の場合にローカルのデモアカウントを有効化 |
| `PORTFOLIO_DEMO_MEMBER_PASSWORD`、`PORTFOLIO_DEMO_ADMIN_PASSWORD` | デモ会員・管理者に設定する別々のパスワード。各12〜72 UTF-8バイト |

デモ用のログインIDは会員が `member@example.test`、管理者が `admin@example.test` です。デモを有効にして起動すると、未設定の初期アカウントにのみパスワードが設定されます。次回起動時に同じ処理でパスワードを上書きすることはありません。一般の新規会員登録には、認証メールを受け取れるアドレスを使います。

決済を試すときは、Stripeテスト環境の `checkout.session.completed` を `/stripe/webhook` に転送してください。決済確認には受信側の署名用シークレットを設定します。

`production` プロファイルでは `PORTFOLIO_DB_URL` で事前に用意したDBへ接続します。SQLによる初期化とデモアカウントの初期化は無効です。

## ビルドとテスト

### Render向けデモ

`demo` プロファイルは起動時にメモリ内H2を初期化します。民宿57件は教材のサンプルデータを使用し、電話番号は公開用のダミー番号に置き換えています。ログイン画面に公開デモ会員の認証情報を表示します。検索、お気に入り、レビュー、デモ予約、予約履歴を操作できます。

デモ予約はH2に保存されます。Stripe決済、外部メール、新規会員登録、共有会員情報の編集、管理画面、H2コンソールは無効です。利用者間でデモ会員と操作結果を共有し、サーバー再起動時に初期状態へ戻ります。レビューには個人情報を入力しないでください。

Java 21で実行JARを作成した後、MySQLや外部サービスの設定なしでローカル起動できます。

```sh
java -jar target/samuraitravel-0.0.1-SNAPSHOT.jar --spring.profiles.active=demo
```

Dockerが使える場合は、Renderと同じエントリーポイントでメモリ上限を設定して起動できます。

```sh
docker build -t samuraitravel-demo .
docker run --rm --memory=512m --memory-swap=512m -p 127.0.0.1:10000:10000 samuraitravel-demo
```

ブラウザで `http://localhost:10000/login` を開きます。Renderでは Docker の Web Service と Free インスタンスを選び、必要に応じてヘルスチェックのパスに `/` を指定します。Dockerfileは `demo` プロファイルを起動し、アプリは Render の `PORT` を使います。Freeインスタンスはアイドル時に停止するため、再アクセス時の起動待ちやH2の初期化が発生します。[Render Freeの仕様](https://render.com/docs/free)

### Mavenコマンド

| 作業 | Windows | macOS / Linux |
| --- | --- | --- |
| テスト | `.\mvnw.cmd test` | `./mvnw test` |
| テストとビルド | `.\mvnw.cmd package` | `./mvnw package` |

テストはMySQL、Stripe、SMTPの接続情報がなくても実行できます。決済通知とメール配信を端から端まで確認する場合は、別途テスト用の外部サービスを設定してください。

## 画像の出典とライセンス

| ファイル | 出典 |
| --- | --- |
| `src/main/resources/static/images/main1.jpg` 〜 `main3.jpg` | 侍テラコヤの教材「Spring Bootで民宿予約アプリを作ろう」 |
| `src/main/resources/static/images/logo.png`、`noImage.png` | 同教材のロゴ・画像 |
| `src/main/resources/static/storage/house01.jpg` 〜 `house10.jpg` | 同教材の民宿サンプル画像 |

教材素材は本ポートフォリオの公開許可に基づいて掲載しています。

予約カレンダーのflatpickr 4.6.13（MIT）は、JavaScript・日本語ロケール・CSSを同梱しています。[同梱ライセンス](src/main/resources/static/vendor/flatpickr/LICENSE.md)

画面では[Bootstrap](https://raw.githubusercontent.com/twbs/bootstrap/v5.3.0/LICENSE)と[Swiper](https://raw.githubusercontent.com/nolimits4web/swiper/v8.4.7/LICENSE)（MIT）、[Noto Sans JP](https://raw.githubusercontent.com/google/fonts/main/ofl/notosansjp/OFL.txt)と[Noto Serif JP](https://raw.githubusercontent.com/google/fonts/main/ofl/notoserifjp/OFL.txt)（SIL Open Font License 1.1）を外部配信先から読み込みます。
