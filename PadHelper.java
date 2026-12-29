package local.pocket.orange;

import android.accessibilityservice.AccessibilityService;
import android.app.KeyguardManager;
import android.content.*;
import android.os.*;
import android.view.accessibility.*;
import android.widget.Toast;
import java.util.List;

/** Optional user-initiated switch through the Pocket Block's own controller UI. */
public final class PadHelper extends AccessibilityService {
    private static final String AYA="com.ayaneo.home";
    private static final String SCREEN="com.ayaneo.settings.ui.global.SettingMainActivity";
    private static PadHelper instance;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable step=this::advance;
    private int desired=-1;
    private SwitchScreen screen;
    private boolean clicked,opened,dialog;
    private int navClicks,customClicks;
    private long deadline;
    static boolean ready(){return instance!=null;}
    @Override public void onServiceConnected(){instance=this;}
    @Override public void onAccessibilityEvent(AccessibilityEvent ignored){}
    @Override public void onInterrupt(){stop();}
    @Override public void onDestroy(){stop();if(instance==this)instance=null;super.onDestroy();}
    private void stop(){
        handler.removeCallbacks(step);desired=-1;
        if(screen!=null){
            SwitchScreen current=screen;screen=null;
            current.finishActivity(1);
            current.finish();
        }
    }
    public static final class SwitchScreen extends android.app.Activity {
        @Override protected void onCreate(Bundle state){
            super.onCreate(state);
            PadHelper owner=instance;
            if(owner==null||owner.desired<0||owner.screen!=null){finish();return;}
            owner.screen=this;
            try{
                startActivityForResult(new Intent().setClassName(AYA,SCREEN),1);
            }catch(ActivityNotFoundException|SecurityException e){owner.done("AYANEO settings unavailable");}
        }
        @Override protected void onActivityResult(int r,int result,Intent data){
            super.onActivityResult(r,result,data);
            if(instance!=null&&instance.screen==this)instance.stop();
            finish();
        }
    }
    private void done(String message){
        stop();
        Toast.makeText(this,message,Toast.LENGTH_SHORT).show();
    }
    static void toggle(Context c){
        if(instance==null){
            Toast.makeText(c,"Enable Pocket Orange D-pad in Accessibility",Toast.LENGTH_SHORT).show();
            return;
        }
        instance.begin();
    }
    private void begin(){
        int mode=Orange.padMode(this);
        if(desired!=-1||mode<0||getSystemService(KeyguardManager.class).isKeyguardLocked())return;
        desired=1-mode;
        clicked=opened=dialog=false;navClicks=customClicks=0;

        deadline=SystemClock.uptimeMillis()+5500;
        try{
            startActivity(new Intent(this,SwitchScreen.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS));
            handler.postDelayed(step,300);
        }catch(ActivityNotFoundException|SecurityException e){done("AYANEO settings unavailable");}
    }
    private AccessibilityNodeInfo find(AccessibilityNodeInfo root,String name){
        List<AccessibilityNodeInfo> matches=root.findAccessibilityNodeInfosByViewId(AYA+":id/"+name);
        if(matches.size()!=1)return null;
        AccessibilityNodeInfo v=matches.get(0);
        return v.isVisibleToUser()&&AYA.contentEquals(v.getPackageName())?v:null;
    }
    private boolean click(AccessibilityNodeInfo v){
        return v!=null&&v.isClickable()&&v.isEnabled()&&v.performAction(AccessibilityNodeInfo.ACTION_CLICK);
    }
    // The firmware's navigation rail responds to touch, while ACTION_CLICK only moves focus.
    private void touchController(AccessibilityNodeInfo nav){
        android.graphics.Rect bounds=new android.graphics.Rect();
        nav.getBoundsInScreen(bounds);
        if(bounds.isEmpty()||!nav.isEnabled()||!nav.refresh()||!nav.isVisibleToUser())return;
        android.graphics.Path path=new android.graphics.Path();
        path.moveTo(bounds.centerX(),bounds.centerY());
        android.accessibilityservice.GestureDescription.Builder builder=new android.accessibilityservice.GestureDescription.Builder();
        builder.addStroke(new android.accessibilityservice.GestureDescription.StrokeDescription(path,0,65));
        dispatchGesture(builder.build(),null,null);
    }
    private void advance(){
        if(desired<0)return;
        if(getSystemService(KeyguardManager.class).isKeyguardLocked()){stop();return;}
        boolean changed=clicked&&Orange.padMode(this)==desired;
        String result=desired==1?"Left joystick":"D-pad";
        if(SystemClock.uptimeMillis()>=deadline){
            done(changed?result:"Couldn’t switch. Check AYANEO → Controller → Custom Button.");
            return;
        }
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(root==null){handler.postDelayed(step,100);return;}
        if(!AYA.contentEquals(root.getPackageName())){
            if(opened){if(changed)done(result);else stop();return;}
            handler.postDelayed(step,100);return;
        }
        AccessibilityNodeInfo nav=find(root,"nav_handler"),row=find(root,"rl_direction_joystick");
        if(changed){
            done(result);return;
        }else if(!clicked){
            if(Orange.padMode(this)!=1-desired){stop();return;}
            if(dialog){
                AccessibilityNodeInfo d=find(root,"tv_direction_dpad_mode"),j=find(root,"tv_left_joystick_mode");
                if(d!=null&&j!=null)clicked=click(desired==1?j:d);
            }else if(nav!=null&&find(root,"tv_sys_setting")!=null){
                opened=true;
                if(row!=null)dialog=click(row);
                else if(find(root,"rl_custom_button")!=null){
                    if(customClicks++<3)click(find(root,"rl_custom_button"));
                }else if(navClicks++<2)touchController(nav);
            }
        }
        handler.postDelayed(step,270);
    }
}
