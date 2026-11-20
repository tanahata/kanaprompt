# KanaPrompt｜開発・保守の入口

- **現行の正本**：本リポジトリの`main`・公開タグと[仕様](docs/SPEC.md)。公開版・最新コミット・未コミット差分を確認してから作業する。過去のKanaFlick時代の名称やコードを戻さない。
- **ビルド・検証**：[docs/BUILD.md](docs/BUILD.md)、[docs/TESTING.md](docs/TESTING.md)、[docs/LINT.md](docs/LINT.md)。関係するGradleビルド・lint・`checks/*.java`と、入力操作に影響がある場合の実機を最小限確認する。GitHub Actionsは原則手動。
- **署名・配布**：[docs/SIGNING.md](docs/SIGNING.md)。公開済み`applicationId=jp.kanaprompt.ime`、`KanaPromptImeService`、v1.0.6以降の専用release署名鍵を維持する。署名鍵を作り直さず、公開済みタグやAPKを差し替えない。
- **データと機能**：[PRIVACY.md](PRIVACY.md)。入力した文字・周辺文字を保存・送信しない。ネットワーク権限、辞書・変換・予測入力、独自設定画面を整理のためだけに追加しない。
- **構成**：Android/Kotlinの標準`app/src/main/java/jp/kanaprompt/ime/`と`app/src/main/res/`、`checks/`を維持。Flutter化、パッケージ改名、ディレクトリ再編は不要。
- **共通方針**：個人開発の横断規約はPrivate GitHub `tanahata/app-dev-rules-private`（とくに`rules/07-repository-and-data.md`）。アクセス権がない環境ではこのファイルと本repoの資料を優先し、Private文書を読んだとみなさない。個別の固定仕様と矛盾すれば変更前に指摘する。

日付：2026-11-20。既存のソース、設定、ビルド方式を変更する指示ではない。
