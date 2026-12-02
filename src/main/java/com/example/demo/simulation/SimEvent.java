package com.example.demo.simulation;

public class SimEvent implements Comparable<SimEvent> {
    private final double time;
    private final EventType eventType;
    private final int componentId;

    public SimEvent(double time, EventType type, int componentId) {
        this.time = time;
        this.eventType = type;
        this.componentId = componentId;
    }

    public double getTime(){
        return time;
    }

    public EventType getEventType(){
        return eventType;
    }

    public int getComponentId(){
        return componentId;
    }

    @Override
    public int compareTo(SimEvent o) { return Double.compare(time, o.time); }
}
