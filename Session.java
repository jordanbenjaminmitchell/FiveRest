package work.fiverest.timer;

public class Session {
    int count;
    long end, paused;
    long began=-1, finished=-1;
    void begin(long now) {
        if(began<0) began=now;
    }
    long elapsed(long now) {
        return began<0 ? 0 : Math.max(0,(finished<0?now:finished)-began);
    }
    String duration(long now) {
        long seconds=elapsed(now)/1000;
        return String.format(java.util.Locale.US,"%d:%02d",seconds/60,seconds%60);
    }
    boolean active() { return end>0 || paused>0; }
    long left(long now) { return paused>0 ? paused : Math.max(0,end-now); }
    void start(long now,int seconds) {
        if(active() || count==5) return;
        begin(now);
        count++;
        if(count==5) finished=now;
        end=now+seconds*1000L;
    }
    boolean tick(long now) {
        if(end==0 || now<end) return false;
        end=0;
        return true;
    }
    void toggle(long now) {
        if(paused>0) { end=now+paused; paused=0; }
        else if(end>now) { paused=end-now; end=0; }
    }
    void skip() { paused=end=0; }
    void undo() { skip(); count=Math.max(0,count-1);
        finished=-1;
        if(count==0) began=-1;
    }
}