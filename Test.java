package io.github.rootsongjc.aitoggle;
import java.util.*;

class Test extends Switch {
    List<String> state;
    String user="0";
    boolean broken,failWrite,changed; int reads;
    int writes;
    static List<String> fixture(String pkg) {
        String component=pkg+(pkg.equals(GPT)?"/com.openai.feature.assistant.impl.AssistantVoiceInteractionService":"/.assist.HatchVoiceInteractionService");
        return Arrays.asList(pkg,component,component,"mComponent="+component,"  mBound=true mService=android.service.voice.IVoiceInteractionService");
    }
    String run(String... a) throws Exception {
        switch(a[1]){
            case "get-current-user": return user;
            case "role":
                assert a[3].equals("--user") && a[4].equals("0") && a[5].equals(ROLE);
                if(a[2].equals("get-role-holders")) return changed && ++reads==2?"other":state.get(0);
                assert a[2].equals("add-role-holder") && a[7].equals("0");
                writes++; if(failWrite) throw new java.io.IOException();
                assert a[6].equals(state.get(0).equals(GPT)?MUSE:GPT); state=fixture(a[6]);
                return "";
            case "--user": return state.get(a[5].equals("assistant")?1:2);
            case "-c": return broken?"mBound=false":state.get(3).trim()+"\n"+state.get(4);
            default: throw new AssertionError();
        }
    }
    static boolean valid(String pkg,int fault) {
        String name=pkg.equals(GPT)?"com.openai.feature.assistant.impl.AssistantVoiceInteractionService":
            "com.facebook.aura.assist.HatchVoiceInteractionService";
        return matches(pkg,fault==1?"other":pkg,fault==2?"wrong":name,
            fault==3?null:fault==4?"wrong":"android.permission.BIND_VOICE_INTERACTION",
            fault!=5,fault!=6,fault!=7,fault!=8,fault==9,fault!=10);
    }
    public static void main(String[] args) throws Exception {
        Test t=new Test();
        Check ok=()->valid(GPT,0) && valid(MUSE,0);
        int blocked=0;
        for(String old:new String[]{GPT,MUSE}){
            t.state=fixture(old);
            for(String bad:new String[]{GPT,MUSE}) for(int i=1;i<=10;i++){
                int fault=i;
                assert t.toggle(()->valid(GPT,bad.equals(GPT)?fault:0)
                    && valid(MUSE,bad.equals(MUSE)?fault:0)).endsWith("未切换");
                assert t.writes==0;
                blocked++;
            }
            assert t.toggle(()->{throw new SecurityException();}).endsWith("未切换");
        }
        assert trusted(GPT,GPT_PIN,1) && trusted(MUSE,MUSE_PIN,1);
        for(String pkg:new String[]{GPT,MUSE}) {
            String pin=pkg.equals(GPT)?GPT_PIN:MUSE_PIN;
            for(String bad:new String[]{null,"",pkg.equals(GPT)?MUSE_PIN:GPT_PIN})
                assert t.toggle(()->trusted(pkg,bad,1)).endsWith("未切换");
            assert t.toggle(()->trusted(pkg,pin,2)).endsWith("未切换");
            assert t.toggle(()->trusted(pkg,pin,0)).endsWith("未切换");
        }
        assert t.writes==0;
        t.changed=true;
        assert t.toggle(ok).endsWith("未切换");
        t.changed=false;
        t.state=fixture("other");
        assert t.toggle(ok).endsWith("未切换");
        t.user="10";
        try { t.toggle(ok); throw new AssertionError(); } catch(java.io.IOException expected){}
        assert t.writes==0;
        t.user="0";
        t.state=fixture(GPT);
        assert t.toggle(ok).equals("当前助理：Muse");
        assert t.toggle(ok).equals("当前助理：ChatGPT");
        t.failWrite=true;
        try { t.toggle(ok); throw new AssertionError(); } catch(java.io.IOException expected){}
        assert t.current().equals(GPT) && t.writes==3;
        t.failWrite=false;
        t.broken=true;
        assert t.toggle(ok).startsWith("未确认");
        assert t.current().equals(MUSE) && t.writes==4;
        t.broken=false;
        assert t.toggle(ok).equals("当前助理：ChatGPT");
        assert t.writes==5;
        System.out.println(blocked+" blocked combinations, exceptions, role changes, both directions and recovery passed");
    }
}
