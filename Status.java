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
    private boolean dirty;
    private Runnable subBack;
    private android.app.AlertDialog discard;
    private Bundle draftState;
    void clearDraft(){
        dirty=false;subBack=null;pendingPair=null;draftState=null;
    }
    boolean confirmDiscard(Runnable leave){
        if(!dirty)return false;
        if(discard!=null)return true;
        discard=new android.app.AlertDialog.Builder(this)
            .setTitle("Discard changes?")
            .setMessage("Your saved settings will stay as they are.")
            .setNegativeButton("Keep editing",null)
            .setPositiveButton("Discard",(dialog,which)->{clearDraft();leave.run();}).create();
        discard.setOnDismissListener(d->discard=null);
        discard.show();
        discard.getButton(android.app.AlertDialog.BUTTON_NEGATIVE).requestFocus();
        return true;
    }
    void requestClose(){
        if(!confirmDiscard(()->dashboard.closeSheet()))dashboard.closeSheet();
    }
    private void saved(){
        dashboard.closeSheet();refresh();dashboard.saved();
    }
    private void remember(String type,int... values){
        draftState=new Bundle();draftState.putString("type",type);draftState.putIntArray("values",values);
    }
    private final class Footer {
        final TextView dot,caption,saveButton;
        final Runnable submit;
        Footer(LinearLayout parent,Runnable submit){
            this.submit=submit;
            View rule=new View(Status.this);rule.setBackgroundColor(0xff45425a);
            parent.addView(rule,-1,dp(1));
            LinearLayout status=row(parent);status.setPadding(dp(4),dp(5),0,dp(6));
            dot=label(status,"●  ",12,ACCENT,false);
            caption=label(status,"",12,SUB,false);
            LinearLayout buttons=row(parent);
            TextView cancel=label(buttons,"Cancel",16,TEXT,true);
            cancel.setGravity(Gravity.CENTER);
            cancel.setLayoutParams(new LinearLayout.LayoutParams(0,dp(46),2));
            interactive(cancel,0xff39364e,12,Status.this::requestClose);
            buttons.addView(new Space(Status.this),dp(8),1);
            saveButton=label(buttons,"✓  Save",17,BG,true);
            saveButton.setContentDescription("Save");
            saveButton.setGravity(Gravity.CENTER);
            saveButton.setLayoutParams(new LinearLayout.LayoutParams(0,dp(46),3));
        }
        void update(boolean changed,boolean allowed,String detail){
            dirty=changed;
            dot.setVisibility(changed?View.VISIBLE:View.GONE);
            caption.setText((changed?"Unsaved changes":"No changes")+(detail.isEmpty()?"":"  ·  "+detail));
            boolean active=allowed&&changed;
            interactive(saveButton,active?ACCENT:0xff333146,12,()->{if(dirty&&allowed)submit.run();});
            saveButton.setTextColor(active?BG:0xff9793aa);
            saveButton.setEnabled(active);saveButton.setFocusable(active);
        }
    }
    private LinearLayout editor(String title){
        subBack=null;
        LinearLayout body=sheet(title,this::requestClose,"");
        body.getChildAt(0).setPadding(dp(10),dp(5),dp(10),dp(5));
        body.setBackground(surface(0xff201f31,16));body.setClipToOutline(true);
        return body;
    }
    private LinearLayout contents(LinearLayout body){
        ScrollView scroll=new ScrollView(this);
        LinearLayout items=new LinearLayout(this);items.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(items);body.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        return items;
    }
    private void original(int id){
        LinearLayout body=editor(id==0?"Other apps":"Assignment");
        LinearLayout items=contents(body);
        boolean changed=Orange.mapping(this,id)!=Orange.ORIGINAL;
        remember("original",id);
        label(items,id==0?"Home only":"Original",18,TEXT,true).setPadding(dp(8),dp(8),0,dp(6));
        String hint=id==0?"Orange will go Home outside your hotkey apps.":id==3&&EditorSession.controlling(this)?
            "Restores AYANEO shortcuts across the device.":"This button will use its device default.";
        label(items,hint,14,SUB,false).setPadding(dp(8),0,dp(8),dp(8));
        new Footer(body,()->save(id,Orange.ORIGINAL,0,0)).update(changed,true,"");
        dashboard.showSheet(body);
    }
    private void save(int id,int kind,int tap,int hold){
        if(id==3&&kind==Orange.ORIGINAL&&EditorSession.controlling(this)){
            EditorSession.leave(this);
            if(!EditorSession.restoreShortcuts(this)){
                Toast.makeText(this,"Restore AYAHome in Accessibility first",Toast.LENGTH_LONG).show();return;
            }
            EditorSession.enter(this);
        }
        SharedPreferences.Editor edit=Orange.prefs(this).edit().putInt("map"+id,kind);
        if(kind==Orange.ACTION_PAIR)edit.putInt("tap"+id,tap).putInt("hold"+id,hold);
        edit.apply();saved();
    }
    private String warning(int id){
        if(id==2)return "Keep Original for Back. Clear Short Press 2 in AYANEO before remapping.";
        if(id==3)return EditorSession.controlling(this)?"Pocket Orange controls gray. Original restores AYANEO shortcuts.":"AYANEO may also respond. See Gray bar → Control.";
        return "";
    }
    void openTile(int id,int row){
        if(row==3){settings();return;}
        if(id==4){
            int mode=Orange.padMode(this);
            if(mode<0||mode==row||row>1)return;
            if(!PadHelper.ready())padSetup();else PadHelper.toggle(this);
            return;
        }
        if(id==3&&row==0){grayControl();return;}
        assignment(id,row);
    }
    private void assignment(int id,int row){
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
            action(root,"Original",m<0?"✓":"",()->original(id));
            action(root,"Tap and hold",m==0?"✓":"›",()->pair(id,-1));
            if(id==1||id==2){
                int light=id==1?Orange.BRIGHTER:Orange.DIMMER;
                action(root,Orange.title(light),"Hold to repeat  ›",()->pairMenu(id,new int[]{light,light}));
            }
            action(root,"Held key",m>0?"✓":"›",()->keys(id));
            present(root);
        }else if(Orange.mapping(this,id)>0){
            if(row==1)keys(id);
            else{
                LinearLayout root=sheet("On release",dashboard::closeSheet,"The key stays down until you release this button. Choose tap and hold for separate actions.");
                action(root,"Assignment","›",()->assignment(id,0));present(root);
            }
        }else pair(id,row-1);
    }
    private void keys(int id){keys(id,id==0?Orange.CODES[Orange.selection(this)]:Orange.mapping(this,id));}
    private void keys(int id,int initial){
        LinearLayout body=editor("Output key");
        LinearLayout root=contents(body);
        String hint=warning(id);
        if(!hint.isEmpty())label(root,hint,13,SUB,false).setPadding(dp(4),dp(3),dp(4),dp(8));
        int current=id==0?Orange.CODES[Orange.selection(this)]:Orange.mapping(this,id);
        int[] selected={initial};
        Footer footer=new Footer(body,()->{
            if(id==0){
                Orange.prefs(this).edit().putInt("output",selected[0]).apply();saved();
            }else save(id,selected[0],0,0);
        });
        List<TextView> marks=new ArrayList<>();
        Runnable update=()->{
            remember("key",id,selected[0]);
            String name="";
            for(int i=0;i<marks.size();i++){
                boolean match=Orange.CODES[i]==selected[0];
                marks.get(i).setText(match?"✓":"");
                if(match)name=Orange.LABELS[i];
            }
            footer.update(selected[0]!=current,true,name);
        };
        for(int i=0;i<Orange.CODES.length;i++){
            int code=Orange.CODES[i];
            LinearLayout item=action(root,Orange.LABELS[i],"",()->{selected[0]=code;update.run();});
            marks.add((TextView)item.getChildAt(1));
        }
        update.run();dashboard.showSheet(body);
    }
    private void pair(int id,int first){
        int[] draft={Orange.action(this,id,false),Orange.action(this,id,true)};
        if(first<0)pairMenu(id,draft);else actions(id,draft,first);
    }
    private void pairMenu(int id,int[] draft){
        String warning=warning(id);
        boolean pad=draft[0]==Orange.PAD||draft[1]==Orange.PAD;
        boolean night=draft[0]==Orange.NIGHT||draft[1]==Orange.NIGHT;
        boolean bt=draft[0]==Orange.BLUETOOTH||draft[1]==Orange.BLUETOOTH;
        boolean light=Orange.brightness(draft[0])||Orange.brightness(draft[1])||night;
        boolean nightPerm=night&&!EditorSession.granted(this);
        boolean btPerm=bt&&!Orange.bluetoothReady(this);
        if(Orange.brightness(draft[1]))warning+=" Hold repeats until release.";
        if(Orange.keyIndex(draft[1])>=0)warning+=" Hold for "+seconds(Orange.holdMillis(this))+" to press the key until release.";
        remember("pair",id,draft[0],draft[1]);
        boolean changed=Orange.mapping(this,id)!=Orange.ACTION_PAIR||draft[0]!=Orange.action(this,id,false)||draft[1]!=Orange.action(this,id,true);
        LinearLayout body=editor(id==0?"Other apps":"Tap and hold");
        LinearLayout root=contents(body);
        label(root,Orange.NAMES[id],13,0xffc5b1ff,true).setPadding(dp(5),dp(1),0,dp(6));
        for(int i=0;i<2;i++){
            int which=i;
            action(root,i==0?"Tap":"Hold",Orange.title(draft[i])+"  ›",()->actions(id,draft,which));
        }
        boolean blocked=pad&&!PadHelper.ready()||light&&!Settings.System.canWrite(this)||nightPerm||btPerm;
        if(pad&&!PadHelper.ready()){
            action(root,"Set up D-pad switch","›",()->padSetup(new int[]{id,draft[0],draft[1]}));
        }
        if(light&&!Settings.System.canWrite(this)){
            action(root,"Allow brightness control","›",()->{
                try{
                    startActivityForResult(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,
                        android.net.Uri.parse("package:"+getPackageName())),55);
                    pendingPair=new int[]{id,draft[0],draft[1]};
                }catch(ActivityNotFoundException|SecurityException missing){
                    Toast.makeText(this,"Open Android Settings → Modify system settings",Toast.LENGTH_LONG).show();
                }
            });
            label(root,"Allow Pocket Orange to modify system settings, then return to save.",13,SUB,false);
        }else if(light&&Settings.System.getInt(getContentResolver(),Settings.System.SCREEN_BRIGHTNESS_MODE,-1)!=0){
            label(root,"Brightness actions pause while adaptive brightness is on.",13,ACCENT,false);
        }
        if(nightPerm){
            if(Settings.Global.getInt(getContentResolver(),Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,0)==0){
                action(root,"About device","›",()->{
                    pendingPair=new int[]{id,draft[0],draft[1]};
                    startActivity(new Intent(Settings.ACTION_DEVICE_INFO_SETTINGS));
                });
                label(root,"Night mode needs secure settings access. Tap Build number seven times in About device, then return to pair.",13,SUB,false);
            }else{
                action(root,"Pair on this device","›",()->{
                    pendingPair=new int[]{id,draft[0],draft[1]};
                    PairSetup.start(this);
                });
                label(root,"Night mode toggles Android Night Light and Extra Dim using secure settings access.",13,SUB,false);
            }
        }
        if(btPerm){
            action(root,"Allow Bluetooth control","›",()->{
                pendingPair=new int[]{id,draft[0],draft[1]};
                requestPermissions(new String[]{android.Manifest.permission.BLUETOOTH_CONNECT},56);
            });
            label(root,"Allow Nearby devices permission so Pocket Orange can toggle Bluetooth directly on Android 12.",13,SUB,false);
        }
        if(night){
            int level=Orange.nightLevel(this);
            action(root,"Night brightness",level+" / 255  ›",()->{
                int next=Orange.NIGHT_LEVELS[0];
                for(int i=0;i<Orange.NIGHT_LEVELS.length;i++)
                    if(Orange.NIGHT_LEVELS[i]==level){next=Orange.NIGHT_LEVELS[(i+1)%Orange.NIGHT_LEVELS.length];break;}
                Orange.prefs(this).edit().putInt("nightLevel",next).apply();
                pairMenu(id,draft);
            });
            label(root,"Toggles Night Light, Extra Dim, and low brightness together. Hold again to restore.",13,SUB,false);
        }
        if(Orange.brightness(draft[0])&&draft[0]!=draft[1])
            action(root,"Repeat on hold","›",()->{draft[1]=draft[0];pairMenu(id,draft);});
        label(root,warning.isEmpty()?"Hold for "+seconds(Orange.holdMillis(this))+" to trigger the second action.":warning.trim(),13,SUB,false)
            .setPadding(dp(5),0,dp(5),dp(6));
        if(id==0)action(root,"Home only","Use instead",()->{
            if(!confirmDiscard(()->original(id)))original(id);
        }).setPadding(dp(14),dp(7),dp(14),dp(7));
        new Footer(body,()->save(id,Orange.ACTION_PAIR,draft[0],draft[1])).update(changed,!blocked,blocked?"Setup needed":"");
        dashboard.showSheet(body);
    }
    private int[] pendingPair;
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==55&&pendingPair!=null){
            int[] d=pendingPair;pendingPair=null;
            pairMenu(d[0],new int[]{d[1],d[2]});
        }
    }
    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){
        super.onRequestPermissionsResult(request,permissions,results);
        if(request==56&&pendingPair!=null){
            int[] d=pendingPair;pendingPair=null;
            if(!Orange.bluetoothReady(this)&&!shouldShowRequestPermissionRationale(android.Manifest.permission.BLUETOOTH_CONNECT)){
                Toast.makeText(this,"Enable Nearby devices in Android app permissions",Toast.LENGTH_LONG).show();
            }
            pairMenu(d[0],new int[]{d[1],d[2]});
        }
    }
    private void actions(int id,int[] draft,int which){
        subBack=()->pairMenu(id,draft);
        LinearLayout root=sheet(which==0?"Tap":"Hold",subBack,"");
        action(root,which==0?"Send key":"Hold key",Orange.keyIndex(draft[which])>=0?Orange.title(draft[which]):"›",()->{
            subBack=()->actions(id,draft,which);
            LinearLayout keys=sheet(which==0?"Send key":"Hold key",subBack,
                which==0?"Sends one key on release.":"Starts after the hold delay. Release the button to release the key.");
            for(int k=0;k<Orange.CODES.length;k++){
                int v=Orange.KEY_BASE+Orange.CODES[k];
                action(keys,Orange.LABELS[k],draft[which]==v?"✓":"",()->{draft[which]=v;pairMenu(id,draft);});
            }
            present(keys);
        });
        for(int i=0;i<Orange.ACTIONS.length;i++){
            if(i==Orange.PAD&&Orange.padMode(this)<0)continue;
            if(i==Orange.RETRO_BACK&&which!=0)continue;
            int value=i;
            action(root,Orange.ACTIONS[i],draft[which]==i?"✓":"",()->{
                draft[which]=value;pairMenu(id,draft);
            });
        }
        present(root);
    }
    private void pickApps(){pickApps(null);}
    private void pickApps(Bundle prior){
        PackageManager pm=getPackageManager();
        Intent launcher=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        Map<String,String> names=new HashMap<>();
        for(ResolveInfo app:pm.queryIntentActivities(launcher,0))
            names.put(app.activityInfo.packageName,app.loadLabel(pm).toString());
        Set<String> selected=new HashSet<>(prior==null?Orange.apps(this):prior.getStringArrayList("apps"));
        // Keep saved selections visible even if an app is currently unavailable.
        for(String id:selected)names.putIfAbsent(id,id);
        List<String> ids=new ArrayList<>(names.keySet());
        ids.sort(Comparator.comparing((String id)->!selected.contains(id))
            .thenComparing(names::get,String.CASE_INSENSITIVE_ORDER).thenComparing(id->id));
        LinearLayout body=editor("Hotkey apps");
        boolean[] smart={prior==null?Orange.smart(this):prior.getBoolean("smart")};
        LinearLayout mode=action(body,"Smart Mode","",()->{});
        TextView state=(TextView)mode.getChildAt(1);
        LinearLayout list=contents(body);
        Footer footer=new Footer(body,()->{
            Orange.prefs(this).edit().putBoolean("smart",smart[0]).putStringSet("apps",new HashSet<>(selected)).apply();
            saved();
        });
        Runnable update=()->{
            remember("apps");
            draftState.putStringArrayList("apps",new ArrayList<>(selected));
            draftState.putBoolean("smart",smart[0]);
            state.setText(smart[0]?"On":"Off");
            footer.update(smart[0]!=Orange.smart(this)||!selected.equals(Orange.apps(this)),true,
                smart[0]?selected.size()+" selected":"All apps");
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
        if(enabled()&&EditorSession.controlling(this)&&!EditorSession.restoreShortcuts(this))
            Toast.makeText(this,"Re-enable AYAHome in Accessibility",Toast.LENGTH_LONG).show();
        Orange.prefs(this).edit().putBoolean("enabled",!enabled()).apply();
        if(settingsOpen)settings();
        refresh();
    }
    @Override public boolean dispatchKeyEvent(KeyEvent e){
        int k=e.getKeyCode();
        if(!showingSetup&&dashboard!=null&&(k==KeyEvent.KEYCODE_BUTTON_L1||k==KeyEvent.KEYCODE_BUTTON_R1)){
            if(e.getAction()==KeyEvent.ACTION_DOWN&&e.getRepeatCount()==0)
                dashboard.select(dashboard.selection()+(k==KeyEvent.KEYCODE_BUTTON_L1?-1:1));
            return true;
        }
        if(k!=KeyEvent.KEYCODE_BUTTON_A&&k!=KeyEvent.KEYCODE_BUTTON_B&&!showingSetup&&dashboard!=null&&enabled()&&k==Orange.CODES[Orange.selection(this)])return true;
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
        if(state!=null)pendingPair=state.getIntArray("pendingPair");
        EditorSession.recover(this);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        dashboard=new Dashboard(this);
        dashboard.select(state==null?0:state.getInt("selected"));
        readSettings();
        if(state!=null?state.getBoolean("setup"):!ready())setup();
        else home();
        Bundle draft=state==null?null:state.getBundle("draft");
        if(draft!=null&&!showingSetup){
            int[] v=draft.getIntArray("values");
            switch(draft.getString("type")){
                case "key":keys(v[0],v[1]);break;
                case "apps":pickApps(draft);break;
                case "pair":pairMenu(v[0],new int[]{v[1],v[2]});break;
                case "original":original(v[0]);break;
            }
        }
    }
    @Override protected void onStart(){
        super.onStart();
        launchCheckPending=!showingSetup;
    }
    @Override protected void onSaveInstanceState(Bundle state){
        state.putBundle("draft",draftState);
        state.putIntArray("pendingPair",pendingPair);
        state.putBoolean("setup",showingSetup);state.putInt("selected",dashboard.selection());
        super.onSaveInstanceState(state);
    }
    @Override protected void onResume(){
        super.onResume();active=true;
        PairSetup.cancel();
        readSettings();
        if(settingsOpen)settings();else if(showingSetup)setup();else {
            EditorSession.enter(this);refresh();
            if(pendingPair!=null&&dashboard.sheetOpen()){
                int[] d=pendingPair;pendingPair=null;pairMenu(d[0],new int[]{d[1],d[2]});
            }
        }
    }
    boolean active,settingsOpen;
    boolean editing(){
        return active&&(discard!=null||hasWindowFocus()||(info!=null&&info.isShowing()&&info.getWindow().getDecorView().hasWindowFocus()));
    }
    void showEditor(){
        if(info!=null)info.dismiss();
        if(showingSetup)home();
    }
    private long suppressBackUntil;
    void guardBack(){suppressBackUntil=android.os.SystemClock.uptimeMillis()+450;}
    @Override public void onBackPressed(){
        if(android.os.SystemClock.uptimeMillis()<suppressBackUntil){suppressBackUntil=0;return;}
        if(settingsOpen)home();else if(showingSetup)settings();
        else if(subBack!=null)subBack.run();
        else if(dashboard.sheetOpen())requestClose();
        else super.onBackPressed();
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
    private void padSetup(){padSetup(null);}
    private void padSetup(int[] resumePair){
        new android.app.AlertDialog.Builder(this).setTitle("Switch D-pad mode")
            .setMessage("Enable Pocket Orange D-pad in Accessibility. Leave its shortcut off. Android grants screen access. The helper uses it only during a switch to select the mode in AYANEO settings. Those screens appear briefly. Return here and tap again to switch.")
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Accessibility",(d,w)->{
                pendingPair=resumePair;
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            }).show();
    }
    private void grayControl(){
        boolean granted=EditorSession.granted(this),enabled=EditorSession.enabled(this);
        android.app.Dialog popup=new android.app.Dialog(this);
        info=popup;
        popup.requestWindowFeature(Window.FEATURE_NO_TITLE);
        popup.setTitle("Gray bar");
        popup.setOnDismissListener(d->{if(info==d)info=null;});
        boolean control=EditorSession.controlling(this);
        LinearLayout body=sheet("Gray bar",popup::dismiss,control?
            "Pocket Orange controls gray everywhere. AYANEO shortcuts are paused. Restore them before uninstalling.":
            "AYANEO opens its panel on tap and AYA Space on hold. Take control to use your assignment alone.");
        action(body,"Assignment",Orange.summary(this,3)+"  ›",()->{popup.dismiss();assignment(3,0);});
        if(control){
            action(body,"Restore AYANEO shortcuts","›",()->{
                popup.dismiss();
                EditorSession.leave(this);
                if(!EditorSession.restoreShortcuts(this))Toast.makeText(this,"Enable AYAHome in Accessibility",Toast.LENGTH_LONG).show();
                refreshGray();
            });

        }else if(EditorSession.pending(this)&&(!enabled||!granted)){
            label(body,"Re-enable AYAHome in Android Accessibility.",14,TEXT,true);
            action(body,"Open Accessibility","›",()->{
                popup.dismiss();startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            });
        }else if(granted){
            action(body,"Take control of gray bar","›",()->{
                if(!service||!enabled()){
                    Toast.makeText(this,"Enable Pocket Orange accessibility and remapping first",Toast.LENGTH_LONG).show();return;
                }
                String layout=Orange.mapping(this,3)==Orange.ORIGINAL?
                    "Gray will open full-screen AYA Space on tap and hold left Ctrl on a long press.":
                    "Gray will use your saved assignment · "+Orange.summary(this,3)+".";
                new android.app.AlertDialog.Builder(this).setTitle("Pause AYANEO shortcuts?")
                    .setMessage(layout+"\n\nThis pauses AYANEO’s shortcut service across all apps, including its side panel and custom shortcuts such as Back. It stays paused after restart. Restore it here before uninstalling or re-enable AYAHome in Android Accessibility.")
                    .setNegativeButton("Cancel",null).setPositiveButton("Take control",(d,w)->{
                        popup.dismiss();
                        EditorSession.leave(this);
                        if(!EditorSession.takeControl(this))
                            Toast.makeText(this,"Check AYAHome and Pocket Orange in Accessibility",Toast.LENGTH_LONG).show();
                        refreshGray();
                    }).show();
            });
            label(body,"Editor only",14,ACCENT,true).setPadding(dp(6),dp(10),0,dp(4));
            action(body,"Prevent gray-bar flash",enabled?"On":"Off",()->{
                popup.dismiss();EditorSession.leave(this);EditorSession.setEnabled(this,!enabled);refreshGray();
            });
            label(body,"Pauses AYANEO shortcuts while editing and restores them on exit.",13,SUB,false);
        }else{
            label(body,"Pair on trusted Wi-Fi to grant broad secure settings access. Pairing enables editor-only flash prevention. Take control separately afterward.",14,TEXT,false)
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
        if(!granted||control)label(body,"For recovery, enable AYAHome in Android Accessibility.",13,SUB,false)
            .setPadding(dp(6),0,dp(6),dp(6));
        ScrollView scroll=new ScrollView(this);scroll.addView(body);
        GradientDrawable bg=new GradientDrawable();bg.setColor(BG);bg.setCornerRadius(dp(16));
        popup.setContentView(scroll);popup.getWindow().setBackgroundDrawable(bg);
        popup.show();
        popup.getWindow().setLayout(Math.min(dp(460),getResources().getDisplayMetrics().widthPixels-dp(30)),-2);
    }
    private String seconds(int ms){return (ms/1000)+"."+((ms/100)%10)+" s";}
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
    private void openInObtainium(){
        // Obtainium routes a repository URL to its existing entry or the add screen.
        // The JSON import route would offer to overwrite a saved entry.
        android.net.Uri link=android.net.Uri.parse("obtainium://add").buildUpon()
            .appendQueryParameter("url","https://github.com/HyperXcess/pocket-orange").build();
        try{
            startActivity(new Intent(Intent.ACTION_VIEW,link));
        }catch(ActivityNotFoundException | SecurityException unavailable){
            Toast.makeText(this,"Install Obtainium first, then try again.",Toast.LENGTH_LONG).show();
        }
    }
    private GradientDrawable surface(int color,int radius){
        GradientDrawable d=new GradientDrawable();
        d.setColor(color);d.setCornerRadius(dp(radius));
        return d;
    }
    private void interactive(View v,int color,int radius,Runnable click){
        android.graphics.drawable.StateListDrawable bg=new android.graphics.drawable.StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_pressed},surface(0xff544367,radius));
        GradientDrawable focus=surface(color,radius);
        focus.setStroke(dp(2),color==ACCENT?0xffffffff:0xffffb066);
        bg.addState(new int[]{android.R.attr.state_focused},focus);
        bg.addState(new int[]{},surface(color,radius));
        v.setBackground(bg);v.setFocusable(true);
        v.setOnClickListener(view->click.run());
    }
    private ImageView glyph(LinearLayout parent,int id,int size,int tint){
        ImageView icon=new ImageView(this);
        icon.setImageResource(id);icon.setColorFilter(tint);
        parent.addView(icon,dp(size),dp(size));
        return icon;
    }
    private LinearLayout column(LinearLayout parent,String title,int tint){
        LinearLayout col=new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        parent.addView(col,new LinearLayout.LayoutParams(0,-2,1));
        TextView t=label(col,title,12,tint,true);
        t.setLetterSpacing(.09f);t.setPadding(dp(4),0,0,dp(6));
        return col;
    }
    private LinearLayout option(LinearLayout parent,int icon,String title,String detail,int tint){
        LinearLayout card=row(parent);
        card.setPadding(dp(11),dp(6),dp(10),dp(6));
        card.setMinimumHeight(dp(59));
        ((LinearLayout.LayoutParams)card.getLayoutParams()).bottomMargin=dp(6);
        ImageView badge=glyph(card,icon,32,tint);
        badge.setBackground(surface((tint&0xffffff)|0x21000000,11));
        badge.setPadding(dp(6),dp(6),dp(6),dp(6));
        LinearLayout copy=new LinearLayout(this);
        copy.setOrientation(LinearLayout.VERTICAL);
        copy.setPadding(dp(9),0,dp(3),0);
        card.addView(copy,new LinearLayout.LayoutParams(0,-2,1));
        label(copy,title,15,TEXT,true);
        if(detail!=null)label(copy,detail,12,SUB,false);
        return card;
    }
    private void link(LinearLayout card,int arrow,Runnable run){
        glyph(card,arrow,17,SUB);
        interactive(card,PANEL,14,run);
    }
    private void drawSwitch(LinearLayout card,FrameLayout track,boolean on){
        track.setBackground(surface(on?ACCENT:0xff66647b,12));
        View dot=track.getChildAt(0);
        dot.setBackground(surface(on?BG:TEXT,9));
        dot.setLayoutParams(new FrameLayout.LayoutParams(dp(17),dp(17),
            Gravity.CENTER_VERTICAL|(on?Gravity.END:Gravity.START)));
        card.setStateDescription(on?"On":"Off");
        track.setSelected(on);
    }
    private void toggleCard(LinearLayout card,boolean on,Runnable change){
        FrameLayout track=new FrameLayout(this);
        track.setPadding(dp(3),0,dp(3),0);
        track.addView(new View(this));
        card.addView(track,dp(40),dp(23));
        drawSwitch(card,track,on);
        interactive(card,PANEL,14,()->{
            change.run();
            drawSwitch(card,track,!track.isSelected());
        });
    }
    private void durationBar(LinearLayout root){
        LinearLayout bar=row(root);
        bar.setBackground(surface(0xff242235,14));
        bar.setPadding(dp(12),dp(10),dp(10),dp(10));
        glyph(bar,R.drawable.tile_clock,21,ACCENT);
        LinearLayout copy=new LinearLayout(this);
        copy.setOrientation(LinearLayout.VERTICAL);copy.setPadding(dp(8),0,0,0);
        bar.addView(copy,new LinearLayout.LayoutParams(0,-2,1.9f));
        label(copy,"Hold duration",15,TEXT,true);
        label(copy,"Tap & hold actions",12,SUB,false);
        TextView[] choices=new TextView[Orange.HOLD_TIMES.length];
        for(int i=0;i<choices.length;i++){
            int ms=Orange.HOLD_TIMES[i];
            TextView t=choices[i]=label(bar,seconds(ms),14,TEXT,true);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(44),1);
            lp.leftMargin=dp(5);t.setLayoutParams(lp);t.setGravity(Gravity.CENTER);
            t.setContentDescription("Hold for "+ms+" milliseconds");
        }
        paintDuration(choices);
    }
    private void paintDuration(TextView[] choices){
        for(int i=0;i<choices.length;i++){
            TextView t=choices[i];int ms=Orange.HOLD_TIMES[i];
            boolean selected=ms==Orange.holdMillis(this);
            t.setSelected(selected);t.setTextColor(selected?BG:TEXT);
            interactive(t,selected?ACCENT:0xff37344b,10,()->{
                Orange.prefs(this).edit().putInt("holdMillis",ms).apply();
                paintDuration(choices);
            });
        }
    }
    private void settings(){
        showingSetup=settingsOpen=true;
        EditorSession.leave(this);
        readSettings();
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(BG);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16),dp(10),dp(16),dp(10));scroll.addView(root);
        LinearLayout head=row(root);
        head.setPadding(0,0,0,dp(12));
        ImageView back=glyph(head,R.drawable.setting_back,42,TEXT);
        back.setPadding(dp(10),dp(10),dp(10),dp(10));
        back.setContentDescription("Back to editor");
        interactive(back,PANEL,21,this::home);
        TextView heading=label(head,"Settings",23,TEXT,true);
        heading.setPadding(dp(10),0,0,0);
        heading.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        label(head,version(),14,SUB,false).setPadding(0,0,dp(6),0);
        LinearLayout grid=row(root);grid.setGravity(Gravity.TOP);
        int lilac=0xffc1adff;
        LinearLayout left=column(grid,"GENERAL",ACCENT);
        grid.addView(new Space(this),dp(12),1);
        LinearLayout right=column(grid,"UPDATES",lilac);
        toggleCard(option(left,R.drawable.tile_swap,"Remapping","Custom buttons",ACCENT),enabled(),this::toggle);
        link(option(left,R.drawable.tile_setup,"Android setup",ready()?"Ready":"Finish setup",ACCENT),R.drawable.setting_next,this::setup);
        link(option(left,R.drawable.tile_apps,"About","Pocket Orange",ACCENT),R.drawable.setting_next,this::about);
        toggleCard(option(right,R.drawable.setting_bell,"Check on launch","Once a day",lilac),autoCheck(),
            ()->updatePrefs().edit().putBoolean("launch",!autoCheck()).apply());
        link(option(right,R.drawable.setting_update,"Check for updates","GitHub releases",lilac),R.drawable.setting_next,()->checkUpdates(true));
        link(option(right,R.drawable.setting_download,"Open in Obtainium","Manage updates",lilac),R.drawable.setting_open,this::openInObtainium);
        root.addView(new Space(this),1,dp(6));
        durationBar(root);
        setContentView(scroll);
    }
    private void refreshGray(){if(active)EditorSession.enter(this);refresh();}
    private void setup(){
        settingsOpen=false;
        showingSetup=true;
        EditorSession.leave(this);
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(BG);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20),dp(10),dp(20),dp(14));scroll.addView(root);
        int complete=(service?1:0)+(ime?1:0)+(gboard?1:0);
        LinearLayout header=row(root);
        ImageView back=glyph(header,R.drawable.setting_back,40,TEXT);
        back.setPadding(dp(10),dp(10),dp(10),dp(10));back.setContentDescription("Settings");
        interactive(back,PANEL,20,this::settings);
        label(header,"  Android setup",21,TEXT,true).setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        label(header,complete+" of 3 ready",14,ready()?OK:ACCENT,true);
        LinearLayout stages=row(root);
        stages.setPadding(0,dp(7),0,dp(6));
        for(boolean done:new boolean[]{service,ime,gboard}){
            View stage=new View(this);stage.setBackground(surface(done?OK:0xff45435c,2));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(4),1);
            lp.setMargins(dp(2),0,dp(2),0);stages.addView(stage,lp);
        }
        String next=!service?"Enable Use Pocket Orange. Leave the floating shortcut off.":
            !ime?"Enable the Pocket Orange keyboard for hotkeys.":
            !gboard?"Choose Gboard for everyday typing.":"Tap a control on the dashboard to customize it.";
        label(root,next,14,ready()?OK:SUB,false).setPadding(dp(4),dp(2),dp(4),dp(8));
        check(root,"1   Accessibility",service,"Enabled","Enable",new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        check(root,"2   Pocket Orange keyboard",ime,"Enabled","Enable",new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
        check(root,"3   Default keyboard",gboard,"Gboard","Choose Gboard",new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
        LinearLayout open=action(root,ready()?"Open dashboard":"Explore dashboard","›",this::home);
        if(ready()){
            for(int i=0;i<2;i++)((TextView)open.getChildAt(i)).setTextColor(BG);
            interactive(open,ACCENT,12,this::home);
        }
        label(root,"To avoid double presses, clear Short Press = in AYANEO → Controller → Custom Keys.",13,SUB,false)
            .setPadding(dp(4),dp(6),dp(4),dp(8));
        action(root,"AYANEO Handheld Settings","↗",()->{
            try{startActivity(new Intent().setClassName("com.ayaneo.home","com.ayaneo.settings.ui.global.SettingMainActivity"));}
            catch(ActivityNotFoundException|SecurityException missing){Toast.makeText(this,"AYANEO settings unavailable",Toast.LENGTH_SHORT).show();}
        });
        setContentView(scroll);
    }
}
