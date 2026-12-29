package com.smarthrms.chat;

import com.smarthrms.auth.AuthService;
import com.smarthrms.announcement.Announcement;
import com.smarthrms.announcement.AnnouncementLike;
import com.smarthrms.announcement.AnnouncementLikeRepository;
import com.smarthrms.announcement.AnnouncementRepository;
import com.smarthrms.common.ApiException;
import com.smarthrms.common.Ids;
import com.smarthrms.display.DisplayIdAdvice;
import com.smarthrms.display.DisplayIdService;
import com.smarthrms.document.DocumentFile;
import com.smarthrms.document.DocumentFileRepository;
import com.smarthrms.document.DocumentStar;
import com.smarthrms.document.DocumentStarRepository;
import com.smarthrms.document.FileStore;
import com.smarthrms.helpdesk.HelpdeskTicket;
import com.smarthrms.helpdesk.HelpdeskTicketRepository;
import com.smarthrms.meeting.Meeting;
import com.smarthrms.meeting.MeetingParticipant;
import com.smarthrms.meeting.MeetingParticipantRepository;
import com.smarthrms.meeting.MeetingRepository;
import com.smarthrms.notification.AppNotification;
import com.smarthrms.notification.AppNotificationRepository;
import com.smarthrms.security.Access;
import com.smarthrms.user.AppUser;
import com.smarthrms.user.AppUserRepository;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;

@Service
public class WorkplaceService {
    private final DocumentFileRepository documents;
    private final DocumentStarRepository stars;
    private final FileStore files;
    private final ChatConversationRepository conversations;
    private final ChatMemberRepository members;
    private final ChatMessageRepository messages;
    private final ChatAttachmentRepository attachments;
    private final ChatReadStateRepository reads;
    private final MeetingRepository meetings;
    private final MeetingParticipantRepository participants;
    private final AnnouncementRepository announcements;
    private final AnnouncementLikeRepository likes;
    private final AppNotificationRepository notifications;
    private final HelpdeskTicketRepository tickets;
    private final AppUserRepository users;
    private final Access access;
    private final AuthService auth;
    private final SimpMessagingTemplate messaging;
    private final DisplayIdService displayIds;
    private final DisplayIdAdvice displayIdAdvice;

    public WorkplaceService(DocumentFileRepository documents, DocumentStarRepository stars, FileStore files,
                            ChatConversationRepository conversations, ChatMemberRepository members, ChatMessageRepository messages,
                            ChatAttachmentRepository attachments, ChatReadStateRepository reads, MeetingRepository meetings,
                            MeetingParticipantRepository participants, AnnouncementRepository announcements,
                            AnnouncementLikeRepository likes, AppNotificationRepository notifications,
                            HelpdeskTicketRepository tickets, AppUserRepository users, Access access, AuthService auth,
                            SimpMessagingTemplate messaging, DisplayIdService displayIds, DisplayIdAdvice displayIdAdvice) {
        this.documents = documents;
        this.stars = stars;
        this.files = files;
        this.conversations = conversations;
        this.members = members;
        this.messages = messages;
        this.attachments = attachments;
        this.reads = reads;
        this.meetings = meetings;
        this.participants = participants;
        this.announcements = announcements;
        this.likes = likes;
        this.notifications = notifications;
        this.tickets = tickets;
        this.users = users;
        this.access = access;
        this.auth = auth;
        this.messaging = messaging;
        this.displayIds = displayIds;
        this.displayIdAdvice = displayIdAdvice;
    }

    public List<Map<String, Object>> listDocuments(String folder, String q, String sort) {
        String uid = access.me().userId();
        Set<String> starred = new HashSet<>();
        stars.findByUserId(uid).forEach(s -> starred.add(s.getDocumentId()));
        return documents.findByCompanyIdOrderByAtDesc(access.companyId()).stream()
                .filter(d -> folder == null || folder.isBlank() || folder.equals(d.getFolder()) || ("Starred".equals(folder) && starred.contains(d.getId())))
                .filter(d -> !"Personal".equals(d.getFolder()) || uid.equals(d.getOwnerId()) || access.me().can("employees.all"))
                .filter(d -> q == null || q.isBlank() || d.getName().toLowerCase().contains(q.toLowerCase()))
                .sorted((a, b) -> "name".equals(sort) ? a.getName().compareToIgnoreCase(b.getName()) : b.getAt().compareTo(a.getAt()))
                .map(d -> docView(d, starred.contains(d.getId())))
                .toList();
    }

