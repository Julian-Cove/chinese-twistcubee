# Twist Cubee 中文树版（补丁仓库）

**中文开源魔方**：2×2 到 20×20 三维魔方，含走棋树分支推演、求解器与计时器，APK 约 342KB，离线、无广告、无追踪。界面语言：中文 / English / Polski。

基于开源魔方游戏 **Twist Cubee 1.6.7**（作者 zk-haunt，MIT License）的派生补丁工程。
它**不修改也不托管原作者的 Kotlin 源码**，而是在原版 APK 上打补丁：

- smali 补丁（Python 脚本对 apktool 反编译出的 smali 做定点修改）
- 新增 `classes2.dex`：`app.twistcubee.tree.*`（Java 编译后 D8 生成）
- 直接重写 `resources.arsc` 全局字符串池做中文（不依赖 aapt2）


<p align="center">
  <img src="docs/screenshots/home.jpg" width="240" alt="中文首页">
  <img src="docs/screenshots/tree.jpg" width="240" alt="走棋树">
  <img src="docs/screenshots/saved.jpg" width="240" alt="存档">
</p>

## 功能

- 每走一步自动成为走棋树的一个节点；底部常驻 **可交互 tree 图**（圆点=步数，折线=分支），点节点跳回该步继续推演，换个走法即新分支；树无限层/无限分支。
- 撤销/重做沿树前后移动；节点按 (父节点, 步数, 最后一步, 打乱序列) 去重，重做不重复建节点。
- 每局（每次打乱/新局）一棵独立当前树 `tree_<size>.sav`；旧树不串局。
- 右上角软盘按钮 = 保存当前整棵树进归档 `saved_trees.sav`；首页 **Saved trees** 列出存档（每尺寸最多 5 棵，超出丢最旧）；点条目载入该树并跳到最深节点。
- 全量中文界面（默认字符串池已替换为中文；波兰语保留）；新增文案三语（中/英/波）。
- 底部树图渲染：`TreeGraphView extends View`（onMeasure/onDraw/onTouchEvent 命中测试）。
- 软盘图标：`SaveIconDrawable`（24dp 单色线框，`act.y0` 随主题）。

## 怎么用

