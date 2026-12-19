package com.soar.kernel.common.telemetry;

import java.util.List;

public interface SoarFrontendTelemetryTrail {

    List<SoarFrontendTelemetryEvent> snapshot();
}
