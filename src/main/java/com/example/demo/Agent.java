package com.example.demo;

import com.example.demo.simulation.EventType;
import com.example.demo.simulation.SimEvent;

import java.util.Random;

public class Agent {
    private final int id;
    private final Random rnd;
    private final double minInterval;
    private final double maxInterval;
    private final ModelClock modelClock;

    public Agent(int id, Random rnd, double minInterval, double maxInterval, ModelClock modelClock) {
        this.id = id;
        this.rnd = rnd;
        this.minInterval = minInterval;
        this.maxInterval = maxInterval;
        this.modelClock = modelClock;
    }

    public int getId(){
        return id;
    }

    public SimEvent scheduleBid() {
        double interval = minInterval + (maxInterval - minInterval) * rnd.nextDouble();
        double nextArrivalTime = modelClock.getCurrentTime() + interval;
        return new SimEvent(nextArrivalTime, EventType.ARRIVAL, id);
    }

    public Bid generateBid(int bidId){
        return new Bid(bidId, id, modelClock.getCurrentTime());
    }
}
