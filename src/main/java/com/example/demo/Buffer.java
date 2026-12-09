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
        this.modelClock = modelClock;
        bidQueue = new ArrayList<>(capacity);
    }

    public Bid add(Bid bid){
        bid.setBufferEnterTime(modelClock.getCurrentTime());

        if (bidQueue.size() < capacity) {
            bidQueue.add(bid);
            return null;
        } else {
            Bid kicked = bidQueue.removeLast();
            bidQueue.add(bid);
            return kicked;
        }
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
