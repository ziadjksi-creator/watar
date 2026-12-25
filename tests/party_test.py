"""نسمع سوا: موبايلين وهميين، ساعتهم مختلفة وتحميلهم مختلف، على خادم رسايل محلي (8790). لازم docs على 8791."""
src=open('/home/claude/watar/tests/ui_test.py').read().split('with sync_playwright()')[0]; exec(src)
exec(open('/home/claude/watar/tests/yt_test.py').read().split('\nwith sync_playwright()')[0].split('exec(src)',1)[1])
import time
SONG=os.urandom(3_300_017)
NAT='''(()=>{const RD=Date.now.bind(Date);window.RD=RD;const SK=%d,LAT=%d;Date.now=()=>RD()+SK;window.PBROKERS=['ws://127.0.0.1:8790'];const LIB=%s;let q=[],s={i:-1,id:'',pos:0,dur:0,play:false,buf:false,sleep:0,qv:0},t0=0,tk=0;window.LOG=[];window.FILES={};window.STALL=0;
const np=()=>s.play&&!s.buf?s.pos+RD()-t0:s.pos;window.NPOS=()=>({p:np(),r:RD(),play:s.play&&!s.buf,id:s.id,want:s.play});
const e=(n,d)=>setTimeout(()=>window.__n&&window.__n(n,d),12);const ps=()=>e('state',{...s,pos:Math.round(np())});const set=(o)=>{s={...s,pos:np(),...o};t0=RD()};
const load=(i,p,pl)=>{const t=q[i];if(!t)return;const k=++tk;if(t.url.startsWith('party:')&&!FILES[t.id]){LOG.push('MISSING '+t.id);e('playerr',t.t);return}s={...s,i,id:t.id,pos:p,dur:(t.dur||40)*1000,play:pl,buf:true};t0=RD();ps();setTimeout(()=>{if(k!==tk)return;s.buf=false;t0=RD();ps()},t.url.startsWith('http')?LAT:60)};
setInterval(()=>{if(s.play&&!s.buf&&np()>=s.dur){if(s.i+1<q.length)load(s.i+1,0,true);else{s.pos=s.dur;s.play=false;ps()}}},50);setInterval(()=>{if(s.play)ps()},1000);
window.N={info:()=>JSON.stringify({shell:%d,build:15,audio:true,sdk:34,ins:{t:32,b:20}}),booted(){},queue:()=>JSON.stringify(q),askQueue(){e('queue',q)},setQueue(j,i,p,pl){q=JSON.parse(j);load(i,p,pl)},updateQueue(j,i){q=JSON.parse(j);s.i=i;ps()},cmd(n,v){LOG.push(n+':'+Math.round(v));if(n==='play')set({play:true});if(n==='pause')set({play:false});if(n==='next')return load((s.i+1)%%q.length,0,true);if(n==='prev')return load(Math.max(0,s.i-1),0,true);if(n==='jump')return load(v,0,true);if(n==='seek'){const b=s.play;set({pos:v,buf:b});s.pos=v;const k=tk;if(b)setTimeout(()=>{if(k!==tk)return;s.buf=false;t0=RD();ps()},(q[s.i]||{url:''}).url.startsWith('http')?LAT/3:40)}ps()},settings(){},scan(){e('library',LIB)},scanIf(){e('library',LIB)},http(id,u){fetch(u).then(r=>r.text()).then(b=>e('http',{id,body:b}),x=>e('http',{id,err:'x'}))},plays:()=>'[]',openUrl:u=>LOG.push('open '+u),share:t=>{window.SHARED=t},haptic(){},slow:()=>'',undownload(){},download(){},checkUpdate(){},applyUpdate(){},
put(id,b,f,l){FILES[id+'~']=(f?'':FILES[id+'~']||'')+atob(b);if(l)FILES[id]=FILES[id+'~'];return true},putClear(){FILES={}}};window.stall=ms=>{set({buf:true});s.buf=true;ps();setTimeout(()=>{t0=RD();s.buf=false;ps()},ms)};window.extPause=()=>{set({play:false});ps()}})();'''
mk=lambda n,t,ar,d:{'id':f'l:{n}','src':'local','t':t,'ar':ar,'al':'','dur':d,'add':1,'n':1,'dir':'Music','art':f'/art/{n}','url':f'content://media/external/audio/media/{n}'}
LA=[mk(1,'أغنيتي','عمر',200),mk(2,'مشتركة','Hany',180),mk(3,'تانية','عمر',190)]; LB=[mk(77,'مشتركة','Hany',181),mk(78,'بتاعة ب','سارة',150)]
songs=[]
def rt2(r):
    u=r.request.url
    if '/song?' in u: songs.append(u); return r.fulfill(body=SONG,content_type='application/octet-stream')
    if '/art/' in u: return r.fulfill(body=png((200,70,60)),content_type='image/png')
    return rt(r)
