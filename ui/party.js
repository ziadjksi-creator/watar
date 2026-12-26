/* ---------- نسمع سوا: جهازين على نفس الأغنية ونفس الثانية.
   الأوامر بتعدّي متشفّرة بالكود على خادمين رسايل عامين، وملفات الأغاني بتتبعت مباشرة بين الجهازين (WebRTC). */
const PB=window.PBROKERS||['wss://broker.emqx.io:8084/mqtt','wss://broker.hivemq.com:8884/mqtt'],PL='https://ziadjksi-creator.github.io/watar/';
const PICE=[{urls:['stun:stun.l.google.com:19302','stun:stun.cloudflare.com:3478']}],PMAX=1e8;
const rnd=n=>[...crypto.getRandomValues(new Uint8Array(n))].map(b=>'ABCDEFGHJKMNPQRSTUVWXYZ23456789'[b%31]).join('');
const pcode=s=>{s=String(s||'').toUpperCase();const x='([A-HJKMNP-Z2-9]{5})[- ]?([A-HJKMNP-Z2-9]{5})(?![A-Z0-9])',m=s.match(new RegExp('J='+x))||s.match(new RegExp('(?:^|[^A-Z0-9])'+x));return m?m[1]+'-'+m[2]:''};
const G={on:false,app:false,me:LS.g('pme','')||(()=>{const i=rnd(8);LS.s('pme',i);return i})(),peers:{},S:null,files:{},get:{},pc:{},out:[],hold:0,lead:0,seen:new Set(),links:[]};
const te=new TextEncoder(),td=new TextDecoder();
/* عميل MQTT صغير: اتصال واشتراك ونشر بس، وبيرجّع الاتصال لوحده */
function mqtt(url,topic,onmsg,onup,own){let w,buf=new Uint8Array(0),dead=false,wait=1500,ka,up=false;const str=s=>{const b=te.encode(s);return[b.length>>8,b.length&255,...b]};
 const pkt=(h,parts)=>{let n=0;for(const p of parts)n+=p.length;const L=[];let x=n;do{let b=x%128;x=Math.floor(x/128);if(x)b|=128;L.push(b)}while(x);const o=new Uint8Array(1+L.length+n);o[0]=h;o.set(L,1);let a=1+L.length;for(const p of parts){o.set(p,a);a+=p.length}return o};
 const open=()=>{if(dead)return;up=false;buf=new Uint8Array(0);try{w=new WebSocket(url,'mqtt')}catch(e){return again()}w.binaryType='arraybuffer';w.onopen=()=>w.send(pkt(16,[[...str('MQTT'),4,2,0,50,...str('w'+rnd(12))]]));w.onclose=again;w.onerror=()=>{};
  w.onmessage=e=>{const d=new Uint8Array(e.data),j=new Uint8Array(buf.length+d.length);j.set(buf);j.set(d,buf.length);buf=j;for(;;){if(buf.length<2)return;let n=0,m=1,k=1,b;do{if(k>=buf.length)return;b=buf[k++];n+=(b&127)*m;m*=128}while(b&128);if(buf.length<k+n)return;const t=buf[0]>>4,p=buf.slice(k,k+n);buf=buf.slice(k+n);
   if(t===2){if(p[1])return w.close();w.send(pkt(130,[[0,1,...str(topic),0,...(own?[...str(own),0]:[])]]))}else if(t===9){up=true;wait=1500;clearInterval(ka);ka=setInterval(()=>{if(w.readyState===1)w.send(new Uint8Array([192,0]))},25000);onup()}else if(t===3){onmsg(p.slice(2+(p[0]<<8|p[1])))}}}};
 const again=()=>{clearInterval(ka);if(up){up=false;gUi()}if(!dead)setTimeout(open,wait=Math.min(20000,wait*1.6))};open();
 return{send:(b,to)=>{if(up&&w.readyState===1){w.send(pkt(48,[str(to||topic),b]));return true}},close:()=>{dead=true;clearInterval(ka);try{w.close()}catch(e){}},get up(){return up}}}
async function gSend(o,ls=G.links){if(!G.key)return;o.f=G.me;o.m=rnd(8);const iv=crypto.getRandomValues(new Uint8Array(12)),c=new Uint8Array(await crypto.subtle.encrypt({name:'AES-GCM',iv},G.key,te.encode(JSON.stringify(o)))),b=new Uint8Array(12+c.length);b.set(iv);b.set(c,12);for(const l of ls)l.send(b)}
async function gRecv(b){let o;try{const d=new Uint8Array(await crypto.subtle.decrypt({name:'AES-GCM',iv:b.slice(0,12)},G.key,b.slice(12)));if(d[0]===1)return gChunk(d);o=JSON.parse(td.decode(d))}catch(e){return}
 if(!G.on||!o||o.f===G.me||typeof o.f!=='string'||!/^[A-Z2-9]{8}$/.test(o.f)||(o.to&&o.to!==G.me))return;const k=o.f+o.m;if(G.seen.has(k))return;G.seen.add(k);if(G.seen.size>600)G.seen=new Set([...G.seen].slice(-200));
 try{gMsg(o)}catch(e){console.warn('party',e)}}
