package dev.pocketpad;

final class Reports {
    // Boot-style keyboard (report 1) and relative mouse with wheel (report 2).
    static final String DESCRIPTOR =
        "05010906a1018501050719e029e715002501750195088102" +
        "95017508810195067508150025650507190029658100c0" +
        "05010902a10185020901a10005091901290315002501950375018102" +
        "95017505810105010930093109381581257f750895038106c0c0";
    static byte[] descriptor() {
        byte[] data = new byte[DESCRIPTOR.length()/2];
        for (int i=0;i<data.length;i++)
            data[i]=(byte)Integer.parseInt(DESCRIPTOR.substring(2*i,2*i+2),16);
        return data;
    }
    static final String NORMAL = "abcdefghijklmnopqrstuvwxyz1234567890\n\b\t -=[]\\;'`,./";
    static final String SHIFT = "ABCDEFGHIJKLMNOPQRSTUVWXYZ!@#$%^&*()    _+{}|:\"~<>?";
    static byte[] key(char c) {
        int index = NORMAL.indexOf(c);
        boolean shifted = index < 0;
        if (shifted) index = SHIFT.indexOf(c);
        if (index < 0) throw new IllegalArgumentException();
        int usage = index+4;
        if (usage>=41) usage++; // Escape
        if (usage>=50) usage++; // non-US #
        return special(usage,shifted);
    }
    static byte[] special(int usage, boolean shift) {
        return new byte[]{(byte)(shift?2:0),0,(byte)usage,0,0,0,0,0};
    }
    static byte[] mouse(int buttons,int x,int y,int wheel) {
        return new byte[]{(byte)buttons,axis(x),axis(y),axis(wheel)};
    }
    static byte axis(int n) { return (byte)Math.max(-127,Math.min(127,n)); }
}