    @Transactional
    public Map<String, Object> upload(String folder, MultipartFile file) {
        FileStore.Stored stored = files.save(access.companyId(), folder == null ? "Personal" : folder, Ids.next(), file);
        DocumentFile d = new DocumentFile();
        d.setId(Ids.next());
        d.setCompanyId(access.companyId());
        d.setOwnerId(access.me().userId());
        d.setFolder(folder == null || folder.isBlank() ? "Personal" : folder);
        d.setName(stored.name());
        d.setContentType(stored.contentType());
        d.setSizeBytes(stored.size());
        d.setStoragePath(stored.path());
        d.setAt(Instant.now());
        documents.save(d);
        displayIds.assign("document", access.companyId(), d.getId());
        return docView(d, false);
    }

    public DocumentFile document(String id) {
        id = displayIds.resolve("document", access.companyId(), id);
        DocumentFile d = documents.findById(id).orElseThrow(() -> ApiException.notFound("Document not found."));
        if (!access.companyId().equals(d.getCompanyId())) throw ApiException.forbidden("Your role does not allow this.");
        if ("Personal".equals(d.getFolder()) && !access.me().userId().equals(d.getOwnerId()) && !access.me().can("employees.all")) {
            throw ApiException.forbidden("Your role does not allow this.");
        }
        return d;
    }

    public Resource fileResource(DocumentFile d) {
        return new FileSystemResource(files.resolve(d.getStoragePath()));
    }

    public MediaType mediaType(DocumentFile d) {
        try { return d.getContentType() == null ? MediaType.APPLICATION_OCTET_STREAM : MediaType.parseMediaType(d.getContentType()); }
        catch (Exception e) { return MediaType.APPLICATION_OCTET_STREAM; }
    }

    @Transactional
    public Map<String, Object> star(String id) {
        document(id);
        Optional<DocumentStar> existing = stars.findByDocumentIdAndUserId(id, access.me().userId());
        if (existing.isPresent()) stars.delete(existing.get());
        else {
            DocumentStar s = new DocumentStar();
            s.setId(Ids.next());
            s.setDocumentId(id);
            s.setUserId(access.me().userId());
            s.setCompanyId(access.companyId());
            stars.save(s);
        }
        return docView(document(id), stars.findByDocumentIdAndUserId(id, access.me().userId()).isPresent());
    }

    @Transactional
    public void deleteDocument(String id) {
        DocumentFile d = document(id);
        if (!access.me().userId().equals(d.getOwnerId()) && !access.me().can("employees.manage")) {
            throw ApiException.forbidden("Your role does not allow this.");
        }
        files.delete(d.getStoragePath());
        documents.delete(d);
    }

    public List<Map<String, Object>> conversations() {
        Set<String> mine = new HashSet<>();
        members.findByUserId(access.me().userId()).forEach(m -> mine.add(m.getConversationId()));
        return conversations.findByCompanyId(access.companyId()).stream()
                .filter(c -> mine.contains(c.getId()))
                .map(this::convView)
                .toList();
    }

    @Transactional
    public Map<String, Object> direct(String userId) {
        userId = access.sameCompany(userId).getId();
        for (ChatMember m : members.findByUserId(access.me().userId())) {
            ChatConversation c = conversations.findById(m.getConversationId()).orElse(null);
            if (c != null && "direct".equals(c.getKind()) && members.existsByConversationIdAndUserId(c.getId(), userId)) {
                return convView(c);
            }
        }
        ChatConversation c = new ChatConversation();
        c.setId(Ids.next());
        c.setCompanyId(access.companyId());
        c.setKind("direct");
        c.setCreatedBy(access.me().userId());
        c.setAt(Instant.now());
        conversations.save(c);
        displayIds.assign("conversation", access.companyId(), c.getId());
        addMember(c.getId(), access.me().userId());
        addMember(c.getId(), userId);
        return convView(c);
    }

