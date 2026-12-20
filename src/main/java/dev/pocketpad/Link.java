package dev.pocketpad;

import android.bluetooth.*;
import android.os.*;
import java.util.*;
import static android.bluetooth.BluetoothProfile.*;

final class Link implements BluetoothProfile.ServiceListener {
    final Main ui;
    final BluetoothAdapter adapter;
    BluetoothHidDevice hid;
    BluetoothDevice host, pending;
    boolean registered, starting, closed;
    final Handler timer = new Handler(Looper.getMainLooper());
    final Runnable timeout = () -> timedOut();
    void timedOut() {
        if (pending!=null) {
            BluetoothDevice d=pending;
            pending=null;
            if (hid!=null) hid.disconnect(d);
            ui.status("No response • Check TV pairing");
        }
    }
    Link(Main ui) {
        this.ui=ui;
        adapter=ui.getSystemService(BluetoothManager.class).getAdapter();
    }
    void start() {
        if (adapter==null || !adapter.isEnabled()) {
            ui.status("Turn on Bluetooth");
            return;
        }
        if (registered || starting) return;
        starting=true;
        ui.status("Starting Bluetooth…");
        if (hid!=null) register();
        else if (!adapter.getProfileProxy(ui,this,HID_DEVICE)) unavailable();
    }
    void unavailable() {
        starting=false;
        ui.status("HID unavailable • Retry");
    }
    public void onServiceConnected(int profile,BluetoothProfile proxy) {
        if (closed) { adapter.closeProfileProxy(profile,proxy); return; }
        hid=(BluetoothHidDevice)proxy;
        register();
    }
    void register() {
        BluetoothHidDeviceAppSdpSettings sdp=new BluetoothHidDeviceAppSdpSettings(
            "Pocket Pad","Keyboard and mouse","Pocket Pad",BluetoothHidDevice.SUBCLASS1_COMBO,
            Reports.descriptor());
        if (!hid.registerApp(sdp,null,null,ui.getMainExecutor(),callback)) unavailable();
    }
    public void onServiceDisconnected(int profile) {
        hid=null;
        reset();
    }
    void reset() {
        registered=starting=false;
        pending=host=null;
        timer.removeCallbacks(timeout);
        if (!closed) ui.status("Bluetooth inactive • Retry");
    }
    final BluetoothHidDevice.Callback callback=new BluetoothHidDevice.Callback(){
        @Override public void onAppStatusChanged(BluetoothDevice plugged,boolean active) {
            if (closed || hid==null) return;
            if (!active) { reset(); return; }
            registered=true;
            starting=false;
            List<BluetoothDevice> devices=hid.getConnectedDevices();
            if (!devices.isEmpty()) connected(devices.get(0));
            else ui.status("Ready to pair");
        }
        @Override public void onConnectionStateChanged(BluetoothDevice d,int state) {
            if (closed || !registered) return;
            if (state==STATE_CONNECTED) connected(d);
            else if (state==STATE_DISCONNECTED && (d.equals(host)||d.equals(pending))) {
                host=pending=null;
                timer.removeCallbacks(timeout);
                ui.status("Disconnected");
            }
        }
        @Override public void onGetReport(BluetoothDevice d,byte type,byte id,int size) {
            if (closed || hid==null) return;
            if (type==BluetoothHidDevice.REPORT_TYPE_INPUT && (id==1||id==2))
                hid.replyReport(d,type,id,new byte[id==1?8:4]);
            else hid.reportError(d,BluetoothHidDevice.ERROR_RSP_INVALID_RPT_ID);
        }
    };
    void connected(BluetoothDevice d) {
        if ((host!=null && !d.equals(host)) || (pending!=null && !d.equals(pending))) {
            hid.disconnect(d);
            return;
        }
        timer.removeCallbacks(timeout);
        host=d;
        pending=null;
        ui.status(name(d));
    }
    String name(BluetoothDevice d) {
        String n=d.getName();
        return n==null?d.getAddress():n;
    }
    void connect(BluetoothDevice d) {
        if (!registered || host!=null || pending!=null) return;
        if (hid.connect(d)) {
            pending=d;
            ui.status("Connecting…");
            timer.postDelayed(timeout,15000);
        } else ui.status("Unable to connect • Retry");
    }
    void disconnect() {
        if (hid!=null && host!=null) hid.disconnect(host);
    }
    boolean send(int id,byte[] bytes) {
        if (host==null || !registered) return false;
        if (hid.sendReport(host,id,bytes)) return true;
        ui.hint("Input failed. Reconnect the TV.");
        return false;
    }
    void key(byte[] data) {
        if (send(1,data)) send(1,new byte[8]);
    }
    void mouse(int buttons,int x,int y,int wheel) {
        send(2,Reports.mouse(buttons,x,y,wheel));
    }
    void close() {
        closed=true;
        timer.removeCallbacksAndMessages(null);
        if (hid!=null) {
            if (registered || starting) hid.unregisterApp();
            adapter.closeProfileProxy(HID_DEVICE,hid);
        }
    }
}
