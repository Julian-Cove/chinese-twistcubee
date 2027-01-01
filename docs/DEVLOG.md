# Twist Cubee 1.6.7 — 检查点树（baduk.ai 式复盘分支）

产物: `build/TwistCubee-1.6.7-tree.apk` (同一 applicationId，同版本号 1.6.7)
输入: `base.apk` (sha256 ba61a6d8…08a5, io.github.zk_haunt.twistcubee 1.6.7)
输出 sha256: 0b1ec64646dc0a46a905d8fdee087e683877590d457f21f4707c1b02a32f8f38

## 改了什么

`b.a`（检查点记录）新增 `l`(节点id) / `m`(父节点id)；`MainActivity` 新增 `curNode`。

* 保存（旗标按钮）→ `TreeManager.saveCheckpoint`：
  - 新节点 id = 现有最大 id + 1，parent = 当前所在的节点（`curNode`，新开一局=0）；
  - 不截断列表（旧版 `j.f.m(list,10)` 的 10 条上限移除）→ 每尺寸无限节点；
  - 保存后 `curNode` = 新节点。
* 读档：`c.e.n(size, rec)` 把 `curNode` 设为该节点 id（或 0）；`c.e.o()`（新打乱/新局）把 `curNode` 归 0。
* 存储：检查点文件升级到 v3（magic 0x43334350, version 3）：
  - 记录尾部多写两个 int：nodeId, parentId；
  - 旧 v2 文件照常读取，读入时按行号补 id=1..n、parent=0（全部为根）；
  - `b.c` 的读取改成 `TreeIO.readCheckpoints`；`a.q` 的写出改成 `TreeIO.writeCheckpoints`（tmp+rename 同旧行为）；
  - 计数上限由 10 放宽到 1,000,000。
* UI：`a.x` 的 checkpoints 分支整体换成 `TreePanel.buildCheckpoints`：
  - 按 parent→child 做 DFS 前序，深度缩进（每层 14dp）+ `↳` 前缀；
  - 行 = 旗标 + `3×3×3 · 12 moves · #id` + 相对时间 + 删除按钮；
  - 点行 = BadukAI 式跳转到该节点继续走（沿用原 `MainActivity.z(rec)`，走原“替换当前对局”确认框）；
  - 删除 = 确认后删该节点及整棵子树（并重置指向它们的 `curNode`）；
  - 文案（note/删除确认）走 Java 字面量（`TreeStrings`），不依赖重编译 resources（本机 aapt2 只有 x86_64，arm64 上不跑）。
* 新代码在 `classes2.dex`（原生 multidex，minSdk 24）：`app.twistcubee.tree.{TreeIO,TreeManager,TreePanel,TreeStrings,SaveTask}`。

## 构建

1. `apktool d` 原 APK → `work/`
2. `python3 patch_smali.py`（对 `work/smali` 打 7 处补丁）
3. `javac`+`d8` 编译 `src/helpers`（stub 在 `src/stubs`，只作编译期类型）→ `build/dex/classes.dex`（= classes2.dex）
4. `java -cp apktool.jar SmaliAssemble work/smali build/dexout/classes.dex 24`
5. `python3 build_apk.py`：原 APK 条目 + 新 classes.dex + classes2.dex → zipalign → apksigner(v2/v3) → `build/TwistCubee-1.6.7-tree.apk`

## 验证

* `apksigner verify` 通过；`zipalign -c 4` 通过。
* jadx 全量反编译通过（`a.x` case 0 → `TreePanel.buildCheckpoints(...)`、`a.j.a(View)` → `TreeManager.saveCheckpoint`、`c.e.n` curNode 逻辑正确）。
* TreeIO 60 节点 v3 写读往返测试通过；`TreePanel.orderTree`（含孤儿/深度）在 JVM 上测试通过：`1@0 2@1 4@2 3@1 5@0 6@0`。
* 跨 dex 引用全对齐（helpers → classes.dex 的字段/方法描述符逐个核对）。
* 未真机运行：签名与原版不同（CN=zk-haunt），装上需先卸载旧版。

## v2 — 底部可交互树图（本轮）

用户要求：树要显示在底下并且能点。

* 新类 `TreeGraphView`（`extends View`，`classes2.dex`）：把检查点树画成 baduk.ai 式树图 ——
  - 节点 = 圆点（半径 10dp，内含手数），父子之间用折线连；
  - 行（y）按分支排：首子沿用父行，后续子节点各占新行；x = 手数 × 30dp（90° 布局，可横向滚动）；
  - 当前节点 = 主题强调色 + 白色描边；行数多时 cellH 自动压缩（上限约 124dp 高）；
  - `onTouchEvent` 命中测试（半径+6dp），点中 = `TreeManager.jump(act, rec)`；横向拖动交给 HorizontalScrollView。
* `TreeBar` 重写：`HorizontalScrollView` 里挂 `TreeGraphView`，在 `MainActivity.b()` 时
  `TreeBar.install(this)` 挂到 `game_layer`（FrameLayout，gravity bottom，bottomMargin = 手势栏高度+14dp，监听 `game_bottom` 布局变化）。
* 每步自动建节点：`c.e.i()` 末尾 `TreeManager.afterMove(this)`：
  - mode 0（手动）、2（redo）、4（solve 播放）、5（hint）→ 前向一步：parent = `curNode`，
    先在 `curNode` 的子节点里按 (手数, 最后一步, scramble序列) 找现有节点复用（redo 不重复建），
    找不到则用 `game.b()` 快照新建（j=fromCheckpoint、计时 0 → 跳过去是复盘/不计时模式），保存 v3，`curNode` = 新节点；
  - mode 1（undo）→ `curNode` 退回该节点 parent；mode 3（scramble）忽略；
  - 每次变更后 `TreeBar.refresh`。