    @Transactional
    public Map<String, Object> group(String name, List<String> memberIds) {
        if (name == null || name.isBlank()) throw ApiException.badRequest("Enter a group name.");
        ChatConversation c = new ChatConversation();
        c.setId(Ids.next());
        c.setCompanyId(access.companyId());
        c.setKind("group");
        c.setName(name.trim());
        c.setCreatedBy(access.me().userId());
        c.setAt(Instant.now());
        conversations.save(c);
        displayIds.assign("conversation", access.companyId(), c.getId());
        addMember(c.getId(), access.me().userId());
        if (memberIds != null) memberIds.forEach(id -> addMember(c.getId(), access.sameCompany(id).getId()));
        return convView(c);
    }

    public List<ChatMessage> messages(String conversationId) {
        conversationId = conversation(conversationId);
        requireMember(conversationId);
        return messages.findByConversationIdOrderByAtAsc(conversationId);
    }

    @Transactional
    public ChatMessage send(String conversationId, String text) {
        conversationId = conversation(conversationId);
        requireMember(conversationId);
        if (text == null || text.isBlank()) throw ApiException.badRequest("Enter a message.");
        ChatMessage m = new ChatMessage();
        m.setId(Ids.next());
        m.setConversationId(conversationId);
        m.setCompanyId(access.companyId());
        m.setSenderId(access.me().userId());
        m.setText(text.trim());
        m.setAt(Instant.now());
        messages.save(m);
        displayIds.assign("message", access.companyId(), m.getId());
        messaging.convertAndSend("/topic/chat/" + displayIds.pub(conversationId), displayIdAdvice.expose(m));
        return m;
    }

    @Transactional
    public ChatMessage attach(String conversationId, MultipartFile file) {
        conversationId = conversation(conversationId);
        requireMember(conversationId);
        FileStore.Stored stored = files.save(access.companyId(), "chat", Ids.next(), file);
        ChatAttachment a = new ChatAttachment();
        a.setId(Ids.next());
        a.setCompanyId(access.companyId());
        a.setConversationId(conversationId);
        a.setName(stored.name());
        a.setContentType(stored.contentType());
        a.setSizeBytes(stored.size());
        a.setStoragePath(stored.path());
        attachments.save(a);
        displayIds.assign("attachment", access.companyId(), a.getId());
        ChatMessage m = new ChatMessage();
        m.setId(Ids.next());
        m.setConversationId(conversationId);
        m.setCompanyId(access.companyId());
        m.setSenderId(access.me().userId());
        m.setText(stored.name());
        m.setAttachmentId(a.getId());
        m.setAt(Instant.now());
        messages.save(m);
        displayIds.assign("message", access.companyId(), m.getId());
        messaging.convertAndSend("/topic/chat/" + displayIds.pub(conversationId), displayIdAdvice.expose(m));
        return m;
    }

    @Transactional
    public void markRead(String conversationId) {
        conversationId = conversation(conversationId);
        requireMember(conversationId);
        ChatReadState s = reads.findByConversationIdAndUserId(conversationId, access.me().userId()).orElseGet(ChatReadState::new);
        if (s.getId() == null) {
            s.setId(Ids.next());
            s.setConversationId(conversationId);
            s.setUserId(access.me().userId());
            s.setCompanyId(access.companyId());
        }
        s.setLastReadAt(Instant.now());
        reads.save(s);
    }

    public long unreadChat() {
        long n = 0;
        for (ChatMember m : members.findByUserId(access.me().userId())) {
            Instant last = reads.findByConversationIdAndUserId(m.getConversationId(), access.me().userId())
                    .map(ChatReadState::getLastReadAt).orElse(Instant.EPOCH);
            n += messages.findByConversationIdAndAtAfter(m.getConversationId(), last).stream()
                    .filter(msg -> !msg.getSenderId().equals(access.me().userId())).count();
        }
        return n;
    }

