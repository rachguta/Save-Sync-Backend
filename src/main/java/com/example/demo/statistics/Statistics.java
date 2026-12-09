package com.example.demo.statistics;

import com.example.demo.Bid;
import com.example.demo.devices.Device;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Statistics {
    private final Map<Integer, SourceStats> sources = new HashMap<>();

    private SourceStats get(int agentId) {
        return sources.computeIfAbsent(agentId, k -> new SourceStats());
    }

    public void recordGenerated(Bid bid) {
        get(bid.getAgentId()).generated++;
    }

    public void recordRejected(Bid bid) {
        get(bid.getAgentId()).rejected++;
    }

    public void recordServed(Bid bid) {
        SourceStats s = get(bid.getAgentId());
        s.served++;

        double wait = bid.getBufferEnterTime() >= 0
                ? bid.getServiceStartTime() - bid.getBufferEnterTime()
                : 0.0;
        double service = bid.getServiceEndTime() - bid.getServiceStartTime();
        double residence = bid.getServiceEndTime() - bid.getArrivalTime();

        s.sumWait += wait;
        s.sumService += service;
        s.sumResidence += residence;
    }

    public int getTotalGenerated() {
        return sources.values().stream().mapToInt(s -> s.generated).sum();
    }

    public int getTotalServed(){
        return sources.values().stream().mapToInt(s -> s.served).sum();
    }

    public int getTotalRejected() {
        return sources.values().stream().mapToInt(s -> s.rejected).sum();
    }

    public void printResults(double totalTime, List<Device> devices) {
        System.out.println("\n" + "=".repeat(130));
        System.out.printf("ИТОГОВАЯ СТАТИСТИКА | Общее время моделирования: %.3f%n", totalTime);
        System.out.println("=".repeat(130));

        System.out.println("\n[ХАРАКТЕРИСТИКИ ИСТОЧНИКОВ] (времена - средние по обслуженным заявкам)");
        System.out.println("┌──────────┬───────────────┬───────────┬─────────┬────────────────────┬────────────────┬────────────────────┬──────────────────┐");
        System.out.println("│ Источник │ Сгенерировано │ Обслужено │ Отказов │ Вероятность отказа │ Время ожидания │ Время обслуживания │ Время пребывания │");
        System.out.println("├──────────┼───────────────┼───────────┼─────────┼────────────────────┼────────────────┼────────────────────┼──────────────────┤");

        for (Map.Entry<Integer, SourceStats> e : sources.entrySet()) {
            SourceStats s = e.getValue();
            double pReject = s.generated == 0 ? 0 : (double) s.rejected / s.generated;
            double tWait = s.served == 0 ? 0 : s.sumWait / s.served;
            double tService = s.served == 0 ? 0 : s.sumService / s.served;
            double tResidence = s.served == 0 ? 0 : s.sumResidence / s.served;

            System.out.printf("│ %-8s │ %-13d │ %-9d │ %-7d │ %-18.4f │ %-14.3f │ %-18.3f │ %-16.3f │%n",
                    "И" + e.getKey(), s.generated, s.served, s.rejected,
                    pReject, tWait, tService, tResidence);
        }
        System.out.println("└──────────┴───────────────┴───────────┴─────────┴────────────────────┴────────────────┴────────────────────┴──────────────────┘");
        int gen = getTotalGenerated();
        int rej = getTotalRejected();

        System.out.println("Суммарно сгенерировано: " + getTotalGenerated());
        System.out.println("Суммарно обслужено: " + getTotalServed());
        System.out.println("Суммарно отклонено: " + getTotalRejected());

        System.out.println("\n[ХАРАКТЕРИСТИКИ ПРИБОРОВ]");
        System.out.println("┌──────────┬──────────────────┬─────────────────┬───────────────────────────┐");
        System.out.println("│ Прибор   │ Обслужено заявок │ Время занятости │ Коэффициент использования │");
        System.out.println("├──────────┼──────────────────┼─────────────────┼───────────────────────────┤");

        double sumUtil = 0.0;
        for (Device d : devices) {
            double util = totalTime == 0 ? 0 : d.getTotalBusyTime() / totalTime;
            sumUtil += util;
            System.out.printf("│ %-8s │ %-16d │ %-15.3f │ %-25.4f │%n",
                    "П" + d.getId(), d.getServedCount(), d.getTotalBusyTime(), util);
        }
        System.out.println("└──────────┴──────────────────┴─────────────────┴───────────────────────────┘");

        System.out.printf("%nСредний коэффициент использования: %.4f%n",
                devices.isEmpty() ? 0 : sumUtil / devices.size());
        System.out.printf("Общая вероятность отказа: %.4f (%d из %d)%n",
                gen == 0 ? 0 : (double) rej / gen, rej, gen);
        System.out.println("=".repeat(130));
    }

}
