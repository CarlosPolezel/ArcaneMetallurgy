package dev.arcanemetallurgy;

import java.math.*;
import static dev.arcanemetallurgy.Tier.*;

public class BalanceTest {
    static void check(boolean v) { if(!v) throw new AssertionError(); }
    public static void main(String[] args) {
        int count=0;
        for(Tier t:values()) {
            int peak=0;
            for(int s=0;s<=8;s++) for(int e=0;e<=8;e++) for(int n=1;n<=16;n++) {
                Cost c=t.cost(s,e);
                check(c.duration()==Math.ceil(2.0*t.ticks/(2+s)));
                var exact=BigDecimal.valueOf(t.energy).multiply(BigDecimal.valueOf(100+5*s,2))
                    .multiply(new BigDecimal("0.85").pow(e));
                check(c.unit()==exact.setScale(0,RoundingMode.CEILING).intValueExact());
                int sum=0;
                for(int k=0;k<c.duration();k++) {
                    int fe=c.charge(n,k);
                    check(fe>=0 && fe<=t.rate && fe<=t.buffer);
                    peak=Math.max(peak,fe);
                    sum+=fe;
                }
                check(sum==n*c.unit());
                count++;
            }
            check(peak==new int[]{2240,4480,11200,28000,2800}[t.ordinal()]);
        }
        check(EXTRACTOR.batch(4,64,0,64000,3,256)==3);
        check(EXTRACTOR.batch(4,64,0,64000,256,79)==15);
        check(SEPARATOR.batch(4,16,0,249,0,64)==0);
        check(MIXER.batch(4,16,2,64000,0,64000)==2);
        check(MIXER.batch(4,16,16,64000,0,999)==0);
        check(EXTRACTOR.cost(8,8).charge(16,0)==7632);
        for(int n:new int[]{64,4096,8192}) {
            int total=n*EXTRACTOR.cost(8,8).unit()+n/4*MIXER.cost(8,8).unit();
            check(total==n/64*67168);
            System.out.printf("%d -> %d dust, %d mB, %d FE%n",n,n*5,n*250,total);
        }
        check(count==6480);
        System.out.println(count+" cases OK");
    }
}
