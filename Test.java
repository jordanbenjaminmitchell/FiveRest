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
        s=new Session();
        assert s.duration(60000).equals("0:00");
        for(int i=0;i<5;i++){
            s.start(1000+105000*i,60);
            if(i<4) s.skip();
        }
        assert s.duration(421000).equals("7:00");
        assert s.duration(481000).equals("7:00");
        s.undo();
        assert s.duration(482000).equals("8:01");
        while(s.count>0) s.undo();
        assert s.elapsed(500000)==0;
        s.begin(0);
        s.start(20000,60);
        s.toggle(30000);
        assert s.duration(70000).equals("1:10");
        s.undo();
        assert s.began==-1;
    }
}