function gHi(re){gSend({c:'hi',name:G.name,re:re?1:0})}
const gPing=()=>gSend({c:'pi',t:Date.now()});
async function gStart(code){if(G.on)gLeave();G.on=true;G.code=code;G.S=null;G.peers={};G.wait=null;G.get={};G.out=[];G.files={};G.user=G.dirty=false;G.lead=0;G.lp=null;G.hold=0;G.settle=Date.now()+3500;G.name=(LS.g('pname','')||'صاحبك').slice(0,24);LS.s('pcode',{c:code,at:Date.now()});G.sp=set.speed;if(set.speed!==1){set.speed=1;P.settings(set)}if(NA&&NA.putClear&&!(cur()||{}).pid)NA.putClear();gUi();
 const bits=new Uint8Array(await crypto.subtle.deriveBits({name:'PBKDF2',hash:'SHA-256',salt:te.encode('watar-party-1'),iterations:120000},await crypto.subtle.importKey('raw',te.encode(code.replace('-','')),'PBKDF2',false,['deriveBits']),384));
 if(!G.on||G.code!==code)return;G.key=await crypto.subtle.importKey('raw',bits.slice(16),'AES-GCM',false,['encrypt','decrypt']);const tp='watar/p/'+[...bits.slice(0,16)].map(x=>x.toString(16).padStart(2,'0')).join('');
 G.tp=tp;G.rx={};G.tx={};G.slow={};G.links=PB.map(u=>mqtt(u,tp,gRecv,()=>{gHi();gPing();gUi()},tp+'/'+G.me));clearInterval(G.iv);G.iv=setInterval(gTick,500);applyParty()}
function gLeave(){if(!G.on)return;const l=G.links;gSend({c:'bye'},l).then(()=>setTimeout(()=>l.forEach(x=>x.close()),400));G.on=false;G.links=[];clearInterval(G.iv);for(const p in G.pc)try{G.pc[p].pc.close()}catch(e){}G.pc={};G.S=null;G.wait=null;LS.s('pcode',null);if(G.sp&&G.sp!==1){set.speed=G.sp;P.settings(set)}applyParty();gUi()}
const applyParty=()=>{const b=$('.ext [data-a=party]');if(b)b.classList.toggle('on',G.on)};
const gN=()=>Object.values(G.peers).length,gName=f=>(G.peers[f]||{}).name||'صاحبك';
const okId=s=>typeof s==='string'&&s.length<900;
function gMsg(o){const f=o.f,now=Date.now();let p=G.peers[f];if(p)p.at=now;
 if(o.c==='hi'){const nw=!p;p=G.peers[f]=p||{off:[],at:now};p.name=String(o.name||'صاحبك').slice(0,24);if(!o.re)gHi(1);if(nw){toast(`${p.name} معاك دلوقتي`);for(let i=0;i<4;i++)setTimeout(gPing,i*350);}if(!o.re&&G.S){clearTimeout(p.st);p.st=setTimeout(gState,nw?500:250)}gUi()}
 else if(o.c==='pi')gSend({c:'po',to:f,t:o.t,u:now});
 else if(o.c==='po'&&p&&isFinite(o.u)&&isFinite(o.t)){p.off=[...p.off,{r:now-o.t,o:o.u-(o.t+now)/2}].filter(x=>x.r>=0).slice(-12);if(p.pend&&p.off.length>=2){const m=p.pend;p.pend=null;gIn(m)}}
 else if(o.c==='bye'&&p){toast(`${p.name} خرج من الجلسة`);delete G.peers[f];gUi()}
 else if(o.c==='st'){if(!p){p=G.peers[f]={off:[],at:now,name:'صاحبك'};gHi()}if(p.off.length<2&&!o.w){p.pend=o;gPing();setTimeout(gPing,150);setTimeout(()=>{if(p.pend===o){p.pend=null;o.w=1;gIn(o)}},2500)}else gIn(o)}
 else if(o.c==='want')gWanted(o);else if(o.c==='fh')gHead(o);else if(o.c==='rq')gServe(o);
 else if(o.c==='got'||o.c==='nof'){for(const x in G.tx)if(o.c==='got'&&G.tx[x].id===o.id&&G.tx[x].to===f)G.tx[x].end();if(o.c==='nof'&&G.get[o.id])gFail(o.id,o.why);else if(G.startFor===o.id){G.startFor=null;if(o.c==='nof')toast('الأغنية ما وصلتش لـ'+gName(f));setTimeout(()=>{if(G.on&&G.S&&G.S.id===o.id&&!st.play&&cur()&&sid(cur())===o.id)toggle()},300)}}
 else if(o.c==='of')gAnswer(o);else if(o.c==='an'){const c=G.pc[f];if(c&&c.pc.signalingState==='have-local-offer')c.pc.setRemoteDescription({type:'answer',sdp:o.sdp}).catch(()=>{})}}
