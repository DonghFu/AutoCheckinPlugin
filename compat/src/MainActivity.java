package io.github.donghfu.checkin;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private LinearLayout list,card;
    private TextView service,summary,details,next;
    private Button arm,check;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private static final int INK=0xff14322e, MUTED=0xff526960, GREEN=0xff006854;
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private GradientDrawable background(int c,int radius){
        GradientDrawable bg=new GradientDrawable();bg.setColor(c);bg.setCornerRadius(dp(radius));return bg;
    }
    private void section(String title) {
        card=new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18),dp(14),dp(18),dp(16));
        card.setBackground(background(Color.WHITE,20));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.topMargin=dp(14);list.addView(card,lp);
        text(title,19,INK,true);
    }
    private TextView text(String s,int size,int color,boolean bold) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0,dp(4),0,dp(4));t.setLineSpacing(0,1.15f);
        card.addView(t);return t;
    }
    private Button button(String s,boolean primary,View.OnClickListener l) {
        Button b=new Button(this); b.setAllCaps(false);b.setText(s);b.setTextSize(16);
        b.setTextColor(primary?Color.WHITE:GREEN);b.setBackground(background(primary?GREEN:0xffe5f5ee,13));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(48)); lp.topMargin=dp(9);
        b.setOnClickListener(l);card.addView(b,lp);return b;
    }
    private void settings(Intent target){
        try {startActivity(target);} catch(ActivityNotFoundException e){startActivity(new Intent(Settings.ACTION_SETTINGS));}
    }
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    private String time(int t){return String.format(Locale.CHINA,"%02d:%02d",t/60,t%60);}
    private void update() {
        if(prefs.getBoolean("armed",false)){
            prefs.edit().putBoolean("armed",false).apply();
            toast("计划已修改，请重新启用");
        }
        Schedule.plan(this);show();
    }
    private void toggle(){
        if(prefs.getBoolean("armed",false)){
            prefs.edit().putBoolean("armed",false).apply();
            if(CheckService.live!=null)CheckService.live.stop();
            Schedule.plan(this);show();return;
        }
        if(CheckService.live==null){toast("请先开启本应用的无障碍服务");return;}
        if(!Schedule.allowed(this)){
            settings(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+getPackageName())));return;
        }
        int count=0;
        java.util.HashSet<Integer> seen=new java.util.HashSet<>();
        for(int i=0;i<4;i++)if(prefs.getBoolean("use"+i,i==0||i==3)){
            count++;seen.add(prefs.getInt("t"+i,Schedule.DEFAULTS[i]));
        }
        if(seen.size()!=count){toast("启用的时段不能重复");return;}
        if(count==0 || prefs.getInt("days",31)==0){toast("请至少选择一天和一个时段");return;}
        new AlertDialog.Builder(this).setTitle("启用定时操作？")
          .setMessage("在所选时间，设备亮屏且已解锁时，助手将打开企业微信，并在范围提示和班次匹配时点击对应按钮。请确保符合所在单位规定，停用其他打卡工具和企微快捷打卡，避免重复操作。")
          .setNegativeButton("取消",null).setPositiveButton("确认启用",(d,i)->{
              CheckService.liveStop();
              prefs.edit().putBoolean("armed",true).apply();Schedule.plan(this);show();
          }).show();
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs=Schedule.prefs(this);
        ScrollView scroll=new ScrollView(this);
        scroll.setOnApplyWindowInsetsListener((v,in)->{
            v.setPadding(0,in.getSystemWindowInsetTop(),0,in.getSystemWindowInsetBottom());return in;
        });
        list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(18),dp(20),dp(18),dp(32));scroll.addView(list);setContentView(scroll);
        card=list;
        text("AUTOCHECKIN    /    兼容版 1.0",12,GREEN,true);
        text("打卡助手",30,INK,true);
        next=text("",15,MUTED,false);
        section("设备状态");
        service=text("",15,GREEN,true);
        summary=text("",14,MUTED,false);
        button("无障碍设置",false,v->settings(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        if(Build.VERSION.SDK_INT>=31) button("闹钟与提醒权限",false,v->
            settings(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+getPackageName()))));
        section("只读检查");
        text("开启后，90 秒内手动切换到企微的消息、工作台和打卡页。助手只识别控件，不会点击。请先关闭企微快捷打卡。",14,MUTED,false);
        details=text("",14,INK,false);
        check=button("开始检查",true,v->{
            if(prefs.getBoolean("armed",false)){toast("请先关闭定时任务");return;}
            if(CheckService.live!=null && CheckService.live.checking()){
                CheckService.live.stop();Schedule.status(this,"已停止检查");
            } else CheckService.begin(this,0);
            show();
        });
        section("定时任务");
        text("仅在亮屏、已解锁且符合考勤规则时执行。编辑时会暂停已启用的计划。",14,MUTED,false);
        button("选择重复日期",false,v->{
            boolean[] on=new boolean[7];for(int i=0;i<7;i++)on[i]=(prefs.getInt("days",31)&(1<<i))!=0;
            new AlertDialog.Builder(this).setTitle("重复日期").setMultiChoiceItems(new String[]{"星期一","星期二","星期三","星期四","星期五","星期六","星期日"},on,(d,k,b)->on[k]=b)
                .setPositiveButton("保存",(d,k)->{int mask=0;for(int j=0;j<7;j++)if(on[j])mask|=1<<j;
                prefs.edit().putInt("days",mask).apply();update();}).setNegativeButton("取消",null).show();
        });
        days=text("",15,MUTED,false);
        for(int j=0;j<4;j++){
            final int i=j;
            LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);card.addView(row);
            CheckBox cb=new CheckBox(this);cb.setText(Schedule.NAMES[i]);cb.setTextSize(16);cb.setTextColor(INK);
            cb.setChecked(prefs.getBoolean("use"+i,i==0||i==3));
            cb.setOnCheckedChangeListener((v,b)->{prefs.edit().putBoolean("use"+i,b).apply();update();});
            row.addView(cb,new LinearLayout.LayoutParams(0,dp(56),1));
            Button b=new Button(this);b.setText(time(prefs.getInt("t"+i,Schedule.DEFAULTS[i])));
            b.setBackground(background(0xffeef4f1,10));b.setTextColor(GREEN);b.setTextSize(17);
            b.setOnClickListener(v->{
                int t=prefs.getInt("t"+i,Schedule.DEFAULTS[i]);
                new TimePickerDialog(this,(p,h,m)->{prefs.edit().putInt("t"+i,h*60+m).apply();
                    b.setText(time(h*60+m));update();},t/60,t%60,true).show();
            });
            row.addView(b,new LinearLayout.LayoutParams(dp(102),dp(46)));
        }
        arm=button("启用定时任务",true,v->toggle());
        card=list;
        text("  仅限授权使用 · 本地运行 · 不申请网络权限",12,MUTED,false);
    }
    TextView days;
    private void show(){
        boolean active=prefs.getBoolean("armed",false);
        StringBuilder s=new StringBuilder("每周 ");
        for(int i=0;i<7;i++)if((prefs.getInt("days",31)&(1<<i))!=0)s.append("一二三四五六日".charAt(i)).append(' ');
        days.setText(s);
        long at=prefs.getLong("next",0);
        next.setText(!active?"定时任务已关闭":!Schedule.allowed(this)||at==0?"定时任务暂停，请检查闹钟权限":
            String.format(Locale.CHINA,"下次执行  %1$tm 月 %1$td 日  %1$tR",at));
        service.setText((CheckService.live==null?"无障碍未连接":"无障碍已连接")+"    ·    "+(Schedule.allowed(this)?"闹钟可用":"未授权精确闹钟"));
        summary.setText(prefs.getString("last","首次使用，请先做只读检查。"));
        details.setText("消息　　"+prefs.getString("m","待检查")+"\n工作台　"+prefs.getString("w","待检查")+"\n打卡页　"+prefs.getString("a","待检查"));
        check.setText(CheckService.live!=null && CheckService.live.checking()?"停止检查":"开始检查");
        arm.setText(active?"关闭定时任务":"启用定时任务");
    }
    final Runnable refresh=new Runnable(){public void run(){show();handler.postDelayed(this,1200);}};
    @Override public void onResume(){super.onResume();refresh.run();}
    @Override public void onPause(){handler.removeCallbacks(refresh);super.onPause();}
}
