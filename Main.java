package work.fiverest.timer;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.media.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.text.DateFormat;

public class Main extends Activity {
    final int bg=0xff10161d, card=0xff202b36, lime=0xffaef879, ink=0xfff5f8fc, muted=0xffb1c1cf;
    final int[] reps=new int[5], rest=new int[5];
    final Handler handler=new Handler(Looper.getMainLooper());
    Session s=new Session();
    SharedPreferences prefs;
    TextView elapsed, clock, status, total, go, skip, undo, sound;
    TextView[] slots=new TextView[5];
    ProgressBar bar;
    ToneGenerator tone;
    boolean beep;
    int boot(){return android.provider.Settings.Global.getInt(getContentResolver(),"boot_count",-1);}
    long now(){return SystemClock.elapsedRealtime();}
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    void color(View v,int c){
        GradientDrawable d=new GradientDrawable();
        d.setColor(c); d.setCornerRadius(dp(16)); v.setBackground(d);
    }
    LinearLayout row(LinearLayout parent){
        LinearLayout r=new LinearLayout(this);
        r.setGravity(Gravity.CENTER);
        parent.addView(r,-1,-2);
        return r;
    }
    TextView label(LinearLayout p,String title,int size,int h,int fg){
        TextView t=new TextView(this);
        t.setText(title); t.setTextColor(fg); t.setTextSize(size);
        t.setGravity(Gravity.CENTER); t.setTypeface(Typeface.DEFAULT_BOLD);
        boolean wide=p.getOrientation()==LinearLayout.VERTICAL;
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(wide?-1:0,dp(h),wide?0:1);
        lp.setMargins(dp(3),dp(4),dp(3),dp(4));
        p.addView(t,lp);
        t.setAutoSizeTextTypeUniformWithConfiguration(10,size,1,android.util.TypedValue.COMPLEX_UNIT_SP);
        return t;
    }
    TextView button(LinearLayout p,String title,int size,int h,Runnable click){
        TextView t=label(p,title,size,h,ink);
        color(t,card);
        t.setOnClickListener(v->click.run());
        t.setFocusable(true);
        TypedValueHelper.ripple(this,t);
        return t;
    }
    static class TypedValueHelper {
        static void ripple(Activity a,TextView t){
            android.util.TypedValue val=new android.util.TypedValue();
            a.getTheme().resolveAttribute(android.R.attr.selectableItemBackground,val,true);
            t.setForeground(a.getDrawable(val.resourceId));
        }
    }
    public void onCreate(Bundle state){
        super.onCreate(state);
        prefs=getSharedPreferences("training",MODE_PRIVATE);
        for(int i=0;i<5;i++){
            reps[i]=prefs.getInt("r"+i,10);
            rest[i]=prefs.getInt("t"+i,60);
        }
        beep=prefs.getBoolean("sound",true);
        s.count=prefs.getInt("count",0);
        s.end=prefs.getLong("end",0);
        s.paused=prefs.getLong("pause",0);
        s.began=prefs.getLong("began",-1);
        s.finished=prefs.getLong("finished",-1);
        if(s.finished<0 && prefs.getInt("boot",-1)!=boot()) s=new Session();
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        try { tone=new ToneGenerator(AudioManager.STREAM_MUSIC,38); }
        catch(RuntimeException ignored){}
        ScrollView scroll=new ScrollView(this);
        scroll.setBackgroundColor(bg);
        scroll.setFitsSystemWindows(true);
        scroll.setFillViewport(true);
        LinearLayout p=new LinearLayout(this);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setPadding(dp(16),dp(10),dp(16),dp(18));
        p.setGravity(Gravity.CENTER_VERTICAL);
        scroll.addView(p);
        setContentView(scroll);
        LinearLayout head=row(p);
        label(head,"FiveRest",21,48,lime);
        sound=button(head,"",14,48,()->{ beep=!beep; if(beep) chime(); refresh(); });
        button(head,"History",14,48,this::history);
        total=label(p,"",17,34,ink);
        elapsed=button(p,"",19,52,()->{
            if(s.began<0){s.begin(now()); refresh();}
        });
        elapsed.setTextColor(lime);
        LinearLayout strip=row(p);
        for(int i=0;i<5;i++){
            int index=i;
            slots[i]=button(strip,"",15,76,()->edit(index));
        }
        label(p,"Tap a set to change reps or rest",14,25,muted);
        status=label(p,"",16,36,lime);
        clock=label(p,"",100,120,ink);
        clock.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        bar.setMax(1000);
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(lime));
        p.addView(bar,-1,dp(12));
        label(p,"",12,6,ink);
        go=button(p,"",25,84,this::action);
        LinearLayout controls=row(p);
        undo=button(controls,"Undo set",15,52,()->{s.undo();refresh();});
        skip=button(controls,"Skip rest",15,52,()->{s.skip();refresh();});
        button(controls,"Edit all",15,52,()->edit(-1));
        refresh();
    }
    void chime(){
        if(beep && tone!=null) tone.startTone(ToneGenerator.TONE_PROP_BEEP2,350);
    }
    int sum(){
        int n=0;
        for(int i=0;i<s.count;i++) n+=reps[i];
        return n;
    }
    void action(){
        if(s.tick(now())) {chime(); refresh();return;}
        if(s.active()) s.toggle(now());
        else if(s.count==5){
            String line=DateFormat.getDateTimeInstance(DateFormat.MEDIUM,DateFormat.SHORT).format(new Date())
                +"   •   "+sum()+" reps   •   "+s.duration(now())+"\n"+Arrays.toString(reps)+"\nRest (s)  "+Arrays.toString(rest);
            String log=line+"\n\n"+prefs.getString("log","");
            prefs.edit().putString("log",log.substring(0,Math.min(log.length(),50000))).apply();
            s=new Session();
        } else s.start(now(),rest[s.count]);
        refresh();
    }
    void history(){
        TextView t=new TextView(this);
        t.setText(prefs.getString("log","Finish five sets and tap Save workout to see your first entry."));
        t.setPadding(dp(22),dp(12),dp(22),dp(12)); t.setTextSize(16);
        ScrollView v=new ScrollView(this); v.addView(t);
        new AlertDialog.Builder(this).setTitle("Workout history").setView(v)
            .setPositiveButton("Close",null).show();
    }
    int number(EditText field){
        try { return Integer.parseInt(field.getText().toString()); }
        catch(NumberFormatException ex){return -1;}
    }
    void fill(EditText field,int value){
        field.setText(Integer.toString(value));
        field.selectAll();
    }
    EditText entry(LinearLayout p,String name,int value,int min,int max){
        label(p,name+"  ("+min+"–"+max+")",16,30,ink);
        LinearLayout r=row(p);
        EditText field=new EditText(this);
        field.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        field.setSingleLine(true);
        field.setSelectAllOnFocus(true);
        field.setGravity(Gravity.CENTER);
        field.setTextSize(24);
        field.setTextColor(ink);
        field.setContentDescription(name);
        fill(field,value);
        button(r,"−",24,50,()->fill(field,Math.max(min,Math.min(max,number(field)-1))))
            .setContentDescription("Decrease "+name);
        r.addView(field,new LinearLayout.LayoutParams(0,dp(60),1.5f));
        button(r,"+",24,50,()->fill(field,Math.max(min,Math.min(max,number(field)+1))))
            .setContentDescription("Increase "+name);
        return field;
    }
    void edit(int index){
        int k=index<0?Math.min(4,s.count):index;
        LinearLayout p=new LinearLayout(this);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setPadding(dp(12),0,dp(12),0);
        EditText a=entry(p,"Reps",reps[k],1,99);
        EditText b=entry(p,"Rest in seconds",rest[k],30,90);
        LinearLayout presets=row(p);
        for(int n:new int[]{30,45,60,75,90}) button(presets,n+"s",14,48,()->fill(b,n));
        ScrollView wrap=new ScrollView(this);
        wrap.addView(p);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(index<0?"All five sets":"Set "+(index+1))
            .setView(wrap).setNegativeButton("Cancel",null)
            .setPositiveButton(index<0?"Apply to all":"Save",null).show();
        View save=dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        save.setOnClickListener(v->{
            int count=number(a), seconds=number(b);
            if(count<1||count>99){a.requestFocus();a.setError("Enter 1–99 reps");return;}
            if(seconds<30||seconds>90){b.requestFocus();b.setError("Enter 30–90 seconds");return;}
            for(int i=0;i<5;i++) if(index<0||index==i){
                int delta=seconds-rest[i];
                reps[i]=count; rest[i]=seconds;
                if(i==s.count-1 && s.active()){
                    if(s.paused>0) s.paused=Math.max(1,s.paused+delta*1000L);
                    else s.end+=delta*1000L;
                }
            }
            refresh();
            dialog.dismiss();
        });
        b.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        b.setOnEditorActionListener((v,id,event)->save.performClick());
        b.requestFocus();
        b.selectAll();
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
            |WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
    }
    int current(){return s.active()?s.count-1:Math.min(4,s.count);}
    void refresh(){
        boolean active=s.active(), done=!active && s.count==5;
        int k=current();
        SharedPreferences.Editor e=prefs.edit();
        for(int i=0;i<5;i++){
            e.putInt("r"+i,reps[i]).putInt("t"+i,rest[i]);
            TextView v=slots[i];
            v.setText((i<s.count?"✓ ":"")+(i+1)+"\n"+reps[i]+" reps\n"+rest[i]+"s");
            boolean focus=i==k&&!done;
            color(v,focus?lime:card);
            v.setTextColor(focus?bg:i<s.count?lime:ink);
        }
        e.putInt("count",s.count).putLong("end",s.end).putLong("pause",s.paused)
          .putLong("began",s.began).putLong("finished",s.finished).putInt("boot",boot())
          .putBoolean("sound",beep).apply();
        sound.setText(beep?"Beep on":"Beep off");
        total.setText(s.count+" / 5 sets    •    "+sum()+" reps logged");
        status.setText(done?"WORKOUT COMPLETE":active?(s.paused>0?"PAUSED":"REST")+"   /   SET "+s.count:
            "SET "+(k+1)+"   /   DO "+reps[k]+" REPS");
        go.setText(done?"Save workout":active?(s.paused>0?"Resume rest":"Pause rest"):
            "GO   ·   Log "+reps[k]+" & rest");
        color(go,active?card:lime);go.setTextColor(active?ink:bg);
        skip.setEnabled(active);skip.setAlpha(active?1f:.35f);
        undo.setText(s.count==0?"Reset clock":"Undo set");
        undo.setEnabled(s.began>=0);undo.setAlpha(s.began>=0?1f:.35f);
        elapsed.setClickable(s.began<0);
        elapsed.setFocusable(s.began<0);
        getWindow().getDecorView().setKeepScreenOn(s.end!=0 || (s.began>=0&&!done&&s.paused==0));
        drawTime();
    }
    void drawTime(){
        String time=s.began<0?"Start workout":(s.finished>=0?"Total time   ":"Workout   ")+s.duration(now());
        if(!time.contentEquals(elapsed.getText())) elapsed.setText(time);
        int seconds=rest[current()];
        long ms=s.active()?s.left(now()):s.count==5?0:seconds*1000L;
        long n=(ms+999)/1000;
        clock.setText(String.format(Locale.US,"%d:%02d",n/60,n%60));
        bar.setProgress((int)(ms/seconds));
    }
    final Runnable ticker=new Runnable(){
        public void run(){
            if(s.tick(now())) {chime();refresh();}
            else if(s.end!=0 || (s.began>=0 && s.finished<0)) drawTime();
            handler.postDelayed(this,100);
        }
    };
    protected void onDestroy(){
        handler.removeCallbacks(ticker);
        if(tone!=null) tone.release();
        super.onDestroy();
    }
    protected void onStart(){
        super.onStart();
        handler.removeCallbacks(ticker);
        ticker.run();
    }
}