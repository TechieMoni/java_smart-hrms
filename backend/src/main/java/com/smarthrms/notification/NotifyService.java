package com.smarthrms.notification;

import com.smarthrms.common.Ids;
import com.smarthrms.display.DisplayIdService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class NotifyService {
    private final AppNotificationRepository notes;
    private final DisplayIdService displayIds;

    public NotifyService(AppNotificationRepository notes, DisplayIdService displayIds) {
        this.notes = notes;
        this.displayIds = displayIds;
    }

    public void push(String companyId, String userId, String title, String body) {
        AppNotification n = new AppNotification();
        n.setId(Ids.next());
        n.setCompanyId(companyId);
        n.setUserId(userId);
        n.setTitle(title);
        n.setBody(body);
        n.setKind("info");
        n.setReadFlag(false);
        n.setAt(Instant.now());
        notes.save(n);
        displayIds.assign("notification", companyId, n.getId());
    }

    public List<AppNotification> mine(String userId) {
        return notes.findByUserIdOrderByAtDesc(userId);
    }
}
