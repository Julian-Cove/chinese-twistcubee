#!/usr/bin/env python3
"""Apply the checkpoint-tree smali patches to the apktool working copy."""
import re, sys, io

ROOT = 'work/smali/'

def rd(p):
    return io.open(ROOT + p, encoding='utf-8').read()

def wr(p, s):
    io.open(ROOT + p, 'w', encoding='utf-8').write(s)

def rep_once(s, old, new, what):
    n = s.count(old)
    if n != 1:
        raise SystemExit(f'[FAIL] {what}: pattern count={n}')
    return s.replace(old, new, 1)

# 1. b/a: node id + parent id ------------------------------------------------
p = 'b/a.smali'
s = rd(p)
if 'public l:I' not in s:
    s = rep_once(s, '.field public final k:J\n',
                 '.field public final k:J\n\n.field public l:I\n\n.field public m:I\n',
                 'b/a fields')
    wr(p, s)
print('[ok] b/a fields l,m')

# 2. MainActivity: curNode ---------------------------------------------------
p = 'app/twistcubee/MainActivity.smali'
s = rd(p)
if 'curNode:I' not in s:
    s = rep_once(s, '# direct methods', '.field public curNode:I\n\n\n# direct methods', 'MainActivity curNode')
    wr(p, s)
print('[ok] MainActivity.curNode')

# 3. b/c dispatch: checkpoint list reader -> TreeIO --------------------------
p = 'b/c.smali'
s = rd(p)
start = s.index('.method public final a(Ljava/lang/Object;)Ljava/lang/Object;')
end = s.index('.end method', start) + len('.end method')
new_method = '''.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3

    iget v0, p0, Lb/c;->a:I

    check-cast p1, Ljava/io/DataInputStream;

    if-nez v0, :cond_cube

    iget v0, p0, Lb/c;->c:I

    invoke-static {p1, v0}, Lapp/twistcubee/tree/TreeIO;->readCheckpoints(Ljava/io/DataInputStream;I)Ljava/util/List;

    move-result-object v0

    return-object v0

    :cond_cube
    const-string v0, "inp"

    invoke-static {p1, v0}, Lp/c;->d(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-virtual {p1}, Ljava/io/DataInputStream;->readInt()I

    move-result v0

    const v1, 0x43334d44

    if-eq v0, v1, :cond_c1

    const/4 v0, 0x0

    return-object v0

    :cond_c1
    invoke-virtual {p1}, Ljava/io/DataInputStream;->readInt()I

    move-result v0

    const/4 v1, 0x1

    if-eq v0, v1, :cond_c2

    const/4 v1, 0x2

    if-eq v0, v1, :cond_c2

    const/4 v0, 0x0

    return-object v0

    :cond_c2
    iget-object v1, p0, Lb/c;->b:Lb/e;

    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    iget v1, p0, Lb/c;->c:I

    invoke-static {p1, v1, v0}, Lb/e;->f(Ljava/io/DataInputStream;II)Lb/a;

    move-result-object v0

    return-object v0
.end method'''
s = s[:start] + new_method + s[end:]
wr(p, s)
print('[ok] b/c reader dispatch')

# 4. a/q writer -> TreeIO ----------------------------------------------------
p = 'a/q.smali'
s = rd(p)
start = s.index('.method public final run()V')
end = s.index('.end method', start) + len('.end method')
new_run = '''.method public final run()V
    .locals 3

    iget-object v0, p0, La/q;->a:Lapp/twistcubee/MainActivity;

    iget-object v1, v0, Lapp/twistcubee/MainActivity;->e:Lb/e;

    if-eqz v1, :cond_qnull

    iget-object v1, v1, Lb/e;->a:Ljava/lang/Object;

    check-cast v1, Ljava/io/File;

    iget v2, p0, La/q;->b:I

    iget-object v0, p0, La/q;->c:Ljava/util/List;

    invoke-static {v1, v2, v0}, Lapp/twistcubee/tree/TreeIO;->writeCheckpoints(Ljava/io/File;ILjava/util/List;)V

    return-void

    :cond_qnull
    return-void
.end method'''
s = s[:start] + new_run + s[end:]
wr(p, s)
print('[ok] a/q writer')

