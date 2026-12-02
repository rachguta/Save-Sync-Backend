package com.example.demo.dispatchers;


import com.example.demo.Bid;
import com.example.demo.Buffer;
import com.example.demo.devices.Device;

public class SynchronizationGateway {
    private final Buffer buffer;
    private final Scheduler scheduler;

    public SynchronizationGateway(Buffer buffer, Scheduler scheduler) {
        this.buffer = buffer;
        this.scheduler = scheduler;
    }

    public Device handleArrival(Bid bid){
        Device device = scheduler.setBidToDeviceByCircle(bid);
        if(device == null){
            buffer.add(bid);
        }
        return device;
    }
}
