package work.fiverest.timer;

public class Session {
    int count;
    long end, paused;
    boolean active() { return end>0 || paused>0; }
    long left(long now) { return paused>0 ? paused : Math.max(0,end-now); }
    void start(long now,int seconds) {
        if(active() || count==5) return;
        count++;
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
    void undo() { skip(); count=Math.max(0,count-1); }
}