with sync_playwright() as p:
    b=p.chromium.launch(args=['--autoplay-policy=no-user-gesture-required','--disable-features=WebRtcHideLocalIpsWithMdns'])
    def ph(skew,lat,L,shell=4,hsh=''):
        c=b.new_context(viewport={'width':390,'height':844},device_scale_factor=2,has_touch=True,is_mobile=True,locale='ar-EG'); c.route('**/*',rt2); g=c.new_page(); g.errs=[]; g.on('pageerror',lambda e:g.errs.append(str(e))); g.on('console',lambda m:g.errs.append(m.text) if m.text.startswith('party') else None); g.add_init_script(NAT%(skew,lat,json.dumps(L,ensure_ascii=False),shell)); g.goto('http://127.0.0.1:8791/index.html'+hsh); g.wait_for_timeout(600); g.evaluate("N.scan()"); return g
    A=ph(0,350,LA); B=ph(7000,1100,LB); W=lambda t:A.wait_for_timeout(t)
    A.evaluate("LS.s('pname','زياد');act('party')"); W(200); A.screenshot(path=SH+'p1.png'); A.locator('[data-a=pnew]').tap(); W(900); A.locator('[data-a=pshare]').tap(); W(100); inv=A.evaluate('SHARED'); code=A.evaluate('G.code'); ok(code in inv,'الدعوة فيها الكود')
    B.evaluate("LS.s('pname','أحمد');act('party')"); W(200); B.fill('#pcd','XX'); B.locator('[data-a=pjoin]').tap(); W(100); ok(not B.evaluate('G.on'),'كود غلط مرفوض'); B.evaluate("t=>{$('#pcd').value=t}",inv.replace('\n',' ')); B.locator('[data-a=pjoin]').tap(); W(2500)
    ok(A.evaluate("Object.values(G.peers).map(p=>p.name).join()")=='أحمد' and B.evaluate("Object.values(G.peers).map(p=>p.name).join()")=='زياد','الاتنين شايفين بعض')
    def diff():
        a=A.evaluate('NPOS()'); x=B.evaluate('NPOS()'); return a,x,(x['p']-x['r'])-(a['p']-a['r'])
    def same(m,tol=400,w=0):
        W(w); a,x,d=diff(); ia,ib=A.evaluate('sid(cur())'),B.evaluate('sid(cur())'); ok(ia==ib and a['play'] and x['play'] and abs(d)<tol,f'{m} (فرق {d:.0f}ms)')
    A.evaluate("playList(mapAu(%s).map(t=>({...t,dur:200})),0,'x')"%json.dumps(au[:6])); same('أغنية أونلاين عند الاتنين',500,9000); W(7000); same('بعد شوية أدق',350)
    B.evaluate('toggle()'); W(700); ok(not A.evaluate('NPOS().want') and not B.evaluate('NPOS().want'),'ب وقّف، وقفت عند أ'); W(3500); ok(not A.evaluate('NPOS().want') and not B.evaluate('NPOS().want'),'فضلت واقفة'); d=diff(); ok(abs(d[0]['p']-d[1]['p'])<700,'نفس مكان الوقفة'); A.evaluate('toggle()'); same('أ كمّل',500,7000)
    B.evaluate('step(1)'); same('ب غيّر الأغنية',500,9000); ok(A.evaluate('cur().id')=='a:T1','أ راح لنفس الأغنية')
    A.evaluate("st.pos=90000;stAt=performance.now();P.cmd('seek',90000)"); W(1500); ok(B.evaluate('NPOS().p')>88000,'أ قدّم، ب اتقدّم'); same('بعد التقديم',500,7000)
    A.evaluate("stall(4000)"); same('أ نتّه وقف 4 ثواني ورجع لحق',500,11000); ok(B.evaluate('NPOS().p')>105000,'ب ما اتقطعش')
    n0=A.evaluate('G.S.n'); W(9000); ok(A.evaluate('G.S.n')==n0 and B.evaluate('G.S.n')==n0,'مفيش رسايل رايحة جاية من غير سبب'); 
    A.evaluate("extPause()"); W(1500); ok(not B.evaluate('NPOS().want'),'وقفة من شاشة القفل بتوصل')
    # متخزنة: نسخة مشتركة
    A.evaluate("playList(lib.filter(t=>t.id==='l:2'),0,'x')"); W(5000); ok(B.evaluate('NPOS().id')=='l:77' and not songs,'أغنية عند الاتنين: كل واحد من نسخته من غير بعت'); same('متزامنين من نسختين',400,3000)
    # متخزنة عند أ بس
    A.evaluate("playList([lib[0],lib[2]],0,'x')"); W(1200); B.evaluate("act('party')"); W(200); B.screenshot(path=SH+'p2.png'); W(7000); ok(B.evaluate("FILES['p:'+Object.keys(G.peers)[0]+':l:1'].length")==len(SONG),'الملف وصل كامل'); same('متخزنة اتبعتت وبدأوا سوا',400,3000); ok(A.evaluate('NPOS().p')<13000,f"بدأت من الأول عندهم {A.evaluate('NPOS().p')}"); ok(B.evaluate("cur().art").startswith('data:image/jpeg'),'الغلاف وصل')
    W(3000); ok(B.evaluate('Q.length')==2 and not B.evaluate("LOG.some(x=>x.startsWith('MISSING'))"),'اللي بعدها اتجهّزت قبل دورها'); B.screenshot(path=SH+'p3.png')
    A.evaluate("st.pos=196000;stAt=performance.now();P.cmd('seek',196000)"); W(9000); same('آخر الأغنية: دخلوا اللي بعدها سوا',500,3000); ok(B.evaluate("cur().t")=='تانية','الأغنية الصح')
    W(1500);     B.evaluate("playList(lib.filter(t=>t.id==='l:78'),0,'x')"); same('ب بعت أغنيته لأ',400,11000); ok(A.evaluate("cur().t")=='بتاعة ب','وصلت أ')
    # الشبكة مانعة المباشر: الطريق الاحتياطي، مع ضياع ربع الحتت
    for g in(A,B): g.evaluate("for(const f in G.pc)gDrop(f);window.RTCPeerConnection=class extends EventTarget{createDataChannel(){return{}}async setLocalDescription(){this.localDescription={sdp:'x'}}async setRemoteDescription(){}get iceGatheringState(){return'complete'}close(){}};gServe=(o=>{const s=gServe;let k=0;return x=>{if(++k%4===0)return;return s(x)}})();0")
    B.evaluate("FILES={};G.files={}"); n=len(songs); A.evaluate("playList([lib[2],lib[0]],0,'x')"); t0=time.time()
    while time.time()-t0<70 and B.evaluate("(FILES['p:'+Object.keys(G.peers)[0]+':l:3']||'').length")!=len(SONG): W(500)
    import hashlib; h=lambda k:hashlib.sha1(B.evaluate("k=>btoa(FILES['p:'+Object.keys(G.peers)[0]+':'+k]||'')",k).encode()).hexdigest(); ref=hashlib.sha1(__import__('base64').b64encode(SONG)).hexdigest()
    ok(h('l:3')==ref,f'مباشر ممنوع: الملف وصل سليم بايت بايت ({time.time()-t0:.0f}ث)'); same('وبدأوا سوا',400,3500); W(30000); ok(h('l:1')==ref,'اللي بعدها وصلت كمان من الطريق الاحتياطي'); ok(A.evaluate('Object.keys(G.tx).length')==0 and B.evaluate('Object.keys(G.rx).length')==0,'مفيش بواقي')
    # يوتيوب
    A.evaluate("go({v:'gym'})"); W(300); A.evaluate("act('gs',undefined,document.querySelector('[data-n=\"Stronger\"]'))"); W(3500); ok(B.evaluate("Y.on&&Y.q[Y.i].t")=='Stronger' and not B.evaluate('st.play'),'فيديو يوتيوب بيفتح عند التاني'); W(4000); d=A.evaluate('yPos()')-B.evaluate('yPos()'); ok(abs(d)<1300,f'الفيديو متزامن {d:.0f}ms'); B.evaluate("ytStep(1)"); W(2500); ok(A.evaluate("Y.q[Y.i].t")=='Power','تغيير الفيديو'); W(1500); A.evaluate("act('ypp')"); W(1500); ok(B.evaluate('Y.s')==2 and A.evaluate('Y.s')==2,'وقفة الفيديو'); W(2500); ok(B.evaluate('Y.s')==2,'فضل واقف')
    A.evaluate("playList(mapAu(%s).map(t=>({...t,dur:200})),2,'x')"%json.dumps(au[:6])); same('رجعوا من الفيديو لأغنية',500,9000); ok(not B.evaluate('Y.on'),'الفيديو اتقفل عنده')
    # إعادة فتح التطبيق عند ب
    B.reload(); W(600); B.evaluate("N.scan()"); W(8000); same('ب قفل وفتح ورجع لوحده',500,5000)
    # حد غريب بكود تاني
    C=ph(0,300,[]); C.evaluate("gStart('AAAAA-BBBBB')"); W(3000); ok(C.evaluate('gN()')==0,'كود تاني ما بيشوفش حاجة')
    # أساسي قديم
    D=ph(-3000,500,[],3); D.evaluate("gStart('%s')"%code); W(5000); ok(D.evaluate("sid(cur())")==A.evaluate("sid(cur())"),'نسخة أساسية قديمة: الأونلاين شغال'); A.evaluate("playList([lib[0]],0,'x')"); W(3500); ok('الأساسية' in D.inner_text('#toast') and D.evaluate('G.wait')!=None,'بيقوله ينزّل الأساسية'); D.evaluate('gLeave()'); W(500)
    B.evaluate('gLeave()'); W(900); ok(A.evaluate('gN()')==0 and not B.evaluate('G.on'),'خروج'); p0=B.evaluate('st.play'); A.evaluate('toggle()'); W(900); ok(B.evaluate('st.play')==p0,'بعد الخروج كل واحد لوحده')
    for g in(A,B,C,D): ok(not g.errs,f'أخطاء {g.errs[:3]}')
    b.close()
print('ALL PASS' if not fails else 'FAILED',fails)
