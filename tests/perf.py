"""قياس السرعة على معالج أبطأ 6 مرات ومكتبة 3000 أغنية. الاستخدام: perf.py <مجلد>"""
import sys,json,re,http.server,threading,functools
from playwright.sync_api import sync_playwright
src=open('/home/claude/watar/tests/ui_test.py').read().split('with sync_playwright()')[0]; exec(src.replace("sys.exit","0 and sys.exit"))
class Q(http.server.SimpleHTTPRequestHandler):
    def log_message(s,*a): pass
sv=http.server.ThreadingHTTPServer(('127.0.0.1',0),functools.partial(Q,directory=sys.argv[1])); threading.Thread(target=sv.serve_forever,daemon=True).start(); U=f'http://127.0.0.1:{sv.server_port}/index.html'
def med(a): a=sorted(a); return round(a[len(a)//2],1)
with sync_playwright() as p:
    b=p.chromium.launch(); c=b.new_context(viewport={'width':390,'height':844},device_scale_factor=2,has_touch=True,is_mobile=True); c.route('**/*',route); g=c.new_page(); g.add_init_script('window.GR=1;'+MOCK%json.dumps(lib,ensure_ascii=False))
    g.goto(U); g.wait_for_timeout(2500); cd=c.new_cdp_session(g); cd.send('Emulation.setCPUThrottlingRate',{'rate':6}); r={}
    x=[]
    for _ in range(5): g.reload(); g.wait_for_timeout(1500); x.append(g.evaluate("performance.getEntriesByType('paint').find(e=>e.name==='first-contentful-paint').startTime"))
    r['فتح التطبيق']=med(x)
    J="async([a,x])=>{const t=performance.now();act(a,x);document.body.offsetHeight;await new Promise(r=>requestAnimationFrame(()=>setTimeout(r)));return performance.now()-t}"
    def T(n,pre,a,x):
        v=[]
        for _ in range(7): g.evaluate("([a,x])=>act(a,x)",pre); g.wait_for_timeout(250); v.append(g.evaluate(J,[a,x]))
        r[n]=med(v)
    g.evaluate("act('tab','lib')"); g.evaluate("act('ls','songs')"); T('فتح الأغاني (3000)',['tab','radio'],'tab','lib'); T('الرئيسية',['tab','radio'],'tab','home')
    g.evaluate("playList(lib,5,'x')"); g.wait_for_timeout(900); T('تشغيل أغنية من 3000',['tab','home'],'next',None)
    def cpu(n):
        cd.send('Performance.enable'); m=lambda:{k['name']:k['value'] for k in cd.send('Performance.getMetrics')['metrics']}; a=m(); g.wait_for_timeout(4000); z=m(); r[n]=round((z['TaskDuration']-a['TaskDuration'])/4*100,1)
    g.evaluate("act('tab','home')"); g.wait_for_timeout(1500); cpu('% معالج: الرئيسية شغالة'); g.evaluate("openPl()"); g.wait_for_timeout(1200); cpu('% معالج: المشغّل مفتوح'); g.evaluate("closePl();$('#view').scrollTop=1500"); g.wait_for_timeout(1500); cpu('% معالج: وإنت نازل في الرئيسية')
    print(json.dumps(r,ensure_ascii=False,indent=1)); b.close()
