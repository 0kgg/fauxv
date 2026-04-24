# fauxv — Phase 00: Multi-language uv-like progress demos

## 1. 目的

`uv sync` 風のロード画面（braille spinner + 色付きパッケージリスト + 完了メッセージ）を複数言語で再現するデモ集を作る．自分の他プロジェクトで使い回すためのリファレンス実装・スニペット置き場．

本フェーズでは5言語分の最小動作デモを一気に実装し，READMEでまとめる．

## 2. 対象リポジトリ / ディレクトリ

- 新規リポジトリ: `fauxv`（GitHubリポジトリ名も同じ）
- ローカルパス: 任意（想定: `~/Projects/fauxv`）
- 本計画書自体の格納先: `docs/phase-00-init/00-plan.md`

## 3. 前提条件

### 開発環境

- Rust: 1.75+（`cargo` 利用）
- Python: 3.11+（`uv` で管理）
- Node.js: 20+（`pnpm` 推奨，`npm` / `bun` でも可）
- Kotlin: 2.0+（Gradle 利用）
- Go: 1.22+

### 対象プラットフォーム

- macOS / Linux 標準ターミナル（truecolor対応想定）
- Windows Terminal（ANSI対応版）
- 古いcmd.exeは対象外

## 4. 対象言語とライブラリ

| 言語 | ライブラリ | 理由 |
|---|---|---|
| Rust | `indicatif` | uv本家が使用．スタイル自由度◎ |
| Python | `rich` | Progress + Live + Spinner 統合．uv再現度◎ |
| TypeScript | `listr2` | タスクリスト構造がuvに近い |
| Kotlin | `mordant` | JVM系で最もANSI表現力が高い |
| Go | `pterm` or 手書きANSI | `schollz/progressbar` は方向性違い．`pterm` 推奨 |

## 5. 統一動作仕様

### 5.1 出力シーケンス

```
⠋ Resolving dependencies...        ← スピナー付きで約1.2秒
✓ Resolved 10 packages in 1.23s    ← ✓ は緑，時間はディム
Downloaded 10 packages in 234ms     ← 任意（uvっぽさ強化）
Installed 10 packages in 567ms      ← 任意
 + numpy==1.26.4                    ← + は緑，バージョンはディム
 + pandas==2.2.1
 ...（10行）
```

### 5.2 共通ダミーパッケージリスト

`assets/packages.txt` に置く．各言語はこのファイルを読むか，ハードコードで同じ内容を持つ．

```
numpy==1.26.4
pandas==2.2.1
requests==2.31.0
click==8.1.7
rich==13.7.1
pydantic==2.6.4
httpx==0.27.0
fastapi==0.110.0
uvicorn==0.29.0
orjson==3.9.15
```

### 5.3 カラースキーム

| 要素 | 色 |
|---|---|
| spinner | cyan |
| `✓` | green (bold) |
| `+` | green |
| パッケージ名 | default |
| バージョン（`==X.Y.Z`）| dim / gray |
| 経過時間（`1.23s`）| dim / gray |

### 5.4 Brailleスピナー

- フレーム: `⠋ ⠙ ⠹ ⠸ ⠼ ⠴ ⠦ ⠧ ⠇ ⠏`
- フレーム間隔: 80ms（12.5fps）
- 多くのライブラリに組み込み済みなので優先使用

### 5.5 タイミング

- spinner表示時間: 1.0〜1.5秒（ランダムでもOK）
- パッケージ行の逐次表示: 各50〜100ms間隔（目視で追える速度）
- 合計ランタイム: 約2〜3秒

## 6. タスク分解

### T1. リポジトリ初期化
- `fauxv/` ディレクトリ作成
- `README.md`（トップレベル）
- `LICENSE`（MIT）
- `.gitignore`（各言語分まとめ: `target/`, `node_modules/`, `.venv/`, `build/`, `*.exe` など）
- `assets/packages.txt`

### T2. Rust実装（`rust/`）
- `Cargo.toml`（indicatif依存）
- `src/main.rs`
- `README.md`（`cargo run` 手順）

### T3. Python実装（`python/`）
- `pyproject.toml`（uv管理，`[project.scripts]` 定義）
- `src/fauxv/__init__.py`, `src/fauxv/main.py`
- `README.md`（`uv run fauxv` 手順）

