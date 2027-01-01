#!/usr/bin/env python3
"""v2: bottom move-tree bar hooks (runs after patch_smali.py)."""
import io
ROOT = 'work/smali/'

def rd(p): return io.open(ROOT+p, encoding='utf-8').read()
def wr(p, s): io.open(ROOT+p, 'w', encoding='utf-8').write(s)

# 1) c.e.i(): call TreeManager.afterMove at every exit
p = 'c/e.smali'
s = rd(p)
i = s.index('.method public final i()V')
end = s.index('.end method', i)
m = s[i:end]
if 'afterMove' not in m:
    old = '    :cond_b\n    return-void\n'
    assert m.count(old) == 1, m.count(old)
    m = m.replace(old, '    :cond_b\n\n    invoke-static {p0}, Lapp/twistcubee/tree/TreeManager;->afterMove(Lc/e;)V\n\n    return-void\n')
    s = s[:i] + m + s[end:]
    wr(p, s)
print('[ok] c/e.i afterMove')

# 2) MainActivity.b(): install bottom bar
p = 'app/twistcubee/MainActivity.smali'
s = rd(p)
i = s.index('.method public final b()V')
end = s.index('.end method', i)
m = s[i:end]
if 'TreeBar;->install' not in m:
    old = '    move-object/from16 v1, p0\n'
    assert m.count(old) >= 1
    m = m.replace(old, old + '\n    invoke-static {v1}, Lapp/twistcubee/tree/TreeBar;->install(Lapp/twistcubee/MainActivity;)V\n', 1)
    s = s[:i] + m + s[end:]
    wr(p, s)
print('[ok] MainActivity.b TreeBar.install')

# 3) c.e.n(): refresh bar after curNode update
p = 'c/e.smali'
s = rd(p)
i = s.index('.method public final n(ILb/a;)V')
end = s.index('.end method', i)
m = s[i:end]
if 'TreeBar;->refresh' not in m:
    old = '    iput v1, v0, Lapp/twistcubee/MainActivity;->curNode:I\n'
    assert m.count(old) == 1
    m = m.replace(old, old + '\n    invoke-static {v0}, Lapp/twistcubee/tree/TreeBar;->refresh(Lapp/twistcubee/MainActivity;)V\n')
    s = s[:i] + m + s[end:]
    wr(p, s)
print('[ok] c/e.n TreeBar.refresh')

# 4) c.e.o(): refresh bar after reset
p = 'c/e.smali'
s = rd(p)
i = s.index('.method public final o()V')
end = s.index('.end method', i)
m = s[i:end]
if 'TreeBar;->refresh' not in m:
    old = '    iput v2, v0, Lapp/twistcubee/MainActivity;->curNode:I\n'
    assert m.count(old) == 1
    m = m.replace(old, old + '\n    invoke-static {v0}, Lapp/twistcubee/tree/TreeBar;->refresh(Lapp/twistcubee/MainActivity;)V\n')
    s = s[:i] + m + s[end:]
    wr(p, s)
print('[ok] c/e.o TreeBar.refresh')

# 5) MainActivity.b(): the Checkpoints button (MainActivity.I) stays visible regardless of
#    d(j0).isEmpty() — the button is now the permanent 存档 entry.
p = 'app/twistcubee/MainActivity.smali'
s = rd(p)
old = '    :goto_7\n    invoke-virtual {v0, v6}, Landroid/view/View;->setVisibility(I)V\n'
if '    :goto_7\n    const/4 v6, 0x0\n' not in s:
    assert s.count(old) == 1, s.count(old)
    s = s.replace(old, '    :goto_7\n    const/4 v6, 0x0\n    invoke-virtual {v0, v6}, Landroid/view/View;->setVisibility(I)V\n')
    wr(p, s)
print('[ok] MainActivity.b forced checkpoints button visible')


# 6) MainActivity.F(): sync the extra 自由练习 button visibility after menu labels refresh
p = 'app/twistcubee/MainActivity.smali'
s = rd(p)
if 'syncFreePlay' not in s:
    i = s.index('.method public final F()V')
    e = s.index('.end method', i)
    m = s[i:e]
    old = '    return-void\n'
    assert m.count(old) == 1, m.count(old)
    m = m.replace(old, '    invoke-static {p0}, Lapp/twistcubee/tree/TreeManager;->syncFreePlay(Lapp/twistcubee/MainActivity;)V\n\n' + old)
    s = s[:i] + m + s[e:]
    wr(p, s)
print('[ok] MainActivity.F syncFreePlay')


# 7) a/x: the old X (Twitter) row becomes Julian-Cove's GitHub row (中文树版)
p = 'a/x.smali'
s = rd(p)
if 'github.com/' in s and 'const-string v10, "@"' in s:
    s = s.replace('    const-string v10, "@"\n', '    const-string v10, "github.com/"\n', 1)
    s = s.replace('    const-string v13, "https://x.com/"\n', '    const-string v13, "https://github.com/"\n', 1)
    s = s.replace('    const v13, 0x7f04002f\n', '    const v13, 0x7f04001f\n', 1)
    wr(p, s)
print('[ok] a/x my GitHub row')

print('V2 PATCHES APPLIED')
