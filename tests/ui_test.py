import json,io,wave,math,struct,sys,re
from playwright.sync_api import sync_playwright
SH='/home/claude/shots/'; import os; os.makedirs(SH,exist_ok=True)
def wav(sec,f=220):
    b=io.BytesIO(); w=wave.open(b,'wb'); w.setnchannels(1); w.setsampwidth(2); w.setframerate(8000); w.writeframes(b''.join(struct.pack('<h',int(9000*math.sin(i*f*6.283/8000))) for i in range(int(sec*8000)))); w.close(); return b.getvalue()
W=wav(40)
def png(c):
    from PIL import Image; b=io.BytesIO(); Image.new('RGB',(480,480),c).save(b,'PNG'); return b.getvalue()
names=['Midnight Cairo','Slow Tide','أغنية البحر','Neon Oud <b>x</b>','A Very Long Track Title That Should Be Cut With Dots At The End','Glass','Nile Steps','Amber','Paper Moon','Sahara Drive','Lantern','Soft Static']
au=[{'id':f'T{i}','title':n,'duration':40,'genre':'World','is_streamable':True,'is_stream_gated':i==11,'is_downloadable':i%2==0,'is_download_gated':False,'permalink':'/x/y','artwork':{'480x480':f'https://img.test/{i}/480x480.jpg'} if i%3 else None,'user':{'id':f'U{i%3}','name':['Layla K','Violin Soundscapes','نور'][i%3]},'access':{'stream':True}} for i,n in enumerate(names)]
rb=[{'stationuuid':f's{i}','name':n,'url_resolved':'https://radio.test/a','favicon':'','tags':'arabic,classics','country':'Egypt'} for i,n in enumerate(['إذاعة القرآن الكريم من القاهرة','نجوم إف إم','OM Kalthom','ميجا إف إم','راديو 9090'])]
ia=[{'identifier':f'78_{i}','title':t,'creator':c} for i,(t,c) in enumerate([('Ya Ghadia Alein','Elie Baida & Laure Dackache'),('None legible','Asmahan'),('Bilbakht Kount Afteker','Cheikh Abou El Ela Mohamed'),('Amana Ya Bul Bul','Abdel Qader'),('Raks Waheeda',['A','B'])])]
lrc='\n'.join(f'[00:{i*3:02d}.00] سطر تجريبي رقم {i+1}' for i in range(12))
offline={'v':False}; calls=[]
def route(r):
    u=r.request.url; calls.append(u); H={'access-control-allow-origin':'*'}
    if offline['v']: return r.abort()
    j=lambda d:r.fulfill(json=d,headers=H)
    if 'img.test' in u or 'services/img' in u:
        i=int(re.search(r'(\d+)',u.split('test/')[-1].split('_')[-1]).group(1)); return r.fulfill(body=png([(200,70,60),(40,120,170),(210,150,40),(70,150,90),(130,70,170)][i%5]),content_type='image/png',headers=H)
    if '/stream?' in u or 'radio.test' in u or '/download/' in u: return r.fulfill(body=W,content_type='audio/wav',headers={**H,'accept-ranges':'bytes'})
    if 'api.audius.co' in u: return j({'data':au})
    if 'radio-browser' in u:
        if '//de1.' in u: return r.fulfill(status=503)
        return j(rb)
    if 'advancedsearch' in u: return j({'response':{'docs':ia}})
    if '/metadata/' in u: return j({'result':[{'name':'x.flac'},{'name':'Song A.mp3','format':'VBR MP3','length':'40.1'}]})
    if 'itunes.apple.com' in u:
        pn=['حكايات زمان','بودكاست التاريخ','Learn English Daily','قهوة وكتاب']
        if '/rss/' in u: return j({'feed':{'entry':[{'im:name':{'label':n},'im:artist':{'label':'مذيع'},'im:image':[{'label':'https://img.test/1/55x55bb.png'},{'label':f'https://img.test/{i}/170x170bb.png'}],'id':{'attributes':{'im:id':str(900+i)}}} for i,n in enumerate(pn)]}})
        if '/lookup' in u: return j({'results':[{'wrapperType':'track','kind':'podcast','collectionId':900}]+[{'wrapperType':'podcastEpisode','trackId':5000+i,'trackName':f'الحلقة {30-i}','collectionName':'حكايات زمان','episodeUrl':f'http://ep.test/{i}.mp3','trackTimeMillis':3600000,'releaseDate':'2026-12-1%dT08:00:00Z'%(9-i),'artworkUrl600':'https://img.test/2/600x600bb.jpg'} for i in range(8)]})
        return j({'results':[{'collectionId':900+i,'collectionName':n,'artistName':'مذيع','artworkUrl600':f'https://img.test/{i}/600x600bb.jpg','feedUrl':'x'} for i,n in enumerate(pn[:2])]})
    if 'lrclib' in u: return j([{'duration':40,'syncedLyrics':lrc,'plainLyrics':'x'}])
    if u.startswith('http://127.0.0.1'): return r.continue_()
    return r.abort()
