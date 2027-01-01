#!/usr/bin/env python3
"""Package patched classes.dex + helper classes2.dex + patched resources.arsc into the base APK.

Usage: build_apk.py <base.apk> <out-unsigned.apk>
"""
import os, subprocess, sys, zipfile

BASE = sys.argv[1] if len(sys.argv) > 1 else 'base.apk'
OUT = sys.argv[2] if len(sys.argv) > 2 else 'build/TwistCubee-1.6.7-tree-unsigned.apk'
RAW = 'build/patched-raw.apk'
ALIGNED = 'build/patched-aligned.apk'

os.makedirs('build', exist_ok=True)
zin = zipfile.ZipFile(BASE)
zout = zipfile.ZipFile(RAW, 'w', zipfile.ZIP_DEFLATED)
for item in zin.infolist():
    if item.filename in ('classes.dex', 'classes2.dex'):
        continue
    data = zin.read(item.filename)
    if item.filename == 'resources.arsc' and os.path.exists('build/resources.arsc'):
        data = open('build/resources.arsc', 'rb').read()
    zout.writestr(item, data)
zout.write('build/dexout/classes.dex', 'classes.dex', zipfile.ZIP_DEFLATED)
zout.write('build/dex/classes.dex', 'classes2.dex', zipfile.ZIP_DEFLATED)
zout.close()

subprocess.check_call(['zipalign', '-f', '-p', '4', RAW, ALIGNED])
os.replace(ALIGNED, OUT)
print('built:', OUT, os.path.getsize(OUT))
