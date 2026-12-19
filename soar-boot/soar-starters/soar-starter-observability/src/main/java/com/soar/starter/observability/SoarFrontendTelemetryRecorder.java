package com.soar.starter.observability;

import com.soar.kernel.common.telemetry.SoarFrontendTelemetryEvent;

public interface SoarFrontendTelemetryRecorder {

    void record(SoarFrontendTelemetryEvent event);
}
