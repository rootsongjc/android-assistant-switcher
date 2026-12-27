package io.github.rootsongjc.aitoggle;

import java.io.*;
import java.util.concurrent.TimeUnit;

class Switch {
    static final String GPT_PIN="b24f4bfbb3cf293f938703b9d87027c1102cc36dc4fa206910e08927db40473c";
    static final String MUSE_PIN="a16bbe0247a738bc8f09fef50d890dc177ec875a83a121f877329b1b89667e99";
    static boolean trusted(String pkg,String digest,int count) {
        return count==1 && ((GPT.equals(pkg) && GPT_PIN.equals(digest))
            || (MUSE.equals(pkg) && MUSE_PIN.equals(digest)));
    }
    interface Check { boolean both() throws Exception; }
    static final String BIND="android.permission.BIND_VOICE_INTERACTION";
    static String service(String pkg) {
        if(GPT.equals(pkg)) return "com.openai.feature.assistant.impl.AssistantVoiceInteractionService";
        if(MUSE.equals(pkg)) return MUSE+".assist.HatchVoiceInteractionService";
        throw new IllegalArgumentException();
    }
    static boolean matches(String expected,String pkg,String name,String permission,
                           boolean installed,boolean enabled,boolean active,boolean exported,
                           boolean suspended,boolean metadata) {
        return expected.equals(pkg) && service(expected).equals(name) && BIND.equals(permission)
            && installed && enabled && active && exported && !suspended && metadata;
    }
    static final String GPT="com.openai.chatgpt", MUSE="com.facebook.aura";
    static final String ROLE="android.app.role.ASSISTANT";

    String run(String... args) throws Exception {
        Process p=new ProcessBuilder(args).redirectErrorStream(true).start();
        try {
            if(!p.waitFor(4,TimeUnit.SECONDS) || p.exitValue()!=0) throw new IOException();
            return new String(p.getInputStream().readAllBytes(),"UTF-8").trim();
        } finally { p.destroyForcibly(); }
    }
    String current() throws Exception {
        if(!run("/system/bin/am","get-current-user").equals("0")) throw new IOException();
        return run("/system/bin/cmd","role","get-role-holders","--user","0",ROLE);
    }
    boolean verified(String pkg) throws Exception {
        String component=pkg+(GPT.equals(pkg)?"/com.openai.feature.assistant.impl.AssistantVoiceInteractionService":"/.assist.HatchVoiceInteractionService");
        for(String key:new String[]{"assistant","voice_interaction_service"})
            if(!component.equals(run("/system/bin/settings","--user","0","get","secure",key))) return false;
        String dump=run("/system/bin/sh","-c","dumpsys voiceinteraction | grep -E '^  mComponent=|^  mBound='");
        return dump.startsWith("mComponent="+component+"\n  mBound=true mService=android.service.voice.IVoiceInteractionService")
            && pkg.equals(current());
    }
    String toggle(Check check) throws Exception {
        String old=current();
        if(!GPT.equals(old) && !MUSE.equals(old)) return "当前助理不是 Muse 或 ChatGPT，未切换";
        String next=GPT.equals(old)?MUSE:GPT;
        try {
            if(!check.both()) return "请检查 ChatGPT 和 Muse 是否安装、启用且签名、语音服务及权限匹配，未切换";
        } catch(Exception e) { return "无法核实双方语音服务，未切换"; }
        if(!old.equals(current())) return "当前助理已变化，未切换";
        run("/system/bin/cmd","role","add-role-holder","--user","0",ROLE,next,"0");
        for(int i=0;i<6;i++){
            Thread.sleep(300);
            if(verified(next)) return "当前助理："+(GPT.equals(next)?"ChatGPT":"Muse");
        }
        return "未确认语音服务已绑定，请检查默认数字助理";
    }
}
