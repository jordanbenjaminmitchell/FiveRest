package work.fiverest.timer;

public class Test {
    public static void main(String[] args) {
        Session s=new Session();
        long now=100;
        for(int i=1;i<=5;i++){
            int seconds=15+i*15;
            s.start(now,seconds);
            s.start(now,30);
            assert s.count==i && s.left(now)==seconds*1000;
            s.toggle(now+500);
            assert !s.tick(now+100000);
            s.toggle(now+100500);
            now+=100000+seconds*1000;
            assert !s.tick(now-1) && s.tick(now) && !s.tick(now+1);
        }
        s.start(now,90);
        assert !s.active() && s.count==5;
        s.undo();
        assert s.count==4;
        s.start(now,30);
        s.skip();
        assert s.count==5 && !s.active();
    }
}