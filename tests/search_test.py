"""البحث عن أي أغنية أو فنان. لازم docs على 8791."""
S=open('/home/claude/watar/tests/party_test.py').read().split('\nwith sync_playwright()')[0]; exec(S)
def sg(i,t,a,aid): return {'wrapperType':'track','kind':'song','trackId':i,'trackName':t,'artistName':a,'artistId':aid,'trackTimeMillis':240000,'artworkUrl100':f'https://img.test/{i%5}/100x100bb.jpg'}
AD=[sg(11,'تملي معاك','عمرو دياب',7),sg(12,'نور العين','عمرو دياب',7),sg(13,'تملي معاك (Live)','عمرو دياب',7),sg(14,'<b>x</b>','سهى',8)]; ap=[]
def rt3(r):
    u=r.request.url; H={'access-control-allow-origin':'*'}
    if 'itunes.apple.com' in u and 'entity=song' in u:
        ap.append(u)
        if '/lookup' in u: return r.fulfill(json={'results':[{'wrapperType':'artist'}]+AD[:3]+[sg(20+i,f'أغنية {i}','عمرو دياب',7) for i in range(30)]},headers=H)
        if 'stronger' in u.lower(): return r.fulfill(json={'results':[sg(31,'Stronger','Kanye West',9)]},headers=H)
        if 'zzz' in u: return r.fulfill(json={'results':[]},headers=H)
        return r.fulfill(json={'results':AD},headers=H)
    return rt2(r)
