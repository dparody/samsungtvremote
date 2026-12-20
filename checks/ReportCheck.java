package dev.pocketpad;
import java.util.*;

public class ReportCheck {
    public static void main(String[] args) {
        Set<String> strokes=new HashSet<>();
        for(char c=32;c<=126;c++) {
            byte[] key=Reports.key(c);
            if(key.length!=8 || !strokes.add(Arrays.toString(key))) throw new AssertionError(c);
        }
        check('a',0,4); check('Z',2,29); check('!',2,30); check(')',2,39);
        check('\n',0,40); check('\b',0,42); check('\t',0,43); check(' ',0,44);
        check('|',2,49); check(';',0,51); check('?',2,56);
        if(!Arrays.equals(Reports.mouse(1,-200,500,-1),new byte[]{1,-127,127,-1}))
            throw new AssertionError();
        int id=0,size=0,count=0;
        int[] bits=new int[3];
        byte[] d=Reports.descriptor();
        for(int i=0;i<d.length;){
            int tag=d[i++]&255, len=tag&3;
            int value=len==0?0:d[i]&255;
            i+=len;
            if(tag==0x85) id=value;
            if(tag==0x75) size=value;
            if(tag==0x95) count=value;
            if(tag==0x81) bits[id]+=size*count;
        }
        if(bits[1]!=64||bits[2]!=32) throw new AssertionError();
        System.out.println("Passed: 95 unique printable keys, control keys, mouse limits, wheel and descriptor sizes.");
    }
    static void check(char c,int modifier,int code){
        byte[] key=Reports.key(c);
        if(key[0]!=modifier||key[2]!=code) throw new AssertionError((int)c);
    }
}
