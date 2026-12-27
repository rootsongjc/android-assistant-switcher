package io.github.rootsongjc.aitoggle;

import android.os.*;
import java.util.concurrent.atomic.AtomicBoolean;

public final class Worker extends Binder {
    private final AtomicBoolean used=new AtomicBoolean();
    public Worker() {
        new Thread(()->{ SystemClock.sleep(30000); System.exit(0); }).start();
    }
    @Override protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) {
        if(code==16777115){ System.exit(0); return true; }
        if(code!=1 || reply==null || Binder.getCallingUid()>=100000
            || android.os.Process.myUid()!=2000 || !used.compareAndSet(false,true)) return false;
        try {
            IBinder verifier=data.readStrongBinder();
            if(verifier==null || data.dataAvail()!=0) return false;
            reply.writeString(new Switch().toggle(()->{
                Parcel in=Parcel.obtain(), out=Parcel.obtain();
                try { return verifier.transact(1,in,out,0) && out.readInt()==1; }
                finally { in.recycle(); out.recycle(); }
            }));
        }
        catch(Exception e){ reply.writeString("无法确认切换，请检查 Shizuku 权限和默认数字助理"); }
        return true;
    }
}
