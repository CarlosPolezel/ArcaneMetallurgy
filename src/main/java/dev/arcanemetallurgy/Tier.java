package dev.arcanemetallurgy;

import java.math.BigInteger;

public enum Tier {
    CRUSHER(2,40,800,0,40000,8000,0),
    SEPARATOR(3,30,1200,250,120000,16000,16000),
    REFINER(4,20,2000,100,400000,32000,32000),
    EXTRACTOR(5,10,2500,250,1000000,64000,64000),
    MIXER(1000,40,1000,1000,120000,16000,64000);

    public final int yield, ticks, energy, fluid, buffer, rate, tank;
    private final Cost[][] costs = new Cost[9][9];

    Tier(int output,int time,int fe,int mb,int capacity,int receive,int volume) {
        yield=output; ticks=time; energy=fe; fluid=mb; buffer=capacity; rate=receive; tank=volume;
        for(int s=0;s<=8;s++) for(int e=0;e<=8;e++) {
            costs[s][e]=calculate(time,fe,s,e);
        }
    }

    static Cost calculate(int time,int fe,int s,int e){
        var num=BigInteger.valueOf(fe*(20L+s)).multiply(BigInteger.valueOf(17).pow(e));
        var den=BigInteger.valueOf(20).pow(e+1);
        return new Cost((2*time+s+1)/(2+s),num.add(den).subtract(BigInteger.ONE).divide(den).intValueExact());
    }
    public Cost cost(int speed,int efficiency) {
        if(speed<0 || speed>8 || efficiency<0 || efficiency>8) throw new IllegalArgumentException();
        return costs[speed][efficiency];
    }

    public int batch(int parallel,int raw,int quartz,int available,int uses,int space) {
        if(parallel<0 || parallel>4) throw new IllegalArgumentException();
        int n=Math.min(1<<parallel, Math.min(raw,space/yield));
        if(fluid>0) n=Math.min(n,available/fluid);
        if(this==MIXER) n=Math.min(n,quartz);
        if(this==EXTRACTOR) n=Math.min(n,uses);
        return Math.max(0,n);
    }

    public record Cost(int duration,int unit) {
        public int spent(int size,int elapsed) {
            if(size<1 || size>16 || elapsed<0 || elapsed>duration) throw new IllegalArgumentException();
            return Math.toIntExact((long)unit*size*elapsed/duration);
        }
        public int charge(int size,int elapsed) {
            return spent(size,elapsed+1)-spent(size,elapsed);
        }
    }
}
