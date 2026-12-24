# Enterprise AI Knowledge Assistant

Java と Spring Boot を使用して開発する、企業向け AI ナレッジアシスタントです。

社内ドキュメントを登録し、AI が内容を検索・参照することで、ユーザーの質問に対して関連情報をもとに回答するシステムを目指しています。

## 技術スタック

- **言語:** Java 21
- **バックエンド:** Spring Boot 4.2.1
- **AI連携:** Spring AI 2.1.1
- **データベース:** PostgreSQL 17 / pgvector
- **ORM:** Spring Data JPA / Hibernate
- **ビルドツール:** Maven
- **インフラ:** Docker Compose
- **AIモデル:** OpenAI

## 主な機能（開発予定）

- PDF・Word などのドキュメント管理
- ドキュメントのテキスト抽出・解析
- ベクトル化（Embedding）
- セマンティック検索
- RAG（Retrieval-Augmented Generation）による AI 質問応答
- 回答の参照元表示
- 日本語・中国語への対応
- ユーザー認証とドキュメントへのアクセス制御
- AWS 環境へのデプロイ

## システム構成

レイヤードアーキテクチャを採用し、以下の構成で開発します。

- Controller
- Service
- Repository
- Entity
- AI Integration

## 起動方法

### 1. PostgreSQL の起動

```bash
docker compose -f infrastructure/docker/docker-compose.yml up -d
```

### 2. Spring Boot アプリケーションの起動
IDE からメインクラスを実行するか、以下のコマンドを実行します。
```bash
./mvnw spring-boot:run
```

### 3. ヘルスチェック
以下の URL にアクセスして、アプリケーションの状態を確認できます。
```bash
curl http://localhost:8080/actuator/health
```

## 開発状況
現在、バックエンドの基本構成とドキュメント管理機能を実装済みです。

今後はドキュメントのアップロード・解析機能を追加し、ベクトル検索と RAG による AI 質問応答機能の実装を進めていきます。

## ライセンス
MIT License