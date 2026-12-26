package com.smarthrms.notification;

import com.smarthrms.common.Ids;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class NotifyService {
    private final AppNotificationRepository notes;

    public NotifyService(AppNotificationRepository notes) {
        this.notes = notes;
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
    }

    public List<AppNotification> mine(String userId) {
        return notes.findByUserIdOrderByAtDesc(userId);
    }
}