# 5. a/x checkpoints panel -> TreePanel --------------------------------------
p = 'a/x.smali'
s = rd(p)
if 'TreePanel;->buildCheckpoints' not in s:
    start_s = '    .line 238\n    :pswitch_3\n'
    end_s = '\n    nop\n\n    :pswitch_data_0\n'
    i = s.index(start_s)
    j = s.index(end_s, i)
    block = [
        '    .line 238',
        '    :pswitch_3',
        '    move-object/from16 v0, p1',
        '',
        '    check-cast v0, Landroid/widget/LinearLayout;',
        '',
        '    move-object/from16 v2, p1',
        '',
        '    check-cast v2, Landroid/widget/LinearLayout;',
        '',
        '    move-object/from16 v3, p0',
        '',
        '    iget-object v3, v3, La/x;->b:Ljava/lang/Object;',
        '',
        '    check-cast v3, Lapp/twistcubee/MainActivity;',
        '',
        '    invoke-static {v3, v2}, Lapp/twistcubee/tree/TreePanel;->buildCheckpoints(Lapp/twistcubee/MainActivity;Landroid/widget/LinearLayout;)V',
        '',
        '    sget-object v0, Li/d;->c:Li/d;',
        '',
        '    return-object v0',
        '',
    ]
    s = s[:i] + '\n'.join(block) + s[j:]
    wr(p, s)
print('[ok] a/x tree panel hook')

# 6. a/j save button -> TreeManager.saveCheckpoint ---------------------------
p = 'a/j.smali'
s = rd(p)
start = s.index('.method private final a(Landroid/view/View;)V')
end = s.index('.end method', start) + len('.end method')
new_save = '''.method private final a(Landroid/view/View;)V
    .locals 2

    iget-object v0, p0, La/j;->b:Landroid/view/KeyEvent$Callback;

    check-cast v0, Lapp/twistcubee/MainActivity;

    invoke-static {v0}, Lapp/twistcubee/tree/TreeManager;->saveCheckpoint(Lapp/twistcubee/MainActivity;)V

    return-void
.end method'''
s = s[:start] + new_save + s[end:]
wr(p, s)
print('[ok] a/j save hook')

# 7. c/e: curNode maintenance on load / new scramble -------------------------
p = 'c/e.smali'
s = rd(p)
if 'MainActivity;->curNode:I' not in s:
    # n(int, b.a): set curNode from the loaded record (or 0)
    old = '.method public final n(ILb/a;)V\n    .locals 9\n'
    new = old + '''
    iget-object v0, p0, Lc/e;->a:Lapp/twistcubee/MainActivity;

    if-eqz p2, :tree_zero_n

    iget v1, p2, Lb/a;->a:I

    if-ne v1, p1, :tree_zero_n

    iget v1, p2, Lb/a;->l:I

    goto :tree_set_n

    :tree_zero_n
    const/4 v1, 0x0

    :tree_set_n
    iput v1, v0, Lapp/twistcubee/MainActivity;->curNode:I
'''
    s = rep_once(s, old, new, 'c/e.n curNode')
    # o(): brand new scramble -> root

    old2 = '.method public final o()V\n    .locals 16\n\n    .line 1\n    move-object/from16 v1, p0\n'
    new2 = old2 + '''
    iget-object v0, v1, Lc/e;->a:Lapp/twistcubee/MainActivity;

    const/4 v2, 0x0

    iput v2, v0, Lapp/twistcubee/MainActivity;->curNode:I
'''
    s = rep_once(s, old2, new2, 'c/e.o curNode reset')
    wr(p, s)
print('[ok] c/e curNode hooks')
print('ALL PATCHES APPLIED')