fails=[]
def ok(c,m): print(('ok   ' if c else 'FAIL ')+m); (None if c else fails.append(m))
MOCK='''(()=>{const lib=%s;let q=[],s={i:-1,id:'',pos:0,dur:0,play:false,buf:false,sleep:0,qv:0};window.LOG=[];const e=(n,d)=>setTimeout(()=>window.__n(n,d),5);const ps=()=>e('state',{...s});
const go=(i,p)=>{s={...s,i,id:q[i].id,pos:p||0,dur:q[i].src==='radio'?0:(q[i].dur||40)*1000,play:true};ps()};
window.N=new Proxy({info:()=>JSON.stringify({shell:2,build:1,audio:!!window.GR,sdk:34,ins:{t:32,b:20}}),booted:()=>{LOG.push('booted')},queue:()=>JSON.stringify(q),setQueue:(j,i,p,pl)=>{q=JSON.parse(j);go(i,p)},updateQueue:(j,i)=>{q=JSON.parse(j);s.i=i;ps()},cmd:(n,v)=>{LOG.push(n+':'+v);if(n==='toggle')s.play=!s.play;if(n==='play')s.play=true;if(n==='next')return go((s.i+1)%%q.length);if(n==='prev')return go(Math.max(0,s.i-1));if(n==='jump')return go(v);if(n==='seek')s.pos=v;if(n==='sleep')s.sleep=v;ps()},settings:j=>{LOG.push('settings');window.SET=JSON.parse(j)},scan:()=>e('library',lib),http:(id,u)=>fetch(u).then(r=>{if(!r.ok)throw Error(r.status);return r.text()}).then(b=>e('http',{id,body:b}),x=>e('http',{id,err:String(x)})),plays:()=>'[]',undownload:(id)=>{LOG.push('undownload:'+id)},exportFile:(id)=>{LOG.push('export:'+id);e('exported',{id})},download:(id)=>{if(window.HOLD){e('dl',{id,p:37,done:false,err:null});return}e('dl',{id,p:50,done:false,err:null});setTimeout(()=>e('dl',{id,p:100,done:true,err:null}),200)}},{get:(t,k)=>t[k]||((...a)=>{LOG.push(k+':'+a.join('|').slice(0,80))})})})()'''
lib=[{'id':f'l:{i}','src':'local','t':f'{["ليلة","قمر","Track","شارع","Dream"][i%5]} {i}','ar':['عمر','Hany','','سارة'][i%4],'al':['ألبوم أول','','Best Of'][i%3],'dur':120+i,'add':1000+i,'n':i%12,'dir':['Music','Download','WhatsApp Audio'][i%3],'art':f'/art/{i}','url':f'content://media/external/audio/media/{i}'} for i in range(3000)]
with sync_playwright() as p:
    b=p.chromium.launch(args=['--autoplay-policy=no-user-gesture-required']); 
    def page(native):
        c=b.new_context(viewport={'width':390,'height':844},device_scale_factor=2,has_touch=True,is_mobile=True,locale='ar-EG'); c.route('**/*',route); g=c.new_page(); g.errs=[]; g.on('pageerror',lambda e:g.errs.append(str(e)))
        if native: g.add_init_script(MOCK%json.dumps(lib,ensure_ascii=False))
        g.goto('http://127.0.0.1:8791/index.html'); g.wait_for_timeout(900); print('errs',g.errs[:3]) if g.errs else None; return g
    g=page(True); shot=lambda n:g.screenshot(path=SH+n+'.png'); tx=lambda s:g.inner_text(s)
    A=lambda a,x=None:g.evaluate('([a,x])=>act(a,x)',[a,x])
    ok('booted' in g.evaluate('LOG'),'boot confirmed to native'); shot('01-first')
    ok(g.locator('#s1 .row').count()==11,'gated track hidden, trending shown'); ok(g.locator('#s3 .disc').count()==4,'heritage filters illegible titles'); ok(g.locator('#s2 .st').count()==5,'radio falls back to next server')
    ok(g.evaluate("document.querySelectorAll('#s1 b').length")==0,'remote titles are escaped')
    g.locator('#s1 .row .m').nth(1).click(); g.wait_for_timeout(500); ok(g.evaluate('cur().id')=='a:T1' and g.locator('#mini.show').count()==1,'tap plays the tapped track')
    g.evaluate("$('#view').scrollTop=0"); g.evaluate("render()"); g.wait_for_timeout(600); shot('02-home')
    g.locator('#mini .m').click(); g.wait_for_timeout(900); shot('03-player'); ok(g.evaluate("$('#pl').getBoundingClientRect().top")==0,'player opens')
    bb=g.locator('#str').bounding_box(); g.mouse.move(bb['x']+20,bb['y']+28); g.mouse.down(); g.mouse.move(bb['x']+bb['width']/2,bb['y']+28); g.mouse.up(); g.wait_for_timeout(50)
    sk=[x for x in g.evaluate('LOG') if x.startswith('seek')]; ok(sk and abs(int(sk[-1][5:])-20000)<900,'drag the string seeks '+str(sk[-1:]))
    st=g.locator('#stage').bounding_box(); cx,cy=st['x']+st['width']/2,st['y']+st['height']/2; i0=g.evaluate('st.i')
    g.mouse.move(cx,cy); g.mouse.down(); g.mouse.move(cx-150,cy,steps=6); g.mouse.up(); g.wait_for_timeout(200); ok(g.evaluate('st.i')==i0+1,'swipe art = next')
    g.locator('#bly').click(); g.wait_for_timeout(500); g.evaluate("P.cmd('seek',10000)"); g.wait_for_timeout(900); shot('04-lyrics'); ok('رقم 4' in tx('#ly p.on'),'lyrics follow time: '+tx('#ly p.on')); g.evaluate("act('lyo','0.5');act('lyo','0.5');act('lyo','0.5');act('lyo','0.5');act('lyo','0.5')"); g.wait_for_timeout(200); ok('رقم 5' in tx('#ly p.on'),'lyrics offset'); g.evaluate('__back()'); ok(g.evaluate("$('#pl').classList.contains('show')&&!$('#ly').classList.contains('show')"),'back closes lyrics first')
    g.locator('#pl [data-a=queue]').click(); g.wait_for_timeout(450); shot('05-queue'); q0=g.evaluate('Q.map(x=>x.id)'); h=g.locator('#ql .gh').nth(0).bounding_box(); g.mouse.move(h['x']+20,h['y']+20); g.mouse.down(); g.mouse.move(h['x']+20,h['y']+20+130,steps=8); g.mouse.up(); g.wait_for_timeout(200); q1=g.evaluate('Q.map(x=>x.id)'); i=g.evaluate('st.i'); ok(q1[i+3]==q0[i+1] and sorted(q0)==sorted(q1),'queue drag reorders')
    n=len(q1); g.locator('[data-a=qrm]').first.click(); ok(g.evaluate('Q.length')==n-1,'queue remove'); g.evaluate('__back()'); g.wait_for_timeout(350)
    c0=g.evaluate('cur().id'); A('shuffle'); g.wait_for_timeout(80); ok(g.evaluate('cur().id')==c0 and g.evaluate('new Set(Q.map(x=>x.id)).size')==n-1,'shuffle keeps current, no loss'); A('shuffle'); g.wait_for_timeout(80); ok(g.evaluate('cur().id')==c0,'unshuffle keeps current')
    A('eqsheet'); g.wait_for_timeout(400); A('eqp','باص'); g.wait_for_timeout(300); shot('06-eq'); ok(g.evaluate('SET.eqOn&&SET.eq[0]===7&&SET.pre===-3.5'),'eq preset reaches native')
    e=g.locator('#eqc').bounding_box(); g.mouse.move(e['x']+16,e['y']+40); g.mouse.down(); g.mouse.move(e['x']+16,e['y']+160); g.mouse.up(); g.wait_for_timeout(100); ok(g.evaluate('SET.eq[0]')<0,'eq drag '+str(g.evaluate('SET.eq[0]'))); g.evaluate('__back()')
    A('slp','900000'); g.wait_for_timeout(100); ok('15:00' in tx('#bsl') or '14:5' in tx('#bsl'),'sleep timer label'); A('slpoff')
    A('curlike'); ok(g.evaluate('fav.length')==1,'like'); g.wait_for_timeout(100); g.evaluate('__back()'); g.wait_for_timeout(400); ok(not g.evaluate("$('#pl').classList.contains('show')"),'back closes player')
    A('tab','lib'); g.wait_for_timeout(200); A('scan'); g.wait_for_timeout(500); shot('07-lib'); A('ls','songs'); g.wait_for_timeout(300); shot('08-songs'); r=g.locator('.row').count(); ok(60<=r<200,'3000 songs drawn lazily '+str(r)); g.evaluate("$('#view').scrollTop=1e6"); g.wait_for_timeout(300); ok(g.locator('.row').count()>r,'more on scroll')
    A('ls','artists'); g.wait_for_timeout(100); ok(g.locator('#lb .row').count()==4,'artists grouped'); A('ls','songs'); g.evaluate("$('#view').scrollTop=0"); g.wait_for_timeout(100)
    g.locator('#lb .row .ib').first.click(); g.wait_for_timeout(400); shot('09-menu'); g.locator('[data-a=mpl]').click(); g.wait_for_timeout(500); g.locator('[data-a=mnew]').click(); g.wait_for_timeout(700); g.fill('#askv','سهرة'); g.locator('#askb').click(); g.wait_for_timeout(300); ok(g.evaluate("pls[0].name==='سهرة'&&pls[0].tracks.length===1"),'new playlist from song')
    A('ls','main'); A('pl',g.evaluate('pls[0].id')); g.wait_for_timeout(150); A('pledit',g.evaluate('pls[0].id')); g.wait_for_timeout(300); A('pldel'); g.wait_for_timeout(200); g.locator('#toast button').click(); ok(g.evaluate('pls.length')==1,'delete playlist can be undone')
    A('tab','search'); g.wait_for_timeout(200); shot('10-search'); g.fill('#q','ليله 5'); g.wait_for_timeout(1100); shot('11-results'); ok('ليلة 5' in tx('#res'),'Arabic search ignores ة/ه'); ok('أسطوانات' in tx('#res') and 'إذاعات' in tx('#res'),'all sources searched')
    A('tab','radio'); g.wait_for_timeout(600); shot('12-radio'); g.locator('#rl .row .m').first.click(); g.wait_for_timeout(300); A('player'); g.wait_for_timeout(500); shot('13-radio-player'); ok('بث مباشر' in tx('#seek'),'radio shows live'); g.evaluate('__back()')
    A('tab','home'); A('listof','her'); g.wait_for_timeout(400); g.locator('.row .m').nth(1).click(); g.wait_for_timeout(900); ok(g.evaluate("cur().id==='i:78_2'&&/Song%20A\\.mp3$/.test(cur().url)&&Q.length===4&&Q[st.i].id===cur().id"),'archive resolves then fills queue '+str(g.evaluate('[cur().id,cur().url,Q.length,st.i,set.shuffle]')))
    g.evaluate("P.cmd('jump',3)"); g.wait_for_timeout(150); g.evaluate("P.cmd('seek',30000)"); g.wait_for_timeout(700); ok(g.evaluate('Q.length>=4&&new Set(Q.map(x=>x.id)).size===Q.length'),'autoplay adds no duplicates'); g.evaluate("P.cmd('jump',1)"); g.wait_for_timeout(150)
    g.evaluate("menu(cur())"); g.locator('[data-a=mdl]').click(); g.wait_for_timeout(700); ok(g.evaluate("!!off['i:78_2']"),'offline save recorded')
    g.evaluate("for(let i=0;i<30;i++)addPlay({t:Date.now()-i*4e7,ms:180000,track:lib[i%6]})"); g.evaluate('__back()'); A('stats'); g.wait_for_timeout(300); shot('14-stats'); A('settings'); g.wait_for_timeout(200); shot('15-settings')
    g.evaluate("__n('update',{name:'1.1.0',ready:true})"); g.wait_for_timeout(300); shot('16-update'); g.locator('#toast button').click(); ok(any(x.startswith('applyUpdate') for x in g.evaluate('LOG')),'update button applies')
    g.evaluate("closeSheet();closePl();playList(mapAu(AUD),0,'x')".replace('AUD',json.dumps(au))); g.wait_for_timeout(300); g.evaluate("openPl()"); g.wait_for_timeout(300)
    ok(g.locator('#pdl').is_visible(),'download button in player'); g.evaluate("window.HOLD=1"); g.locator('#pdl').click(); g.wait_for_timeout(150); ok('37%' in tx('#pdl'),'download percent '+tx('#pdl')); shot('33-dl'); g.evaluate("window.HOLD=0"); g.locator('#pdl').click(); g.wait_for_timeout(100); ok(g.evaluate("LOG.includes('undownload:a:T0')&&dl['a:T0']==null"),'tap again cancels')
    g.locator('#pdl').click(); g.wait_for_timeout(500); ok(g.evaluate("!!off['a:T0']"),'downloaded'); g.evaluate("menu(cur())"); g.wait_for_timeout(300); g.locator('[data-a=mexp]').click(); g.wait_for_timeout(100); ok(g.evaluate("LOG.includes('export:a:T0')"),'save as file'); g.wait_for_timeout(250)
    g.evaluate("P.cmd('jump',1)"); g.wait_for_timeout(150); g.locator('#pdl').click(); g.wait_for_timeout(500); ok('مانع تحميلها' in tx('#sbd') and not g.evaluate("off['a:T1']||dl['a:T1']!=null"),'locked track explained, not downloaded'); shot('34-locked'); g.evaluate('closeSheet()')
    g.evaluate("P.cmd('jump',4)"); g.wait_for_timeout(150); g.evaluate("fav=fav.filter(x=>x.id!==cur().id)"); g.locator('#plk').click(); g.wait_for_timeout(100); shot('35-like'); ok('حمّلها' in tx('#toast'),'like offers download'); g.locator('#toast button').click(); g.wait_for_timeout(450); ok(g.evaluate("!!off['a:T4']"),'download from like')
    g.evaluate("set.autodl=true;P.cmd('jump',6)"); g.wait_for_timeout(150); g.evaluate("fav=fav.filter(x=>x.id!==cur().id)"); g.locator('#plk').click(); g.wait_for_timeout(450); ok(g.evaluate("!!off['a:T6']"),'auto download on like'); g.evaluate("set.autodl=false;closePl()")
    A('listof','free'); g.wait_for_timeout(700); ok(g.evaluate("lists[lk].a.length>3&&lists[lk].a.every(canDl)"),'free list all downloadable'); shot('36-free'); g.locator('[data-a=alldl]').click(); g.wait_for_timeout(350); g.locator('#dla').click(); g.wait_for_timeout(2500); ok(g.evaluate("lists[lk].a.every(t=>off[t.id])&&!Object.keys(dlT).length"),'download all, two at a time')
    A('tab','pod'); g.wait_for_timeout(700); shot('20-pod'); ok(g.locator('#pg .tile').count()==4,'podcast chart'); ok('300x300bb' in g.locator('#pg img').nth(0).get_attribute('src'),'podcast art url')
    g.locator('#pg .tile').first.click(); g.wait_for_timeout(600); ok(g.locator('.ll .row').count()==8,'episodes listed'); g.locator('[data-a=sub]').click(); g.wait_for_timeout(300); ok(g.evaluate('subs.length')==1,'follow show')
    g.locator('.ll .row .m').nth(2).click(); g.wait_for_timeout(400); ok(g.evaluate("cur().id==='p:5002'&&cur().url.startsWith('https:')"),'episode plays over https'); g.evaluate("P.cmd('seek',1500000)"); g.wait_for_timeout(200); g.evaluate("P.cmd('toggle')"); g.wait_for_timeout(200)
    A('player'); g.wait_for_timeout(500); shot('21-podplayer'); ok(g.locator('#fw').is_visible() and not g.locator('#bsh').is_visible(),'15/30 buttons for episodes'); A('fw'); g.wait_for_timeout(100); ok(1525000<=g.evaluate('st.pos')<=1535000,'+30 works '+str(g.evaluate('st.pos'))); g.evaluate('__back()'); g.wait_for_timeout(300)
    g.evaluate("keep(true)"); g.locator('.ll .row .m').nth(0).click(); g.wait_for_timeout(300); g.locator('.ll .row .m').nth(2).click(); g.wait_for_timeout(300); ok(g.evaluate('st.pos')>1500000,'episode resumes where it stopped '+str(g.evaluate('st.pos'))); g.evaluate("render()"); g.wait_for_timeout(500); shot('22-show')
    g.evaluate("P.cmd('jump',0)"); g.wait_for_timeout(200); g.evaluate("P.cmd('jump',2)"); g.wait_for_timeout(400); ok(g.evaluate('st.pos')>1500000,'auto-advance also resumes')
    A('tab','home'); A('tab','home'); g.wait_for_timeout(700); ok(g.locator('.mix').count()==6,'mixes on home'); g.evaluate("$('.mix').scrollIntoView({block:'center'})"); g.wait_for_timeout(200); shot('23-mixes'); A('mix','focus'); g.wait_for_timeout(600); shot('25-mix'); ok(g.locator('.ll .row').count()==11,'mix unique tracks'); a1=g.evaluate("mix('focus').then(a=>a.map(x=>x.id).join())"); ok(a1==g.evaluate("mix('focus').then(a=>a.map(x=>x.id).join())"),'mix stable within the day')
    A('mix','me'); g.wait_for_timeout(600); ok(g.locator('.ll .row').count()>3,'personal mix'); g.locator('[data-a=allto]').click(); g.wait_for_timeout(400); n0=g.evaluate('pls[0].tracks.length'); g.locator('[data-a=maddall]').first.click(); g.wait_for_timeout(200); ok(g.evaluate('pls[0].tracks.length')>n0,'add all to playlist'); g.wait_for_timeout(300)
    A('pall') if False else g.locator('[data-a=pall]').click(); g.wait_for_timeout(300); A('car'); g.wait_for_timeout(300); shot('24-car'); i0=g.evaluate('st.i'); g.locator('#car [data-a=next]').click(); g.wait_for_timeout(200); ok(g.evaluate('st.i')==i0+1 and g.evaluate("$('#car b').textContent===cur().t"),'car mode next'); g.evaluate('__back()'); ok(not g.locator('#car').is_visible(),'back leaves car mode')
    A('tab','lib'); A('ls','songs'); g.wait_for_timeout(200); g.fill('#lq','قمر 11'); g.wait_for_timeout(400); ok(0<g.locator('#lg .row').count()<30,'library filter'); q0=g.evaluate('Q.length')
    g.evaluate("""()=>{const r=$('#lg .row'),b=r.getBoundingClientRect(),y=b.top+20,f=(n,x)=>{const t=new Touch({identifier:1,target:r,clientX:x,clientY:y});r.dispatchEvent(new TouchEvent(n,{bubbles:true,cancelable:true,touches:n==='touchend'?[]:[t],changedTouches:[t]}))};f('touchstart',100);f('touchmove',130);f('touchmove',200);f('touchend',200)}"""); g.wait_for_timeout(200); ok(g.evaluate('Q.length')==q0+1,'swipe row adds to queue')
    ok(g.evaluate("getComputedStyle(document.body).backgroundColor")=='rgb(0, 0, 0)','black background')
    A('tab','home'); A('tab','home'); A('settings'); g.wait_for_timeout(100); A('layout'); g.wait_for_timeout(200)
    N=lambda:g.evaluate("[...document.querySelectorAll('#nav button')].map(b=>b.dataset.x).join()")
    def drag(i,n):
        q=g.locator('#ll .gh').nth(i).bounding_box(); x,y=q['x']+20,q['y']+20; g.mouse.move(x,y); g.mouse.down(); g.mouse.move(x,y+n*62/2,steps=4); g.mouse.move(x,y+n*62,steps=4); g.mouse.up(); g.wait_for_timeout(150)
    drag(4,-3); ok(N()=='home,lib,search,pod,radio','drag moves nav icon '+N()); g.locator('[data-a=laysw]').nth(3).click(); g.wait_for_timeout(100); ok(N()=='home,lib,search,pod','hide nav icon '+N()); shot('30-layout')
    A('layg','ext'); g.wait_for_timeout(100); drag(4,-4); ok(g.evaluate("$('.ext').firstElementChild.dataset.a")=='car','player buttons reorder'); shot('31-ext')
    A('layg','home'); g.wait_for_timeout(100); drag(4,-4); g.locator('[data-a=laysw]').nth(1).click(); g.wait_for_timeout(100); shot('32-homelay'); A('tab','home'); g.wait_for_timeout(600); ok(g.evaluate("$('.big2').nextElementSibling.id")=='s5' and g.locator('.quick').count()==0,'home sections follow order, hidden one gone')
    g.reload(); g.wait_for_timeout(900); ok(N()=='home,lib,search,pod' and g.evaluate("$('.ext').firstElementChild.dataset.a")=='car','order kept after restart')
    A('settings'); A('layout'); A('layg','nav'); g.wait_for_timeout(100); A('layreset'); g.wait_for_timeout(100); ok(N()=='home,search,pod,radio,lib','reset'); g.locator('#toast button').click(); g.wait_for_timeout(100); ok(N()=='home,lib,search,pod','reset can be undone')
    A('tab','home'); g.wait_for_timeout(100); nb=g.locator('#nav').bounding_box(); g.mouse.move(nb['x']+nb['width']/2,nb['y']+25); g.mouse.down(); g.wait_for_timeout(750); g.mouse.up(); g.wait_for_timeout(150); ok(g.locator('#ll').count()==1 and g.evaluate('tab')=='home','long press on bar opens editor')
    g.evaluate("for(const k in localStorage)if(k.startsWith('w.c.')){const o=JSON.parse(localStorage[k]);o.at-=2e8;localStorage[k]=JSON.stringify(o)}"); t0=g.evaluate("(async()=>{const a=performance.now();const v=await trend();return [v.length,performance.now()-a]})()"); ok(t0[0]>5 and t0[1]<40,'old cache shows instantly '+str(t0))
    sm=g.evaluate("[...document.querySelectorAll('button')].filter(b=>b.offsetParent&&!b.getAttribute('aria-label')&&!b.textContent.trim()).length"); ok(sm==0,'every button is labelled '+str(g.evaluate("[...document.querySelectorAll('button')].filter(b=>b.offsetParent&&!b.getAttribute('aria-label')&&!b.textContent.trim()).map(b=>b.outerHTML.slice(0,90)).slice(0,3)")))
    ok(g.evaluate("$('#app').scrollTop===0&&document.scrollingElement.scrollTop===0&&$('nav').getBoundingClientRect().bottom===812"),'app frame never scrolls')
    ok(not g.errs,'no JS errors (native) '+str(g.errs[:3]))
    offline['v']=False; g2=page(False); 
    g2.locator('#s1 .row .m').nth(0).click(); g2.wait_for_timeout(2500); ok(g2.evaluate('st.play&&st.pos>800'),'web: real audio plays '+str(g2.evaluate('st.pos'))); g2.evaluate("P.cmd('seek',38500)"); g2.wait_for_timeout(3500); ok(g2.evaluate('st.i')==1,'web: advances'); g2.evaluate("P.cmd('toggle')"); g2.wait_for_timeout(200); ok(not g2.evaluate('st.play'),'web: pause'); ok(not g2.errs,'no JS errors (web) '+str(g2.errs[:3]))
    offline['v']=True; c=b.new_context(viewport={'width':360,'height':600},device_scale_factor=2); c.route('**/*',lambda r:r.continue_() if '127.0.0.1' in r.request.url else r.abort()); g=c.new_page(); g.errs=[]; g.on('pageerror',lambda e:g.errs.append(str(e))); g.add_init_script(MOCK%json.dumps(lib[:20],ensure_ascii=False)); g.goto('http://127.0.0.1:8791/index.html'); g.wait_for_timeout(900); shot('17-offline'); ok('للنت' in tx('#s1'),'offline explains itself'); g.evaluate("N.scan()"); g.wait_for_timeout(300); g.evaluate("playList(lib,0,'x')"); g.wait_for_timeout(200); g.evaluate('openPl()'); g.wait_for_timeout(600); shot('18-small'); ok(g.evaluate("$('.ext').getBoundingClientRect().bottom<=600&&$('#cov').getBoundingClientRect().height>90"),'small phone fits'); ok(not g.errs,'no JS errors (offline)')
    b.close()
print('FAILED' if fails else 'ALL PASS',fails); sys.exit(bool(fails))
