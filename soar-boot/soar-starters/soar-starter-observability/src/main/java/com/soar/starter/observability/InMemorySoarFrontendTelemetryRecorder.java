package com.soar.starter.observability;

import com.soar.kernel.common.telemetry.SoarFrontendTelemetryEvent;
import com.soar.kernel.common.telemetry.SoarFrontendTelemetryTrail;

import java.util.ArrayList;
import java.util.List;

public class InMemorySoarFrontendTelemetryRecorder
        implements SoarFrontendTelemetryRecorder, SoarFrontendTelemetryTrail {

    private final int maxSize;

    private final List<SoarFrontendTelemetryEvent> events = new ArrayList<>();

    public InMemorySoarFrontendTelemetryRecorder(int maxSize) {
        this.maxSize = Math.max(1, maxSize);
    }

    @Override
    public synchronized void record(SoarFrontendTelemetryEvent event) {
        events.add(event);
        if (events.size() > maxSize) {
            events.remove(0);
        }
    }

    @Override
    public synchronized List<SoarFrontendTelemetryEvent> snapshot() {
        return List.copyOf(events);
    }
}