1. 到 [Releases](https://github.com/Julian-Cove/chinese-twistcubee/releases) 下载 APK。装之前先卸载原版 Twist Cubee（包名相同、签名不同，不卸载装不上）。
2. 正常打乱、还原。每走一步，底部树图就多一个节点。
3. 点树图上任意节点，魔方跳回那一步；从那里换个走法，就长出一条新分支，老分支还在。
4. 撤销/重做就是沿着树往回/往前走。
5. 想留住一棵树，点右上角软盘按钮保存；首页「Saved trees」里点条目就能载入，继续推演。

## 目录

```
src/helpers/        新增 Java 源码（app.twistcubee.tree.*）→ classes2.dex
src/stubs/          javac 编译期的原 app 类存根（字段/方法名按原 dex 的混淆名）
scripts/patch_smali.py    v1 补丁（b.a 字段、MainActivity.curNode、b.c/a.q 读写、a.x 面板、a.j 保存、c.e 钩子）
scripts/patch_smali_v2.py v2 补丁（c.e.i 末尾 afterMove、MainActivity.b install、c.e.n onLoad、c.e.o onNewGame）
scripts/patch_arsc.py     中文：重建 resources.arsc 字符串池（读 scripts/zh_strings.py）
scripts/zh_strings.py     123 条英文→中文映射（字符串池索引 → 文本）
scripts/build_apk.py      原 APK 条目 + 新 classes.dex + classes2.dex + 新 resources.arsc → zipalign
scripts/SmaliAssemble.java 用 apktool 自带 smali 库把 work/smali 汇编成 classes.dex
scripts/build.sh / sign.sh 一键构建 / 签名
```

## 构建

依赖（自己放在 `tools/` 或设 `TOOLS=`）：

- base APK：Twist Cubee 1.6.7（`io.github.zk_haunt.twistcubee`，versionCode 5，sha256 `ba61a6d8…08a5`）
- JDK 17+（含 javac；用 `-source 8 -target 8`）
- `apktool.jar` 2.10.0（只用于反编译；smali 汇编走其内置库）
- `android.jar`（platform 28 起任选，编译 stubs 用）
- `r8.jar`（含 D8，`com.android.tools.r8.D8`）
- Android SDK build-tools 的 `zipalign`、`apksigner`
- python3

```bash
cp base.apk .
mkdir -p tools   # 放入 apktool.jar / android.jar / r8.jar
./scripts/build.sh base.apk
# → build/TwistCubee-1.6.7-tree-unsigned.apk
```

## 签名

```bash
keytool -genkeypair -v -keystore release.keystore -alias twistcubee \
  -keyalg RSA -keysize 4096 -validity 10000
./scripts/sign.sh build/TwistCubee-1.6.7-tree-unsigned.apk \
  TwistCubee-1.6.7-tree.apk release.keystore twistcubee
```

- keystore / 密码 **不要提交**；GitHub Actions 用 secrets（base64 keystore、密码、alias）。
- 这个 key 只签你自己的构建；以后每次发版都用同一个 keystore 才能覆盖升级。
- 原版签名是作者 zk-haunt 的（CN=zk-haunt），**你不能用自己 key 覆盖签名**；
  所以要么发版说明"先卸载原版"（同 package 名），要么改 applicationId 让两版共存。
- F-Droid 会在自己基础设施上重编译并用 F-Droid key 签，你不需要给 key；但 F-Droid 需要可复现构建/源代码包，此仓库目前以"APK 补丁"形式存在，需按平台要求处理（可提交带 base APK 的构建脚本）。

## 许可

原版 Twist Cubee 为 MIT（作者 zk-haunt）。本仓库的补丁源码同样 MIT；发布时请保留原版作者署名与 MIT 声明，并说明为第三方修改版。

### 关于签名 key（重要）

- 仓库里**不要提交 keystore / 密码**（`.gitignore` 已排除 `*.keystore`、`build/`、`tools/`）。
- 密码已从旧的 `android` 换成强随机密码（同 key 同证书 SHA-256 `77:C2:92:…:14:93`，不影响覆盖升级）。
- 公开仓库里若历史提交过旧 keystore：用 `git filter-repo` 清历史，或直接弃用换新 key（换 key 后旧安装需卸载重装）。

---

# Twist Cubee Chinese Tree Edition (patch repository)

A derivative patch project based on the open-source cube game **Twist Cubee 1.6.7**
by zk-haunt (MIT License). It does **not modify or host the original author's
Kotlin source**; instead it patches the original APK:

- smali patches (Python scripts making targeted edits to the smali from apktool)
- an added `classes2.dex`: `app.twistcubee.tree.*` (Java compiled, then D8)
- Chinese localization by rewriting the global string pool in `resources.arsc`
  directly (no aapt2 needed)

## Features

- Every move becomes a node in a move tree. An **interactive tree graph** sits
  at the bottom (dots = moves, lines = branches); tap a node to jump back to
  that move and explore from there — a different move starts a new branch.
  Unlimited depth, unlimited branches.
- Undo/redo move along the tree. Nodes are deduplicated by (parent, move count,
  last move, scramble), so redoing a move never creates a duplicate node.
- Each game (each scramble / new game) has its own current tree,
  `tree_<size>.sav`; old trees never leak into a new game.
- The floppy-disk button in the top right saves the whole current tree into an
  archive, `saved_trees.sav`. **Saved trees** on the home screen lists the
  archive (up to 5 trees per size, oldest dropped first); tapping an entry
  loads that tree and jumps to its deepest node.
- Full Chinese UI (the default string pool is replaced with Chinese; Polish is
  kept). New strings come in three languages (Chinese / English / Polish).
- Bottom tree rendering: `TreeGraphView extends View`
  (onMeasure / onDraw / onTouchEvent hit testing).
- Floppy icon: `SaveIconDrawable` (24dp monochrome outline, follows the theme).

## How to use

1. Download the APK from [Releases](https://github.com/Julian-Cove/chinese-twistcubee/releases). Uninstall the original Twist Cubee first (same package name, different signature — Android will refuse otherwise).
2. Scramble and solve as usual. Every move adds a node to the tree graph at the bottom.
3. Tap any node and the cube jumps back to that move; play a different move from there and a new branch grows, the old one stays.
4. Undo/redo simply walk back and forth along the tree.
5. To keep a tree, tap the floppy-disk button in the top right; open it again from "Saved trees" on the home screen and keep exploring.

## Layout

```
src/helpers/        new Java sources (app.twistcubee.tree.*) -> classes2.dex
src/stubs/          compile-time stubs of the original app classes (obfuscated names from the original dex)
scripts/patch_smali.py    v1 patch (b.a fields, MainActivity.curNode, b.c/a.q save-load, a.x panel, a.j save, c.e hooks)
scripts/patch_smali_v2.py v2 patch (afterMove at end of c.e.i, MainActivity.b install, c.e.n onLoad, c.e.o onNewGame)
scripts/patch_arsc.py     Chinese: rebuild the resources.arsc string pool (reads scripts/zh_strings.py)
scripts/zh_strings.py     123 English -> Chinese mappings (string pool index -> text)
scripts/build_apk.py      original APK entries + new classes.dex + classes2.dex + new resources.arsc -> zipalign
scripts/SmaliAssemble.java assembles work/smali into classes.dex with apktool's bundled smali library
scripts/build.sh / sign.sh one-shot build / signing
```

## Build

Dependencies (put them in `tools/` or set `TOOLS=`):

- base APK: Twist Cubee 1.6.7 (`io.github.zk_haunt.twistcubee`, versionCode 5,
  sha256 `ba61a6d8…08a5`)
- JDK 17+ (with javac; built with `-source 8 -target 8`)
- `apktool.jar` 2.10.0 (decompilation only; smali assembly uses its bundled library)
- `android.jar` (platform 28 or later, for compiling the stubs)
- `r8.jar` (contains D8, `com.android.tools.r8.D8`)
- `zipalign` and `apksigner` from Android SDK build-tools
- python3

```bash
cp base.apk .
mkdir -p tools   # put apktool.jar / android.jar / r8.jar here
./scripts/build.sh base.apk
# -> build/TwistCubee-1.6.7-tree-unsigned.apk
```

## Signing

```bash
keytool -genkeypair -v -keystore release.keystore -alias twistcubee \
  -keyalg RSA -keysize 4096 -validity 10000
./scripts/sign.sh build/TwistCubee-1.6.7-tree-unsigned.apk \
  TwistCubee-1.6.7-tree.apk release.keystore twistcubee
```

- Never commit the keystore or its password; on GitHub Actions use secrets
  (base64 keystore, password, alias).
- This key signs only your own builds; keep using the same keystore for every
  release so updates install over the previous version.
- The original is signed by zk-haunt (CN=zk-haunt); **you cannot sign over it
  with your own key**. Either tell users to uninstall the original first (same
  package name), or change the applicationId so both versions coexist.
- F-Droid rebuilds on its own infrastructure and signs with the F-Droid key, so
  you don't hand over a key; but F-Droid needs a reproducible build / source
  package, and this repository is currently an "APK patch", so it needs the
  platform-specific treatment (e.g. a build script that fetches the base APK).

## License

The original Twist Cubee is MIT (zk-haunt). The patch sources in this
repository are MIT as well. When redistributing, keep the original author's
attribution and the MIT notice, and state that this is a third-party modified
version.
