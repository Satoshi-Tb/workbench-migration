# Workbench 機能ミニマム移植案（Java Spring Boot + Next.js）

## 目的

- Salesforce アプリ開発を支援するため、Workbench の「オブジェクトビューア」と「SOQL 実行」機能を Java (Spring Boot) / React (Next.js) へ移植し、現行より軽量で保守しやすいツールを提供すること。

## 対象機能

- オブジェクトフィールドビューア、SOQL 実行。
- Salesforce ログイン不要で、API キーを `application.properties` などから読み込む前提。Redis や高度なログ機能は省略。

## バックエンド（Spring Boot 3 / Java 17, Maven）

- ビルド: Maven（`spring-boot-starter-parent`）、JDK 17 前提。
- 依存: `spring-boot-starter-web`, `spring-boot-configuration-processor`, `spring-boot-starter-validation`, `jackson-databind`, Salesforce SOAP/WSC (`com.force.api:force-wsc`)。必要に応じて `spring-boot-starter-actuator` を追加。
- 設定例（application.properties）
  - `salesforce.instance-url=https://yourInstance.my.salesforce.com`
  - `salesforce.api-version=62.0`
  - `salesforce.api-key=xxxxxx`（SOAP セッション ID として利用）
- コンポーネント構成
  - `SalesforceProperties` (@ConfigurationProperties) で上記をバインド。
  - `SfdcSoapClient`（WSC 利用、SOAP API 固定）
    - Partner SOAP `describeSObjects` でフィールド情報取得。
    - `query` / `queryMore` で SOQL 実行（REST は使用しない）。
    - SOAP ヘッダの SessionId に設定ファイルの API キーを設定し、ログイン処理を省略。
  - サービス層（`service` パッケージ）
    - `SchemaService`：`SfdcSoapClient` をラップし、describe のフィールド抽出や簡易整形を担当。
    - `SoqlService`：SOQL 実行と `queryMore` を担当。
  - REST コントローラ（フロントエンド用 API）
    - `GET /api/schema/{object}` → `SchemaService` 経由で describe 結果を返却。
    - `POST /api/soql` (body: `{ "query": "SELECT ..." }`) → `SoqlService` で実行し JSON 返却。`nextRecordsUrl` などがあればそのまま返す。
- 割り切り: キャッシュなし・リトライなし・ログ最小（INFO）・エラーハンドリングは 400/500 の簡易 JSON のみ。

## フロントエンド（Next.js 14 / TypeScript, Pages Router, pnpm）

- 依存: `next`, `react`, `react-dom`, `typescript`, `@mui/material`, `@emotion/react`, `@emotion/styled`, `swr`, `react-hook-form`.
- パッケージマネージャ: pnpm（ワークスペース対応）。
- 環境変数: `.env.local` に `NEXT_PUBLIC_BACKEND_BASE_URL=http://localhost:8080`。
- フェッチ戦略: ブラウザ標準 `fetch` を使用し、結果キャッシュは `SWR`。フォーム管理は `react-hook-form`。
- 画面構成（Pages Router）
  - `/objects`: フォーム（react-hook-form）でオブジェクト名入力 → `GET /api/schema/{object}` を fetch → フィールドを MUI `DataGrid` で表示（name / label / type / nillable）。
  - `/soql`: MUI `TextField multiline` で SOQL 入力 → `POST /api/soql` を fetch → 結果を `DataGrid` で表示。`nextRecordsUrl` が返れば「次を取得」ボタンで追加 fetch。
  - CSR 前提のシンプル構成。

## 起動手順（ローカル）

1. バックエンド: `mvn spring-boot:run`（ポート 8080）。
2. フロントエンド: `cd frontend && pnpm install && pnpm dev`（ポート 3000）。
3. ブラウザ: `http://localhost:3000/objects` または `/soql` で動作確認。

## 参考資料

- Workbench (PHP版) GitHub リポジトリ: https://github.com/forceworkbench/forceworkbench

## リポジトリ構成案（モノレポ）

```
.
├─ backend/                           # Spring Boot 3 (Java 17, Maven)
│  ├─ pom.xml
│  └─ src/main/java/com/example/workbench/
│     ├─ config/SalesforceProperties.java
│     ├─ client/SfdcSoapClient.java
│     ├─ service/{SchemaService,SoqlService}.java
│     ├─ controller/SchemaController.java
│     ├─ controller/SoqlController.java
│     └─ model/                       # describe/query の DTO
│  └─ src/main/resources/
│     ├─ application.properties
│     └─ logback-spring.xml
├─ frontend/                         # Next.js 14 (Pages Router, TypeScript, npm)
│  ├─ pages/{index,objects,soql}.tsx
│  ├─ components/{ObjectForm,SchemaGrid,SoqlForm,QueryResultGrid}.tsx
│  ├─ lib/fetcher.ts                  # SWR 用 fetch ラッパー
│  └─ .env.local.example              # NEXT_PUBLIC_BACKEND_BASE_URL
├─ pnpm-workspace.yaml                # frontend 用ワークスペース定義（ルートで pnpm 実行可）
├─ docs/                              # 仕様/設計（mydocs を含む）
├─ docker-compose.yml                 # backend:8080 / frontend:3000 を一括起動
├─ scripts/{dev.sh,lint-format.sh}
└─ README.md                          # 目的/起動手順の短縮版
```

このモノレポ構成を勧める理由

- バックエンドとフロントの変更を同一 PR で同期でき、仕様ズレを防げる。
- `docker-compose` や共通スクリプトで「一発起動」を実現し、環境差異を削減。
- Lint/format/CI を `scripts/` などで共有し、二重メンテを避けられる。
- 役割分離は `backend/` と `frontend/` で担保され、将来のサブリポ切り出しも容易。
- README と `.env` を一箇所にまとめ、オンボーディングを簡素化。
