package local.pocket.orange;

import android.app.Activity;
import android.content.*;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.view.*;
import android.os.Bundle;
import android.widget.*;
import android.content.pm.*;
import java.util.*;

public class Status extends Activity {
    private static final int BG=0xff181725, PANEL=0xff2b293e, TEXT=0xfff5f7fb,
            SUB=0xffb7c5da, ACCENT=0xffff994e, OK=0xff71e4bf;
    private int dp(int n) { return Math.round(n*getResources().getDisplayMetrics().density); }
    private LinearLayout row(LinearLayout parent) {
        LinearLayout l=new LinearLayout(this);
        l.setGravity(Gravity.CENTER_VERTICAL);
        parent.addView(l,new LinearLayout.LayoutParams(-1,-2));
        return l;
    }
    private TextView label(LinearLayout parent,String s,int size,int color,boolean bold) {
        TextView t=new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);
        parent.addView(t);
        return t;
    }
    private void check(LinearLayout parent,String name,boolean ok,String yes,String no,Intent intent) {
        LinearLayout r=row(parent);
        r.setPadding(dp(14),dp(11),dp(14),dp(11));
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(PANEL); bg.setCornerRadius(dp(10));
        r.setBackground(bg);
        ((LinearLayout.LayoutParams)r.getLayoutParams()).bottomMargin=dp(5);
        label(r,name,15,TEXT,true).setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        label(r,ok?yes:no,14,ok?OK:ACCENT,false);
        if(intent!=null) {
            label(r,"   ›",17,SUB,true);
            r.setFocusable(true);
            r.setOnFocusChangeListener((v,f)->bg.setStroke(dp(2),f?ACCENT:PANEL));
            r.setOnClickListener(v->{
                try { startActivity(intent); }
                catch(ActivityNotFoundException | SecurityException e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
            });
        }
    }
    private Dashboard dashboard;
    boolean service;
    private boolean showingSetup,ime,gboard;



    private LinearLayout action(LinearLayout root,String name,String value,Runnable click){
        LinearLayout r=row(root);
        r.setPadding(dp(14),dp(11),dp(14),dp(11));
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(PANEL);bg.setCornerRadius(dp(10));r.setBackground(bg);
        ((LinearLayout.LayoutParams)r.getLayoutParams()).bottomMargin=dp(6);
        label(r,name,16,TEXT,true).setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        TextView detail=label(r,value,15,ACCENT,true);
        detail.setMaxWidth(dp(206));detail.setGravity(Gravity.END);
        detail.setPadding(dp(6),0,0,0);
        r.setFocusable(true);
        r.setOnFocusChangeListener((v,f)->bg.setStroke(dp(2),f?ACCENT:PANEL));
        r.setOnClickListener(v->click.run());
        return r;
    }
    private String version(){
        try { return "v"+getPackageManager().getPackageInfo(getPackageName(),0).versionName; }
        catch(android.content.pm.PackageManager.NameNotFoundException e){ return ""; }
    }
    private android.app.Dialog info;
    void about(){
        android.app.Dialog dialog=new android.app.Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        info=dialog;
        dialog.setOnDismissListener(d->info=null);
        dialog.setTitle("About Pocket Orange");
        ScrollView scroll=new ScrollView(this);
        LinearLayout body=new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(20),dp(18),dp(20),dp(12));
        scroll.addView(body);
        LinearLayout header=row(body);
        ImageView icon=new ImageView(this);
        icon.setImageDrawable(getApplicationInfo().loadIcon(getPackageManager()));
        header.addView(icon,dp(54),dp(54));
        LinearLayout title=new LinearLayout(this);
        title.setOrientation(LinearLayout.VERTICAL);
        title.setPadding(dp(12),0,0,0);
        header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        label(title,"Pocket Orange",21,TEXT,true);
        label(title,"Created by HyperXcess",15,ACCENT,true);
        label(header,version(),13,SUB,false);
        label(body,ABOUT,15,TEXT,false)
            .setPadding(0,dp(16),0,dp(16));
        action(body,"View on GitHub","↗",()->{
            String url="https://github.com/HyperXcess/pocket-orange";
            try { startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url))); }
            catch(ActivityNotFoundException e){ Toast.makeText(this,url,Toast.LENGTH_LONG).show(); }
        });
        action(body,"Close","",dialog::dismiss);
        dialog.setContentView(scroll);
        GradientDrawable surface=new GradientDrawable();
        surface.setColor(BG);surface.setCornerRadius(dp(18));
        dialog.getWindow().setBackgroundDrawable(surface);
        dialog.show();
        dialog.getWindow().setLayout(Math.min(dp(440),getResources().getDisplayMetrics().widthPixels-dp(28)),-2);
    }
    private LinearLayout sheet(String heading,Runnable back,String hint){
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(8),dp(8),dp(8),dp(8));
        action(root,"‹  "+heading,"",back);
        if(!hint.isEmpty())label(root,hint,13,SUB,false).setPadding(dp(6),0,dp(6),dp(8));
        return root;
    }
    private void present(LinearLayout root){
        ScrollView scroll=new ScrollView(this);
        scroll.setFillViewport(true);
        GradientDrawable surface=new GradientDrawable();
        surface.setColor(0xff201f31);surface.setCornerRadius(dp(16));
        scroll.setBackground(surface);scroll.setClipToOutline(true);
        scroll.addView(root);
        dashboard.showSheet(scroll);
    }
    private void save(int id,int kind,int tap,int hold){
        SharedPreferences.Editor edit=Orange.prefs(this).edit().putInt("map"+id,kind);
        if(kind==Orange.ACTION_PAIR)edit.putInt("tap"+id,tap).putInt("hold"+id,hold);
        edit.apply();dashboard.closeSheet();refresh();
    }
    private String warning(int id){
        if(id==2)return "Keep Original for Back. Clear Short Press 2 in AYANEO before remapping.";
        if(id==3)return "Experimental. AYANEO may still open its panel.";
        return "";
    }
    void openTile(int id,int row){
        if(row==3){settings();return;}
        if(id==0){
            if(row==0)keys(0);
            else if(row==1)pickApps();
            else if(Orange.smart(this))pair(id,-1);
            else{
                LinearLayout root=sheet("Other apps",dashboard::closeSheet,"Smart Mode is off. Orange sends the output key in every app.");
                action(root,"Hotkey apps","›",()->{dashboard.closeSheet();pickApps();});
                present(root);
            }
            return;
        }
        if(row==0){
            LinearLayout root=sheet("Assignment",dashboard::closeSheet,warning(id));
            int m=Orange.mapping(this,id);
            action(root,"Original",m<0?"✓":"",()->save(id,Orange.ORIGINAL,0,0));
            action(root,"Tap and hold",m==0?"✓":"›",()->pair(id,-1));
            action(root,"Held key",m>0?"✓":"›",()->keys(id));
            present(root);
        }else if(Orange.mapping(this,id)>0){
            if(row==1)keys(id);
            else{
                LinearLayout root=sheet("On release",dashboard::closeSheet,"The key stays down until you release this button. Choose tap and hold for separate actions.");
                action(root,"Assignment","›",()->openTile(id,0));present(root);
            }
        }else pair(id,row-1);
    }
    private void keys(int id){
        LinearLayout root=sheet("Output key",dashboard::closeSheet,warning(id));
        int current=id==0?Orange.CODES[Orange.selection(this)]:Orange.mapping(this,id);
        for(int i=0;i<Orange.CODES.length;i++){
            int code=Orange.CODES[i];
            action(root,Orange.LABELS[i],code==current?"✓":"",()->{
                if(id==0){
                    Orange.prefs(this).edit().putInt("output",code).apply();
                    dashboard.closeSheet();refresh();
                }else save(id,code,0,0);
            });
        }
        present(root);
    }
    private void pair(int id,int first){
        int[] draft={Orange.action(this,id,false),Orange.action(this,id,true)};
        if(first<0)pairMenu(id,draft);else actions(id,draft,first);
    }
    private void pairMenu(int id,int[] draft){
        String warning=warning(id);
        LinearLayout root=sheet(id==0?"Other apps":"Tap and hold",dashboard::closeSheet,
            warning.isEmpty()?"Hold actions run after "+seconds(Orange.holdMillis(this))+" while the button is down.":warning);
        for(int i=0;i<2;i++){
            int which=i;
            action(root,i==0?"Tap":"Hold",Orange.ACTIONS[draft[i]],()->actions(id,draft,which));
        }
        action(root,"Save actions","✓",()->save(id,Orange.ACTION_PAIR,draft[0],draft[1]));
        if(id==0)action(root,"Home only","Use instead",()->save(id,Orange.ORIGINAL,0,0));
        present(root);
    }
    private void actions(int id,int[] draft,int which){
        LinearLayout root=sheet(which==0?"Tap":"Hold",()->pairMenu(id,draft),"");
        for(int i=0;i<Orange.ACTIONS.length;i++){
            int value=i;
            action(root,Orange.ACTIONS[i],draft[which]==i?"✓":"",()->{
                draft[which]=value;pairMenu(id,draft);
            });
        }
        present(root);
    }
    private void pickApps(){
        PackageManager pm=getPackageManager();
        Intent launcher=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        Map<String,String> names=new HashMap<>();
        for(ResolveInfo app:pm.queryIntentActivities(launcher,0))
            names.put(app.activityInfo.packageName,app.loadLabel(pm).toString());
        Set<String> selected=new HashSet<>(Orange.apps(this));
        // Keep saved selections visible even if an app is currently unavailable.
        for(String id:selected)names.putIfAbsent(id,id);
        List<String> ids=new ArrayList<>(names.keySet());
        ids.sort(Comparator.comparing((String id)->!selected.contains(id))
            .thenComparing(names::get,String.CASE_INSENSITIVE_ORDER).thenComparing(id->id));
        LinearLayout body=sheet("Hotkey apps",dashboard::closeSheet,"");
        GradientDrawable surface=new GradientDrawable();
        surface.setColor(0xff201f31);surface.setCornerRadius(dp(16));body.setBackground(surface);
        boolean[] smart={Orange.smart(this)};
        LinearLayout mode=action(body,"Smart Mode","",()->{});
        TextView state=(TextView)mode.getChildAt(1);
        LinearLayout list=new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroller=new ScrollView(this);
        scroller.addView(list);
        body.addView(scroller,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout save=action(body,"Save","",()->{
            Orange.prefs(this).edit().putBoolean("smart",smart[0]).putStringSet("apps",selected).apply();
            dashboard.closeSheet();refresh();
        });
        ((LinearLayout.LayoutParams)save.getLayoutParams()).topMargin=dp(5);
        Runnable update=()->{
            state.setText(smart[0]?"On":"Off");
            ((TextView)save.getChildAt(1)).setText(smart[0]?selected.size()+" selected":"All apps");
        };
        mode.setOnClickListener(v->{smart[0]=!smart[0];update.run();});
        update.run();
        for(String id:ids){
            String name=names.get(id);
            if(Collections.frequency(names.values(),name)>1)name+=" ("+id+")";
            LinearLayout app=action(list,name,selected.contains(id)?"✓":"",()->{});
            TextView mark=(TextView)app.getChildAt(1);
            mark.setTextColor(OK);
            app.setOnClickListener(v->{
                if(!selected.remove(id))selected.add(id);
                smart[0]=true;
                mark.setText(selected.contains(id)?"✓":"");
                update.run();
            });
        }
        action(list,"Clear selection","",()->{
            selected.clear();smart[0]=true;
            for(int i=0;i<ids.size();i++)
                ((TextView)((LinearLayout)list.getChildAt(i)).getChildAt(1)).setText("");
            update.run();
        });
        dashboard.showSheet(body);
    }
    private boolean enabled(){return Orange.prefs(this).getBoolean("enabled",true);}
    private boolean ready(){return service&&ime&&gboard;}
    private String appNames(){
        if(!Orange.smart(this))return "All apps";
        Set<String> ids=Orange.apps(this);
        if(ids.isEmpty())return "None";
        if(ids.size()>2)return ids.size()+" selected";
        List<String> names=new ArrayList<>();
        for(String id:ids){
            try{
                ApplicationInfo app=getPackageManager().getApplicationInfo(id,0);
                String name=app.loadLabel(getPackageManager()).toString();
                if(name.startsWith("RetroArch ("))name="RetroArch";
                names.add(name);
            }catch(PackageManager.NameNotFoundException missing){return ids.size()+" selected";}
        }
        names.sort(Collections.reverseOrder(String.CASE_INSENSITIVE_ORDER));
        String list=String.join(" + ",names);
        return list.length()>24?ids.size()+" selected":list;
    }
    void refresh(){
        dashboard.refresh(enabled(),ready(),Orange.LABELS[Orange.selection(this)],appNames());
    }
    void toggle(){
        Orange.prefs(this).edit().putBoolean("enabled",!enabled()).apply();
        refresh();
    }
    @Override public boolean dispatchKeyEvent(KeyEvent e){
        int k=e.getKeyCode();
        if(!showingSetup&&dashboard!=null&&(k==KeyEvent.KEYCODE_BUTTON_L1||k==KeyEvent.KEYCODE_BUTTON_R1)){
            if(e.getAction()==KeyEvent.ACTION_DOWN&&e.getRepeatCount()==0)
                dashboard.select(dashboard.selection()+(k==KeyEvent.KEYCODE_BUTTON_L1?-1:1));
            return true;
        }
        if(!showingSetup&&dashboard!=null&&enabled()&&k==Orange.CODES[Orange.selection(this)])return true;
        return super.dispatchKeyEvent(e);
    }
    @Override public void onWindowFocusChanged(boolean focused){
        super.onWindowFocusChanged(focused);
        if(focused)Orange.preview=dashboard;
        if(focused&&launchCheckPending){
            launchCheckPending=false;
            if(!showingSetup)checkUpdates(false);
        }
        if(!focused&&dashboard!=null)dashboard.clearPress();
    }
    @Override protected void onPause(){
        if(Orange.preview==dashboard)Orange.preview=null;
        active=false;
        EditorSession.leave(this);
        super.onPause();
    }
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        EditorSession.recover(this);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        dashboard=new Dashboard(this);
        dashboard.select(state==null?0:state.getInt("selected"));
        readSettings();
        if(state!=null?state.getBoolean("setup"):!ready())setup();
        else home();
    }
    @Override protected void onStart(){
        super.onStart();
        launchCheckPending=!showingSetup;
    }
    @Override protected void onSaveInstanceState(Bundle state){
        state.putBoolean("setup",showingSetup);state.putInt("selected",dashboard.selection());
        super.onSaveInstanceState(state);
    }
    @Override protected void onResume(){
        super.onResume();active=true;
        PairSetup.cancel();
        readSettings();
        if(settingsOpen)settings();else if(showingSetup)setup();else {EditorSession.enter(this);refresh();}
    }
    boolean active,settingsOpen;
    boolean editing(){
        return active&&(hasWindowFocus()||(info!=null&&info.isShowing()&&info.getWindow().getDecorView().hasWindowFocus()));
    }
    void showEditor(){
        if(info!=null)info.dismiss();
        if(showingSetup)home();
    }
    private long suppressBackUntil;
    void guardBack(){suppressBackUntil=android.os.SystemClock.uptimeMillis()+450;}
    @Override public void onBackPressed(){
        if(android.os.SystemClock.uptimeMillis()<suppressBackUntil){suppressBackUntil=0;return;}
        if(settingsOpen)home();else if(showingSetup)settings();else if(!dashboard.closeSheet())super.onBackPressed();
    }
    private void home(){
        settingsOpen=false;showingSetup=false;
        if(active)EditorSession.enter(this);
        setContentView(dashboard);
        if(hasWindowFocus())Orange.preview=dashboard;
        refresh();
    }
    private void readSettings(){
        String list=Settings.Secure.getString(getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        service=false;
        if(list!=null)for(String id:list.split(":"))
            if(new ComponentName(this,Orange.class).equals(ComponentName.unflattenFromString(id)))service=true;
        ime=Orange.enabledIme(this);
        gboard=Orange.GBOARD.equals(Orange.keyboard(this));
    }
    private void quietSetup(){
        boolean granted=EditorSession.granted(this),enabled=EditorSession.enabled(this);
        android.app.Dialog popup=new android.app.Dialog(this);
        info=popup;
        popup.requestWindowFeature(Window.FEATURE_NO_TITLE);
        popup.setTitle("Prevent gray-bar flash");
        popup.setOnDismissListener(d->{if(info==d)info=null;});
        LinearLayout body=sheet("Prevent gray-bar flash",popup::dismiss,
            "AYANEO can flash its menu when you press the gray bar. This pauses AYAHome shortcuts in the editor and restores them on exit.");
        if(EditorSession.pending(this)){
            label(body,"Re-enable AYAHome in Android Accessibility.",14,TEXT,true);
            action(body,"Open Accessibility","›",()->{
                popup.dismiss();startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            });
        }else if(granted){
            label(body,"Secure settings permission granted",14,OK,true)
                .setPadding(dp(6),0,dp(6),dp(8));
            action(body,enabled?"Turn off":"Turn on","›",()->{
                popup.dismiss();EditorSession.setEnabled(this,!enabled);refreshSettings();
            });
        }else{
            label(body,"Use trusted Wi-Fi. Pairing grants broad secure settings access and turns this feature on.",14,TEXT,false)
                .setPadding(dp(6),0,dp(6),dp(6));
            if(Settings.Global.getInt(getContentResolver(),Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,0)==0){
                label(body,"Tap Build number seven times in About device, then return here.",14,ACCENT,false);
                action(body,"About device","›",()->{popup.dismiss();startActivity(new Intent(Settings.ACTION_DEVICE_INFO_SETTINGS));});
            }else{
                label(body,"1. Turn on Wireless debugging and tap its name.\n2. Tap Pair device with pairing code. Enter six digits, then tap Pair. If it fails, tap Retry and request a fresh code.\n3. Turn Wireless debugging off.",14,TEXT,false)
                    .setPadding(dp(6),0,dp(6),dp(8));
                action(body,"Pair on this device","›",()->{popup.dismiss();PairSetup.start(this);});
            }
        }
        label(body,"If interrupted, reopen Pocket Orange or enable AYAHome in Android Accessibility.",13,SUB,false)
            .setPadding(dp(6),0,dp(6),dp(6));
        ScrollView scroll=new ScrollView(this);scroll.addView(body);
        GradientDrawable bg=new GradientDrawable();bg.setColor(BG);bg.setCornerRadius(dp(16));
        popup.setContentView(scroll);popup.getWindow().setBackgroundDrawable(bg);
        popup.show();
        popup.getWindow().setLayout(Math.min(dp(460),getResources().getDisplayMetrics().widthPixels-dp(30)),-2);
    }
    private String seconds(int ms){return (ms/1000)+"."+((ms/100)%10)+" s";}
    private void holdDuration(){
        android.app.Dialog dialog=new android.app.Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        info=dialog;
        dialog.setOnDismissListener(d->info=null);
        LinearLayout body=sheet("Hold duration",dialog::dismiss,
            "Applies to all Tap and hold actions. Hotkeys stay down until you release them.");
        String[] names={"Fast","Normal (default)","Slow","Extended"};
        int current=Orange.holdMillis(this);
        for(int i=0;i<Orange.HOLD_TIMES.length;i++){
            int ms=Orange.HOLD_TIMES[i];
            action(body,names[i],(current==ms?"✓  ":"")+seconds(ms),()->{
                Orange.prefs(this).edit().putInt("holdMillis",ms).apply();
                dialog.dismiss();
                settings();
            });
        }
        ScrollView scroll=new ScrollView(this);
        scroll.setBackgroundColor(BG);
        scroll.addView(body);
        dialog.setContentView(scroll);
        dialog.show();
        dialog.getWindow().setLayout(Math.min(dp(420),getResources().getDisplayMetrics().widthPixels-dp(28)),-2);
    }
    private boolean launchCheckPending,checkingUpdates,manualCheck;
    private SharedPreferences updatePrefs(){return getSharedPreferences("updates",MODE_PRIVATE);}
    private boolean autoCheck(){return updatePrefs().getBoolean("launch",false);}
    private void checkUpdates(boolean manual){
        if(!manual&&(!autoCheck()||!Updates.due(updatePrefs().getLong("last",0),System.currentTimeMillis())))return;
        if(manual){
            manualCheck=true;
            Toast.makeText(this,"Checking GitHub…",Toast.LENGTH_SHORT).show();
        }
        if(checkingUpdates)return;
        checkingUpdates=true;
        String installed=version();
        new Thread(()->{
            try{
                String latest=Updates.latest();
                boolean newer=Updates.newer(latest,installed);
                runOnUiThread(()->updateResult(latest,newer));
            }catch(java.io.IOException | RuntimeException e){
                runOnUiThread(()->updateResult(null,false));
            }
        },"PocketOrangeUpdates").start();
    }
    private void updateResult(String latest,boolean newer){
        boolean manual=manualCheck;
        manualCheck=checkingUpdates=false;
        if(!active||isFinishing()||isDestroyed()||info!=null||!hasWindowFocus())return;
        if(manual&&!settingsOpen)return;
        if(!manual&&(!autoCheck()||showingSetup||dashboard.sheetOpen()))return;
        if(latest==null){
            if(manual)Toast.makeText(this,"Couldn’t check GitHub. Check your connection and try again.",Toast.LENGTH_LONG).show();
            return;
        }
        updatePrefs().edit().putLong("last",System.currentTimeMillis()).apply();
        if(!newer){
            if(manual)Toast.makeText(this,"Pocket Orange "+version()+" is up to date.",Toast.LENGTH_SHORT).show();
            return;
        }
        android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this)
            .setTitle("Pocket Orange "+latest+" is available")
            .setMessage("You have "+version()+". Review the release on GitHub and choose whether to download the APK.")
            .setNegativeButton("Later",null)
            .setPositiveButton("View release",(d,w)->{
                try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(Updates.TAG+latest)));}
                catch(ActivityNotFoundException | SecurityException e){
                    Toast.makeText(this,"Open HyperXcess/pocket-orange on GitHub to update.",Toast.LENGTH_LONG).show();
                }
            }).create();
        info=dialog;
        dialog.setOnDismissListener(d->info=null);
        dialog.show();
    }
    private static final String ABOUT="Customize the controls on your KONKR Pocket Block. Remap the orange button, both side buttons and the gray bar with separate shortcuts for taps and holds. Smart Mode lets you choose where the orange button acts as a hotkey and what it does everywhere else.";
    private void addToObtainium(){
        try{
            org.json.JSONObject settings=new org.json.JSONObject().put("about",ABOUT);
            org.json.JSONObject app=new org.json.JSONObject()
                .put("id",getPackageName())
                .put("url","https://github.com/HyperXcess/pocket-orange")
                .put("author","HyperXcess").put("name","Pocket Orange")
                .put("categories",new org.json.JSONArray().put("Utilities"))
                .put("additionalSettings",settings.toString());
            android.net.Uri link=android.net.Uri.parse("obtainium://app/").buildUpon()
                .appendPath(app.toString()).build();
            startActivity(new Intent(Intent.ACTION_VIEW,link));
        }catch(ActivityNotFoundException | SecurityException unavailable){
            Toast.makeText(this,"Install Obtainium first, then try again.",Toast.LENGTH_LONG).show();
        }catch(org.json.JSONException invalid){
            Toast.makeText(this,"Couldn’t create the Obtainium link.",Toast.LENGTH_SHORT).show();
        }
    }
    private void settings(){
        showingSetup=settingsOpen=true;
        EditorSession.leave(this);
        readSettings();
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(BG);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24),dp(18),dp(24),dp(16));scroll.addView(root);
        action(root,"‹   Settings","Done",this::home);
        action(root,"Remapping",enabled()?"On":"Off",()->{toggle();settings();});
        action(root,"Android setup",ready()?"Ready   ›":"Finish setup   ›",this::setup);
        action(root,"Prevent gray-bar flash",quietStatus()+"   ›",this::quietSetup);
        action(root,"About Pocket Orange",version()+"   ›",this::about);
        label(root,"Advanced",14,SUB,true).setPadding(dp(6),dp(10),0,dp(6));
        action(root,"Hold duration",seconds(Orange.holdMillis(this))+"   ›",this::holdDuration);
        label(root,"Updates",14,SUB,true).setPadding(dp(6),dp(10),0,dp(6));
        action(root,"Check for updates","GitHub   ›",()->checkUpdates(true));
        LinearLayout launch=action(root,"Check on launch",autoCheck()?"On":"Off",()->{});
        launch.setOnClickListener(v->{
            boolean next=!autoCheck();
            updatePrefs().edit().putBoolean("launch",next).apply();
            ((TextView)launch.getChildAt(1)).setText(next?"On":"Off");
        });
        label(root,"Checks GitHub once a day when you open the app. You choose whether to download.",13,SUB,false)
            .setPadding(dp(6),0,dp(6),dp(6));
        action(root,"Add to Obtainium","↗",this::addToObtainium);
        setContentView(scroll);
    }
    private String quietStatus(){
        if(EditorSession.pending(this))return "Restore AYAHome";
        if(!EditorSession.granted(this))return "Set up";
        return EditorSession.enabled(this)?"On":"Off";
    }
    private void refreshSettings(){if(settingsOpen)settings();else setup();}
    private void setup(){
        settingsOpen=false;
        showingSetup=true;
        EditorSession.leave(this);
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(BG);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20),dp(10),dp(20),dp(14));scroll.addView(root);
        action(root,"‹   Android setup",ready()?"Ready":"Back",this::settings);
        label(root,"Turn on Use Pocket Orange. Leave Pocket Orange shortcut off to avoid a floating button.",14,TEXT,true)
            .setPadding(dp(4),dp(2),dp(4),dp(8));
        check(root,"Accessibility",service,"Enabled","Enable",new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        check(root,"Pocket Orange keyboard",ime,"Enabled","Enable",new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
        check(root,"Default keyboard",gboard,"Gboard","Choose Gboard",new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
        check(root,"AYANEO Custom Keys",true,"Open settings","",new Intent().setClassName("com.ayaneo.home","com.ayaneo.settings.ui.global.SettingMainActivity"));
        action(root,"Prevent gray-bar flash",quietStatus()+"   ›",this::quietSetup);
        label(root,"Enable the Pocket Orange keyboard and keep Gboard selected for typing. In AYANEO, go to Controller → Custom Keys and remove Short Press = to prevent duplicate actions.",14,SUB,false).setPadding(dp(4),dp(4),dp(4),dp(8));
        label(root,"To bind a combo, hold orange first, then press the second button. Use Hotkey apps to choose where the key works. Press a button or tap its label to edit it.",14,SUB,false)
            .setPadding(dp(4),dp(2),0,0);
        setContentView(scroll);
    }
}
