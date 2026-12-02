package com.example.demo;

public class Bid {
    private final int id;
    private final int agentId;
    private double bufferEnterTime = -1.0;

    public Bid(int id, int sessionId){
        this.id = id;
        this.agentId = sessionId;
    }

    public int getId(){
        return id;
    }
    public int getAgentId(){
        return agentId;
    }

    public double getBufferEnterTime(){
        return bufferEnterTime;
    }

    public void setBufferEnterTime(double bufferEnterTime){
        this.bufferEnterTime = bufferEnterTime;
    }
}
