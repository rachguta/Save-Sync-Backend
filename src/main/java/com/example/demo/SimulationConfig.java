package com.example.demo;

import com.example.demo.devices.Device;
import com.example.demo.dispatchers.Scheduler;
import com.example.demo.dispatchers.SynchronizationGateway;
import com.example.demo.simulation.SimulationEngine;
import com.example.demo.statistics.Statistics;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Configuration
public class SimulationConfig {

    @Bean
    public ModelClock modelClock(){
        return new ModelClock();
    }

    @Bean
    public Statistics statistics(){
        return new Statistics();
    }

    @Bean
    public SynchronizationGateway synchronizationGateway(Buffer buffer, Scheduler scheduler, Statistics statistics){
        return new SynchronizationGateway(buffer, scheduler, statistics);
    }

    @Bean
    public Buffer buffer(@Value("${buffer.buffer_capacity}") int capacity, ModelClock modelClock){
        return new Buffer(capacity, modelClock);
    }

    @Bean
    public Scheduler scheduler(Buffer buffer,List<Device> devicePool){
        return new Scheduler(buffer, devicePool);
    }

    @Bean
    public List<Agent> agents(@Value("${agents.num_agents}") int numAgents,
                                @Value("${agents.min_interval}") int minInterval,
                                @Value("${agents.max_interval}") int maxInterval,
                                @Value("${simulation.seed}") int seed,
                                ModelClock modelClock){
        Random rnd = new Random(seed);
        List<Agent> agents = new ArrayList<>();
        for(int i = 1; i <= numAgents; i++){
            agents.add(new Agent(i, rnd, minInterval, maxInterval, modelClock));
        }
        return agents;
    }

    @Bean
    public List<Device> devicePool(@Value("${simulation.seed}") int seed,
                                   @Value("${device.mean_service_time}") double meanServiceTime,
                                   @Value("${device.num_devices}") int numDevices,
                                   ModelClock modelClock){
        Random rnd = new Random(seed);
        List<Device> pool = new ArrayList<>();
        for(int i = 1; i <= numDevices; i++){
            pool.add(new Device(i, meanServiceTime, rnd, modelClock));
        }
        return pool;
    }

    @Bean
    public SimulationEngine simulationEngine(List<Agent> agents,
                                             List<Device> devicePool,
                                             SynchronizationGateway synchronizationGateway,
                                             Scheduler scheduler,
                                             ModelClock modelClock,
                                             Buffer buffer,
                                             @Value("${simulation.max_num_bids}") int maxNumBids,
                                             @Value("${simulation.step-by-step}") boolean stepByStepMode,
                                             Statistics statistics){
        return new SimulationEngine(agents, devicePool, synchronizationGateway, scheduler, modelClock, buffer, maxNumBids, stepByStepMode, statistics);
    }

}
