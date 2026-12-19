package com.soar.starter.observability;

import com.soar.kernel.common.audit.SoarAuditRecord;
import com.soar.kernel.common.audit.SoarAuditTrail;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

@Slf4j
public class InMemorySoarHttpAuditRecorder implements SoarHttpAuditRecorder, SoarAuditTrail {

    private final int capacity;
    private final Deque<SoarAuditRecord> records = new ArrayDeque<>();

    public InMemorySoarHttpAuditRecorder(int capacity) {
        this.capacity = Math.max(1, capacity);
    }

    @Override
    public synchronized void record(SoarAuditRecord event) {
        if (records.size() >= capacity) {
            records.removeFirst();
        }
        records.addLast(event);
        log.info(
                "http audit traceId={} method={} path={} status={} durationMs={} clientIp={}",
                event.traceId(),
                event.method(),
                event.path(),
                event.status(),
                event.durationMs(),
                event.clientIp()
        );
    }

    @Override
    public synchronized List<SoarAuditRecord> snapshot() {
        return List.copyOf(new ArrayList<>(records));
    }
}
