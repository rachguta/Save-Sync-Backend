package com.example.demo.dispatchers;

import com.example.demo.Bid;
import com.example.demo.Buffer;
import com.example.demo.devices.Device;

import java.util.List;

public class Scheduler {
    private final Buffer buffer;
    private final List<Device> devicesPool;
    private final int devicesNum;
    private int lastIndex = 0;

    public Scheduler(Buffer buffer, List<Device> devicePool){
        this.buffer = buffer;
        this.devicesPool = devicePool;
        devicesNum = devicePool.size();
    }

    public Device setBidToDeviceByCircle(Bid bid){
        Device freeDevice = getFreeDeviceByCircle();
        if(freeDevice == null) return null;

        if(freeDevice.handleBid(bid)){
            int freeDeviceIndex = devicesPool.indexOf(freeDevice);
            lastIndex = (freeDeviceIndex + 1) % devicesNum;
            return freeDevice;
        }
        return null;
    }

    private Device getFreeDeviceByCircle(){
        for(int i = 0; i < devicesNum; i++){
            Device device = devicesPool.get((lastIndex+i) % devicesNum);
            if(device.isFree()){
                return device;
            }
        }
        return null;
    }


    public Bid getBidByPriority(){
        List<Bid> bidQueue = buffer.getBidQueue();
        if(bidQueue == null || bidQueue.isEmpty()) return null;
        Bid selectedBid = bidQueue.getFirst();
        for(Bid bid: bidQueue){
            int priority = bid.getAgentId();
            if(priority < selectedBid.getAgentId()){
                selectedBid = bid;
            }
            else if(priority == selectedBid.getAgentId()) {
                if (bid.getBufferEnterTime() > selectedBid.getBufferEnterTime()) {
                    selectedBid = bid;
                }
            }
        }
        bidQueue.remove(selectedBid);
        return selectedBid;
    }

    public int getLastIndex(){
        return lastIndex;
    }

}
