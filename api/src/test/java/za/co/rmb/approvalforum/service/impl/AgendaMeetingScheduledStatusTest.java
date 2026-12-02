package za.co.rmb.approvalforum.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import za.co.rmb.approvalforum.data.ApprovalForumAgendaRepository;
import za.co.rmb.approvalforum.data.entity.*;
import za.co.rmb.approvalforum.model.agenda.*;
import za.co.rmb.approvalforum.service.*;

import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

/**
 * The Scheduled meeting status: a meeting is Scheduled while it has at least one approved item and
 * no item waiting for papers, review or approval, and Draft otherwise. Nobody sets it; the system
 * recalculates it whenever an item joins or leaves the meeting or its approval changes.
 */
class AgendaMeetingScheduledStatusTest {
    private static final String ANALYST = "analyst@rmb.co.za";
    private static final String REVIEWER = "reviewer@rmb.co.za";
    private static final String SECRETARY = "secretary@rmb.co.za";

    private final ApprovalForumAgendaRepository repository = mock(ApprovalForumAgendaRepository.class);
    private final AgendaMailService mail = mock(AgendaMailService.class);
    private final AgendaServiceImpl service = new AgendaServiceImpl(repository, mail,
            mock(ApprovalForumListManagementService.class), mock(AgendaCalendarService.class));

    private ApprovalForumAgcAgendaCommitteeEntity committee;
    private ApprovalForumAgmAgendaMeetingEntity meeting;
    private ApprovalForumAgmAgendaMeetingEntity otherMeeting;
    private final List<ApprovalForumAgiAgendaItemEntity> items = new ArrayList<>();
    private final List<ApprovalForumAgwAgendaWorkflowActionEntity> actions = new ArrayList<>();

    private static Timestamp nextWeekday(DayOfWeek day, int weeks) {
        return Timestamp.valueOf(LocalDate.now().with(TemporalAdjusters.next(day)).plusWeeks(weeks).atStartOfDay());
    }

