"""لمس حقيقي بالصباع على كل حتة في كل صف وكارت: صورة، نص، وقت، فراغ، وحواف. أي لمسة ما تعملش حاجة = فشل."""
src=open('/home/claude/watar/tests/ui_test.py').read().split('with sync_playwright()')[0]; exec(src.replace("sys.exit","0 and sys.exit"))
bad={}; n=0
with sync_playwright() as p:
    b=p.chromium.launch(args=['--autoplay-policy=no-user-gesture-required']); c=b.new_context(viewport={'width':390,'height':844},device_scale_factor=2,has_touch=True,is_mobile=True,locale='ar-EG'); c.route('**/*',lambda r:r.continue_() if '127.0.0.1' in r.request.url else route(r)); g=c.new_page(); g.errs=[]; g.on('pageerror',lambda e:g.errs.append(str(e)))
    g.add_init_script(MOCK%json.dumps(lib[:60],ensure_ascii=False)); g.goto('http://127.0.0.1:8791/index.html'); g.wait_for_timeout(700); g.evaluate("N.scan()"); g.wait_for_timeout(300); g.evaluate("fav=lib.slice(0,5);pls=[{id:'pz',name:'سهرة',tracks:lib.slice(0,6)}];savePls()"); cd=c.new_cdp_session(g); g.evaluate("window.ACTS=[];{const o=act;act=function(a,x,e){ACTS.push(a);return o(a,x,e)}}")
    def touch(x,y,dx=0,dy=0):
        T=lambda t,X,Y:cd.send('Input.dispatchTouchEvent',{'type':t,'touchPoints':[] if t=='touchEnd' else [{'x':X,'y':Y}]})
        T('touchStart',x,y); g.wait_for_timeout(40)
        if dx or dy:
            for k in (1,2,3): T('touchMove',x+dx*k/3,y+dy*k/3); g.wait_for_timeout(12)
        T('touchEnd',x,y)
    V={'حلقات بودكاست':"act('tab','pod');go({v:'show',p:{id:'900',t:'حكايات',ar:'x',art:''}})",'فصول كتاب':"act('tab','book');go({v:'show',p:{id:'ia:dracula_1006_librivox',t:'Dracula',ar:'x',art:''}})",'مكتبتي':"act('tab','lib');act('tab','lib');act('ls','main')",'الأغاني':"act('tab','lib');act('ls','songs')",'الفنانين':"act('tab','lib');act('ls','artists')",'قائمة':"act('tab','lib');go({v:'playlist',id:'pz'})",'راديو':"act('tab','radio')",'المفضلة':"act('tab','lib');go({v:'smart',k:'fav'})",'الإعدادات':"act('tab','home');act('tab','home');act('settings')",'الترتيب':"act('tab','home');act('tab','home');act('layout','home')",'الدور':"act('tab','home');playList(lib,0,'x');queueSheet()"}
    for name,js in V.items():
        def reset(): g.evaluate("closeSheet();closePl();window.lp=null"); g.evaluate("()=>{"+js+"}"); g.wait_for_timeout(420)
        reset(); R=g.evaluate("[...document.querySelectorAll('#view .row,#view .item[data-a],#view .lrow,#sheet.show .row')].map(e=>{const r=e.getBoundingClientRect();return [r.left,r.top,r.width,r.height]}).filter(r=>r[1]>120&&r[1]+r[3]<670).slice(0,3)")
        for ri,(x,y,w,h) in enumerate(R[-2:]):
            for lab,fx,fy,dx,dy in [('الصورة',.92,.5,0,0),('حافة يمين',.985,.5,0,0),('النص',.65,.5,0,0),('بين النص والوقت',.3,.5,0,0),('الوقت',.2,.5,0,0),('فوق',.6,.07,0,0),('تحت',.6,.93,0,0),('صباع اتهز',.7,.5,17,4),('صباع اتهز شمال',.7,.5,-17,3)]:
                reset(); g.evaluate("ACTS.length=0"); touch(x+w*fx,y+h*fy,dx,dy); g.wait_for_timeout(230); n+=1; A=g.evaluate("ACTS")
                if len(A)!=1 or A[0] in('menu',): bad.setdefault(name,set()).add(lab+(' '+str(A) if A else ''))
                g.evaluate("P.cmd('pause',0);st.play=false;$('#mini').classList.remove('show')"); 
        if not R: bad.setdefault(name,set()).add('مفيش صفوف')
    b.close()
print('لمسات',n,'| أخطاء',g.errs[:2]); [print('FAIL',k,'، '.join(v)) for k,v in bad.items()]; print('ALL PASS' if not bad else 'FAILED')
