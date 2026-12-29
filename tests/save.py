"""Exercise the real draft guard and dirty comparisons without Android or stored preferences."""
from pathlib import Path
import subprocess,tempfile
s=Path('Status.java').read_text()
def block(start,end):
    a=s.index(start)
    return s[a:s.index(end,a)]
java="""import java.util.*;
class Status {
 static class Bundle{}
 static class Orange {
  static final int ACTION_PAIR=0, ORIGINAL=-1;
  static int mapping(Status c,int id){return c.mode;}
  static int action(Status c,int id,boolean held){return held?1:0;}
  static Set<String> apps(Status c){return new HashSet<>(Arrays.asList("emulator"));}
  static boolean smart(Status c){return true;}
 }
 int mode;
 boolean pairChanged(int id,int... draft){return """+block('boolean changed=Orange.mapping(this,id)!=Orange.ACTION_PAIR',';').split('=',1)[1]+""";}
 boolean appsChanged(boolean[] smart, Set<String> selected){return """+block('footer.update(smart[0]',',true,').replace('footer.update(','')+""";}
 static class android {
  static class app {
   static class AlertDialog {
    static final int BUTTON_NEGATIVE=0;
    interface Click{void act(Object d,int n);}
    interface Dismiss{void act(Object d);}
    Click discard;Dismiss dismiss;
    void setOnDismissListener(Dismiss d){dismiss=d;}
    void show(){}
    AlertDialog getButton(int n){return this;}
    void requestFocus(){}
    static class Builder {
     AlertDialog dlg=new AlertDialog();
     Builder(Status s){}
     Builder setTitle(String v){return this;}
     Builder setMessage(String v){return this;}
     Builder setNegativeButton(String v,Click c){return this;}
     Builder setPositiveButton(String v,Click c){dlg.discard=c;return this;}
     AlertDialog create(){return dlg;}
    }
   }
  }
 }
 int[] pendingPair;
"""+block('    private boolean dirty;', '    void requestClose()')+"""
 int left;
 void run(){
  for(int i=0;i<4;i++){
   mode=0; assert !pairChanged(i,0,1);assert pairChanged(i,2,1);assert pairChanged(i,0,2);
   mode=-1;assert pairChanged(i,0,1);mode=113;assert pairChanged(i,0,1);
  }
  Set<String> apps=Orange.apps(this);
  assert !appsChanged(new boolean[]{true},apps);
  assert appsChanged(new boolean[]{false},apps);apps.clear();assert appsChanged(new boolean[]{true},apps);
  Runnable leave=()->left++;
  assert !confirmDiscard(leave);dirty=true;
  assert confirmDiscard(leave);android.app.AlertDialog first=discard;
  assert confirmDiscard(leave)&&first==discard;
  first.dismiss.act(null);assert dirty&&left==0;
  assert confirmDiscard(leave);discard.discard.act(null,1);
  assert !dirty&&left==1;
  System.out.println("PASS: changed, reverted, alternate assignment, app selection, keep editing, discard and duplicate prompt");
 }
 public static void main(String[] args){new Status().run();}
}
"""
with tempfile.TemporaryDirectory() as d:
    src=Path(d)/'Status.java'
    src.write_text(java)
    subprocess.run(['java','-ea',str(src)],check=True)
