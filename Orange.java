package local.pocket.orange;

import android.accessibilityservice.AccessibilityService;
import android.app.KeyguardManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.view.accessibility.AccessibilityEvent;
import android.view.inputmethod.InputMethodManager;

public class Orange extends AccessibilityService {
    static final String POCKET="local.pocket.orange/.Keys";
    static final String GBOARD="com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME";
    static final String IME=Settings.Secure.DEFAULT_INPUT_METHOD;
    static final int DEFAULT=KeyEvent.KEYCODE_CTRL_LEFT;
    static final int[] CODES={DEFAULT,KeyEvent.KEYCODE_CTRL_RIGHT,KeyEvent.KEYCODE_SHIFT_RIGHT,
        KeyEvent.KEYCODE_F1,KeyEvent.KEYCODE_F2,KeyEvent.KEYCODE_F3,KeyEvent.KEYCODE_F4,
        KeyEvent.KEYCODE_F5,KeyEvent.KEYCODE_F6,KeyEvent.KEYCODE_F7,KeyEvent.KEYCODE_F8,
        KeyEvent.KEYCODE_F9,KeyEvent.KEYCODE_F10,KeyEvent.KEYCODE_F11,KeyEvent.KEYCODE_F12,
        KeyEvent.KEYCODE_C,KeyEvent.KEYCODE_BUTTON_C,KeyEvent.KEYCODE_BUTTON_THUMBL,
        KeyEvent.KEYCODE_BUTTON_A,KeyEvent.KEYCODE_BUTTON_B};
    static final String[] LABELS={"Ctrl (left)","Ctrl (right)","Shift (right)",
        "F1","F2","F3","F4","F5","F6","F7","F8","F9","F10","F11","F12","C (keyboard)","C (gamepad)","L3 (gamepad)",
        "A (gamepad)","B (gamepad)"};
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("button",MODE_PRIVATE);}
    static boolean smart(Context c){return prefs(c).getBoolean("smart",false);}
    static java.util.Set<String> apps(Context c){
        return prefs(c).getStringSet("apps",java.util.Collections.emptySet());
    }
    static boolean useHome(Context c,String pkg){return smart(c)&&!apps(c).contains(pkg);}
    static int selection(Context c){
        int code=prefs(c).getInt("output",DEFAULT);
        for(int i=0;i<CODES.length;i++)if(CODES[i]==code)return i;
        return 0;
    }
    static String keyboard(Context c){return Settings.Secure.getString(c.getContentResolver(),IME);}
    static boolean enabledIme(Context c){
        return c.getSystemService(InputMethodManager.class).getEnabledInputMethodList()
            .stream().anyMatch(i->POCKET.equals(i.getId()));
    }
    private final Handler h=new Handler(Looper.getMainLooper());
    private boolean pending,held,active;
    private long start,delivered;
    private int code,device;
    private String foreground="";
    private final Runnable finish=this::release;
    private final Runnable connect=new Runnable(){
        public void run(){
            if(!pending||active)return;
            if(getSystemService(KeyguardManager.class).isKeyguardLocked()){release();return;}
            if(POCKET.equals(keyboard(Orange.this))&&Keys.send(start,code,device,true)){
                active=true;
                delivered=SystemClock.uptimeMillis();
                h.removeCallbacks(finish);
                h.postDelayed(finish,held?60000:55);
            }else h.postDelayed(this,12);
        }
    };
    @Override public void onServiceConnected(){PairSetup.service=this;EditorSession.recover(this);restore();}
    @Override public void onAccessibilityEvent(AccessibilityEvent event){
        if(event.getPackageName()==null)return;
        String pkg=event.getPackageName().toString();
        PairSetup.window(pkg);
        if(pkg.equals("com.google.android.inputmethod.latin")||pkg.equals("com.android.systemui"))return;
        if(pkg.equals(getPackageName())&&!Status.class.getName().contentEquals(
                String.valueOf(event.getClassName())))return;
        if(!pkg.equals(foreground)){
            if(pending)release();
            for(Press b:buttons)b.cancelAction();
        }
        foreground=pkg;
        if(pkg.equals("com.ayaneo.home")&&panelHost!=null&&"android.view.ViewGroup".contentEquals(String.valueOf(event.getClassName())))maybeDismiss();
    }
    @Override public void onInterrupt(){release();for(Press b:buttons)b.clear();}
    @Override public boolean onUnbind(Intent intent){
        EditorSession.recover(this);
        return super.onUnbind(intent);
    }
    @Override public void onDestroy(){if(PairSetup.service==this){PairSetup.cancel();PairSetup.service=null;}onInterrupt();super.onDestroy();}
    private boolean switchIme(String id){
        try{return getSoftKeyboardController().switchToInputMethod(id);}
        catch(IllegalStateException | SecurityException unavailable){return false;}
    }
    private void restore(){
        if(POCKET.equals(keyboard(this)))
            switchIme(GBOARD);
    }
    private void release(){
        h.removeCallbacks(connect);
        h.removeCallbacks(finish);
        if(active)Keys.send(start,code,device,false);
        if(pending)restore();
        pending=held=active=false;owner=null;
    }
    private boolean available(){
        return prefs(this).getBoolean("enabled",true)&&
            !getSystemService(KeyguardManager.class).isKeyguardLocked();
    }
    static final String[] NAMES={"Orange outside hotkey apps","1  ·  Mode","2  ·  Side","Gray bar  ·  AYANEO"};
    static final String[] ACTIONS={"Home","Recent Apps","Back","Notifications","Quick Settings","Disabled","Brightness up","Brightness down","AYA Space","Back (B in RetroArch)","D-pad / joystick","Night mode","Bluetooth"};
    static final int[] GLOBALS={GLOBAL_ACTION_HOME,GLOBAL_ACTION_RECENTS,GLOBAL_ACTION_BACK,
        GLOBAL_ACTION_NOTIFICATIONS,GLOBAL_ACTION_QUICK_SETTINGS,0};
    static final int ORIGINAL=-1, ACTION_PAIR=0;
    // IDs 0..5 and all existing map/output preferences retain their 5.4 meanings.
    static final int BRIGHTER=6,DIMMER=7,SPACE=8,RETRO_BACK=9,PAD=10,NIGHT=11,BLUETOOTH=12,KEY_BASE=1000;
    static boolean brightness(int a){return a==BRIGHTER||a==DIMMER;}
    static int keyIndex(int a){
        for(int i=0;i<CODES.length;i++)if(a==KEY_BASE+CODES[i])return i;
        return -1;
    }
    static String title(int a){
        int k=keyIndex(a);
        return k>=0?LABELS[k]:a>=0&&a<ACTIONS.length?ACTIONS[a]:"Disabled";
    }
    static int resolveAction(int value,String app){
        if(value!=RETRO_BACK)return value;
        return app.equals("com.retroarch")||app.startsWith("com.retroarch.")?
            KEY_BASE+KeyEvent.KEYCODE_BUTTON_B:2;
    }
    static int level(int current,int action){
        // Never increase a dim screen when the user requests less light.
        return action==BRIGHTER?Math.min(255,current+13):Math.min(current,Math.max(5,current-13));
    }
    private boolean adjust(int action,Press button){
        ContentResolver r=getContentResolver();
        try{
            if(!Settings.System.canWrite(this)||
                Settings.System.getInt(r,Settings.System.SCREEN_BRIGHTNESS_MODE,-1)!=Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL)return false;
            int value=Settings.System.getInt(r,Settings.System.SCREEN_BRIGHTNESS,-1);
            if(value<0||value>255)return false;
            // Firmware may impose a lower ceiling. Stop if the last step made no progress.
            if(button.lastLevel>=0&&(action==BRIGHTER?value<=button.lastLevel:value>=button.lastLevel))return false;
            button.lastLevel=value;
            int next=level(value,action);
            return next!=value&&Settings.System.putInt(r,Settings.System.SCREEN_BRIGHTNESS,next);
        }catch(SecurityException denied){return false;}
    }
    static final String NIGHT_DISPLAY="night_display_activated";
    static final String EXTRA_DIM="reduce_bright_colors_activated";
    static final int[] NIGHT_LEVELS={5,15,30,50};
    static int nightLevel(Context c){
        int saved=prefs(c).getInt("nightLevel",5);
        for(int n:NIGHT_LEVELS)if(saved==n)return n;
        return 5;
    }
    static boolean bluetoothReady(Context c){
        return c.checkSelfPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
            ==android.content.pm.PackageManager.PERMISSION_GRANTED;
    }
    private static int readSecure(ContentResolver r,String key){
        try{return Settings.Secure.getInt(r,key,0);}
        catch(SecurityException denied){
            android.util.Log.w("PocketOrange","Cannot read secure "+key+": "+denied.getMessage());
            return -1;
        }
    }
    private static boolean putSecure(ContentResolver r,String key,int value){
        try{return Settings.Secure.putInt(r,key,value);}
        catch(SecurityException denied){
            android.util.Log.w("PocketOrange","Cannot write secure "+key+": "+denied.getMessage());
            return false;
        }
    }
    private static int readSystem(ContentResolver r,String key){
        try{return Settings.System.getInt(r,key,-1);}
        catch(SecurityException denied){
            android.util.Log.w("PocketOrange","Cannot read system "+key+": "+denied.getMessage());
            return -1;
        }
    }
    private static boolean putSystem(ContentResolver r,String key,int value){
        try{return Settings.System.putInt(r,key,value);}
        catch(SecurityException denied){
            android.util.Log.w("PocketOrange","Cannot write system "+key+": "+denied.getMessage());
            return false;
        }
    }
    private void toggleNight(){
        ContentResolver r=getContentResolver();
        SharedPreferences p=prefs(this);
        if(!EditorSession.granted(this)){
            android.widget.Toast.makeText(this,"Pair Pocket Orange in setup for Night mode",android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        int nd=readSecure(r,NIGHT_DISPLAY);
        int ed=readSecure(r,EXTRA_DIM);
        // Fall back to saved state when Android 12 blocks reading non-@Readable secure keys.
        boolean unreadable=nd<0||ed<0;
        boolean active=p.getBoolean("nightActive",false)&&(unreadable||nd==1||ed==1);
        boolean canBrightness=Settings.System.canWrite(this)
            &&readSystem(r,Settings.System.SCREEN_BRIGHTNESS_MODE)==Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL;
        if(active){
            int prevDisplay=Math.max(0,p.getInt("nightPrevDisplay",0));
            int prevDim=Math.max(0,p.getInt("nightPrevDim",0));
            int prevBrightness=p.getInt("nightPrevBrightness",-1);
            boolean okNd=putSecure(r,NIGHT_DISPLAY,prevDisplay);
            boolean okEd=putSecure(r,EXTRA_DIM,prevDim);
            boolean okBright=canBrightness&&prevBrightness>=0&&prevBrightness<=255
                &&putSystem(r,Settings.System.SCREEN_BRIGHTNESS,prevBrightness);
            p.edit().putBoolean("nightActive",false).apply();
            String msg=okNd&&okEd?"Night mode off":okNd?"Night mode off (Extra Dim blocked)":
                okEd?"Night mode off (Night Light blocked)":okBright?"Brightness restored (display blocked)":"Night mode write blocked";
            android.widget.Toast.makeText(this,msg,android.widget.Toast.LENGTH_SHORT).show();
        }else{
            int prevBrightness=readSystem(r,Settings.System.SCREEN_BRIGHTNESS);
            boolean okNd=putSecure(r,NIGHT_DISPLAY,1);
            boolean okEd=putSecure(r,EXTRA_DIM,1);
            boolean okBright=canBrightness&&putSystem(r,Settings.System.SCREEN_BRIGHTNESS,nightLevel(this));
            if(okNd||okEd||okBright){
                p.edit()
                    .putInt("nightPrevDisplay",Math.max(0,nd))
                    .putInt("nightPrevDim",Math.max(0,ed))
                    .putInt("nightPrevBrightness",prevBrightness)
                    .putBoolean("nightActive",true)
                    .apply();
            }
            String msg;
            if(okNd&&okEd)msg=canBrightness?"Night mode on":"Night mode on (manual brightness off)";
            else if(okNd)msg="Night mode on (Extra Dim blocked)";
            else if(okEd)msg="Night mode on (Night Light blocked)";
            else if(okBright)msg="Dimmed only (Night/Extra Dim blocked)";
            else msg="Night mode write blocked";
            android.widget.Toast.makeText(this,msg,android.widget.Toast.LENGTH_SHORT).show();
        }
    }
    private void toggleBluetooth(){
        BluetoothManager bm=getSystemService(BluetoothManager.class);
        BluetoothAdapter bt=bm==null?null:bm.getAdapter();
        if(bt==null){
            android.widget.Toast.makeText(this,"Bluetooth unavailable",android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        if(!bluetoothReady(this)){
            android.widget.Toast.makeText(this,"Allow Bluetooth access in Pocket Orange",android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        try{
            int state=bt.getState();
            if(state==BluetoothAdapter.STATE_TURNING_ON||state==BluetoothAdapter.STATE_TURNING_OFF)return;
            boolean on=state==BluetoothAdapter.STATE_ON;
            boolean ok=on?bt.disable():bt.enable();
            if(ok){
                android.widget.Toast.makeText(this,on?"Bluetooth off":"Bluetooth on",android.widget.Toast.LENGTH_SHORT).show();
            }else{
                // Android 13+ blocks programmatic toggling for apps targeting API 33+.
                startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            }
        }catch(SecurityException denied){
            android.widget.Toast.makeText(this,"Allow Bluetooth access in Pocket Orange",android.widget.Toast.LENGTH_SHORT).show();
        }catch(ActivityNotFoundException unavailable){
            android.widget.Toast.makeText(this,"Bluetooth settings unavailable",android.widget.Toast.LENGTH_SHORT).show();
        }
    }
    private void launchSpace(){
        try{
            startActivity(new Intent().setClassName("com.ayaneo.home","com.ayaneo.space.ui.global.SpaceActivity")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS));
        }catch(ActivityNotFoundException|SecurityException unavailable){
            android.widget.Toast.makeText(Orange.this,"AYA Space unavailable",android.widget.Toast.LENGTH_SHORT).show();
        }
    }
    private static final String STICKS="yt_gamepad_swap_map_sticks";
    static int padMode(Context c){
        if(!"Pocket_Block".equalsIgnoreCase(Build.DEVICE))return -1;
        try{
            int mode=Settings.System.getInt(c.getContentResolver(),STICKS,-1);
            return mode==0||mode==1?mode:-1;
        }catch(SecurityException unavailable){return -1;}
    }
    private void togglePad(){PadHelper.toggle(this);}
    static boolean grayPreset(Context c,int id){
        return id==3&&prefs(c).getInt("map3",ORIGINAL)==ORIGINAL&&EditorSession.controlling(c);
    }
    static int mapping(Context c,int id){
        if(grayPreset(c,id))return ACTION_PAIR;
        // Orange reaches this route only outside hotkey apps in Smart Mode.
        // An explicit Home only choice stores ORIGINAL and must win on upgrade.
        return prefs(c).getInt("map"+id,id==0?ACTION_PAIR:ORIGINAL);
    }
    static int action(Context c,int id,boolean hold){
        if(grayPreset(c,id))return hold?KEY_BASE+DEFAULT:SPACE;
        return prefs(c).getInt((hold?"hold":"tap")+id,id==2?2:hold?1:0);
    }
    static String summary(Context c,int id){
        int m=mapping(c,id);
        if(m==ORIGINAL)return id==0?"Home":"Original";
        if(m==ACTION_PAIR){
            int a=action(c,id,false),b=action(c,id,true);
            return title(a)+(a==b?"":" / "+title(b));
        }
        for(int i=0;i<CODES.length;i++)if(CODES[i]==m)return LABELS[i];
        return "Unknown";
    }
    static final int[] HOLD_TIMES={400,600,800,1000};
    static int holdMillis(Context c){
        int saved=prefs(c).getInt("holdMillis",600);
        for(int ms:HOLD_TIMES)if(saved==ms)return ms;
        return 600;
    }
    // Decide on key-down. A release can never be routed to a second app.
    private final class Press implements Runnable {
        final int id;
        long down=-1;
        String origin;
        int kind;
        Press(int id){this.id=id;}
        int threshold;
        boolean armed,repeated;
        int tap,hold,lastLevel;
        void cancelAction(){armed=false;h.removeCallbacks(this);}
        void clear(){cancelAction();down=-1;origin=null;}
        boolean valid(){
            return armed&&origin.equals(foreground)&&available()&&mapping(Orange.this,id)==ACTION_PAIR
                &&(id!=0||useHome(Orange.this,foreground))&&(preview==null||!preview.editing())
                &&tap==action(Orange.this,id,false)&&hold==action(Orange.this,id,true);
        }
        @Override public void run(){
            if(!valid()||SystemClock.uptimeMillis()-down>=60000){cancelAction();return;}
            if(brightness(hold)){
                repeated=true;
                if(adjust(hold,this))h.postDelayed(this,140);
                else cancelAction();
            }else dispatch(hold);
        }
        void dispatch(int value){
            if(!valid()){cancelAction();return;}
            cancelAction();
            value=resolveAction(value,origin);
            if(brightness(value)){adjust(value,this);return;}
            if(keyIndex(value)>=0){beginKey(this,SystemClock.uptimeMillis(),value-KEY_BASE);return;}
            if(value==PAD){togglePad();return;}
            if(value==NIGHT){toggleNight();return;}
            if(value==BLUETOOTH){toggleBluetooth();return;}
            if(value==SPACE){
                if(pending)release();
                launchSpace();
                return;
            }
            int command=value>=0&&value<GLOBALS.length?GLOBALS[value]:0;
            if(command!=0){
                if(pending)release();
                performGlobalAction(command);
            }
        }
        boolean handle(KeyEvent e){
            if(e.getAction()==KeyEvent.ACTION_DOWN&&e.getRepeatCount()==0){
                clear();
                if(!available())return false;
                kind=id==0&&!useHome(Orange.this,foreground)?CODES[selection(Orange.this)]:mapping(Orange.this,id);
                if(id!=0&&kind==ORIGINAL)return false;
                down=e.getEventTime();
                origin=foreground;
                if(kind==ORIGINAL)performGlobalAction(GLOBAL_ACTION_HOME);
                else if(kind>0)beginKey(this,e.getDownTime(),kind);
                else if(kind==ACTION_PAIR){
                    threshold=holdMillis(Orange.this);
                    tap=action(Orange.this,id,false);
                    hold=action(Orange.this,id,true);
                    lastLevel=-1;repeated=false;armed=true;
                    if(tap==hold&&brightness(tap))adjust(tap,this);
                    h.postAtTime(this,down+threshold);
                }
                return true;
            }
            if(down<0)return false;
            if(e.getAction()==KeyEvent.ACTION_UP){
                long duration=e.getEventTime()-down;

                // Fall back to event time if key-up arrived before a delayed callback.
                if(armed&&!e.isCanceled()&&duration>=0&&duration<60000){
                    // A repeating hold has already run. Never send another step on release.
                    if(duration>=threshold){
                        if(!brightness(hold)||!repeated)dispatch(hold);
                    }else if(!(tap==hold&&brightness(tap))&&!repeated)dispatch(tap);
                }
                if(owner==this)endKey(e);
                clear();
            }
            return true;
        }
    }
    private final Press[] buttons={new Press(0),new Press(1),new Press(2),new Press(3)};
    private Press owner;
    // Keep press ownership through release, including focus changes.
    static Dashboard preview;
    // AYANEO also receives gray. Dismiss only its observed overlay while
    // our editor is still resumed and the gray press is recent.
    private Dashboard panelHost;
    private long grayTime;
    private final Runnable forgetPanel=()->panelHost=null;
    private void maybeDismiss(){
        Dashboard screen=panelHost;
        Runnable dismiss=()->{
            if(screen!=null&&screen==panelHost&&screen.isShown()&&!screen.editing()
                &&screen.isAttachedToWindow()&&screen.editorActive()&&"com.ayaneo.home".equals(foreground)
                &&SystemClock.uptimeMillis()-grayTime<800&&!getSystemService(KeyguardManager.class).isKeyguardLocked()){
                panelHost=null;
                performGlobalAction(GLOBAL_ACTION_BACK);
            }
        };
        dismiss.run();
        if(panelHost!=null)h.postDelayed(dismiss,16);
    }
    private final boolean[] editing=new boolean[4];
    private boolean route(int id,KeyEvent e){
        boolean first=e.getAction()==KeyEvent.ACTION_DOWN&&e.getRepeatCount()==0;
        if(first)editing[id]=preview!=null&&preview.editing();
        if(editing[id]){
            if(id==3&&preview!=null&&preview.editing()&&e.getRepeatCount()==0){
                panelHost=preview;
                grayTime=SystemClock.uptimeMillis();
                h.removeCallbacks(forgetPanel);
                h.postDelayed(forgetPanel,800);
            }
            if(e.getAction()==KeyEvent.ACTION_UP)editing[id]=false;
            if(preview!=null&&preview.editing())preview.observe(id,e);
            return true;
        }
        return buttons[id].handle(e);
    }
    @Override public boolean onKeyEvent(KeyEvent e){
        int scan=e.getScanCode();
        if(scan!=316&&scan!=752&&scan!=753&&scan!=754)return false;
        InputDevice source=e.getDevice();
        if(source==null)return false;
        if(scan==316)return "AYANEO Controller".equals(source.getName())&&route(1,e);
        if(!"odm:gpio_keys".equals(source.getName()))return false;
        return route(scan==753?0:scan==752?2:3,e);
    }
    private void endKey(KeyEvent e){
        if(!pending)return;
        held=false;
        if(e.isCanceled())release();
        else if(active){
            h.removeCallbacks(finish);
            h.postDelayed(finish,Math.max(0,55-(SystemClock.uptimeMillis()-delivered)));
        }
    }
    private void beginKey(Press button,long time,int output){
        // One keyboard connection. Do not interrupt a held modifier with another output.
        if(pending&&held&&owner!=button)return;
        if(pending)release();
        if(!GBOARD.equals(keyboard(this))||!enabledIme(this))return;
        start=time;
        code=output;
        device=!Keys.gamepad(code)&&foreground.startsWith("com.retroarch")?-1:Keys.controller();
        if(!switchIme(POCKET))return;
        owner=button;
        held=pending=true;
        h.postDelayed(finish,900);
        h.post(connect);
    }
}
