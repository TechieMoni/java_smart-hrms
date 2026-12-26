package com.smarthrms.meeting;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MeetingParticipantRepository extends JpaRepository<MeetingParticipant, String> {
    java.util.List<MeetingParticipant> findByMeetingId(String meetingId); java.util.List<MeetingParticipant> findByUserId(String userId); java.util.Optional<MeetingParticipant> findByMeetingIdAndUserId(String meetingId, String userId); void deleteByMeetingId(String meetingId);
}