    @BeforeEach
    void setUp() {
        committee = new ApprovalForumAgcAgendaCommitteeEntity();
        committee.setAgcId(1);
        committee.setActive(true);
        committee.setCommitteeName("CCC");
        committee.setMandateLevel("L3");
        committee.setQuorumSize(2);
        committee.setQuorumRoles("Chair;IndependentMember");
        committee.setMeetingSecretaryId(SECRETARY);
        committee.setRequiredDocTypes("Credit Paper");

        meeting = meeting(10, nextWeekday(DayOfWeek.TUESDAY, 1));
        otherMeeting = meeting(11, nextWeekday(DayOfWeek.TUESDAY, 2));

        lenient().when(repository.getCommittee(1)).thenReturn(committee);
        lenient().when(repository.getMeeting(10)).thenReturn(meeting);
        lenient().when(repository.getMeetingForUpdate(10)).thenReturn(meeting);
        lenient().when(repository.findMeeting(eq(1), any())).thenAnswer(inv -> {
            Timestamp date = inv.getArgument(1);
            if (date.equals(meeting.getMeetingDate())) return meeting;
            if (date.equals(otherMeeting.getMeetingDate())) return otherMeeting;
            return null;
        });
        lenient().when(repository.getItemsForMeeting(anyInt())).thenAnswer(inv -> {
            int agmId = inv.getArgument(0);
            return items.stream().filter(i -> i.getAgmAgendaMeetingByAgmId().getAgmId() == agmId)
                    .collect(Collectors.toList());
        });
        lenient().when(repository.getItem(anyInt())).thenAnswer(inv -> find(inv.getArgument(0)));
        lenient().when(repository.getItemForUpdate(anyInt())).thenAnswer(inv -> find(inv.getArgument(0)));
        lenient().when(repository.saveItem(any())).thenAnswer(inv -> {
            ApprovalForumAgiAgendaItemEntity i = inv.getArgument(0);
            if (i.getAgiId() == 0) {
                i.setAgiId(500 + items.size());
                items.add(i);
            }
            return i;
        });
        lenient().when(repository.saveMeeting(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(repository.saveWorkflowAction(any())).thenAnswer(inv -> {
            actions.add(inv.getArgument(0));
            return inv.getArgument(0);
        });
        lenient().when(repository.getWorkflowActionsForItem(anyInt())).thenReturn(new ArrayList<>());
        lenient().when(repository.getDocumentsForItem(anyInt())).thenAnswer(inv -> java.util.Collections.singletonList(acceptedPaper(find(inv.getArgument(0)))));
        lenient().when(repository.getParticipantsForItem(anyInt())).thenAnswer(inv -> quorum(find(inv.getArgument(0))));
    }

    private ApprovalForumAgmAgendaMeetingEntity meeting(int id, Timestamp date) {
        ApprovalForumAgmAgendaMeetingEntity m = new ApprovalForumAgmAgendaMeetingEntity();
        m.setAgmId(id);
        m.setStatus("Draft");
        m.setActive(true);
        m.setAgcAgendaCommitteeByAgcId(committee);
        m.setMeetingDate(date);
        m.setCutOffOn(Timestamp.valueOf(LocalDateTime.now().plusDays(3)));
        return m;
    }

    private ApprovalForumAgiAgendaItemEntity item(int id, String status, String start, ApprovalForumAgmAgendaMeetingEntity on) {
        ApprovalForumAgiAgendaItemEntity i = new ApprovalForumAgiAgendaItemEntity();
        i.setAgiId(id);
        i.setActive(true);
        i.setItemStatus(status);
        i.setAgmAgendaMeetingByAgmId(on);
        i.setCounterpartyName("Counterparty " + id);
        i.setCreatedBy(ANALYST);
        i.setPrimaryAnalyst("A Analyst");
        i.setPrimaryAnalystId(ANALYST);
        i.setReviewAnalyst("R Reviewer");
        i.setReviewAnalystId(REVIEWER);
        i.setEstimatedMinutes(30);
        i.setStartTime(start);
        i.setEndTime(start.substring(0, 3) + "30");
        items.add(i);
        return i;
    }

    private ApprovalForumAgiAgendaItemEntity find(int id) {
        return items.stream().filter(i -> i.getAgiId() == id).findFirst().orElse(null);
    }

    private ApprovalForumAgidAgendaItemDocumentEntity acceptedPaper(ApprovalForumAgiAgendaItemEntity on) {
        ApprovalForumAgidAgendaItemDocumentEntity d = new ApprovalForumAgidAgendaItemDocumentEntity();
        d.setAgiAgendaItemByAgiId(on);
        d.setDocType("Credit Paper");
        d.setValidationStatus("Accepted");
        d.setVersion(1);
        d.setActive(true);
        return d;
    }

    private List<ApprovalForumAgpAgendaParticipantEntity> quorum(ApprovalForumAgiAgendaItemEntity on) {
        List<ApprovalForumAgpAgendaParticipantEntity> list = new ArrayList<>();
        for (String[] p : new String[][]{{"Chair", "chair@rmb.co.za"}, {"IndependentMember", "independent@rmb.co.za"}}) {
            ApprovalForumAgpAgendaParticipantEntity participant = new ApprovalForumAgpAgendaParticipantEntity();
            participant.setAgiAgendaItemByAgiId(on);
            participant.setCommitteeRole(p[0]);
            participant.setPersonId(p[1]);
            participant.setPersonName(p[1]);
            participant.setQuorumEligible(true);
            participant.setActive(true);
            list.add(participant);
        }
        return list;
    }

    private List<ApprovalForumAgwAgendaWorkflowActionEntity> statusChanges() {
        return actions.stream().filter(a -> "MeetingStatus".equals(a.getAction())).collect(Collectors.toList());
    }

    @Test
    @DisplayName("Approving the last waiting item makes the meeting Scheduled, and the change is recorded")
    void approvingLastItemSchedulesTheMeeting() {
        item(100, "Approved", "09:00", meeting);
        item(101, "Reviewed", "10:00", meeting);

        AgendaItemDTO approved = service.approveItem(101, "fine", SECRETARY);

        assertEquals("Scheduled", meeting.getStatus());
        assertEquals("Scheduled", approved.getMeetingStatus());
        assertEquals(1, statusChanges().size());
        assertEquals("Draft", statusChanges().get(0).getFromStatus());
        assertEquals("Scheduled", statusChanges().get(0).getToStatus());
        assertEquals(Integer.valueOf(10), statusChanges().get(0).getAgmId());
    }

    @Test
    @DisplayName("A meeting stays Draft while any item is still waiting for review or approval")
    void meetingStaysDraftWhileAnItemWaits() {
        item(100, "Reviewed", "09:00", meeting);
        item(101, "Submitted", "10:00", meeting);

        service.approveItem(100, "fine", SECRETARY);

        assertEquals("Draft", meeting.getStatus());
        assertTrue(statusChanges().isEmpty());
    }

    @Test
    @DisplayName("Re-opening an approved item puts a Scheduled meeting back to Draft")
    void reopeningPutsMeetingBackToDraft() {
        meeting.setStatus("Scheduled");
        item(100, "Approved", "09:00", meeting);
        item(101, "Approved", "10:00", meeting);

        service.reopenItem(101, "Paper needs a correction", SECRETARY);

        assertEquals("Draft", meeting.getStatus());
        assertEquals("Scheduled", statusChanges().get(0).getFromStatus());
        assertEquals("Draft", statusChanges().get(0).getToStatus());
    }

    @Test
    @DisplayName("Booking a new item onto a Scheduled meeting puts it back to Draft")
    void bookingPutsMeetingBackToDraft() {
        meeting.setStatus("Scheduled");
        item(100, "Approved", "09:00", meeting);

        AgendaItemDTO dto = new AgendaItemDTO();
        dto.setCounterpartyName("New Co");
        dto.setPrimaryAnalyst("A Analyst");
        dto.setPrimaryAnalystId(ANALYST);
        dto.setReviewAnalyst("R Reviewer");
        dto.setReviewAnalystId(REVIEWER);
        dto.setStartTime("11:00");
        dto.setEstimatedMinutes(30);
        BookAgendaItemRequest request = new BookAgendaItemRequest();
        request.setAgcId(1);
        request.setMeetingDate(meeting.getMeetingDate());
        request.setItem(dto);

        AgendaItemDTO booked = service.bookItem(request, ANALYST);

        assertEquals("Captured", booked.getItemStatus());
        assertEquals("Draft", meeting.getStatus());
        assertEquals("Draft", booked.getMeetingStatus());
    }

    @Test
    @DisplayName("Rejecting or removing the last waiting item leaves the approved ones Scheduled")
    void rejectingAndRemovingTheLastWaitingItemSchedules() {
        item(100, "Approved", "09:00", meeting);
        item(101, "Reviewed", "10:00", meeting);
        service.rejectItem(101, "Not ready", SECRETARY);
        assertEquals("Scheduled", meeting.getStatus());

        meeting.setStatus("Draft");
        find(101).setItemStatus("Captured");
        service.removeItem(101, "SYSTEM", "Credit paper not uploaded by the cut-off");
        assertEquals("Scheduled", meeting.getStatus());
    }

    @Test
    @DisplayName("A meeting with no approved items is Draft, even when nothing is waiting")
    void noApprovedItemsMeansDraft() {
        meeting.setStatus("Scheduled");
        item(100, "Approved", "09:00", meeting);

        service.removeItem(100, SECRETARY, "Withdrawn by the business unit");

        assertEquals("Draft", meeting.getStatus());
    }

    @Test
    @DisplayName("Moving a waiting item updates both meetings")
    void movingUpdatesBothMeetings() {
        item(100, "Approved", "09:00", meeting);
        ApprovalForumAgiAgendaItemEntity moving = item(101, "Submitted", "10:00", meeting);
        otherMeeting.setStatus("Scheduled");
        item(200, "Approved", "09:00", otherMeeting);

        MoveAgendaItemRequest request = new MoveAgendaItemRequest();
        request.setMeetingDate(otherMeeting.getMeetingDate());
        request.setStartTime("11:00");
        request.setReason("Business unit asked");
        service.moveItem(moving.getAgiId(), request, ANALYST);

        assertEquals("Scheduled", meeting.getStatus(), "only an approved item is left on the first meeting");
        assertEquals("Draft", otherMeeting.getStatus(), "the second meeting now has a waiting item");
    }

    @Test
    @DisplayName("Reinstating a cancelled meeting whose items are all approved makes it Scheduled")
    void reinstatingSchedulesWhenEverythingIsApproved() {
        meeting.setStatus("Cancelled");
        item(100, "Approved", "09:00", meeting);

        AgendaMeetingDTO reinstated = service.reinstateMeeting(10, "Date confirmed again", SECRETARY);

        assertEquals("Scheduled", meeting.getStatus());
        assertEquals("Scheduled", reinstated.getStatus());
    }

    @Test
    @DisplayName("Held, closed and cancelled meetings keep their status")
    void finishedMeetingsAreLeftAlone() {
        meeting.setStatus("Cancelled");
        item(100, "Approved", "09:00", meeting);
        item(101, "Submitted", "10:00", meeting);

        service.removeItem(101, SECRETARY, "Withdrawn");

        assertEquals("Cancelled", meeting.getStatus());
        assertTrue(statusChanges().isEmpty());
    }

    @Test
    @DisplayName("A legacy Compiled meeting stays Compiled until every item is approved, then becomes Scheduled")
    void legacyCompiledMeeting() {
        meeting.setStatus("Compiled");
        item(100, "Reviewed", "09:00", meeting);
        item(101, "Submitted", "10:00", meeting);

        service.approveItem(100, "fine", SECRETARY);
        assertEquals("Compiled", meeting.getStatus());

        service.removeItem(101, SECRETARY, "Withdrawn");
        assertEquals("Scheduled", meeting.getStatus());
    }

    @Test
    @DisplayName("A Scheduled meeting still counts as open for schedule changes and reviewer reassignment")
    void scheduledMeetingIsOpen() {
        meeting.setStatus("Scheduled");
        item(100, "Submitted", "09:00", meeting);

        assertTrue(service.canChangeSchedule(100, ANALYST, AgendaAccess.none()));
        assertTrue(service.canReassignReviewer(100, SECRETARY, new AgendaAccess(true, false, false, false)));
    }

    private static <T> T eq(T value) {
        return org.mockito.ArgumentMatchers.eq(value);
    }
}
