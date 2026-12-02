package com.example.demo.devices;

import com.example.demo.Bid;
import com.example.demo.ModelClock;
import com.example.demo.simulation.EventType;
import com.example.demo.simulation.SimEvent;

import java.util.Random;

public class Device {
    private final int id;
    private final double meanServiceTime;
    private final Random rnd;
    private Bid currentBid = null;

    private final ModelClock modelClock;

    public Device(int id, double meanServiceTime, Random rnd, ModelClock modelClock){
        this.id = id;
        this.meanServiceTime = meanServiceTime;
        this.rnd = rnd;
        this.modelClock = modelClock;
    }

    public int getId(){
        return id;
    }

    public Bid getCurrentBid(){
        return currentBid;
    }

    public boolean isFree(){return currentBid == null;}

    public boolean handleBid(Bid bid){
        if (currentBid != null || bid == null) return false;
        currentBid = bid;
        return true;
    }

    public SimEvent scheduleRelease(){
        double serviceTime = -meanServiceTime * Math.log(1.0 - rnd.nextDouble());
        double releaseTime =  modelClock.getCurrentTime() + serviceTime;
        return new SimEvent(releaseTime, EventType.DEVICE_FREE, id);
    }

    public void finishBid() {
        currentBid = null;
    }

}
