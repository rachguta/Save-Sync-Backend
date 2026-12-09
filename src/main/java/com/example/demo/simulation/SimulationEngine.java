package com.example.demo.simulation;

import com.example.demo.*;
import com.example.demo.devices.Device;
import com.example.demo.dispatchers.Scheduler;
import com.example.demo.dispatchers.SynchronizationGateway;
import com.example.demo.statistics.Statistics;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;


public class SimulationEngine {
    private final List<Agent> agents;
    private final List<Device> devicePool;
    private final SynchronizationGateway synchronizationGateway;
    private final Scheduler scheduler;
    private final ModelClock modelClock;
    private final Buffer buffer;
    private final int maxNumBids;
    private final boolean stepByStepMode;
    private final Statistics statistics;
    private final Map<Integer, Agent> agentsById = new HashMap<>();
    private final Map<Integer, Device> devicesById = new HashMap<>();

    private final BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

    private int stepCounter = 0;

    private final Queue<SimEvent> calendar = new PriorityQueue<>();

    private int currentNumBids;

    private int lastBidId;

    public SimulationEngine(List<Agent> agents, List<Device> devicePool, SynchronizationGateway synchronizationGateway,
                            Scheduler scheduler, ModelClock modelClock, Buffer buffer, int maxNumBids, boolean stepByStepMode, Statistics statistics ) {
        this.agents = agents;
        this.devicePool = devicePool;
        this.synchronizationGateway = synchronizationGateway;
        this.scheduler = scheduler;
        this.modelClock = modelClock;
        this.buffer = buffer;
        this.maxNumBids = maxNumBids;
        this.stepByStepMode = stepByStepMode;

        this.statistics = statistics;
        for(Agent agent : agents){
            agentsById.put(agent.getId(), agent);
        }

        for(Device device: devicePool){
            devicesById.put(device.getId(), device);
        }

    }

    public void run(){
        for(Agent agent: agents){
            scheduleNextArrival(agent);
        }

        if (stepByStepMode) {
            printInitialState();
            waitForUserInput();
        }

        while(!calendar.isEmpty()){
            SimEvent event = calendar.poll();
            modelClock.setCurrentTime(event.getTime());
            if(event.getEventType() == EventType.ARRIVAL){
                onArrival(event);
            } else{
                onDeviceFree(event);
            }

            if (stepByStepMode) {
                printState(event);
                waitForUserInput();
            }
        }

        if (!stepByStepMode) {
            statistics.printResults(modelClock.getCurrentTime(), devicePool);
        }

    }


    public void onArrival(SimEvent event){
        Agent agent = agentsById.get(event.getComponentId());
        Bid bid = agent.generateBid(++lastBidId);

        statistics.recordGenerated(bid);

        Device device = synchronizationGateway.handleArrival(bid);
        if(device != null){
            calendar.add(device.scheduleRelease());
        }

        scheduleNextArrival(agent);
    }

    public void onDeviceFree(SimEvent event){
        Device device = devicesById.get((event.getComponentId()));
        Bid finishedBid = device.finishBid();
        if(finishedBid != null){
            statistics.recordServed(finishedBid);
        }

        Bid bid = scheduler.getBidByPriority();
        if(device.handleBid(bid)){
            calendar.add(device.scheduleRelease());
        }
    }

    private void scheduleNextArrival(Agent agent) {
        if (currentNumBids < maxNumBids) {
            calendar.add(agent.scheduleBid());
            currentNumBids++;
        }
    }

    private void waitForUserInput() {
        System.out.print("\nНажмите Enter для перехода к следующему шагу...");
        System.out.flush();
        try {
            String line = reader.readLine();

            if (line == null) {
                System.out.println("\n[Получен EOF. Завершаем пошаговый режим.]");
                System.exit(0);
            }
        } catch (IOException e) {
            System.err.println("Ошибка чтения ввода: " + e.getMessage());
            System.exit(0);
        }
    }

