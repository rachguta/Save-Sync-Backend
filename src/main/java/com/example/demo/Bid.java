package com.example.demo;

public class Bid {
    private final int id;
    private final int agentId;
    private final double arrivalTime;
    private double bufferEnterTime = -1.0;
    private double serviceStartTime = -1.0; // Когда прибор начал обработку
    private double serviceEndTime = -1.0;

    public Bid(int id, int agentId, double arrivalTime){
        this.id = id;
        this.agentId = agentId;
        this.arrivalTime = arrivalTime;
    }

    public int getId() { return id; }
    public int getAgentId() { return agentId; }
    public double getArrivalTime() { return arrivalTime; }

    public double getBufferEnterTime() { return bufferEnterTime; }
    public void setBufferEnterTime(double t) { this.bufferEnterTime = t; }

    public double getServiceStartTime() { return serviceStartTime; }
    public void setServiceStartTime(double t) { this.serviceStartTime = t; }

    public double getServiceEndTime() { return serviceEndTime; }
    public void setServiceEndTime(double t) { this.serviceEndTime = t; }
}
