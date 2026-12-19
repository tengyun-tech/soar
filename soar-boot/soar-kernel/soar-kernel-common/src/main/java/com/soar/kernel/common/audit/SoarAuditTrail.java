package com.soar.kernel.common.audit;

import java.util.List;

public interface SoarAuditTrail {

    List<SoarAuditRecord> snapshot();
}