### T4. TypeScript実装（`typescript/`）
- `package.json`（listr2 + chalk 依存）
- `src/index.ts`
- `tsconfig.json`
- `README.md`（`pnpm start` 手順）

### T5. Kotlin実装（`kotlin/`）
- `build.gradle.kts`（mordant依存，application plugin）
- `src/main/kotlin/Main.kt`
- `README.md`（`./gradlew run` 手順）

### T6. Go実装（`go/`）
- `go.mod`（pterm依存）
- `main.go`
- `README.md`（`go run .` 手順）

### T7. トップREADME仕上げ
- 各言語セクションへのリンク
- デモgif用プレースホルダ（`assets/demo.gif`，空でOK）
- セットアップ手順サマリ

## 7. 完了条件（Definition of Done）

各言語ごと：
- [ ] 当該ディレクトリで単一コマンドで起動できる
- [ ] 出力が「5.1 出力シーケンス」の見た目に揃っている（完全一致でなくてもよいが，スピナー→✓→+リストの順序は必須）
- [ ] カラースキームが「5.3」とおおむね一致
- [ ] 各ディレクトリ直下に README.md がある

全体：
- [ ] ルート `README.md` から各言語実装に辿れる
- [ ] `LICENSE` と `.gitignore` がある
- [ ] `docs/phase-00-init/` 以下に `00-plan.md`（本書）と `00-dev-log.md` がある

## 8. 対象外（Out of Scope）

- 実際のパッケージ解決・ダウンロード処理
- ユニットテスト（視覚的デモなので不要）
- CI/CD
- クロスプラットフォーム完全互換（Windows cmd.exe対応など）
- デモgifの収録（後続フェーズで対応）
- ライブラリをまとめた共通パッケージの切り出し（使い回し方法は各プロジェクトで別途コピペ想定）

## 9. テスト要件

- 自動テスト: なし
- 手動確認: 各言語ディレクトリで起動コマンドを叩き，出力が仕様どおりか目視確認

## 10. dev-log ポリシー

- `docs/phase-00-init/00-dev-log.md` に記載
- casual プロジェクトのため簡易運用
- 記載対象: ライブラリ選定で迷った点，色やタイミングの微調整理由，環境依存の罠
- フェーズ間の分離は不要（本プロジェクトはPhase 00のみで完結予定）

## 11. モデル割り当て

全タスク Opus をデフォルト（Max plan 適用）．
Sonnet 可: README文言調整，色コード微調整など．

## 12. 想定される曖昧箇所（要判断）

Claude Code 実装中に以下のいずれかが発生した場合は，実装継続のまま合理的判断で進めてよい．ただし判断内容を `decisions.md` に記録すること．

1. **Go の実装方針**: `pterm` が使いづらい場合は手書きANSI（`\r` + escape sequence）でも可．`bubbletea` はオーバースペックのため不採用．
2. **Kotlinのビルド構成**: Gradle with Kotlin DSL を推奨．Mavenは避ける．
3. **TypeScriptパッケージマネージャ**: `pnpm` 推奨だが，Node.js 20系に入っているデフォルトの `npm` でも可．
4. **Pythonエントリポイント**: `[project.scripts]` で `fauxv` コマンドを定義し `uv run fauxv` で起動できる形が望ましい．
5. **スピナーFPS**: 80msは目安．ライブラリのデフォルト（100msなど）でも実用上問題ない．
6. **ダミーパッケージの読み込み**: `assets/packages.txt` を読むか，各言語のソース内にハードコードするか．後者で実装してよいが，その場合「10行完全一致」は必須．
7. **Bundle size対策**: デモなので不要．`listr2` が重くても気にしない．
8. **色の微調整**: ターミナル背景色で見づらい場合，ANSI 256色パレット範囲で調整可．truecolorは使わない方が無難．

## 13. 参考

- uv GitHub: https://github.com/astral-sh/uv
- indicatif（Rust）: https://github.com/console-rs/indicatif
- rich（Python）: https://github.com/Textualize/rich
- listr2（TypeScript）: https://github.com/listr2/listr2
- mordant（Kotlin）: https://github.com/ajalt/mordant
- pterm（Go）: https://github.com/pterm/pterm