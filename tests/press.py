# Run from repository root with python3 tests/press.py and a JDK on PATH.
from pathlib import Path
import tempfile, subprocess
s=Path('Orange.java').read_text()
def section(a,b):return s[s.index(a):s.index(b,s.index(a))]
test="""import java.util.*;
class Orange {
 static class KeyEvent{
 static final int KEYCODE_BUTTON_B=97,ACTION_DOWN=0,ACTION_UP=1;
 int a,t; KeyEvent(int a,int t){this.a=a;this.t=t;}
 int getDownTime(){return t;} int getAction(){return a;} int getEventTime(){return t;}
 int getRepeatCount(){return a==2?1:0;} boolean isCanceled(){return t==123;}
 }
 static class SystemClock{static long now; static long uptimeMillis(){return now;}}
 static class Clock extends HashMap<Runnable,Long>{
 void removeCallbacks(Runnable r){remove(r);}
 void postAtTime(Runnable r,long t){put(r,t);}
 void postDelayed(Runnable r,long t){put(r,SystemClock.now+t);}
 void advance(int t){SystemClock.now=t;for(Runnable r:new ArrayList<>(keySet()))if(get(r)<=t)r.run();}
 }
 Clock h=new Clock();
 Map<String,Integer> data=new HashMap<>();
 static Map<String,Integer> prefs(Orange o){return o.data;}
 boolean enabled=true,home=true,pending; String foreground="home";
 boolean available(){return enabled;} boolean useHome(Orange o,String p){return home;}
 static class EditorSession{static boolean control; static boolean controlling(Orange o){return control;}}
 static final int DEFAULT=113;
 int selection(Orange o){return 0;} static int[] CODES={113};
 Orange preview=null; boolean editing(){return true;}
 List<Integer> log=new ArrayList<>();
 void performGlobalAction(int v){log.add(v);}
 void release(){pending=false;}
 boolean adjust(int a,Press button){log.add(a);return true;} void togglePad(){log.add(10);} void toggleNight(){log.add(11);} void toggleBluetooth(){log.add(12);} void launchSpace(){log.add(8);}
 void beginKey(Press p,long e,int k){owner=p;log.add(k);}
 void endKey(KeyEvent e){log.add(-1);owner=null;}
 static final int GLOBAL_ACTION_HOME=1,GLOBAL_ACTION_RECENTS=2,GLOBAL_ACTION_BACK=3,GLOBAL_ACTION_NOTIFICATIONS=4,GLOBAL_ACTION_QUICK_SETTINGS=5;
"""+section("    static final int[] GLOBALS","    static String title")+section("    static int resolveAction","    private boolean adjust")+section("    static boolean grayPreset","    static String summary")+section("    static final int[] HOLD_TIMES","    // Keep press ownership")+"""
 void check(Integer... expected){assert log.equals(Arrays.asList(expected)):log;log.clear();}
 boolean press(int id,int a,int t){return buttons[id].handle(new KeyEvent(a,t));}
 void runTests(){
 assert holdMillis(this)==600;
 assert mapping(this,3)==ORIGINAL;
 EditorSession.control=true;assert mapping(this,3)==ACTION_PAIR;
 press(3,0,0);press(3,1,200);check(8);
 press(3,0,0);h.advance(600);press(3,1,850);check(113,-1);
 data.put("map3",114);assert mapping(this,3)==114;
 EditorSession.control=false;assert mapping(this,3)==114;data.clear();
 assert mapping(this,3)==ORIGINAL;
 data.put("map3",0);data.put("tap3",10);data.put("hold3",10);
 press(3,0,0);press(3,1,120);check(10);
 press(3,0,0);h.advance(600);h.advance(810);press(3,1,910);check(10);data.clear();
 assert resolveAction(RETRO_BACK,"com.retroarch.aarch64")==KEY_BASE+97;
 assert resolveAction(RETRO_BACK,"com.android.settings")==2;
 assert resolveAction(2,"com.retroarch.aarch64")==2;
 press(0,0,0);h.advance(600);check(2);press(0,1,900);check();
 for(int id=0;id<4;id++)for(int ms:HOLD_TIMES){
 data.put("holdMillis",ms);data.put("map"+id,0);data.put("tap"+id,2);data.put("hold"+id,4);
 Map<String,Integer> saved=new HashMap<>(data);
 press(id,0,0);h.advance(ms-1);check();press(id,1,ms-1);h.advance(2000);check(3);
 press(id,0,10);h.advance(ms+9);check();h.advance(ms+10);check(5);
 press(id,2,1500);h.advance(1800);press(id,1,2000);check();
 press(id,0,0);press(id,1,ms);h.advance(2000);check(5);
 press(id,0,0);press(id,1,123);h.advance(2000);check();
 press(id,0,0);for(Press p:buttons)p.cancelAction();h.advance(2000);press(id,1,2100);check();
 press(id,0,0);enabled=false;h.advance(2000);enabled=true;press(id,1,2100);check();
 press(id,0,0);foreground="other";h.advance(2000);press(id,1,2100);foreground="home";check();
 assert data.equals(saved);assert h.isEmpty();
 }
 data.put("hold0",5);press(0,0,0);h.advance(2000);press(0,1,2300);check();
 data.put("map0",-1);press(0,0,0);check(1);h.advance(2000);press(0,1,2300);check();
 home=false;press(0,0,0);h.advance(3000);check(113);press(0,1,3300);check(-1);
 data.put("map1",-1);assert !press(1,0,0);
 data.put("map2",114);press(2,0,0);h.advance(3000);check(114);press(2,1,3500);check(-1);
 home=true;data.put("holdMillis",600);data.put("map1",0);
 for(int light:new int[]{DIMMER,BRIGHTER}){
   data.put("tap1",light);data.put("hold1",light);
   press(1,0,0);press(1,1,120);h.advance(800);check(light);
   press(1,0,0);h.advance(600);h.advance(740);press(1,1,800);h.advance(999);check(light,light,light);
   press(1,0,0);h.advance(600);enabled=false;h.advance(740);enabled=true;press(1,1,900);check(light,light);
   data.put("tap1",2);press(1,0,0);press(1,1,210);check(3);
   press(1,0,0);h.advance(600);press(1,1,900);check(light);
 }
 assert level(254,BRIGHTER)==255&&level(6,DIMMER)==5&&level(2,DIMMER)==2;
 data.put("tap1",KEY_BASE+113);data.put("hold1",KEY_BASE+113);
 press(1,0,0);press(1,1,200);check(113,-1);
 press(1,0,0);h.advance(599);check();h.advance(600);check(113);press(1,1,900);check(-1);
 data.put("tap1",SPACE);press(1,0,0);press(1,1,100);check(8);
 data.put("map1",0);data.put("tap1",BRIGHTER);data.put("hold1",NIGHT);
 press(1,0,0);press(1,1,200);h.advance(1000);check(BRIGHTER);
 press(1,0,0);h.advance(600);h.advance(1500);press(1,1,1600);check(NIGHT);
 data.put("map2",0);data.put("tap2",DIMMER);data.put("hold2",BLUETOOTH);
 press(2,0,0);press(2,1,200);h.advance(1000);check(DIMMER);
 press(2,0,0);h.advance(600);h.advance(1500);press(2,1,1600);check(BLUETOOTH);
 assert h.isEmpty();System.out.println("PASS: four buttons x four durations, defaults, cancellation, delayed callback, held keys, original, disabled, night mode and bluetooth actions");
 }
 public static void main(String[] args){new Orange().runTests();}
}
"""
with tempfile.TemporaryDirectory() as tmp:
    source=Path(tmp)/'Orange.java'
    source.write_text(test.replace('Context c','Orange c').replace('.getInt(','.getOrDefault('))
    subprocess.run(['javac',str(source)],check=True)
    subprocess.run(['java','-ea','-cp',tmp,'Orange'],check=True)