    public List<Map<String, Object>> meetingList() {
        return meetings.findByCompanyIdOrderByStartsAtAsc(access.companyId()).stream()
                .filter(m -> participants.findByMeetingId(m.getId()).stream().anyMatch(p -> p.getUserId().equals(access.me().userId()))
                        || access.me().userId().equals(m.getCreatedBy()) || access.me().can("employees.all"))
                .map(this::meetingView).toList();
    }

    public List<Map<String, Object>> meetingsToday() {
        LocalDate today = LocalDate.now();
        return meetingList().stream().filter(m -> {
            Instant start = (Instant) m.get("startsAt");
            return start.atZone(ZoneOffset.systemDefault()).toLocalDate().equals(today);
        }).toList();
    }

    @Transactional
    public Map<String, Object> saveMeeting(String id, Map<String, Object> body) {
        Meeting m = id == null ? new Meeting() : meetings.findById(displayIds.resolve("meeting", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Meeting not found."));
        if (m.getId() == null) {
            m.setId(Ids.next());
            m.setCompanyId(access.companyId());
            m.setCreatedBy(access.me().userId());
            m.setStatus("Scheduled");
        } else if (!access.companyId().equals(m.getCompanyId())) throw ApiException.forbidden("Your role does not allow this.");
        m.setTitle(str(body.get("title")));
        m.setStartsAt(parseInstant(body, "startsAt", "date", "time"));
        if (body.get("endsAt") != null && !str(body.get("endsAt")).isBlank()) m.setEndsAt(parseInstant(body, "endsAt", "date", "endTime"));
        else if (body.get("endTime") != null) m.setEndsAt(parseInstant(body, "endsAt", "date", "endTime"));
        m.setLocation(str(body.get("location")));
        m.setAgenda(str(body.get("agenda")));
        meetings.save(m);
        displayIds.assign("meeting", access.companyId(), m.getId());
        participants.deleteByMeetingId(m.getId());
        addParticipant(m.getId(), access.me().userId());
        Object raw = body.get("participantIds");
        if (raw instanceof List<?> list) list.forEach(x -> addParticipant(m.getId(), String.valueOf(x)));
        return meetingView(m);
    }

    @Transactional
    public Map<String, Object> meetingStatus(String id, String status) {
        Meeting m = meetings.findById(displayIds.resolve("meeting", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Meeting not found."));
        if (!access.companyId().equals(m.getCompanyId())) throw ApiException.forbidden("Your role does not allow this.");
        m.setStatus(status);
        meetings.save(m);
        if ("Joined".equals(status) || "In progress".equals(status)) {
            participants.findByMeetingIdAndUserId(m.getId(), access.me().userId()).ifPresent(p -> { p.setJoined(true); participants.save(p); });
        }
        return meetingView(m);
    }

    public List<Map<String, Object>> announcementList(String kind) {
        return announcements.findByCompanyIdOrderByPinnedDescAtDesc(access.companyId()).stream()
                .filter(a -> kind == null || kind.isBlank() || "All".equals(kind) || kind.equals(a.getKind()))
                .map(this::annView).toList();
    }

    @Transactional
    public Map<String, Object> publish(Map<String, Object> body) {
        access.need("announcements.publish");
        Announcement a = new Announcement();
        a.setId(Ids.next());
        a.setCompanyId(access.companyId());
        String bodyText = str(body.getOrDefault("body", body.get("text")));
        String title = str(body.get("title"));
        if (title.isBlank() && !bodyText.isBlank()) title = bodyText.length() > 80 ? bodyText.substring(0, 80) : bodyText;
        a.setTitle(title);
        a.setBody(bodyText);
        a.setKind(str(body.getOrDefault("kind", "Announcement")));
        a.setPinned(Boolean.TRUE.equals(body.get("pinned")));
        a.setAuthorId(access.me().userId());
        a.setAt(Instant.now());
        if (a.getTitle().isBlank() || a.getBody().isBlank()) throw ApiException.badRequest("Enter a title and message.");
        announcements.save(a);
        displayIds.assign("announcement", access.companyId(), a.getId());
        users.findByCompanyId(access.companyId()).forEach(u -> {
            // notifications created by caller if needed
        });
        return annView(a);
    }

    @Transactional
    public Map<String, Object> like(String id) {
        final String resolved = displayIds.resolve("announcement", access.companyId(), id);
        Announcement a = announcements.findById(resolved).orElseThrow(() -> ApiException.notFound("Announcement not found."));
        likes.findByAnnouncementIdAndUserId(resolved, access.me().userId()).ifPresentOrElse(likes::delete, () -> {
            AnnouncementLike l = new AnnouncementLike();
            l.setId(Ids.next());
            l.setAnnouncementId(resolved);
            l.setUserId(access.me().userId());
            l.setCompanyId(access.companyId());
            likes.save(l);
        });
        return annView(a);
    }

    @Transactional
    public Map<String, Object> pin(String id) {
        access.need("announcements.publish");
        Announcement a = announcements.findById(displayIds.resolve("announcement", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Announcement not found."));
        a.setPinned(!a.isPinned());
        return annView(announcements.save(a));
    }

    public List<AppNotification> myNotes() {
        return notifications.findByUserIdOrderByAtDesc(access.me().userId());
    }

    public long unreadNotes() {
        return notifications.countByUserIdAndReadFlagFalse(access.me().userId());
    }

    @Transactional
    public void readNote(String id) {
        AppNotification n = notifications.findById(displayIds.resolve("notification", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Notification not found."));
        if (!n.getUserId().equals(access.me().userId())) throw ApiException.forbidden("Your role does not allow this.");
        n.setReadFlag(true);
        notifications.save(n);
    }

    @Transactional
    public void readAllNotes() {
        notifications.findByUserIdOrderByAtDesc(access.me().userId()).forEach(n -> { n.setReadFlag(true); notifications.save(n); });
    }

    @Transactional
    public void clearNotes() {
        notifications.deleteByUserId(access.me().userId());
    }

    public List<HelpdeskTicket> ticketList(String q, String status) {
        List<HelpdeskTicket> list = access.me().can("employees.all")
                ? tickets.findByCompanyIdOrderByAtDesc(access.companyId())
                : tickets.findByCompanyIdAndUserIdOrderByAtDesc(access.companyId(), access.me().userId());
        return list.stream()
                .filter(t -> q == null || q.isBlank() || (t.getTitle() + " " + t.getBody() + " " + displayIds.get(t.getId())).toLowerCase().contains(q.toLowerCase()))
                .filter(t -> status == null || status.isBlank() || "All".equals(status) || status.equals(t.getStatus()))
                .toList();
    }

    @Transactional
    public HelpdeskTicket addTicket(Map<String, Object> body) {
        HelpdeskTicket t = new HelpdeskTicket();
        t.setId(Ids.next());
        t.setCompanyId(access.companyId());
        t.setUserId(access.me().userId());
        t.setTitle(str(body.get("title")));
        t.setBody(str(body.get("body")));
        t.setCategory(str(body.getOrDefault("category", "General")));
        t.setStatus("Open");
        t.setAt(Instant.now());
        if (t.getTitle().isBlank() || t.getBody().isBlank()) throw ApiException.badRequest("Enter a title and details.");
        HelpdeskTicket saved = tickets.save(t);
        displayIds.assign("ticket", access.companyId(), saved.getId());
        return saved;
    }

    @Transactional
    public HelpdeskTicket resolveTicket(String id) {
        HelpdeskTicket t = tickets.findById(displayIds.resolve("ticket", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Ticket not found."));
        if (!access.companyId().equals(t.getCompanyId())) throw ApiException.forbidden("Your role does not allow this.");
        if (!t.getUserId().equals(access.me().userId()) && !access.me().can("employees.all")) throw ApiException.forbidden("Your role does not allow this.");
        t.setStatus("Resolved");
        return tickets.save(t);
    }

    public List<Map<String, Object>> directory() {
        return users.findByCompanyId(access.companyId()).stream()
                .filter(AppUser::isActive)
                .map(u -> auth.userView(u, u.getCompanyId()))
                .toList();
    }

    private void addMember(String conversationId, String userId) {
        if (members.existsByConversationIdAndUserId(conversationId, userId)) return;
        ChatMember m = new ChatMember();
        m.setId(Ids.next());
        m.setConversationId(conversationId);
        m.setUserId(userId);
        m.setCompanyId(access.companyId());
        members.save(m);
    }

    private String conversation(String conversationId) {
        return displayIds.resolve("conversation", access.companyId(), conversationId);
    }

    private void requireMember(String conversationId) {
        if (!members.existsByConversationIdAndUserId(conversationId, access.me().userId())) {
            throw ApiException.forbidden("You are not in this conversation.");
        }
    }

    private void addParticipant(String meetingId, String userId) {
        if (participants.findByMeetingIdAndUserId(meetingId, userId).isPresent()) return;
        MeetingParticipant p = new MeetingParticipant();
        p.setId(Ids.next());
        p.setMeetingId(meetingId);
        p.setUserId(userId);
        p.setCompanyId(access.companyId());
        participants.save(p);
    }

    private Map<String, Object> convView(ChatConversation c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("kind", c.getKind());
        m.put("name", c.getName());
        m.put("memberIds", members.findByConversationId(c.getId()).stream().map(ChatMember::getUserId).toList());
        List<ChatMessage> msgs = messages.findByConversationIdOrderByAtAsc(c.getId());
        m.put("lastMessage", msgs.isEmpty() ? null : msgs.get(msgs.size() - 1));
        return m;
    }

    private Map<String, Object> meetingView(Meeting m) {
        Map<String, Object> v = new LinkedHashMap<>();
        v.put("id", m.getId());
        v.put("title", m.getTitle());
        v.put("startsAt", m.getStartsAt());
        v.put("endsAt", m.getEndsAt());
        v.put("location", m.getLocation());
        v.put("agenda", m.getAgenda());
        v.put("status", m.getStatus());
        v.put("createdBy", m.getCreatedBy());
        v.put("participantIds", participants.findByMeetingId(m.getId()).stream().map(MeetingParticipant::getUserId).toList());
        return v;
    }

    private Map<String, Object> annView(Announcement a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", a.getId());
        m.put("title", a.getTitle());
        m.put("body", a.getBody());
        m.put("kind", a.getKind());
        m.put("pinned", a.isPinned());
        m.put("authorId", a.getAuthorId());
        m.put("at", a.getAt());
        m.put("likes", likes.countByAnnouncementId(a.getId()));
        m.put("liked", likes.findByAnnouncementIdAndUserId(a.getId(), access.me().userId()).isPresent());
        return m;
    }

    private Map<String, Object> docView(DocumentFile d, boolean starred) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", d.getId());
        m.put("folder", d.getFolder());
        m.put("name", d.getName());
        m.put("contentType", d.getContentType());
        m.put("sizeBytes", d.getSizeBytes());
        m.put("ownerId", d.getOwnerId());
        m.put("at", d.getAt());
        m.put("starred", starred);
        return m;
    }

    private Instant parseInstant(Map<String, Object> body, String instantKey, String dateKey, String timeKey) {
        String raw = str(body.get(instantKey));
        if (!raw.isBlank()) {
            if (raw.length() == 16) raw = raw + ":00Z";
            else if (raw.length() == 19 && !raw.endsWith("Z")) raw = raw + "Z";
            return Instant.parse(raw);
        }
        String date = str(body.get(dateKey));
        String time = str(body.get(timeKey));
        if (date.isBlank() || time.isBlank()) throw ApiException.badRequest("Enter a meeting date and time.");
        if (time.length() == 5) time = time + ":00";
        return Instant.parse(date + "T" + time + "Z");
    }

    private String str(Object v) { return v == null ? "" : String.valueOf(v); }
}
