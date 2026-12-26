package com.smarthrms.chat;

import com.smarthrms.common.ApiResponse;
import com.smarthrms.document.DocumentFile;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class WorkplaceController {
    private final WorkplaceService workplace;

    public WorkplaceController(WorkplaceService workplace) {
        this.workplace = workplace;
    }

    @GetMapping("/documents")
    public ApiResponse<?> documents(@RequestParam(required = false) String folder, @RequestParam(required = false) String q, @RequestParam(required = false) String sort) {
        return ApiResponse.ok(workplace.listDocuments(folder, q, sort));
    }

    @PostMapping("/documents")
    public ApiResponse<?> upload(@RequestParam("file") MultipartFile file, @RequestParam(required = false) String folder) {
        return ApiResponse.ok(workplace.upload(folder, file));
    }

    @GetMapping("/documents/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable String id) {
        DocumentFile d = workplace.document(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + d.getName() + "\"")
                .contentType(workplace.mediaType(d))
                .body(workplace.fileResource(d));
    }

    @GetMapping("/documents/{id}/preview")
    public ResponseEntity<Resource> preview(@PathVariable String id) {
        DocumentFile d = workplace.document(id);
        return ResponseEntity.ok().contentType(workplace.mediaType(d)).body(workplace.fileResource(d));
    }

    @PostMapping("/documents/{id}/star")
    public ApiResponse<?> star(@PathVariable String id) { return ApiResponse.ok(workplace.star(id)); }

    @DeleteMapping("/documents/{id}")
    public ApiResponse<Void> deleteDoc(@PathVariable String id) { workplace.deleteDocument(id); return ApiResponse.ok("Deleted", null); }

    @GetMapping("/chat/conversations")
    public ApiResponse<?> conversations() { return ApiResponse.ok(workplace.conversations()); }

    @PostMapping("/chat/conversations/direct")
    public ApiResponse<?> direct(@RequestBody Map<String, Object> body) { return ApiResponse.ok(workplace.direct(String.valueOf(body.get("userId")))); }

    @PostMapping("/chat/conversations/group")
    public ApiResponse<?> group(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<String> ids = (List<String>) body.get("memberIds");
        return ApiResponse.ok(workplace.group(String.valueOf(body.get("name")), ids));
    }

    @GetMapping("/chat/conversations/{id}/messages")
    public ApiResponse<?> messages(@PathVariable String id) { return ApiResponse.ok(workplace.messages(id)); }

    @PostMapping("/chat/conversations/{id}/messages")
    public ApiResponse<?> send(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(workplace.send(id, String.valueOf(body.get("text"))));
    }

    @PostMapping("/chat/conversations/{id}/attachments")
    public ApiResponse<?> attach(@PathVariable String id, @RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(workplace.attach(id, file));
    }

    @PostMapping("/chat/conversations/{id}/read")
    public ApiResponse<Void> read(@PathVariable String id) { workplace.markRead(id); return ApiResponse.ok("Read", null); }

    @GetMapping("/chat/unread-count")
    public ApiResponse<?> unreadChat() { return ApiResponse.ok(Map.of("count", workplace.unreadChat())); }

    @GetMapping("/chat/directory")
    public ApiResponse<?> directory() { return ApiResponse.ok(workplace.directory()); }

    @GetMapping("/meetings")
    public ApiResponse<?> meetings() { return ApiResponse.ok(workplace.meetingList()); }

    @GetMapping("/meetings/today")
    public ApiResponse<?> meetingsToday() { return ApiResponse.ok(workplace.meetingsToday()); }

    @PostMapping("/meetings")
    public ApiResponse<?> addMeeting(@RequestBody Map<String, Object> body) { return ApiResponse.ok(workplace.saveMeeting(null, body)); }

    @PutMapping("/meetings/{id}")
    public ApiResponse<?> saveMeeting(@PathVariable String id, @RequestBody Map<String, Object> body) { return ApiResponse.ok(workplace.saveMeeting(id, body)); }

    @PostMapping("/meetings/{id}/cancel")
    public ApiResponse<?> cancelMeeting(@PathVariable String id) { return ApiResponse.ok(workplace.meetingStatus(id, "Cancelled")); }

    @PostMapping("/meetings/{id}/join")
    public ApiResponse<?> joinMeeting(@PathVariable String id) { return ApiResponse.ok(workplace.meetingStatus(id, "In progress")); }

    @PostMapping("/meetings/{id}/complete")
    public ApiResponse<?> completeMeeting(@PathVariable String id) { return ApiResponse.ok(workplace.meetingStatus(id, "Completed")); }

    @GetMapping("/announcements")
    public ApiResponse<?> announcements(@RequestParam(required = false) String kind) { return ApiResponse.ok(workplace.announcementList(kind)); }

    @PostMapping("/announcements")
    public ApiResponse<?> publish(@RequestBody Map<String, Object> body) { return ApiResponse.ok(workplace.publish(body)); }

    @PostMapping("/announcements/{id}/like")
    public ApiResponse<?> like(@PathVariable String id) { return ApiResponse.ok(workplace.like(id)); }

    @PostMapping("/announcements/{id}/pin")
    public ApiResponse<?> pin(@PathVariable String id) { return ApiResponse.ok(workplace.pin(id)); }

    @GetMapping("/notifications")
    public ApiResponse<?> notes() { return ApiResponse.ok(workplace.myNotes()); }

    @GetMapping("/notifications/unread-count")
    public ApiResponse<?> unreadNotes() { return ApiResponse.ok(Map.of("count", workplace.unreadNotes())); }

    @PostMapping("/notifications/{id}/read")
    public ApiResponse<Void> readNote(@PathVariable String id) { workplace.readNote(id); return ApiResponse.ok("Read", null); }

    @PostMapping("/notifications/read-all")
    public ApiResponse<Void> readAll() { workplace.readAllNotes(); return ApiResponse.ok("Read", null); }

    @DeleteMapping("/notifications")
    public ApiResponse<Void> clearNotes() { workplace.clearNotes(); return ApiResponse.ok("Cleared", null); }

    @GetMapping("/helpdesk/tickets")
    public ApiResponse<?> tickets(@RequestParam(required = false) String q, @RequestParam(required = false) String status) {
        return ApiResponse.ok(workplace.ticketList(q, status));
    }

    @PostMapping("/helpdesk/tickets")
    public ApiResponse<?> addTicket(@RequestBody Map<String, Object> body) { return ApiResponse.ok(workplace.addTicket(body)); }

    @PostMapping("/helpdesk/tickets/{id}/resolve")
    public ApiResponse<?> resolve(@PathVariable String id) { return ApiResponse.ok(workplace.resolveTicket(id)); }
}
