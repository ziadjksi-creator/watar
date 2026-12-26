package app.watar;
import java.util.*;
public class CoreTest {
  static long clock=1000; static int fails=0, live=0;
  static class D implements Core.Deck { int i; double p; int du; boolean on,dead,prep; float v=1,sp=1; D nx; Core c; int readyAt; boolean bad, sc;
    D(int i,int du,Core c,boolean bad){ this.i=i;this.du=du;this.c=c;this.bad=bad; live++; }
    public void start(float s){ ck(!dead&&prep,"start on unprepared/dead"); on=true; sp=s; } public void pause(){ on=false; } public void seek(int m){ p=m; } public int pos(){ return (int)p; } public int dur(){ return du; } public void vol(float x){ v=x; } public void chain(Core.Deck n){ if(!sc&&!(n!=null&&((D)n).sc)) nx=(D)n; } public void release(){ if(!dead){ dead=true; on=false; live--; } } }
  static class H implements Core.Host { Core c; int[] du; Set<Integer> scs=new HashSet<Integer>(), bad=new HashSet<Integer>(), radio=new HashSet<Integer>(); List<D> all=new ArrayList<D>(); List<Integer> tr=new ArrayList<Integer>(); Map<Integer,Long> hd=new HashMap<Integer,Long>(); int maxOn; long silent;
    H(int... d){ du=d; c=new Core(this); }
    public Core.Deck open(int i){ D d=new D(i,du[i],c,bad.contains(i)); d.sc=scs.contains(i); all.add(d); return d; } public int size(){ return du.length; } public boolean live(int i){ return radio.contains(i); } public void changed(){} public void track(int i){ tr.add(i); } public void heard(int i,long m){ hd.put(i,(hd.containsKey(i)?hd.get(i):0)+m); } public void failed(int i){} public long now(){ return clock; }
    void run(int ms){ for(int t=0;t<ms;t+=20){ clock+=20; int on=0; for(D d:new ArrayList<D>(all)){ if(d.dead) continue; if(!d.prep){ if(d.bad) c.error(d); else { d.prep=true; c.prepared(d);} continue; } if(d.on){ d.p+=20*d.sp; if(d.p>=d.du){ d.p=d.du; d.on=false; D n=d.nx; if(n!=null&&!n.dead) n.on=true; c.completed(d); } } } for(D d:all) if(!d.dead&&d.on) on++; maxOn=Math.max(maxOn,on); if(on==0&&c.want) silent+=20; if((clock/20)%(c.fading()?2:12)==0) c.tick(); } } }
  static void ck(boolean b,String m){ if(!b){ fails++; System.out.println("FAIL "+m); } }
  static void done(String n){ System.out.println("ok  "+n); }
  public static void main(String[] a){
    H h=new H(60000,60000,60000); h.c.load(0,0,true); h.run(190000); ck(h.tr.equals(Arrays.asList(0,1,2,0)),"order "+h.tr); ck(!h.c.want,"stop at end"); ck(h.maxOn==1,"overlap"); ck(h.silent<=60,"gap "+h.silent); ck(h.hd.get(1)>58000&&h.hd.get(1)<61000,"heard "+h.hd); done("gapless, stops at end, listening time");
    h=new H(60000,60000); h.c.repeat=Core.ALL; h.c.load(0,0,true); h.run(200000); ck(h.tr.equals(Arrays.asList(0,1,0,1)),"repeat all "+h.tr); done("repeat all");
    h=new H(30000,30000); h.c.setRepeat(Core.ONE); h.c.load(1,0,true); h.run(100000); ck(h.c.idx==1&&h.tr.size()==4,"repeat one "+h.tr); done("repeat one");
    h=new H(60000,60000,60000); h.c.setXf(6000); h.c.load(0,0,true); h.run(55000); ck(h.c.idx==1&&h.c.fading(),"xf started"); D o=h.all.get(0),n=h.all.get(1); ck(o.on&&n.on,"both on"); ck(Math.abs(o.v*o.v+n.v*n.v-1)<.05,"equal power "+o.v+" "+n.v); h.run(6000); ck(!h.c.fading()&&o.dead&&n.v==1f,"xf end"); h.run(200000); ck(h.tr.equals(Arrays.asList(0,1,2,0)),"xf order "+h.tr); done("crossfade");
    h=new H(60000,60000); h.c.setXf(6000); h.c.load(0,0,true); h.run(56000); h.c.pause(); h.run(3000); int on=0; for(D d:h.all) if(d.on) on++; ck(on==0,"pause in fade"); h.c.play(); h.run(1000); ck(h.all.get(1).on&&h.all.get(1).v==1f,"resume"); done("pause during crossfade");
    h=new H(60000,60000,60000); h.bad.add(1); h.c.load(0,0,true); h.run(70000); ck(h.c.idx==2&&h.c.want,"skip broken "+h.c.idx+h.tr); done("broken track skipped");
    h=new H(60000,60000,60000,60000,60000,60000); for(int i=0;i<6;i++) h.bad.add(i); h.c.setRepeat(1); h.c.load(0,0,true); h.run(5000); ck(!h.c.want,"all broken must stop"); done("all broken stops");
    h=new H(60000,60000); h.c.load(0,0,true); h.run(45000); ck(h.c.chained,"chained"); h.c.seek(1000); ck(h.c.next==null&&h.all.get(0).nx==null,"unchain"); h.run(20000); ck(h.c.idx==0,"still 0"); done("seek back near end");
    h=new H(60000,60000,60000); h.c.load(0,0,true); h.run(50000); h.c.moved(1); h.run(15000); ck(h.c.idx==2,"moved "+h.c.idx); done("queue reordered near end");
    h=new H(60000,60000); h.c.load(0,0,true); h.run(50000); h.c.setSleepEnd(true); h.run(30000); ck(!h.c.want&&h.c.idx==1,"sleep end"); h.c.play(); h.run(1000); ck(h.c.want&&h.c.pos()>500,"play after sleep"); done("sleep at end of track");
    h=new H(0,60000); h.radio.add(0); h.c.load(0,0,true); h.all.get(0).du=1<<30; h.run(60000); ck(h.c.idx==0&&h.all.size()==1,"radio"); done("radio never preloads");
    h=new H(60000,60000); h.c.setSpeed(2f); h.c.load(0,0,true); h.run(31000); ck(h.c.idx==1&&((D)h.c.cur).sp==2f,"speed carry"); done("speed carries over");
    h=new H(60000,60000); h.c.idx=1; h.c.startPos=30000; h.c.play(); h.run(1000); ck(h.c.pos()>30000,"resume pos "+h.c.pos()); h.c.prev(); h.run(500); ck(h.c.idx==1&&h.c.pos()<1000,"prev restarts"); h.c.prev(); h.run(500); ck(h.c.idx==0,"prev"); done("resume + prev");
    h=new H(60000,60000,60000,60000); h.scs.add(1); h.scs.add(2); h.c.load(0,0,true); h.run(250000); ck(h.tr.equals(Arrays.asList(0,1,2,3,0)),"sc order "+h.tr); ck(h.maxOn==1,"sc overlap"); ck(h.silent<=120,"sc gap "+h.silent); done("soundcloud mixed with normal tracks");
    Random r=new Random(7); for(int k=0;k<300;k++){ live=0; h=new H(9000,25000,40000,3000,60000); if(k%3==0) h.bad.add(r.nextInt(5)); h.c.setXf(r.nextInt(3)*4000); h.c.load(0,0,true); for(int s=0;s<40;s++){ switch(r.nextInt(11)){ case 0:h.c.next();break; case 1:h.c.prev();break; case 2:h.c.toggle();break; case 3:h.c.seek(r.nextInt(60000));break; case 4:h.c.moved(r.nextInt(5));break; case 5:h.c.setXf(r.nextInt(3)*4000);break; case 6:h.c.setRepeat(r.nextInt(3));break; case 7:h.c.setSpeed(1+r.nextInt(2));break; case 8:h.c.jump(r.nextInt(5));break; case 9:h.c.setSleepEnd(r.nextBoolean());break; default:} h.run(r.nextInt(9000)); ck(live<=3,"deck leak "+live); ck(h.maxOn<=2,"3 at once"); int z=0; for(D d:h.all) if(d.on) z++; if(!h.c.want) ck(z==0,"sound while paused"); } h.c.stop(); ck(live==0,"leak after stop "+live); }
    done("300 random sessions"); System.out.println(fails==0?"ALL PASS":fails+" FAILURES"); System.exit(fails==0?0:1);
  }
}
