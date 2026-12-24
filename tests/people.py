"""10 مستخدمين تجريبيين: كل واحد بموبايل وعادات مختلفة، بيدوس على كل حاجة لحد ما يلاقي مشكلة."""
import json,random,sys
src=open('/home/claude/watar/tests/ui_test.py').read().split('with sync_playwright()')[0]; exec(src.replace("sys.exit","0 and sys.exit"))
P=[ # name,w,h,cpu,songs,start tab,set,offline
('سمير: موبايل صغير وخط كبير',320,568,4,200,'home',{'fs':1.4,'is':1.4},0),('منى: بودكاست طول اليوم',390,844,4,0,'pod',{},0),('كريم: 3000 أغنية',412,915,6,3000,'lib',{},0),
('هدى: كتب قبل النوم',360,740,4,20,'book',{'fs':1.2},0),('علي: من غير نت',360,800,4,300,'home',{},1),('نور: بتخصّص كل حاجة',393,852,4,100,'lib',{'lv':'grid'},0),
('ياسر: سواقة وراديو',412,892,4,50,'radio',{},0),('سلمى: خط صغير',430,932,4,80,'search',{'fs':.8,'is':.8},0),('جدو: شاشة عرض',740,360,4,60,'home',{'fs':1.3,'is':1.3},0),('زياد: مستعجل بيدوس بسرعة',384,832,8,800,'home',{},0)]
SKIP={'share','export','import','upd','frz','appset','mshare','mlink','scan','yt','ytq'}
CHK='''()=>{const W=innerWidth,H=innerHeight,bad=[],vis=e=>{const r=e.getBoundingClientRect();return r.width&&r.height&&getComputedStyle(e).visibility!=='hidden'};
const scope=$('#sheet').classList.contains('show')?'#sheet':$('#car').classList.contains('show')?'#car':$('#pl').classList.contains('show')?'#pl':'#view,#dock';
for(const root of $$(scope))for(const e of root.querySelectorAll('button,h1,h2,span,b,input,p')){if(!vis(e)||e.closest('.hs,.chips,svg,.gen,.mix,#ly,canvas'))continue;const r=e.getBoundingClientRect();if(r.right>W+2||r.left<-2)bad.push('خارج الشاشة '+(e.dataset.a||e.className||e.tagName)+' "'+e.textContent.slice(0,24)+'"');
if(e.matches('button')&&(r.height<34||r.width<34)&&!e.closest('#toast'))bad.push('زرار صغير '+(e.dataset.a||'')+' '+Math.round(r.width)+'x'+Math.round(r.height));
if(e.matches('button')&&!e.querySelector('.x')&&e.scrollHeight>e.clientHeight+6&&getComputedStyle(e).overflow!=='hidden'&&e.clientHeight)bad.push('نص طالع من مكانه '+(e.dataset.a||e.tagName)+' "'+e.textContent.slice(0,24)+'"')}
if($('#pl').classList.contains('show')&&scope==='#pl'){for(const q of['.ctl','.ext','#seek','.inf']){const r=$('#pl '+q).getBoundingClientRect();if(r.height&&(r.bottom>H+1||r.top<0))bad.push('المشغّل: '+q+' مقطوع')}const c=$('#cov').getBoundingClientRect(),t=$('#pl .inf').getBoundingClientRect();if(t.top<50)bad.push('المشغّل: الاسم فوق الشاشة')}
if(/undefined|NaN|\\[object/.test(document.body.innerText))bad.push('نص غلط: '+document.body.innerText.match(/.{0,20}(undefined|NaN|\\[object).{0,10}/)[0]);
return [...new Set(bad)]}'''
R={}
def rep(who,k,where): R.setdefault(k,{}).setdefault(where,set()).add(who)
SEED=abs(int(sys.argv[1])); FL=int(sys.argv[1])<0; only=sys.argv[2:] ; steps=130
with sync_playwright() as p:
    b=p.chromium.launch(args=['--autoplay-policy=no-user-gesture-required'])
    for n,(who,w,h,cpu,songs,tab,st,offl) in enumerate(P):
        if only and str(n) not in only: continue
        nm=who.split(':')[0]; random.seed(n+SEED); offline['v']=False
        c=b.new_context(viewport={'width':w,'height':h},device_scale_factor=2,has_touch=True,is_mobile=True,locale='ar-EG'); c.route('**/*',lambda r:r.continue_() if '127.0.0.1' in r.request.url else (r.abort() if FL and random.random()<.35 else r.fulfill(status=503) if FL and random.random()<.1 else route(r))); g=c.new_page(); g.set_default_timeout(8000); acts=[]
        g.on('pageerror',lambda e:rep(nm,'خطأ برمجي: '+str(e)[:120],' > '.join(acts[-3:])))
        g.add_init_script(MOCK%json.dumps(lib[:songs],ensure_ascii=False)); g.goto('http://127.0.0.1:8791/index.html'); g.wait_for_timeout(700)
        g.evaluate("s=>{Object.assign(set,s);LS.s('set',set)}",st); 
        if songs: g.evaluate("N.scan()"); g.wait_for_timeout(300)
        if offl: offline['v']=True; g.evaluate("for(const k in localStorage)if(k.startsWith('w.c.'))localStorage.removeItem(k)")
        g.reload(); g.wait_for_timeout(700)
        if songs and not g.evaluate('lib.length'): g.evaluate("N.scan()"); g.wait_for_timeout(300)
        g.evaluate("t=>act('tab',t)",tab); cd=c.new_cdp_session(g); cd.send('Emulation.setCPUThrottlingRate',{'rate':cpu})
        seen={}; g.evaluate("window.LT=[];new PerformanceObserver(l=>{for(const e of l.getEntries())LT.push(Math.round(e.duration))}).observe({entryTypes:['longtask']})")
        for s in range(steps):
            chk=None
            L=g.evaluate('''()=>{const top=(e)=>{const r=e.getBoundingClientRect(),x=r.left+r.width/2,y=r.top+r.height/2;if(!r.width||x<0||y<0||x>innerWidth||y>innerHeight)return 0;const h=document.elementFromPoint(x,y);return h&&(e.contains(h)||h.contains(e))};return $$('[data-a]').map((e,i)=>[i,e.dataset.a,e.dataset.x||'',top(e)]).filter(x=>x[3])}''')
            L=[x for x in L if x[1] not in SKIP]; r=random.random()
            if r<.10 or not L:
                acts.append('رجوع'); g.evaluate('__back()')
            elif r<.22: acts.append('نزول'); g.evaluate("$('#view').scrollTop+=innerHeight*.8")
            else:
                m=min(seen.get(x[1]+x[2][:9],0) for x in L); x=random.choice([x for x in L if seen.get(x[1]+x[2][:9],0)==m]); seen[x[1]+x[2][:9]]=m+1; acts.append(x[1]+(':'+x[2][:18] if x[2] else ''))
                g.evaluate("LT.length=0"); d=g.evaluate('''([i,a])=>new Promise(f=>{const e=$$('[data-a]')[i];if(!e||e.dataset.a!==a)return f(-1);window.MU=0;window.MO&&MO.disconnect();window.MO=new MutationObserver(l=>MU+=l.length);MO.observe(document.body,{subtree:true,childList:true,attributes:true,characterData:true});window.L0=LOG.length;const t=performance.now();e.click();requestAnimationFrame(()=>setTimeout(()=>f(performance.now()-t),0))})''',[x[0],x[1]]); chk=(x[1],x[2])
                if d<0: chk=None
                if d>400: rep(nm,f'بطء بعد الضغطة على {x[1]}',f'{round(d)}ms {here if 0 else ""}')
            g.wait_for_timeout(60 if nm=='زياد' else 330)
            if chk and nm!='زياد' and g.evaluate('MU===0&&LOG.length===L0'): rep(nm,'زرار ما بيعملش حاجة: '+chk[0]+' '+chk[1][:14],'')
            if nm!='زياد' or s%5==0:
                if nm=='زياد': g.wait_for_timeout(350)
                wh=g.evaluate("(document.querySelector('#sheet.show')?'نافذة ':'')+(document.querySelector('#car.show')?'سواقة ':'')+(document.querySelector('#pl.show')?'مشغّل ':'')+here().v+(here().g?':'+here().g:'')+(here().s?':'+here().s:'')")
                for z in g.evaluate(CHK): rep(nm,z,wh)
                lt=g.evaluate("Math.max(0,...LT)")
                if lt>450: rep(nm,'تجميد طويل',f'{lt}ms بعد {acts[-1]} في {wh}')
        for _ in range(12): g.evaluate('__back()'); g.wait_for_timeout(120)
        if g.evaluate("tab!=='home'||stacks.home.length>1||!!document.querySelector('#sheet.show,#pl.show,#car.show')"): rep(nm,'زرار الرجوع ما وصّلش للرئيسية',g.evaluate('JSON.stringify([tab,here()])')[:120])
        g.evaluate("closeSheet();act('tab','home')"); g.wait_for_timeout(500); g.screenshot(path=SH+f'p{n}.png'); print(who,'| خطوات',steps,'| أزرار مختلفة',len(seen),flush=True); c.close()
    b.close()
print('\n== المشاكل',len(R))
for k,v in sorted(R.items(),key=lambda x:-sum(len(q) for q in x[1].values())): print('-',k,'|',' ; '.join(f"{a} ({'، '.join(sorted(q))})" for a,q in list(v.items())[:4]))