    private void printInitialState(){
        System.out.println("\n" + "=".repeat(80));
        System.out.println("НАЧАЛЬНОЕ СОСТОЯНИЕ СИСТЕМЫ (t = 0.000)");
        System.out.println("=".repeat(80));

        printCalendarTable();
    }

    private void printState(SimEvent event){
        System.out.println("\n" + "=".repeat(80));
        String eventMessage;
        if(event.getEventType() == EventType.ARRIVAL){
            eventMessage = String.format("Приход заявки %d от И%d", lastBidId, event.getComponentId());
        }
        else{
            eventMessage = String.format("Освобождение прибора П%d", event.getComponentId());
        }
        System.out.printf("ШАГ %d | t = %.3f | Событие: %s%n",
                ++stepCounter, modelClock.getCurrentTime(), eventMessage);
        System.out.println("=".repeat(80));

        printCalendarTable();

        printBufferTable();

        printSystemStateTable();

        System.out.println("=".repeat(80));
    }

    private void printCalendarTable() {
        System.out.println("\n[КАЛЕНДАРЬ СОБЫТИЙ]");
        System.out.println("┌──────────┬──────────┬────────────────────────┐");
        System.out.println("│ Событие  │ Время    │ Тип                    │");
        System.out.println("├──────────┼──────────┼────────────────────────┤");

        List<SimEvent> sortedEvents = new ArrayList<>(calendar);
        sortedEvents.sort(Comparator.comparingDouble(SimEvent::getTime));


        for (SimEvent e : sortedEvents) {
            String eventName;
            String eventTypeStr;

            if (e.getEventType() == EventType.ARRIVAL) {
                eventName = "И" + e.getComponentId();
                eventTypeStr = "Приход заявки";
            } else {
                eventName = "П" + e.getComponentId();
                eventTypeStr = "Освобождение прибора";
            }

            System.out.printf("│ %-8s │ %-8.3f │ %-22s │%n",
                    eventName, e.getTime(), eventTypeStr);
        }


        System.out.println("└──────────┴──────────┴────────────────────────┘");
    }

    private void printBufferTable() {
        System.out.println("\n[БУФЕРНАЯ ПАМЯТЬ] (" + buffer.getSize() + "/" + buffer.getCapacity() + ")");
        System.out.println("┌──────────┬───────────┬────────┬──────────┐");
        System.out.println("│ Позиция  │Время входа│ Номер  │ Источник │");
        System.out.println("├──────────┼───────────┼────────┼──────────┤");

        List<Bid> queue = buffer.getBidQueue();
        for (int i = 0; i < queue.size(); i++) {
            Bid bid = queue.get(i);
            System.out.printf("│ %-8d │ %-9.3f │%-8d│%-10s│%n",
                    i+1, bid.getBufferEnterTime(), bid.getId(), "И" + bid.getAgentId());
        }

        System.out.println("└──────────┴───────────┴────────┴──────────┘");
    }

    private void printSystemStateTable() {
        System.out.println("\n[СОСТОЯНИЕ СИСТЕМЫ]");
        System.out.println("┌──────────┬─────────────────────────────────────────┐");
        System.out.println("│ Прибор   │ Статус                                  │");
        System.out.println("├──────────┼─────────────────────────────────────────┤");

        for (Device device : devicePool) {
            String status;
            if (device.isFree()) {
                status = "СВОБОДЕН";
            } else {
                Bid current = device.getCurrentBid();
                status = String.format("ЗАНЯТ (заявка номер %s)",
                        current.getId());
            }
            System.out.printf("│ П%-8d│ %-39s │%n", device.getId(), status);
        }

        System.out.println("└──────────┴─────────────────────────────────────────┘");

        System.out.printf("%n[УКАЗАТЕЛЬ Д2П2] : П%d (следующий поиск начнется с этого прибора)%n",
                scheduler.getLastIndex() + 1);
    }
}
