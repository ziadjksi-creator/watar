"""يقلّد موبايل حقيقي: ردود متأخرة، حالة قديمة بتوصل بعد الضغط، وقراءة الدور مكلفة. hang.py <مجلد>"""
import sys,json,http.server,threading,functools
from playwright.sync_api import sync_playwright
exec(open('/home/claude/watar/tests/ui_test.py').read().split('with sync_playwright()')[0])
class Q(http.server.SimpleHTTPRequestHandler):
    def log_message(s,*a): pass
sv=http.server.ThreadingHTTPServer(('127.0.0.1',0),functools.partial(Q,directory=sys.argv[1])); threading.Thread(target=sv.serve_forever,daemon=True).start(); U=f'http://127.0.0.1:{sv.server_port}/index.html'
SLOW='''(()=>{const N0=window.N;window.R={queue:0,bytes:0,sent:0};let live=[],s={i:-1,id:'',pos:0,dur:0,play:false,buf:false,sleep:0,qv:0};const push=()=>{const c={...s};setTimeout(()=>window.__n&&__n('state',c),15)};
window.N=new Proxy({queue:()=>{R.queue++;const j=JSON.stringify(live);R.bytes+=j.length;const t=performance.now();while(performance.now()-t<40+j.length/20000);return j},setQueue:(j,i,p,pl)=>{R.sent+=j.length;setTimeout(()=>{live=JSON.parse(j);s={...s,i,id:live[i].id,pos:p||0,dur:0,play:true,buf:true};push();setTimeout(()=>{s.buf=false;s.dur=live[s.i].dur*1000;push()},250)},350)},updateQueue:(j,i)=>{R.sent+=j.length;setTimeout(()=>{live=JSON.parse(j);s.i=i;push()},120)},cmd:(n,v)=>setTimeout(()=>{if(n==='toggle')s.play=!s.play;if(n==='play')s.play=true;if(n==='pause')s.play=false;if(n==='next'){s.i=(s.i+1)%live.length;s.id=live[s.i].id;s.pos=0}if(n==='jump'){s.i=v;s.id=live[v].id;s.pos=0}if(n==='seek')s.pos=v;push()},120)},{get:(t,k)=>k==='askQueue'||k==='scanIf'?undefined:t[k]||N0[k]});setInterval(()=>{if(s.play&&!s.buf){s.pos+=250}if(s.i>=0)push()},250)})();'''
with sync_playwright() as p:
    b=p.chromium.launch(); c=b.new_context(viewport={'width':390,'height':844},device_scale_factor=2,has_touch=True,is_mobile=True); c.route('**/*',route); g=c.new_page(); g.errs=[]; g.on('pageerror',lambda e:g.errs.append(str(e))); g.add_init_script('window.GR=1;'+MOCK%json.dumps(lib,ensure_ascii=False)+';'+SLOW)
    g.goto(U); g.wait_for_timeout(2500); c.new_cdp_session(g).send('Emulation.setCPUThrottlingRate',{'rate':6})
    g.evaluate("window.MX=0;(()=>{let l=performance.now();setInterval(()=>{const n=performance.now();MX=Math.max(MX,n-l-20);l=n},20)})()")
    def step(name,js,wait=1600):
        g.evaluate("MX=0;R.queue=0;R.bytes=0;R.sent=0"); g.evaluate(js); g.wait_for_timeout(wait); print(f"{name}: أطول تجميد {round(g.evaluate('MX'))}ms، قراءة الدور {g.evaluate('R.queue')} مرة، اتبعت {round(g.evaluate('R.sent')/1024)}KB")
    g.evaluate("act('tab','lib');act('ls','songs')"); g.wait_for_timeout(1200)
    step('تشغيل أغنية من المكتبة',"$('#lb .row .m').click()")
    g.evaluate("window.T0=performance.now();$$('#lb .row .m')[3].click();window.VV=document.querySelector('#mini .t').textContent===lists[lk].a[3].t"); print('رد فعل فوري على الشاشة:',g.evaluate('VV')); g.wait_for_timeout(1500)
    step('تاني أغنية',"$$('#lb .row .m')[6].click()"); step('شغّل الكل عشوائي',"act('pshuf',null,$('#lb [data-a=pshuf]'))"); step('التالي',"act('next')"); step('إيقاف/تشغيل',"act('toggle')")
    g.evaluate("act('toggle');window.VV=st.play"); a=g.evaluate('VV'); g.wait_for_timeout(700); print('الإيقاف فوري وثابت:',a==g.evaluate('st.play'))
    g.evaluate("set.shuffle=false;playList(lib.slice(0,900),0,'طويلة')"); g.wait_for_timeout(900); bad=0
    for k in range(260):
        e=g.evaluate("base[%d].id"%(k+1)); g.evaluate("act('next')"); bad+=g.evaluate("cur().id")!=e
        if k%20==0: g.wait_for_timeout(260)
    g.wait_for_timeout(900); print('260 تقليبة ورا بعض: غلط',bad,'| المشغّل والشاشة على نفس الأغنية:',g.evaluate("cur().id===base[260].id&&Q[st.i].id===st.id"),'| الدور',g.evaluate('Q.length'),'+',g.evaluate('tail.length'))
    step('الرجوع للتطبيق',"__n('resume');N.scan()",2500); print('أخطاء',g.errs[:2]); b.close()
