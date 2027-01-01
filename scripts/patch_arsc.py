#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Replace default-locale UI strings in resources.arsc with Chinese (in-place string pool rebuild)."""
import json, struct, zipfile, importlib.util, sys, os

APK = sys.argv[1] if len(sys.argv) > 1 else 'base.apk'
OUT = 'build/resources.arsc'

spec = importlib.util.spec_from_file_location('t', os.path.join(os.path.dirname(os.path.abspath(__file__)), 'zh_strings.py'))
m = importlib.util.module_from_spec(spec)
spec.loader.exec_module(m)
T = m.T

d = zipfile.ZipFile(APK).read('resources.arsc')
ttype, ths, tsize = struct.unpack_from('<HHI', d, 0)
assert ttype == 0x0002 and ths == 12 and tsize == len(d), (hex(ttype), ths, tsize, len(d))

# first chunk: global string pool
off = 12
ptype, phs, psize = struct.unpack_from('<HHI', d, off)
assert ptype == 0x0001, hex(ptype)
cnt, style_cnt, flags, str_start, style_start = struct.unpack_from('<IIIII', d, off + 8)
assert flags == 0x100 and style_cnt == 0, (hex(flags), style_cnt)

# decode
pos = off + str_start
strings = []
for i in range(cnt):
    ln = d[pos]; pos += 1
    if ln & 0x80:
        ln = ((ln & 0x7f) << 8) | d[pos]; pos += 1
    ln2 = d[pos]; pos += 1
    if ln2 & 0x80:
        ln2 = ((ln2 & 0x7f) << 8) | d[pos]; pos += 1
    raw = d[pos:pos + ln2]; pos += ln2 + 1
    strings.append(raw.decode('utf-8'))
assert len(strings) == 334
for i, zh in T.items():
    assert 0 <= i < len(strings)
    strings[i] = zh

def enc_len(n):
    if n > 0x7f:
        return bytes([0x80 | (n >> 8), n & 0xff])
    return bytes([n])

data = bytearray()
offsets = []
for s in strings:
    offsets.append(len(data))
    b = s.encode('utf-8')
    u16 = len(s.encode('utf-16-le')) // 2
    data += enc_len(u16) + enc_len(len(b)) + b + b'\x00'

new_cnt = len(strings)
while len(data) % 4:
    data.append(0)
str_start_new = 28 + 4 * new_cnt
pool_size = str_start_new + len(data)
hdr = struct.pack('<HHIIIIII', 0x0001, 28, pool_size, new_cnt, 0, 0x100, str_start_new, 0)
offs = b''.join(struct.pack('<I', o) for o in offsets)
new_pool = hdr + offs + bytes(data)

rest = d[off + psize:]
new_arsc = bytearray(d[:12])
struct.pack_into('<I', new_arsc, 4, 12 + len(new_pool) + len(rest))
new_arsc += new_pool + rest
open(OUT, 'wb').write(new_arsc)
print('arsc patched:', len(d), '->', len(new_arsc), 'pool count', new_cnt)
