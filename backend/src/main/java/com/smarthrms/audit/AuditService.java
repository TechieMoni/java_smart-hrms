package com.smarthrms.audit;

import com.smarthrms.common.Ids;
import com.smarthrms.display.DisplayIdService;
import com.smarthrms.security.AuthContext;
import com.smarthrms.security.CurrentUser;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class AuditService {
    private final AuditLogRepository logs;
    private final DisplayIdService displayIds;

    public AuditService(AuditLogRepository logs, DisplayIdService displayIds) {
        this.logs = logs;
        this.displayIds = displayIds;
    }

    public void log(String action, String detail) {
        CurrentUser user;
        try {
            user = AuthContext.require();
        } catch (Exception e) {
            return;
        }
        AuditLog row = new AuditLog();
        row.setId(Ids.next());
        row.setCompanyId(user.companyId());
        row.setUserId(user.userId());
        row.setName(user.name());
        row.setAction(action);
        row.setDetail(detail == null ? "" : detail);
        row.setAt(Instant.now());
        logs.save(row);
        displayIds.assign("audit", user.companyId(), row.getId());
    }

    public List<AuditLog> list(String companyId) {
        return logs.findByCompanyIdOrderByAtDesc(companyId);
    }
}
