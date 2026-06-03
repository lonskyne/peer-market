package app;

import servent.message.PingMessage;
import servent.message.SuspectMessage;
import servent.message.util.MessageUtil;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class HeartbeatWorker implements Runnable {
    private final Map<Integer, Long> suspectedAt = new ConcurrentHashMap<>();
    private final Set<Integer> confirmed = ConcurrentHashMap.newKeySet();
    private final Set<Integer> stronglyFailed = ConcurrentHashMap.newKeySet();

    public void recordConfirm(int port) {
        confirmed.add(port);
    }

    @Override
    public void run() {
        // Wait until fully joined the ring
        while (!AppConfig.INITIALIZED) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                return;
            }
        }

        for (int port : getNeighborPorts()) {
            AppConfig.chordState.getLastSeen().putIfAbsent(port, System.currentTimeMillis());
        }

        while (true) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                return;
            }

            long now = System.currentTimeMillis();
            Set<Integer> neighbors = getNeighborPorts();

            // Ping every neighbor
            for (int port : neighbors) {
                if (stronglyFailed.contains(port))
                    continue;

                AppConfig.chordState.getLastSeen().putIfAbsent(port, now); // new neighbor
                MessageUtil.sendMessage(new PingMessage(AppConfig.myServentInfo.getListenerPort(), port));
            }

            for (int port : neighbors) {
                Long lastSeen = AppConfig.chordState.getLastSeen().get(port);
                if (lastSeen == null)
                    continue;

                long silent = now - lastSeen;

                if (suspectedAt.containsKey(port)) {
                    long suspectedDuration = now - suspectedAt.get(port);
                    if (confirmed.contains(port) && suspectedDuration >= AppConfig.STRONG_FAILURE_THRESHOLD) {
                        AppConfig.timestampedStandardPrint("[SYS-STRONG-FAIL] node:" + port);
                        stronglyFailed.add(port);
                        suspectedAt.remove(port);
                        confirmed.remove(port);
                        AppConfig.chordState.getLastSeen().remove(port);
                        // Remove from ring and rebuild routing
                        AppConfig.chordState.handleNodeFailure(port);
                    }
                } else if (silent >= AppConfig.WEAK_FAILURE_THRESHOLD) {
                    AppConfig.timestampedStandardPrint("[SYS-WEAK-FAIL] node:" + port);
                    suspectedAt.put(port, now);

                    ServentInfo witness = pickWitness(port, neighbors);
                    if (witness != null) {
                        MessageUtil.sendMessage(new SuspectMessage(AppConfig.myServentInfo.getListenerPort(), witness.getListenerPort(), String.valueOf(port)));
                    } else {
                        // only 2 nodes, other has failed
                        confirmed.add(port);
                    }
                }
            }
        }
    }

    private Set<Integer> getNeighborPorts() {
        Set<Integer> ports = new HashSet<>();
        for (ServentInfo si : AppConfig.chordState.getSuccessorTable()) {
            if (si != null && !stronglyFailed.contains(si.getListenerPort()))
                ports.add(si.getListenerPort());
        }
        ServentInfo pred = AppConfig.chordState.getPredecessor();
        if (pred != null && !stronglyFailed.contains(pred.getListenerPort()))
            ports.add(pred.getListenerPort());
        return ports;
    }

    private ServentInfo pickWitness(int suspectedPort, Set<Integer> neighborPorts) {
        for (ServentInfo si : AppConfig.chordState.getSuccessorTable()) {
            if (si != null && si.getListenerPort() != suspectedPort) return si;
        }
        ServentInfo pred = AppConfig.chordState.getPredecessor();
        if (pred != null && pred.getListenerPort() != suspectedPort) return pred;
        return null;
    }

    public boolean isSuspected(int port) {
        return suspectedAt.containsKey(port);
    }
}
