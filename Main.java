package io.jimmysong.aitoggle;

import android.app.Activity;
import android.content.*;
import android.os.*;
import android.content.pm.*;
import android.content.res.XmlResourceParser;
import android.service.voice.VoiceInteractionService;
import org.xmlpull.v1.XmlPullParser;
import android.widget.Toast;
import rikka.shizuku.Shizuku;

public final class Main extends Activity implements ServiceConnection {
    private static long last;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private Shizuku.UserServiceArgs args;
    private volatile boolean ended;
    private boolean started;
    private final Shizuku.OnBinderReceivedListener ready=this::start;
    private final Shizuku.OnRequestPermissionResultListener result=(id,grant)->{
        if(id==7) done(grant==0?"已授权，请再点图标切换":"请在 Shizuku 的已授权应用中允许 Android Assistant Switcher");
    };

    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        Intent i=getIntent();
        long now=SystemClock.elapsedRealtime();
        if(state!=null || !Intent.ACTION_MAIN.equals(i.getAction()) || !i.hasCategory(Intent.CATEGORY_LAUNCHER)
            || i.getData()!=null || (last!=0 && now-last<3000)){ finish(); return; }
        if(android.os.Process.myUid()>=100000){ done("仅支持手机主用户"); return; }
        handler.postDelayed(()->done("请打开 Shizuku，通过无线调试启动服务后重试"),3000);
        Shizuku.addRequestPermissionResultListener(result);
        Shizuku.addBinderReceivedListenerSticky(ready);
    }
    private void start(){
        if(ended || started) return;
        started=true;
        handler.removeCallbacksAndMessages(null);
        try {
            if(Shizuku.checkSelfPermission()!=0){
                handler.postDelayed(()->done("请在 Shizuku 中授权后重试"),60000);
                Shizuku.requestPermission(7);
                return;
            }
            if(Shizuku.getUid()!=2000){ done("请用无线调试启动 Shizuku"); return; }
            handler.postDelayed(()->done("等待超时，请检查 Shizuku 和当前数字助理"),26000);
            args=new Shizuku.UserServiceArgs(new ComponentName(this,Worker.class))
                .daemon(false).processNameSuffix("toggle").version(4);
            Shizuku.bindUserService(args,this);
        } catch(Exception e){ done("请检查 Shizuku 是否已启动并授权"); }
    }
    private boolean available(String pkg) throws Exception {
        PackageManager pm=getPackageManager();
        PackageInfo info=pm.getPackageInfo(pkg,PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES));
        if(!pkg.equals(info.packageName) || info.signingInfo==null) return false;
        var signers=info.signingInfo.getApkContentsSigners();
        if(signers==null || signers.length!=1) return false;
        byte[] digest=java.security.MessageDigest.getInstance("SHA-256").digest(signers[0].toByteArray());
        StringBuilder hex=new StringBuilder();
        for(byte value:digest) hex.append(String.format(java.util.Locale.ROOT,"%02x",value));
        if(!Switch.trusted(pkg,hex.toString(),signers.length)) return false;
        Intent query=new Intent(VoiceInteractionService.SERVICE_INTERFACE).setPackage(pkg);
        // Default resolution excludes disabled components for the calling user.
        var results=pm.queryIntentServices(query,PackageManager.ResolveInfoFlags.of(PackageManager.GET_META_DATA));
        if(results.size()!=1) return false;
        ServiceInfo s=results.get(0).serviceInfo;
        ApplicationInfo a=s.applicationInfo;
        if(info.applicationInfo==null || info.applicationInfo.uid!=a.uid || !pkg.equals(a.packageName) || a.uid<0 || a.uid>=100000) return false;
        try(XmlResourceParser xml=s.loadXmlMetaData(pm,VoiceInteractionService.SERVICE_META_DATA)){
            if(xml==null) return false;
            int event;
            do { event=xml.next(); } while(event!=XmlPullParser.START_TAG && event!=XmlPullParser.END_DOCUMENT);
            return Switch.matches(pkg,s.packageName,s.name,s.permission,
                (a.flags & ApplicationInfo.FLAG_INSTALLED)!=0,a.enabled,s.enabled,s.exported,
                (a.flags & ApplicationInfo.FLAG_SUSPENDED)!=0,
                event==XmlPullParser.START_TAG && "voice-interaction-service".equals(xml.getName()));
        }
    }
    // Query in the app context immediately before the shell worker changes the role.
    private final Binder verifier=new Binder(){
        @Override protected boolean onTransact(int code, Parcel data, Parcel reply, int flags){
            if(code!=1 || reply==null || data.dataAvail()!=0 || Binder.getCallingUid()!=2000) return false;
            long identity=Binder.clearCallingIdentity();
            boolean ok=false;
            try { ok=!ended && available(Switch.GPT) && available(Switch.MUSE) && !ended; }
            catch(Exception ignored){} finally { Binder.restoreCallingIdentity(identity); }
            reply.writeInt(ok?1:0);
            return true;
        }
    };
    public void onServiceConnected(ComponentName name, IBinder binder){
        if(ended) return;
        new Thread(()->{
            Parcel in=Parcel.obtain(), out=Parcel.obtain();
            String message="切换未确认，请检查 Shizuku 和默认助理";
            try {
                in.writeStrongBinder(verifier);
                if(binder.transact(1,in,out,0)) message=out.readString();
            } catch(Exception ignored){} finally { in.recycle(); out.recycle(); }
            String text=message;
            handler.post(()->done(text));
        }).start();
    }
    public void onServiceDisconnected(ComponentName name){ done("Shizuku 连接中断，请核对当前助理"); }
    private void done(String text){
        if(ended) return;
        ended=true;
        last=SystemClock.elapsedRealtime();
        Toast.makeText(getApplicationContext(),text,Toast.LENGTH_LONG).show();
        finish();
    }
    @Override protected void onDestroy(){
        ended=true;
        handler.removeCallbacksAndMessages(null);
        Shizuku.removeBinderReceivedListener(ready);
        Shizuku.removeRequestPermissionResultListener(result);
        if(args!=null) try { Shizuku.unbindUserService(args,this,true); } catch(Exception ignored){}
        super.onDestroy();
    }
}
