#!/usr/bin/env python3
"""يجمع الواجهة في ملف واحد + version.json، ولو طلبت --apk يبني ويوقّع الـ APK."""
import re,json,base64,hashlib,subprocess,sys,os,shutil,glob
R=os.path.dirname(os.path.abspath(__file__)); rd=lambda p:open(f'{R}/{p}',encoding='utf8').read()
v=json.loads(rd('version.json')); css,js,html=rd('ui/style.css'),rd('ui/app.js').replace('/*PARTY*/',rd('ui/party.js')).replace('/*SONGS*/',rd('ui/songs.js')),rd('ui/index.src.html')
b64=lambda n:'data:font/woff2;base64,'+base64.b64encode(open(f'{R}/node_modules/@fontsource-variable/alexandria/files/alexandria-{n}-wght-normal.woff2','rb').read()).decode()
def icon(n):
    s=rd(f'node_modules/lucide-static/icons/{n}.svg'); return re.sub(r'\s+',' ',re.search(r'<svg[^>]*>(.*)</svg>',s,re.S).group(1)).strip()
names=set(re.findall(r"'([a-z][a-z0-9-]*)'",js))|set(re.findall(r'__I:([a-z0-9-]+)__',html))
icons={n:icon(n) for n in sorted(names) if os.path.exists(f'{R}/node_modules/lucide-static/icons/{n}.svg')}
html=re.sub(r'__I:([a-z0-9-]+)__',lambda m:f'<svg class="i" viewBox="0 0 24 24" aria-hidden="true">{icons[m[1]]}</svg>',html)
css=css.replace('__FONT_AR__',b64('arabic')).replace('__FONT_LA__',b64('latin'))
for k,x in {'__CSS__':css,'__ICONS__':json.dumps(icons),'__VERSION__':json.dumps(v['name']),'__BUILD__':str(v['build']),'__NOTES__':json.dumps(v['notes'],ensure_ascii=False),'__JS__':js}.items(): html=html.replace(k,x)
os.makedirs(f'{R}/docs',exist_ok=True); open(f'{R}/docs/index.html','w',encoding='utf8').write(html)
v['sha256']=hashlib.sha256(html.encode()).hexdigest(); v['apk']='https://ziadjksi-creator.github.io/watar/watar.apk'
json.dump(v,open(f'{R}/docs/version.json','w',encoding='utf8'),ensure_ascii=False,indent=1); open(f'{R}/docs/.nojekyll','w').close()
print('ui',len(html)//1024,'KB build',v['build'])
if '--apk' in sys.argv:
    A=f'{R}/android'; J=os.environ.get('ANDROID_JAR','/home/claude/tools/plat/android-34/android.jar'); env={k:x for k,x in os.environ.items() if 'JAVA' not in k or k=='JAVA_HOME'}
    sh=lambda c:subprocess.run(c,shell=True,check=True,cwd=A,env=env)
    shutil.rmtree(f'{A}/out',ignore_errors=True); os.makedirs(f'{A}/out/cls'); os.makedirs(f'{A}/gen',exist_ok=True); os.makedirs(f'{A}/assets',exist_ok=True)
    for f in ('index.html','version.json'): shutil.copy(f'{R}/docs/{f}',f'{A}/assets/{f}')
    sh(f'aapt package -f -m -J gen -M AndroidManifest.xml -S res -A assets -I {J} -0 arsc -F out/u.apk')
    sh(f'javac -nowarn -Xlint:-options -source 8 -target 8 -bootclasspath {J} -d out/cls $(find src gen -name "*.java")')
    sh('dalvik-exchange --dex --min-sdk-version=26 --output=out/classes.dex out/cls && cd out && aapt add -f u.apk classes.dex >/dev/null && zipalign -f -p 4 u.apk a.apk')
    ks=os.environ.get('WATAR_KS',f'{R}/../watar-signing/watar.jks'); pw=open(os.path.join(os.path.dirname(ks),'pass.txt')).read().strip()
    sh(f'apksigner sign --ks "{ks}" --ks-pass pass:{pw} --out out/watar.apk out/a.apk'); shutil.copy(f'{A}/out/watar.apk',f'{R}/docs/watar.apk'); print('apk',os.path.getsize(f'{R}/docs/watar.apk')//1024,'KB')