* `c.e.n` / `c.e.o` 钩子里追加 `TreeBar.refresh`，跳转/换尺寸/新打乱都刷新。
* 保存写合并：`SaveTask.schedule` 用 PENDING 表，队列里旧的写任务直接跳过（只写最新列表），避免每步整文件重写。
* 文案：`TreeStrings` 更新（底部树 + 悔棋沿树走 + 旗标钉检查点 + 无限分支）。

构建（同前）：`patch_smali.py` → `patch_smali_v2.py` → javac(stubs) → d8 → SmaliAssemble → build_apk.py。
本版 APK sha256: 02c18d93886545a82739ae5f25072ef6a1208dc47e870305ce930716885cc32b

## v3 — 一局一棵独立的树 + 可保存/归档（本轮）

用户反馈：开新局旧树还在；检查点无意义（大家只点树节点）。目标：

* **每局独立树**：当前树按尺寸存 `tree_<size>.sav`；`c.e.o()`（新打乱/新局）钩子换成 `TreeManager.onNewGame` → `TreeStore.reset` 清空当前树并删除文件、`curNode=0`；
  `c.e.n()`（载入快照）钩子换成 `TreeManager.onLoad(act,size,rec)` → 尺寸变了就换树（加载对应 `tree_<size>.sav`），并把 `curNode=rec.l`。
* **检查点 → 保存整棵树**：旗标按钮（`a/j.a(View)` → `TreeManager.saveCheckpoint`）现在是「把这棵当前树归档」：`saved_trees.sav` 里追加一条 `SavedTree{size, savedAt, nodes[]}`（整树深拷贝，节点数/步数不限）。
* **Checkpoints 菜单按钮 → Saved trees**：`TreeBar.customize()` 在 `MainActivity.b()` 之后改写 `btn_checkpoints` 的文案（Saved trees / Zapisane drzewa）、可见性（恒显示）与点击监听 → `TreeManager.showSavedTrees`：
  - 列表每行：`3×3×3 · 24 moves · 7 nodes` + 相对时间 + `✕` 删除（✕ 后会刷新列表）；
  - 点行 = `openSavedTree`：把该树载入为当前树（写回 `tree_<size>.sav`），`j0=size`，跳到最深节点（`act.z`，无计时复盘模式），底部树图立刻切到这棵树；
  - 空列表显示提示：在游戏里按旗标保存当前树。
* 旧 `checkpoints_<size>.sav` 不再被读取（旧数据保留在磁盘上但不显示）；`a.x` 面板分支（旧树列表面板）不再被进入。
* 新文件：`TreeStore`、`SavedTree`；`TreeIO` 增加 `readTree/writeTree`、`readSaved/writeSaved`；`SaveTask` 写 `tree_<size>.sav`；JVM 测试 `SavedIOTest` 通过（2 棵存档树往返）；目录树/画图类照旧。
* 本版 APK sha256: 0054597e7416af5606e5440639d40662db66fb4c93809f8c9e323e3cfb265b43

## v4 — 每尺寸最多 5 棵存档树

* `TreeManager.MAX_PER_SIZE = 5` + `pruneSaved(saved, size)`：保存新树后，同尺寸按 `savedAt` 只留最新 5 棵（最旧的删除）；`normalizeSaved` 在打开 Saved trees 列表时也会把老存档裁到 5 棵并写回。
* 保存提示：`Tree saved (n/5 for this size)` / `Zapisano drzewo (n/5 dla tego rozmiaru)`。
* prune 单测：7 棵 3×3×3 + 2 棵 4×4×4 → 3×3×3 留 5 棵（1002..1006）、4×4×4 留 2 棵。

## v5 — 旗标换成经典软盘（方案 A）

* 新类 `SaveIconDrawable extends Drawable`：24dp 单色线框经典软盘（外框切角 + 顶部写入片槽 + 底部标签框），`draw()` 时取 `act.y0` 随主题走色，stroke 2.1/24 单位圆角。
* `TreeBar.customize()` 在 setup 时：`act.J`（游戏屏右上 btn_checkpoint）→ `setImageDrawable(new SaveIconDrawable(act))` + contentDescription 改 "Save tree / Zapisz drzewo"。
* 行为不变：点击 = 保存当前整棵树到 archive（每尺寸最多 5 棵）。
* 本版 APK sha256: a93836218982940aeb8cbefc0f8642817487ad41650760250ac6e9a14286961f

## v6 — 全量中文（默认字符串池直改）

* 本机无 arm64 aapt2：写 `patch_arsc.py` 直接重建 `resources.arsc` 的全局字符串池（334 条，UTF-8 flag 0x100）：
  - 把 123 条英文界面字符串（索引 74–207，保留品牌/字体名/Ao5）换成中文；plurals 的 one/other 都写成中文短句，数组（color_names / theme_names）也译；
  - 字符串池 count 不变、顺序不变 → 资源 ID 与引用全部不动；table 长度 32036→32004 已修正；APK 内 resources.arsc 保持 Stored 并 zipalign 对齐。
* `TreeStrings` 增加 `isChinese()`（zh* 语言）→ 我们 Java 里的 20 来条文案（树说明、删除确认、Saved trees 空态/行标题、保存提示等）走中文分支。
* 验证：apktool 重新 decode 出中文 strings/plurals/arrays；androguard 解析通过；apksigner verify + zipalign -c 通过；波兰语 values-pl 保留。
* 本版 APK sha256: 见最终输出。