with sync_playwright() as p:
    b=p.chromium.launch(args=['--autoplay-policy=no-user-gesture-required'])
    def ph(shell,L=[]):
        c=b.new_context(viewport={'width':390,'height':844},device_scale_factor=2,has_touch=True,is_mobile=True,locale='ar-EG'); c.route('**/*',rt3); g=c.new_page(); g.errs=[]; g.on('pageerror',lambda e:g.errs.append(str(e))); g.add_init_script(NAT%(0,200,json.dumps(L,ensure_ascii=False),shell)+";N.yt=(u,t,f)=>{window.YTU=[u,t,f]};N.ytClose=()=>{window.YTC=1};"); g.goto('http://127.0.0.1:8791/index.html'); g.wait_for_timeout(600); g.evaluate("N.scan()"); g.wait_for_timeout(200); return g
    g=ph(5,[mk(1,'نور العين','عمرو دياب',240)]); E=g.evaluate; W=g.wait_for_timeout; tx=g.inner_text
    E("act('tab','search')"); W(200); g.fill('#q','عمرو دياب'); W(1500); g.screenshot(path=SH+'s1.png'); ok('تملي معاك' in tx('#fa') and 'فنانين' in tx('#fa'),'أغاني وفنانين'); ok(tx('#fa').count('تملي معاك')==1,'من غير تكرار نسخ'); ok(E("document.querySelectorAll('#fa b').length")==0 ,'الأسماء متأمّنة'); ok('على موبايلك' in tx('#fa'),'اللي على الموبايل متعلّم'); ok('country=EG' in ap[0],'العربي من مصر')
    g.locator('#fa [data-a=ap]').nth(1).tap(); W(500); ok(E("cur().id")=='l:1','نسخة الموبايل بتشتغل على طول')
    g.locator('#fa [data-a=ap]').nth(0).tap(); W(300); u=E('YTU'); ok('m.youtube.com/results' in u[0] and not u[2] and u[1]>50,'يوتيوب جوه التطبيق '+str(u[1])); g.screenshot(path=SH+'s2.png')
    ok(E("__back()") and E("YTC")==1 and not E("$('#ys').classList.contains('show')"),'رجوع يقفلها'); g.locator('#fa [data-a=ap]').nth(0).tap(); W(200); E("__n('ytpick',{id:'AAAAAAAAAAA'})"); W(900); ok(E("Y.on&&Y.s===1&&Y.q[0].t")=='تملي معاك' and not E('st.play'),'اختار واشتغلت باسمها'); ok(E("yts[0].k")==11,'اتحفظت'); g.screenshot(path=SH+'s3.png')
    E("ytStop();YTU=null"); g.locator('#fa [data-a=ap]').nth(0).tap(); W(700); ok(E("Y.on") and E("YTU")is None,'تاني مرة على طول'); E("ytStop()")
    g.locator('#fa [data-a=ytq2]').tap(); W(150); E("__n('ytpick',{id:'BBBBBBBBBBB'})"); W(900); ok(E("yts[0].t")=='T BBBBBBBBBBB' and E("$('#yn').textContent")=='T BBBBBBBBBBB','بحث حر: الاسم من الفيديو'); E("ytStop();__n('ytpick',{id:'<bad>'})"); ok(not E('Y.on'),'رقم غلط مرفوض')
    g.fill('#q','stronger'); W(1300); E("YTU=null"); g.locator('#fa [data-a=ap]').first.tap(); W(700); ok('country=US' in ap[-1] and E("Y.q[0].ids[0]")=='PsO6ZnUZI0g','المشاهير على طول من غير اختيار'); E("ytStop()")
    g.fill('#q','https://youtu.be/CCCCCCCCCCC?si=x'); W(900); g.locator('[data-a=ytv]').tap(); W(700); ok(E("Y.on&&Y.q[0].ids[0]")=='CCCCCCCCCCC','لزق لينك'); fr=[f for f in g.frames if 'yt.html' in f.url][0]; E("ytStop()")
    g.fill('#q','عمرو دياب'); W(1300); g.locator('[data-a=apar]').first.tap(); W(900); ok(g.locator('#al .row').count()>=30,'صفحة الفنان'); g.screenshot(path=SH+'s4.png'); E("__back()"); W(300)
    g.fill('#q',''); W(300); g.screenshot(path=SH+'s5.png'); ok('أغاني لقيتها' in tx('#res'),'اللي لقيته قبل كده'); g.locator('[data-a=yts]').tap(); W(300); n=E('yts.length'); g.locator('[data-a=ytsx]').first.tap(); W(200); ok(E('yts.length')==n-1,'شيل'); g.locator('#toast button').tap(); ok(E('yts.length')==n,'رجّع'); g.locator('.fm[data-a=ytsp]').tap(); W(800); ok(E('Y.q.length')==n and E('Y.s')==1,'شغّلهم ورا بعض'); E("ytStop()")
    # مقفولة من صاحبها
    E("ytPlay([{t:'مقفولة',ar:'س',ids:['DDDDDDDDDDD']}],0,'x')"); W(600); [f for f in g.frames if 'yt.html' in f.url][0].evaluate("say('fail',{code:150})"); W(300); g.locator('#toast button').tap(); W(200); u=E('YTU'); ok('watch?v=DDDDDDDDDDD' in u[0] and u[2] and not E('Y.on'),'المقفولة بتفتح في صفحة يوتيوب جوه التطبيق'); E('__back()')
    g.evaluate("act('tab','search')"); g.fill('#q','zzz'); W(1500); ok(g.locator('#fa [data-a=ytq2]').count()==1,'مفيش نتيجة: يوتيوب موجود'); offline['v']=False
    o=ph(4); o.evaluate("act('tab','search')"); o.wait_for_timeout(200); o.fill('#q','عمرو دياب'); o.wait_for_timeout(1300); o.locator('#fa [data-a=ap]').first.tap(); o.wait_for_timeout(200); ok('الأساسية' in o.inner_text('#toast') and o.evaluate("LOG.some(x=>x.startsWith('open https://www.youtube'))"),'أساسي قديم: بيقوله ينزّل')
    ok(not g.errs and not o.errs,f'أخطاء {g.errs[:3]} {o.errs[:3]}'); b.close()
print('ALL PASS' if not fails else 'FAILED',fails)
from PIL import Image
a=[Image.open(SH+f's{i}.png').convert('RGB').resize((390,844)) for i in(1,3,4,5)]; o=Image.new('RGB',(1590,844),'#444')
for k,i in enumerate(a): o.paste(i,(k*400,0))
o.save(SH+'sall.png')
