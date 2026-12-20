package dev.pocketpad;

import android.app.*;
import android.bluetooth.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.widget.LinearLayout.LayoutParams;
import java.util.*;
import static android.Manifest.permission.*;
import static android.content.pm.PackageManager.PERMISSION_GRANTED;

public class Main extends Activity {
    static final int BG=0xff0d131d, PANEL=0xff182331, KEY=0xff293647,
        LIGHT=0xffeff5ff, MUTED=0xffa3b6cc, MINT=0xff74efd1;
    Link link;
    TextView state,action;
    LinearLayout keyboard;
    boolean shift,symbols,openWhenReady;
    AlertDialog dialog;
    Toast toast;
    int dp(float n) {return Math.round(n*getResources().getDisplayMetrics().density);}
    LinearLayout row(boolean vertical) {
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(vertical?1:0);
        l.setGravity(Gravity.CENTER);
        return l;
    }
    void add(LinearLayout parent,View v,float weight,int gap) {
        boolean vert=parent.getOrientation()==1;
        LayoutParams p=new LayoutParams(vert?-1:0,vert?0:-1,weight);
        int m=dp(gap);
        p.setMargins(m,m,m,m);
        parent.addView(v,p);
    }
    GradientDrawable shape(int color,int r) {
        GradientDrawable g=new GradientDrawable();
        g.setCornerRadius(dp(r));
        g.setColor(color);
        return g;
    }
    TextView label(String s,int size,int color) {
        TextView v=new TextView(this);
        v.setText(s);
        v.setTextSize(size);
        v.setGravity(Gravity.CENTER);
        v.setSingleLine();
        v.setTextColor(color);
        return v;
    }
    TextView button(String s,int size,int bg,Runnable run) {
        TextView v=label(s,size,bg==MINT?BG:LIGHT);
        v.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x66a0fbe3),shape(bg,11),null));
        v.setOnClickListener(x->{x.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);run.run();});
        return v;
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        link=new Link(this);
        LinearLayout root=row(true);
        root.setBackgroundColor(BG);
        root.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(dp(7)+i.getSystemWindowInsetLeft(),dp(7)+i.getSystemWindowInsetTop(),
                dp(7)+i.getSystemWindowInsetRight(),dp(8)+i.getSystemWindowInsetBottom());
            return i;
        });
        LinearLayout header=row(false),title=row(true);
        TextView brand=label("Pocket Pad",24,LIGHT);
        brand.setTypeface(Typeface.DEFAULT_BOLD);
        brand.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
        state=label("Bluetooth • Offline",13,MUTED);
        state.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
        add(title,brand,3,0);
        add(title,state,2,0);
        add(header,title,2,5);
        action=button("Connect",15,MINT,this::choose);
        action.setTypeface(Typeface.DEFAULT_BOLD);
        add(header,action,1,8);
        add(root,header,11,2);
        LinearLayout modes=row(false);
        add(modes,label("TRACKPAD",12,MINT),1,0);
        add(modes,label("Two fingers to scroll",13,MUTED),2,0);
        add(modes,button("Help",14,PANEL,this::help),0.72f,2);
        add(root,modes,6,2);
        Touch pad=new Touch(this);
        pad.setBackground(shape(PANEL,22));
        add(root,pad,32,4);
        LinearLayout clicks=row(false);
        add(clicks,button("Left click",15,KEY,()->click(1)),1,3);
        add(clicks,button("Right click",15,KEY,()->click(2)),1,3);
        add(root,clicks,8,1);
        LinearLayout nav=row(false);
        String[] names={"Esc","←","↑","↓","→","OK"};
        int[] usages={41,80,82,81,79,40};
        for (int i=0;i<names.length;i++) {
            int usage=usages[i];
            add(nav,button(names[i],i==0||i==5?15:21,PANEL,()->special(usage)),1,3);
        }
        add(root,nav,8,1);
        LinearLayout info=row(false);
        add(info,label("KEYBOARD",12,MINT),1,0);
        add(info,label("English  ·  US",13,MUTED),2,0);
        add(info,button("Tab",14,PANEL,()->special(43)),0.72f,2);
        add(root,info,6,2);
        keyboard=row(true);
        add(root,keyboard,35,0);
        keys();
        setContentView(root);
    }
    void keys() {
        keyboard.removeAllViews();
        String[] rows=symbols?new String[]{"1234567890","!@#$%^&*()","-_=+[]{}\\|",";:'\"/`~"}:
            new String[]{"1234567890","qwertyuiop","asdfghjkl","zxcvbnm"};
        for(int i=0;i<4;i++) {
            LinearLayout line=row(false);
            if(i==2&&!symbols) line.setPadding(dp(16),0,dp(16),0);
            if(i==3) add(line,button(symbols?"<":"⇧",19,shift?MINT:PANEL,()->{
                if(symbols) {type('<');return;}
                shift=!shift;keys();
            }),1.5f,2);
            for(char c:rows[i].toCharArray()) {
                char ch=shift?Character.toUpperCase(c):c;
                add(line,button(""+ch,18,KEY,()->type(ch)),1,2);
            }
            if(i==3) add(line,button("⌫",21,PANEL,()->special(42)),1.5f,2);
            add(keyboard,line,1,0);
        }
        LinearLayout bottom=row(false);
        add(bottom,button(symbols?"ABC":"?123",14,PANEL,()->{symbols=!symbols;shift=false;keys();}),1.7f,2);
        for(char c:(symbols?", >.?":", .?").toCharArray())
            add(bottom,button(c==' '?"space":""+c,c==' '?15:18,KEY,()->type(c)),c==' '?3.5f:1,2);
        add(bottom,button("Enter",15,MINT,()->special(40)),1.8f,2);
        add(keyboard,bottom,1,0);
    }
    boolean ready() {
        if(link.host!=null) return true;
        hint("Tap Connect to pair your TV");
        return false;
    }
    void type(char c) {
        if(ready()) link.key(Reports.key(c));
        if(shift){shift=false;keys();}
    }
    void special(int code) {if(ready())link.key(Reports.special(code,false));}
    void click(int button) {
        if(ready()) {
            link.mouse(button,0,0,0);
            link.mouse(0,0,0,0);
        }
    }
    void hint(String s) {
        if(toast!=null) toast.cancel();
        toast=Toast.makeText(this,s,Toast.LENGTH_SHORT);
        toast.show();
    }
    void status(String s) {
        boolean on=link.host!=null;
        state.setText((on?"●  ":"")+s);
        state.setTextColor(on?MINT:MUTED);
        action.setText(on?"Disconnect":"Connect");
        if(on && dialog!=null) dialog.dismiss();
        if(openWhenReady && link.registered && !on) devices();
        if(!link.starting) openWhenReady=false;
    }
    boolean allowed() {
        return Build.VERSION.SDK_INT<31 || (checkSelfPermission(BLUETOOTH_CONNECT)==PERMISSION_GRANTED &&
            checkSelfPermission(BLUETOOTH_ADVERTISE)==PERMISSION_GRANTED);
    }
    void choose() {
        if(!allowed()) {
            requestPermissions(new String[]{BLUETOOTH_CONNECT,BLUETOOTH_ADVERTISE},1);
        } else if(link.adapter==null) hint("Bluetooth unavailable on this device");
        else if(!link.adapter.isEnabled()) startActivityForResult(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE),2);
        else if(link.host!=null) link.disconnect();
        else if(link.pending!=null) hint("Waiting for the TV");
        else if(link.registered) devices();
        else {openWhenReady=true;link.start();}
    }
    @Override public void onRequestPermissionsResult(int code,String[] p,int[] result) {
        super.onRequestPermissionsResult(code,p,result);
        if(allowed()) choose(); else hint("Allow Nearby devices in Android app settings");
    }
    @Override protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);
        if(request==2 && result==RESULT_OK) choose();
        if(request==3 && result>0 && link.host==null) {
            status("Visible • Select phone on TV");
            state.postDelayed(()->{
                if(link.registered && link.host==null && link.pending==null)
                    status("Visibility ended • Retry");
            },result*1000L+500);
        }
    }
    static final String GUIDE="On the Samsung TV, open Settings → General → External Device Manager → Input Device Manager → Bluetooth Device List.\n\nMake this phone visible, select its Bluetooth name on the TV and approve pairing on both screens. If needed, tap Connect again and choose the paired TV.";
    void devices() {
        List<BluetoothDevice> bonded=new ArrayList<>(link.adapter.getBondedDevices());
        String[] items=new String[bonded.size()+1];
        items[0]="＋   Pair a new TV";
        for(int i=0;i<bonded.size();i++) items[i+1]=link.name(bonded.get(i));
        dialog=new AlertDialog.Builder(this).setTitle("Bluetooth devices")
            .setItems(items,(d,i)->{
                if(i>0) link.connect(bonded.get(i-1));
                else dialog=new AlertDialog.Builder(this).setTitle("Pair with your TV")
                    .setMessage(GUIDE+"\n\nPhone: "+link.adapter.getName())
                    .setPositiveButton("Make visible",(a,b)->startActivityForResult(
                        new Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE)
                        .putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION,120),3))
                    .setNegativeButton("Cancel",null).show();
            }).setNegativeButton("Cancel",null).show();
    }
    void help() {
        new AlertDialog.Builder(this).setTitle("Using Pocket Pad").setMessage(GUIDE+
            "\n\nKeep Pocket Pad open. Slide to move, tap to click and scroll with two fingers. Try the TV browser for pointer control. Use arrows, OK and Esc in menus.\n\nSelect a text field before typing. Set the TV keyboard to English (US). Some apps restrict external input.").setPositiveButton("Done",null).show();
    }
    @Override protected void onResume(){
        super.onResume();
        if(allowed() && link.adapter!=null && link.adapter.isEnabled()) link.start();
    }
    @Override protected void onDestroy(){link.close();super.onDestroy();}
}
