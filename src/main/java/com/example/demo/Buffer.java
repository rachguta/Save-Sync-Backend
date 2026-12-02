package com.example.demo;
import java.util.ArrayList;
import java.util.List;


public class Buffer {
    private final List<Bid> bidQueue;
    private final int capacity;

    private final ModelClock modelClock;

    public Buffer(int capacity, ModelClock modelClock)
    {
        this.capacity = capacity;
        bidQueue = new ArrayList<>(capacity);
        this.modelClock = modelClock;
    }

    public void add(Bid bid){
        if(bidQueue.size() == capacity) bidQueue.removeLast();
        bidQueue.add(bid);
        bid.setBufferEnterTime(modelClock.getCurrentTime());
    }

    public int getSize(){
        return bidQueue.size();
    }

    public int getCapacity(){
        return capacity;
    }

    public List<Bid> getBidQueue() {
        return bidQueue;
    }

}
