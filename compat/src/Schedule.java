package io.github.donghfu.checkin;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.*;
import android.os.Build;
import java.util.Calendar;
import java.util.Locale;

public class Schedule extends BroadcastReceiver {
    static final String[] NAMES={"上午上班","上午下班","下午上班","下午下班"};
    static final int[] DEFAULTS={540,720,810,1080};
    static final String FIRE="io.github.donghfu.checkin.SLOT";
    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("local",Context.MODE_PRIVATE);
    }
    static void status(Context c,String msg) {
        prefs(c).edit().putString("last",String.format(Locale.CHINA,"%1$tm/%1$td %1$tR  %2$s",Calendar.getInstance(),msg)).apply();
    }
    static boolean allowed(Context c) {
        return Build.VERSION.SDK_INT<31 || c.getSystemService(AlarmManager.class).canScheduleExactAlarms();
    }
    static long next(long now,int minutes,int mask) {
        Calendar time=Calendar.getInstance();
        time.setTimeInMillis(now);
        time.set(Calendar.HOUR_OF_DAY,minutes/60);
        time.set(Calendar.MINUTE,minutes%60);
        time.set(Calendar.SECOND,0);
        time.set(Calendar.MILLISECOND,0);
        for(int i=0;i<=7;i++,time.add(Calendar.DATE,1)) {
            int day=(time.get(Calendar.DAY_OF_WEEK)+5)%7;
            if(time.getTimeInMillis()>now && (mask & (1<<day))!=0) return time.getTimeInMillis();
        }
        return 0;
    }
    static synchronized void plan(Context c) {
        AlarmManager am=c.getSystemService(AlarmManager.class);
        SharedPreferences p=prefs(c);
        boolean armed=p.getBoolean("armed",false);
        long earliest=0,now=System.currentTimeMillis();
        for(int i=0;i<4;i++) {
            long at=armed && allowed(c) && p.getBoolean("use"+i,i==0||i==3)
                ? next(now,p.getInt("t"+i,DEFAULTS[i]),p.getInt("days",31)) : 0;
            Intent job=new Intent(c,Schedule.class).setAction(FIRE).putExtra("slot",i).putExtra("at",at);
            PendingIntent call=PendingIntent.getBroadcast(c,i,job,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
            am.cancel(call);
            if(at>0) {
                try {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,call);
                    earliest=earliest==0?at:Math.min(earliest,at);
                } catch(SecurityException e) {at=0;}
            }
            p.edit().putLong("due"+i,at).apply();
        }
        p.edit().putLong("next",earliest).apply();
    }
    @Override public void onReceive(Context c,Intent intent) {
        SharedPreferences p=prefs(c);
        if(!FIRE.equals(intent.getAction())) {plan(c);return;}
        int slot=intent.getIntExtra("slot",-1);
        long at=intent.getLongExtra("at",0);
        if(slot<0 || slot>3 || at<=0 || !p.getBoolean("armed",false) || p.getLong("due"+slot,0)!=at) return;
        long age=System.currentTimeMillis()-at;
        if(age>=0 && age<120000) CheckService.begin(c,slot%2+1);
        else status(c,"任务已过期，已跳过");
        plan(c);
    }
}