const gOff=f=>{const a=(G.peers[f]||{off:[]}).off;return a.length?a.reduce((x,y)=>y.r<x.r?y:x).o:0};
/* ---- الحالة المشتركة */
const mineP='p:'+G.me+':',isFile=t=>t.src==='local'||t.src==='file';
const sid=t=>t.pid&&(String(t.url).startsWith('party:')||String(t.url).startsWith('blob:')||(G.S&&G.S.q&&G.S.q.some(x=>x.id===t.pid)))?t.pid:isFile(t)?mineP+t.id:t.id;
const gShare=t=>{const id=sid(t);if(id.startsWith('p:'))return{id,src:'p',t:t.t,ar:t.ar||'',al:t.al||'',dur:t.dur||0};const o=slim(t);delete o.pid;return o};
const yId=t=>'y:'+(t.list?(Y.vid||t.list):t.ids[0]);
const yPos=()=>Y.s===1?(Y.p||0)+(performance.now()-(Y.pt||0)):(Y.p||0);
function gLoc(){if(Y.on&&Y.q[Y.i])return{yt:1,id:yId(Y.q[Y.i]),play:Y.s!==2,buf:Y.s!==1&&Y.s!==2,pos:yPos()};const c=cur();return c?{id:sid(c),play:st.play,buf:st.buf,pos:pos(),live:c.src==='radio'}:null}
const gPos=()=>{const S=G.S;return S.play&&!S.buf?S.pos+(Date.now()-S.at):S.pos};
function gPub(){const L=gLoc();if(!L)return;const o=G.S,S={n:(o?o.n:0)+1,by:G.me,id:L.id,play:L.play,buf:L.buf&&L.play,pos:Math.max(0,Math.round(L.pos)),at:Date.now()};
 if(L.yt)S.yt=Y.q[Y.i].list?{q:[{t:Y.ti||Y.q[Y.i].t,ar:Y.q[Y.i].t,ids:[Y.vid||'']}],i:0,x:Y.ctx}:{q:Y.q.slice(0,60),i:Y.i,x:Y.ctx};
 else{const a=Math.max(0,st.i-5);S.q=Q.slice(a,st.i+30).map(gShare);S.i=st.i-a;if(o&&o.q){const x=o.q.findIndex(t=>t.id===S.id),m=S.q.slice(S.i);if(x>=0&&m.length<o.q.length-x&&m.every((t,j)=>t.id===o.q[x+j].id)){S.q=o.q;S.i=x}}}
 G.S=S;G.user=G.dirty=false;G.lp=null;G.wait=null;gState();gUi()}
