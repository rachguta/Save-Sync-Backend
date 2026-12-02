package com.example.demo.dispatchers;


import com.example.demo.Bid;
import com.example.demo.Buffer;
import com.example.demo.statistics.Statistics;
import com.example.demo.devices.Device;

public class SynchronizationGateway {
    private final Buffer buffer;
    private final Scheduler scheduler;
    private final Statistics statistics;

    public SynchronizationGateway(Buffer buffer, Scheduler scheduler, Statistics statistics) {
        this.buffer = buffer;
        this.scheduler = scheduler;
        this.statistics = statistics;
    }

    public Device handleArrival(Bid bid){
        Device device = scheduler.setBidToDeviceByCircle(bid);
        if(device == null){
            Bid kickedBid = buffer.add(bid);
            if(kickedBid != null){
                statistics.recordRejected(kickedBid);
            }
        }
        return device;
    }
}
