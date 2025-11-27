# Salesforce なしで進めるモック開発手順

## ゴール

- Salesforce 接続できない環境でも、Workbench ミニマム移植版（Spring Boot + Next.js）の UI/フロー開発を継続できるようにする。
- プロファイル切替だけで「実機/モック」を入れ替えられる構成にする。

## 基本方針

- **契約固定**: REST API 契約を OpenAPI などで固定し、バックエンド/フロント両方が同じスキーマを参照。
- **差し替え可能なクライアント**: Salesforce 依存部はインターフェース `SalesforceClient` 経由で呼び出し、`Real` と `Mock` を Spring Profile で切替。
- **固定 JSON を返すだけのモック**: DB や外部モックサーバを使わず、クラスパス上の JSON を読み込んで戻す。

## 実装スケッチ

1) インターフェース

- `SalesforceClient` (例) `describe(String objectName)`, `query(String soql)`, `queryMore(String nextLocator)`。

2) 本番用実装

- `RealSalesforceClient` に `@Profile("prod")` を付与。WSC/SOAP を使用し、`application.properties` の接続情報を参照。

3) モック実装

- `MockSalesforceClient` に `@Profile("mock")` を付与。
- 起動時に `src/main/resources/mock/describe.json`, `mock/query.json` を `ObjectMapper` で読み込み、マップにキャッシュ。
- `describe` / `query` / `queryMore` はマップから返すだけ。存在しないキーなら 501（Not Implemented）を投げ、未定義ケースを早期検知。

### 最小の JSON フィクスチャ例

`src/main/resources/mock/describe.json`

```json
{
  "account": {
    "fields": [
      {"name": "Id", "label": "Account ID", "type": "id", "nillable": false},
      {"name": "Name", "label": "Account Name", "type": "string", "nillable": false}
    ]
  }
}
```

`src/main/resources/mock/query.json`

```json
{
  "select id, name from account": [
    {
      "done": true,
      "records": [
        {"Id": "001xx000003DGb0AAG", "Name": "Acme"}
      ]
    }
  ]
}
```

## 起動方法

- モックで起動: `SPRING_PROFILES_ACTIVE=mock mvn spring-boot:run`
- フロントエンド: `.env.local` はそのまま `NEXT_PUBLIC_BACKEND_BASE_URL=http://localhost:8080`
- 必要なら Next.js 側に MSW を導入し、ブラウザ内で `/api/schema/*`, `/api/soql` をスタブして UI 単体開発も可能。

## テスト戦略

- CI では `SPRING_PROFILES_ACTIVE=mock` で API/E2E を実行し、Salesforce 依存を排除。
- モックに存在しないオブジェクト/クエリを呼んだ場合は 501 を返すことで、ケース漏れを検出。

## 切替と安全策

- 本番接続は `SPRING_PROFILES_ACTIVE=prod` でのみ有効化。
- 接続先/認証情報は `application-prod.properties` に分離し、モック起動時は読み込まない。