function gState(){const S=G.S;if(S)gSend({c:'st',n:S.n,by:S.by,id:S.id,play:S.play,buf:S.buf,pos:S.pos,at:S.at,q:S.q,i:S.i,yt:S.yt})}
const okUrl=u=>typeof u==='string'&&/^https?:\/\//.test(u);
function gClean(t){if(!t||!okId(t.id))return null;const o={id:t.id,t:String(t.t||'').slice(0,200),ar:String(t.ar||'').slice(0,200),al:String(t.al||'').slice(0,200),dur:+t.dur||0};if(t.src==='p')return t.id.startsWith('p:')?{...o,src:'p'}:null;if(!['audius','archive','radio','pod','sc'].includes(t.src)||!okUrl(t.url)||(t.src==='sc')!==/^https:\/\/soundcloud\.com\/[\w-]+\/[\w-]+$/.test(t.url)||/^(p|l|f):/.test(t.id))return null;for(const k of['g','uid','lk','sid','date'])if(typeof t[k]==='string'||typeof t[k]==='number')o[k]=t[k];if(typeof t.dl==='string'?okUrl(t.dl):t.dl===true||t.dl===1)o.dl=t.dl;return{...o,src:t.src,url:t.url,art:/^https:\/\//.test(t.art||'')?t.art:''}}
function gIn(o){if(!G.on)return;const S=G.S,n=+o.n;if(!isFinite(n)||!okId(o.id))return;if(S&&(n<S.n||(n===S.n&&String(o.by)<=S.by))){if(n<S.n&&Date.now()-(G.re||0)>1500){G.re=Date.now();gState()}return}
 const N={n,by:String(o.by),id:o.id,play:!!o.play,buf:!!o.buf,pos:Math.max(0,+o.pos||0),at:o.w?Date.now():Math.min(Date.now()+500,(+o.at||0)-gOff(o.f))};
 if(o.yt){const q=(o.yt.q||[]).slice(0,60).map(t=>({t:String(t.t||'').slice(0,200),ar:String(t.ar||'').slice(0,200),ids:(t.ids||[]).filter(x=>/^[\w-]{11}$/.test(x)).slice(0,4)})),i=+o.yt.i||0;if(!q[i]||!q[i].ids.length)return;N.yt={q:q.filter(t=>t.ids.length),x:String(o.yt.x||'').slice(0,80)};N.yt.i=N.yt.q.indexOf(q[i])}
 else{const q=(o.q||[]).slice(0,60).map(gClean).filter(Boolean),i=q.findIndex(t=>t.id===o.id);if(i<0)return;N.q=q;N.i=i}
 G.S=N;gApply();gUi()}
/* أغنية مبعوتة: نسختي أنا، أو نسخة زيها على موبايلي، أو ملف هيتبعتلي */
function gRes(r){if(r.src!=='p')return r;if(r.id.startsWith(mineP)){const id=r.id.slice(mineP.length),x=lib.find(t=>t.id===id)||Q.find(t=>t.id===id)||base.find(t=>t.id===id);if(x)return x}
 const w=norm(r.t).trim(),x=r.dur&&lib.find(t=>Math.abs(t.dur-r.dur)<=2&&norm(t.t).trim()===w&&(!r.ar||!t.ar||norm(t.ar)===norm(r.ar)));if(x)return{...x,pid:r.id};
 const f=G.files[r.id];return{id:r.id,pid:r.id,src:'file',t:r.t,ar:r.ar,al:r.al,dur:r.dur,art:f&&f.art||'',url:f&&f.url||'party:'+r.id}}
const gNeed=t=>String(t.url).startsWith('party:')&&!G.files[t.id];
const gCmd=(n,v)=>{const a=G.app;G.app=true;try{P.cmd(n,v)}finally{G.app=a}};
function gPlaySet(v){if(st.play===v)return;const a=G.app;G.app=true;try{toggle()}finally{G.app=a}}
function gApply(){const S=G.S;if(!S||!G.on)return;G.app=true;G.wait=null;G.user=G.dirty=false;G.lp=null;G.end='';G.cor=0;try{
 if(S.yt){const L=gLoc();if(!(Y.on&&L.id===S.id)){ytPlay(S.yt.q,S.yt.i,S.yt.x);G.yp=!S.play}else if(S.play!==L.play)ySay({c:S.play?'play':'pause'});if(Y.on&&Y.s===1||Y.s===2){const d=gPos();if(Math.abs(yPos()-d)>1200)ySay({c:'seek',p:d})}G.hold=Date.now()+2000;return}
 if(Y.on)ytStop();const all=S.q.map(gRes),t=all[S.i];let e=S.i+1;while(e<all.length&&!gNeed(all[e]))e++;
 if(t.src==='sc'&&!scUp()){gPlaySet(false);G.wait=S.id;needApk();return}
 if(gNeed(t)){gPlaySet(false);G.wait=S.id;gGet(t);G.hold=Date.now()+1200;return}
 const c=cur(),list=all.slice(0,e).map((x,j)=>j<S.i&&gNeed(x)?null:x).filter(Boolean),k=list.indexOf(t),p=gPos();
 if(c&&sid(c)===S.id){const m=Q.slice(st.i+1).map(sid),r=list.slice(k+1).map(sid);if(!r.every((x,j)=>x===m[j])&&!(m.length&&m.every((x,j)=>x===r[j])&&r.length===m.length)){Q=[...Q.slice(0,st.i+1),...list.slice(k+1).map(slim)];tail=[];base=Q.slice();P.updateQueue(Q,st.i)}
  if(t.src!=='radio'&&Math.abs(pos()-p)>(S.play?500:150)){st.pos=p;stAt=performance.now();P.cmd('seek',Math.round(p+(S.play?G.lead:0)));kick()}gPlaySet(S.play)}
 else{playTok++;Q=list.map(slim);tail=[];base=Q.slice();ctxName='نسمع سوا';const q=t.src==='radio'?0:Math.round(p+(S.play&&!S.buf?G.lead:0));optim(k,q);if(!S.play){st.play=false;st.buf=false;paint()}P.setQueue(Q,k,q,S.play)}
 G.hold=Date.now()+1800;gAhead()}finally{G.app=false}}
/* كل نص ثانية: أنا غيّرت حاجة؟ أبعتها. اتأخرت أو سبقت؟ أظبط نفسي */
function gTick(){if(!G.on)return;const now=Date.now();for(const x in G.rx)gAsk(x);if(now-(G.hb||0)>12000){G.hb=now;gHi(1);gPing()}for(const f in G.peers)if(now-G.peers[f].at>42000){toast(`${gName(f)} اتقطع عن الجلسة`);delete G.peers[f];gUi()}
 for(const id in G.get)if(G.get[id].st==='go'&&now-G.get[id].at>30000)gFail(id,'net');
 if(now<G.hold)return;const L=gLoc(),S=G.S;if(!L)return;if(!S){if(now>G.settle&&(L.play||G.user))gPub();return}
 if(G.wait){if(L.play&&L.id!==S.id)gPub();return}
 if(L.yt){if(document.hidden)return;if(G.yp){if(Y.s===1){G.yp=false;ySay({c:'pause'});ySay({c:'seek',p:S.pos});G.hold=now+1500}return}}
 if(L.id===S.id&&S.play&&!L.play&&!G.user&&!L.yt&&st.dur&&st.dur-L.pos<1800&&G.end!==S.id){G.end=S.id;G.hold=now+4000;return}
 if(G.user||G.dirty||L.id!==S.id||(L.play!==S.play&&!(L.yt&&L.buf))){gPub();return}
 if(S.buf){if(!L.buf&&L.pos>0&&(S.by===G.me||now-S.at>8000))gPub();return}
 if(L.buf){G.lb=now;G.lp=null;return}if(L.live)return;
 const j=G.lp&&now-G.lp.t<4000?(L.pos-G.lp.p)-(L.play?now-G.lp.t:0):0;G.lp={p:L.pos,t:now};if(Math.abs(j)>2500&&now-(G.lb||0)>2500){gPub();return}
 if(!S.play)return;const d=L.pos-gPos(),c=cur(),tol=L.yt?900:c&&isFile(c)?250:320;G.d=d;if(G.chk&&now>G.chk){G.chk=0;if(Math.abs(d)<4000)G.lead=Math.max(0,Math.min(3000,G.lead-d))}
 if(Math.abs(d)>tol&&now-(G.cor||0)>4000&&!(st.dur&&!L.yt&&gPos()>st.dur-3000)){const p=Math.max(0,gPos()+G.lead);G.cor=now;G.chk=now+2200;G.hold=now+1500;G.lp=null;if(L.yt)ySay({c:'seek',p});else{st.pos=p-G.lead;stAt=performance.now();gCmd('seek',Math.round(p))}}
 if(Math.abs(G.d-(G.dd||0))>200){G.dd=G.d;gUi()}}
for(const k of['setQueue','updateQueue','cmd']){const o=P[k];P[k]=(...a)=>{if(G.on&&!G.app&&!(k==='cmd'&&a[0]==='sleep')){if(k==='updateQueue')G.dirty=true;else{G.user=true;G.hold=0;G.wait=null}setTimeout(gTick,70)}return o(...a)}}
/* ---- بعت الأغاني المتخزنة */
const b64=u=>{let s='';for(let i=0;i<u.length;i+=32768)s+=String.fromCharCode.apply(null,u.subarray(i,i+32768));return btoa(s)};
function gGet(t){const g=G.get[t.id];if(g&&g.st==='go')return;const f=t.id.split(':')[1];if(NA&&SH()<4){gFail(t.id,'old',t);return}G.get[t.id]={t:t.t,st:'go',p:0,at:Date.now()};if(!G.peers[f])return gFail(t.id,'gone');gSend({c:'want',id:t.id,to:f});gUi()}
function gAhead(){const S=G.S;if(!S||!S.q||NA&&SH()<4)return;const t=S.q.slice(S.i+1,S.i+3).map(gRes).find(gNeed);if(t&&!Object.values(G.get).some(g=>g.st==='go')&&!(G.get[t.id]&&G.get[t.id].st==='no'))gGet(t)}
function gFail(id,why,t){G.get[id]={...(G.get[id]||{t:t?t.t:''}),st:'no'};const f=id.split(':')[1];gSend({c:'got',id,to:f});if(G.wait===id)toast({old:'الأغنية دي متخزنة عنده. عشان توصلك محتاج النسخة الأساسية الجديدة',gone:'صاحب الأغنية مش موجود دلوقتي',big:'الملف كبير أوي على البعت',his:'لازم صاحبك ينزّل النسخة الأساسية الجديدة عشان يبعت أغانيه'}[why]||'الأغنية ما وصلتش، النت قطع. شغّلوها تاني',why==='old'?'نزّلها':'',()=>NA&&NA.openUrl(PL+'watar.apk'));gUi()}
function gWanted(o){const id=o.id,S=G.S;if(!okId(id)||!id.startsWith(mineP)||!S||!S.q||!S.q.some(t=>t.id===id))return;if(!NA||SH()<4&&!window.PSONG){gSend({c:'nof',id,to:o.f,why:'his'});if(NA)toast('عشان صاحبك يسمع أغانيك المتخزنة، نزّل النسخة الأساسية الجديدة مرة واحدة','نزّلها',()=>NA.openUrl(PL+'watar.apk'));return}
 if(id===S.id&&S.play&&gPos()<25000&&!G.startFor){G.startFor=id;gPlaySet(false);st.pos=0;gCmd('seek',0);G.hold=0;gPub();toast(`ببعت الأغنية لـ${gName(o.f)}، وهتبدأ عندكم سوا`);setTimeout(()=>{if(G.startFor===id&&G.on){G.startFor=null;if(G.S&&G.S.id===id&&!st.play)toggle()}},100000)}
 G.out.push({id,to:o.f});if(!G.busy)gPump()}
async function gPump(){G.busy=true;while(G.out.length&&G.on){const{id,to}=G.out.shift();try{const t=gRes({id,src:'p',t:'',ar:''});G.up={t:t.t,p:0};gUi();const r=await fetch('/song?id='+encodeURIComponent(t.id));if(!r.ok)throw Error('read');const u=new Uint8Array(await r.arrayBuffer());if(!u.length)throw Error('read');if(u.length>PMAX)throw Error('big');const art=await gThumb(t);let ok=false;if(!(G.slow[to]>Date.now()))try{const ch=await gChan(to);ch.send(JSON.stringify({h:1,id,size:u.length,art}));
  for(let i=0;i<u.length;i+=16384){if(ch.readyState!=='open'||!G.on)throw Error('net');if(ch.bufferedAmount>1<<20)await new Promise((y,n)=>{const z=setTimeout(()=>n(Error('net')),20000);ch.onbufferedamountlow=()=>{clearTimeout(z);y()}});ch.send(u.subarray(i,i+16384));const p=Math.round(i/u.length*100);if(p>=G.up.p+5){G.up.p=p;gUi()}}ok=true}catch(e){G.slow[to]=Date.now()+6e5;gDrop(to)}
  if(!ok&&G.on)await gRelay(id,u,art,to)
 }catch(e){gDrop(to);gSend({c:'nof',id,to,why:e.message==='big'?'big':'net'});if(G.startFor===id){G.startFor=null;if(!st.play)toggle()}}G.up=null;gUi()}G.busy=false}
async function gThumb(t){try{if(!/^\/art\//.test(t.art||''))return'';const b=await createImageBitmap(await(await fetch(t.art+'?big=1')).blob()),c=document.createElement('canvas');c.width=c.height=240;const k=Math.max(240/b.width,240/b.height);c.getContext('2d').drawImage(b,(240-b.width*k)/2,(240-b.height*k)/2,b.width*k,b.height*k);const d=c.toDataURL('image/jpeg',.72);return d.length<60000?d:''}catch(e){return''}}
const gIce=pc=>pc.iceGatheringState==='complete'?Promise.resolve():new Promise(r=>{const z=setTimeout(r,2500);pc.addEventListener('icegatheringstatechange',()=>{if(pc.iceGatheringState==='complete'){clearTimeout(z);r()}})});
function gDrop(f){const c=G.pc[f];if(c){delete G.pc[f];try{c.pc.close()}catch(e){}}}
async function gChan(f){let c=G.pc[f];if(c&&c.ch&&c.ch.readyState==='open')return c.ch;gDrop(f);const pc=new RTCPeerConnection({iceServers:PICE}),ch=pc.createDataChannel('f');gRx(ch,f);G.pc[f]={pc,ch};const open=new Promise((y,n)=>{const z=setTimeout(()=>n(Error('net')),9000);ch.onopen=()=>{clearTimeout(z);y(ch)}});await pc.setLocalDescription();await gIce(pc);gSend({c:'of',to:f,sdp:pc.localDescription.sdp});return open}
async function gAnswer(o){gDrop(o.f);const pc=new RTCPeerConnection({iceServers:PICE});G.pc[o.f]={pc};pc.ondatachannel=e=>{if(G.pc[o.f]&&G.pc[o.f].pc===pc)G.pc[o.f].ch=e.channel;gRx(e.channel,o.f)};
 try{await pc.setRemoteDescription({type:'offer',sdp:String(o.sdp)});await pc.setLocalDescription();await gIce(pc);gSend({c:'an',to:o.f,sdp:pc.localDescription.sdp})}catch(e){gDrop(o.f)}}
/* الطريق الاحتياطي: لو الشبكة منعت البعت المباشر، الملف يعدّي متشفّر من طريق الجلسة. اللي بيستقبل هو اللي بيطلب كل حتة، فالضايع بيتطلب تاني */
const CK=window.PCHUNK||98304;
function gRelay(id,u,art,to){const x=rnd(8);return new Promise((y,n)=>{let last=Date.now();const end=e=>{clearInterval(iv);delete G.tx[x];e?n(e):y()},iv=setInterval(()=>{if(!G.on)end(Error('net'));else if(Date.now()-last>40000)end(Error('net'))},1000);G.tx[x]={id,to,u,end:()=>end(),ping:()=>{last=Date.now()}};gSend({c:'fh',to,id,x,size:u.length,ck:CK,art})})}
async function gServe(o){const t=G.tx[o.x],i=+o.i;if(!t||t.to!==o.f||!(i>=0&&i*CK<t.u.length))return;t.ping();const d=t.u.subarray(i*CK,(i+1)*CK),p=new Uint8Array(13+d.length);p[0]=1;p.set(te.encode(o.x),1);new DataView(p.buffer).setUint32(9,i);p.set(d,13);const iv=crypto.getRandomValues(new Uint8Array(12)),c=new Uint8Array(await crypto.subtle.encrypt({name:'AES-GCM',iv},G.key,p)),b=new Uint8Array(12+c.length);b.set(iv);b.set(c,12);
 const L=G.links,tp=G.tp+'/'+o.f;(L[o.l]&&L[o.l].send(b,tp))||L.some(l=>l.send(b,tp));if(G.up){const q=Math.min(99,Math.round(i*CK/t.u.length*100));if(q>=G.up.p+4){G.up.p=q;gUi()}}}
function gHead(o){const g=G.get[o.id],ck=+o.ck;if(!g||!okId(o.id)||!o.id.startsWith('p:'+o.f+':')||!(o.size>0&&o.size<=PMAX)||!(ck>=4096&&ck<=262144)||!/^[A-Z2-9]{8}$/.test(o.x))return;for(const k in G.rx)if(G.rx[k].id===o.id)delete G.rx[k];const ch={};gRx(ch,o.f);ch.onmessage({data:JSON.stringify({h:1,id:o.id,size:o.size,art:o.art})});G.rx[o.x]={id:o.id,f:o.f,ch,n:Math.ceil(o.size/ck),nx:0,wr:0,sq:0,buf:new Map(),q:new Map()};gAsk(o.x)}
function gAsk(x){const r=G.rx[x];if(!r)return;const g=G.get[r.id],now=Date.now();if(!g||g.st!=='go'||!G.on){delete G.rx[x];return}const up=G.links.map((l,i)=>l.up?i:-1).filter(i=>i>=0);if(!up.length)return;
 const ask=(i,l)=>{r.q.set(i,{at:now,l,k:++r.sq,m:0});gSend({c:'rq',to:r.f,x,i,l})};for(const[i,q]of r.q)if(now-q.at>9000||q.m>1)ask(i,up.find(k=>k!==q.l)??up[0]);
 while(r.nx<r.n&&r.q.size<up.length*3&&r.buf.size<24){const c=up.map(l=>[[...r.q.values()].filter(q=>q.l===l).length,l]).sort((a,b)=>a[0]-b[0])[0][1];ask(r.nx++,c)}}
function gChunk(d){const x=td.decode(d.subarray(1,9)),r=G.rx[x];if(!r)return;const i=new DataView(d.buffer,d.byteOffset).getUint32(9);if(!r.q.has(i))return;{const c=r.q.get(i);r.q.delete(i);for(const q of r.q.values())if(q.l===c.l&&q.k<c.k)q.m++}r.buf.set(i,d.slice(13));while(r.buf.has(r.wr)){const p=r.buf.get(r.wr);r.buf.delete(r.wr++);r.ch.onmessage({data:p.buffer})}if(r.wr>=r.n)delete G.rx[x];else gAsk(x)}
/* القناة بتشتغل في الاتجاهين: نفس الاستقبال عند اللي فتحها واللي رد */
function gRx(ch,f){ch.binaryType='arraybuffer';ch.bufferedAmountLowThreshold=1<<18;let h=null,got=0,parts=[],pn=0,first=true;
  const put=last=>{const u=new Uint8Array(pn);let a=0;for(const p of parts){u.set(p,a);a+=p.length}parts=[];pn=0;const r=NA.put(h.id,b64(u),first,last);first=false;return r};
  ch.onmessage=m=>{if(typeof m.data==='string'){let d;try{d=JSON.parse(m.data)}catch(x){return}h=null;const g=G.get[d.id];if(d.h&&g&&d.id.startsWith('p:'+f+':')&&d.size>0&&d.size<=PMAX){h=d;got=0;parts=[];pn=0;first=true;g.st='go';g.at=Date.now()}return}
   if(!h)return;const u=new Uint8Array(m.data);got+=u.length;if(got>h.size){h=null;return}parts.push(u);pn+=u.length;const g=G.get[h.id];if(!g)return;g.at=Date.now();const p=Math.floor(got/h.size*100),done=got===h.size;let ok=true;if(NA&&NA.put){if(pn>=262144||done)ok=put(done)}
   if(ok===false){gFail(h.id,'net');h=null;return}if(done){const art=/^data:image\/jpeg;base64,[A-Za-z0-9+/=]+$/.test(h.art||'')&&h.art.length<60000?h.art:'';G.files[h.id]={art,url:NA&&NA.put?'':URL.createObjectURL(new Blob(parts))};delete G.get[h.id];gSend({c:'got',id:h.id,to:f});const id=h.id;h=null;gUi();if(G.wait===id||G.S&&G.S.q&&!G.wait)gFresh()}else if(p>=g.p+4){g.p=p;gUi()}}}
/* ملف وصل: لو مستنيينه نشغّله، ولو اللي بعدها نزوّده في الدور من غير ما نقطع */
function gFresh(){const S=G.S;if(!S||!S.q)return;if(G.wait)return gApply();const c=cur();if(!c||sid(c)!==S.id)return;const all=S.q.map(gRes);let e=S.i+1;while(e<all.length&&!gNeed(all[e]))e++;const nx=all.slice(S.i+1,e);if(nx.length>Q.length-st.i-1){G.app=true;try{Q=[...Q.slice(0,st.i+1),...nx.map(slim)];tail=[];base=Q.slice();P.updateQueue(Q,st.i)}finally{G.app=false}}gAhead()}
/* ---- الشاشة */
let gT=0;function gUi(){if(gT)return;gT=setTimeout(()=>{gT=0;if(here().v==='party'){const b=$('#gb');if(b&&G.on&&b.dataset.on)b.innerHTML=gBody();else if(!b||G.on!==!!b.dataset.on)render(true)}},120)}
function gBody(){const n=gN(),up=G.links.some(l=>l.up),S=G.S,g=Object.values(G.get).filter(x=>x.st==='go'),nm=S?(S.yt?S.yt.q[S.yt.i].t:S.q[S.i].t):'';
 return`<div class="pcd"><small>كود الجلسة</small><b dir="ltr">${G.code}</b><button class="btn p" data-a="pshare">${ic('share-2')}ابعت الكود</button></div>
 <h2>مين معاك</h2>${Object.values(G.peers).map(p=>`<div class="item">${ic('user')}<span dir="auto">${esc(p.name)}<small>متصل</small></span></div>`).join('')||`<div class="item">${ic('loader-circle','spin')}<span>${up?'مستنيين حد يدخل بالكود':'بيتصل…'}<small>${up?'سيب التطبيق مفتوح لحد ما يدخل':'محتاج نت'}</small></span></div>`}
 ${nm?`<h2>شغّال عندكم</h2><div class="item">${ic(S.play?'play':'pause')}<span dir="auto">${esc(nm)}<small>${G.wait?(G.get[G.wait]&&G.get[G.wait].st==='no'?'ما وصلتش عندك':'مستنيين الأغنية توصلك'):!S.play?'واقفة عند الكل':!n?'لوحدك دلوقتي':S.buf?'بتبدأ…':Math.abs(G.d||0)<700?'ماشيين سوا':`فرق ${(Math.abs(G.d)/1000).toFixed(1)} ثانية، بيتظبط`}</small></span></div>`:n?`<p class="pad sub">شغّل أي أغنية وهتشتغل عندكم سوا.</p>`:''}
 ${[...g.map(x=>['download','بتوصلك',x]),...(G.up?[['upload','بتتبعت',G.up]]:[])].map(([i,l,x])=>`<div class="item">${ic(i)}<span dir="auto">${esc(x.t)}<small>${l} ${x.p}%</small><span class="pg"><i style="width:${x.p}%"></i></span></span></div>`).join('')}
 <button class="item dn" data-a="pleave">${ic('log-out')}<span>اخرج من الجلسة</span></button>`}
V.party=(r,v)=>{const nm=LS.g('pname','');v.innerHTML=bar('نسمع سوا')+(G.on?`<div id="gb" data-on="1">${gBody()}</div>`:`<div id="gb"><p class="pad sub" style="padding-bottom:14px">إنت وصاحبك على نفس الأغنية ونفس اللحظة. أي حد فيكم يشغّل أو يوقّف أو يغيّر، بيحصل عند التاني.</p>
 <div class="fld"><div class="l"><span>اسمك اللي هيظهر له</span></div><input class="inp" id="pnm" maxlength="24" value="${esc(nm)}" placeholder="اسمك" autocomplete="off"></div>
 ${r.code?'':`<button class="fm" data-a="pnew">${ic('users')}<span><b>ابدأ جلسة</b><small>هيطلعلك كود تبعته له</small></span></button><h2>معاك كود؟</h2>`}
 <div class="pjn"><input class="inp" id="pcd" dir="ltr" value="${esc(r.code||'')}" placeholder="XXXXX-XXXXX" autocapitalize="characters" autocomplete="off" aria-label="كود الجلسة"><button class="btn p" data-a="pjoin">انضم</button></div>
 <p class="pad sub" style="padding-top:18px">الأغاني المتخزنة على موبايلك بتتبعت له مباشرة عشان يسمعها معاك في الجلسة، ومش بتتحفظ في مكتبته.</p></div>`)};
function gAct(a){const nm=$('#pnm');if(nm)LS.s('pname',nm.value.trim());if(a==='pnew')gStart(rnd(5)+'-'+rnd(5));else if(a==='pjoin'){const c=pcode($('#pcd').value);if(!c)return toast('الكود مش مظبوط، 10 حروف وأرقام');delete here().code;gStart(c)}else if(a==='pleave')gLeave();
 else if(a==='pshare'){const t=`تعالى نسمع سوا على وتر\nالكود: ${G.code}\nمن التطبيق: الرئيسية ثم «نسمع سوا»\nأو من المتصفح على طول: ${PL}#j=${G.code}`;if(NA)NA.share(t,'');else if(navigator.share)navigator.share({text:t}).catch(()=>{});else navigator.clipboard.writeText(t).then(()=>toast('الدعوة اتنسخت'))}}
