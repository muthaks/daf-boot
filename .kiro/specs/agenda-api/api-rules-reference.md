# Agenda API business rules reference

This is a generated backend contract reference for the Agenda Builder API in daf-boot. Literal declarations below are part of the specification; requirements.md and design.md explain them. It is not evidence of a live service, environment or database.

Refresh from the repository root with `python api/tools/document-agenda-api.py`; use `--check` to detect drift. No API, directory or database is accessed.


The service contract and its implementation, in source order, grouped by the section comments in the code. These declarations are the exact rules behind requirements.md; design.md gives the state machines they implement. Response mapping (DTO conversion) is included because it decides what each endpoint returns.

## Service contract

Source: `api/src/main/java/za/co/rmb/approvalforum/service/AgendaService.java`. SHA-256: `dd65b56fd056e0f7db1434788e27714a04bfd4675adf7b7743c4844666f1c51b`.

```java
public interface AgendaService {

    List<AgendaCommitteeDTO> getCommittees();

    AgendaCommitteeDTO getCommittee(int agcId);

    AgendaCommitteeDTO updateCommittee(AgendaCommitteeDTO committee, String user);

    ListManagementList getCommitteeMembers(int agcId);

    List<Timestamp> getAvailableMeetingDates(int agcId);

    List<AgendaMeetingDTO> getMeetingsForCommittee(int agcId);

    AgendaMeetingDTO getMeeting(int agmId);

    /**
     * The meeting as {@code userId} may see it: items they may open (see {@link #canViewItem}) in full,
     * every other item reduced to its slot (id, times, duration, status, agenda number).
     */
    AgendaMeetingDTO getMeetingFor(int agmId, String userId, AgendaAccess access);

    AgendaItemDTO bookItem(BookAgendaItemRequest request, String user);

    /**
     * Books the item. Without full quorum, a reason on the item asks for a quorum exception; it is
     * approved straight away when the booker is this committee's secretary or chair.
     */
    AgendaItemDTO bookItem(BookAgendaItemRequest request, String user, AgendaAccess access);

    /** The item's analyst, before submission, while quorum is not met and no request is pending or approved. */
    boolean canRequestQuorumException(int agiId, String user);

    /** Asks this committee's secretary and chair for a quorum exception; they are emailed. */
    AgendaItemDTO requestQuorumException(int agiId, String reason, String user);

    /** This committee's secretary or chair, while a request is pending and the item is not yet approved. */
    boolean canDecideQuorumException(int agiId, String user, AgendaAccess access);

    /** Approves (the analyst can then submit without full quorum) or declines (a note is required); the analysts are emailed. */
    AgendaItemDTO decideQuorumException(int agiId, boolean approved, String note, String user, AgendaAccess access);

    AgendaItemDTO updateItem(AgendaItemDTO item, String user);

    List<AgendaItemDTO> getAllItems();

    List<AgendaItemDTO> getItemsForUser(String userId);

    /** Items this user booked (CreatedBy): what an analyst's agenda list is limited to. */
    List<AgendaItemDTO> getItemsCreatedBy(String userId);

    /**
     * The agenda items {@code userId} is allowed to open, given the DAF roles they hold (BR-024).
     * Ownership always wins; the oversight roles are scoped - see {@link AgendaAccess}.
     */
    List<AgendaItemDTO> getVisibleItems(String userId, AgendaAccess access);

    /** Whether {@code userId} may open this one item, evaluated with the same rules as the list. */
    boolean canViewItem(int agiId, String userId, AgendaAccess access);

    /** Whether {@code userId} may change this item: the booking analyst or the primary analyst. */
    boolean canEditItem(int agiId, String userId);

    /**
     * Whether {@code userId} may capture meeting outcomes on this item - the owner, or the
     * secretary / chair of the committee the item sits on.
     */
    boolean canCaptureOutcome(int agiId, String userId, AgendaAccess access);

    /** Whether {@code userId} is the secretary or chair serving the committee this meeting belongs to. */
    boolean decidesForMeeting(int agmId, String userId, AgendaAccess access);

    /** Whether {@code userId} is the secretary or chair serving this committee. */
    boolean decidesForCommittee(int agcId, String userId, AgendaAccess access);

    /** Whether {@code userId} may open the item this document belongs to. */
    boolean canViewDocument(int agidId, String userId, AgendaAccess access);

    /** Whether {@code userId} may close or waive this condition: the secretary or chair of its item's committee. */
    boolean canCloseCondition(int agcaId, String userId, AgendaAccess access);

    /**
     * Whether {@code userId} may change the participant roster: the owner while the meeting has
     * not been held (the planned roster their submission is checked against), and the committee's
     * secretary or chair at any time.
     */
    boolean canEditParticipants(int agiId, String userId, AgendaAccess access);

    AgendaItemDTO getLastRoster(int agcId);

    AgendaItemDTO getItem(int agiId);

    AgendaItemDTO attachDocument(int agiId, String docStashId, String fileName, String user);

    AgendaItemDTO uploadDocument(int agiId, String docType, String fileName, String fileExtension, byte[] fileData, String user);

    AgendaItemDocumentDTO getDocument(int agidId);

    byte[] getDocumentData(int agidId);

    AgendaItemDTO removeItem(int agiId, String user, String reason);

    AgendaMeetingDTO sendInvitation(int agmId, String user);

    AgendaMeetingDTO sendInvitationUpdate(int agmId, String user);

    AgendaMeetingDTO markMeetingHeld(int agmId, String user);

    AgendaPostMeetingDTO unlockPostMeeting(int agiId, String user);

    int processCutOffs();

    int processReminders();

    List<AgendaNotificationDTO> getNotificationsForItem(int agiId);

    AgendaPostMeetingDTO getPostMeeting(int agiId);

    AgendaPostMeetingDTO savePostMeeting(AgendaPostMeetingDTO postMeeting, String user);

    // ---- BRS alignment: committee & calendar administration ----

    List<AgendaCommitteeDTO> getAllCommittees();

    AgendaCommitteeDTO createCommittee(AgendaCommitteeDTO committee, String user);

    AgendaCommitteeDTO deactivateCommittee(int agcId, String user);

    AgendaMeetingDTO createMeeting(AgendaMeetingDTO meeting, String user);

    AgendaMeetingDTO updateMeeting(AgendaMeetingDTO meeting, String user);

    AgendaMeetingDTO cancelMeeting(int agmId, String reason, String user);

    /** Restore a cancelled meeting for editing; a new invitation is sent explicitly. */
    AgendaMeetingDTO reinstateMeeting(int agmId, String reason, String user);

    List<AgendaMeetingDTO> getMeetingsBetween(Timestamp from, Timestamp to);

    // ---- review & approval workflow ----

    AgendaItemDTO submitItem(int agiId, String quorumOverrideReason, String user);

    /** As {@link #submitItem(int, String, String)}; a quorum override reason is accepted only from the
     *  item committee's own secretary or chair (their roles in {@code access}). */
    AgendaItemDTO submitItem(int agiId, String quorumOverrideReason, String user, AgendaAccess access);

    AgendaItemDTO returnItem(int agiId, String reason, String user);

    AgendaItemDTO completeReview(int agiId, String comments, String user);

    boolean canReassignReviewer(int agiId, String user, AgendaAccess access);

    AgendaItemDTO reassignReviewer(int agiId, ReassignAgendaReviewerRequest request, String user, AgendaAccess access);

    AgendaItemDTO approveItem(int agiId, String comments, String user);

    AgendaItemDTO rejectItem(int agiId, String reason, String user);

    AgendaItemDTO reopenItem(int agiId, String reason, String user);

    List<AgendaWorkflowActionDTO> getWorkflowActions(int agiId);

    // ---- documents ----

    AgendaItemDocumentDTO validateDocument(int agidId, String status, String comment, String user);

    // ---- participants & quorum ----

    List<AgendaParticipantDTO> getParticipants(int agiId);

    List<AgendaParticipantDTO> saveParticipants(int agiId, List<AgendaParticipantDTO> participants, String user);

    /**
     * Whether this user may move the item to another meeting date and change its quorum roster: the
     * owning analyst or the review analyst assigned to it (holding the reviewer role), until the item
     * is approved, while its meeting is open (not locked, held, closed or cancelled).
     */
    boolean canChangeSchedule(int agiId, String userId, AgendaAccess access);

    /** Moves the item to another meeting date of its committee (or another start time); its status is kept. */
    AgendaItemDTO moveItem(int agiId, MoveAgendaItemRequest request, String user);

    /** Replaces the item's quorum roster and attendees, including after submission; its status is kept. */
    AgendaItemDTO updateRoster(int agiId, AgendaItemDTO roster, String user);

    // ---- Booking drafts: the booking wizard saved part-way, owned by the analyst who saved it ----

    List<AgendaBookingDraftDTO> getBookingDrafts(String user);

    AgendaBookingDraftDTO getBookingDraft(int agbdId, String user);

    /** Creates the draft (agbdId 0) or updates the caller's own draft. */
    AgendaBookingDraftDTO saveBookingDraft(AgendaBookingDraftDTO draft, String user);

    void deleteBookingDraft(int agbdId, String user);

    AgendaQuorumResultDTO evaluateQuorum(int agiId);

    // ---- meeting execution, records, close ----

    AgendaMeetingDTO markMeetingHeld(int agmId, String actualStartTime, String actualEndTime, Boolean quorumAchieved, String user);

    AgendaMeetingDTO closeMeeting(int agmId, String user);

    AgendaMeetingDTO reopenMeeting(int agmId, String reason, String user);

    List<AgendaMeetingRecordDTO> getMeetingRecords(int agmId);

    AgendaMeetingRecordDTO addMeetingRecord(AgendaMeetingRecordDTO record, String user);

    // ---- conditions & actions ----

    List<AgendaConditionDTO> getConditions(int agiId);

    List<AgendaConditionDTO> saveConditions(int agiId, List<AgendaConditionDTO> conditions, String user);

    AgendaConditionDTO closeCondition(int agcaId, String status, String closureComments, String user);

    // ---- reporting ----

    AgendaReportSummaryDTO getReportSummary(Timestamp from, Timestamp to);

    /** The same aggregates; the late-item details list only the items {@code userId} may open. */
    AgendaReportSummaryDTO getReportSummary(Timestamp from, Timestamp to, String userId, AgendaAccess access);

}
```

## Implementation

Source: `api/src/main/java/za/co/rmb/approvalforum/service/impl/AgendaServiceImpl.java`. SHA-256: `8e8cb074e134ed162a9f1e9f95e73932e902d21341b016887085eac7c140fd4a`.
```java
    private static final Logger logger = LoggerFactory.getLogger(AgendaServiceImpl.class);
```
```java
    // Item lifecycle (BRS section 6.3): Captured -> Confirmed (mandatory papers in) -> Submitted
    // -> Returned (corrections) / Reviewed (independent review complete) -> Approved / Rejected. Removed = dropped.
    static final String STATUS_CAPTURED = "Captured";
```
```java
    static final String STATUS_CONFIRMED = "Confirmed";
```
```java
    static final String STATUS_SUBMITTED = "Submitted";
```
```java
    static final String STATUS_REVIEWED = "Reviewed";
```
```java
    static final String STATUS_RETURNED = "Returned";
```
```java
    static final String STATUS_APPROVED = "Approved";
```
```java
    static final String STATUS_REJECTED = "Rejected";
```
```java
    static final String STATUS_REMOVED = "Removed";
```
```java
    static final String DOC_TYPE_CREDIT_PAPER = "Credit Paper";
```
```java
    static final String DOC_PENDING = "Pending";
```
```java
    static final String DOC_ACCEPTED = "Accepted";
```
```java
    static final String DOC_REJECTED = "Rejected";
```
```java
    static final String DOC_SUPERSEDED = "Superseded";
```
```java
    // Meeting lifecycle (BRS section 6.2): Draft -> Scheduled -> Held -> Closed, or Cancelled before Held.
    // Scheduled is not set by anyone: the meeting is Scheduled while it has at least one approved item
    // and no item waiting (Captured, Confirmed, Submitted, Returned or Reviewed), and Draft otherwise
    // (refreshMeetingStatus). Each item is frozen when it is approved, so there is no agenda lock;
    // Compiled and Locked remain only as statuses of meetings from before that rule and behave like
    // Draft. A Closed record is only re-opened through an audited chairperson/secretary correction (RULE-015).
    static final String MEETING_DRAFT = "Draft";
```
```java
    static final String MEETING_SCHEDULED = "Scheduled";
```
```java
    static final String MEETING_COMPILED = "Compiled";
```
```java
    static final String MEETING_LOCKED = "Locked";
```
```java
    static final String MEETING_HELD = "Held";
```
```java
    static final String MEETING_CLOSED = "Closed";
```
```java
    static final String MEETING_CANCELLED = "Cancelled";
```
```java
    // Workflow action names recorded in AGW (BRS section 6.6).
    static final String ACTION_SUBMIT = "Submit";
```
```java
    static final String ACTION_RETURN = "Return";
```
```java
    static final String ACTION_APPROVE = "Approve";
```
```java
    static final String ACTION_REJECT = "Reject";
```
```java
    static final String ACTION_REOPEN = "Reopen";
```
```java
    static final String ACTION_REMOVE = "Remove";
```
```java
    static final String ACTION_HELD = "Held";
```
```java
    static final String ACTION_CANCEL = "Cancel";
```
```java
    static final String ACTION_CLOSE = "Close";
```
```java
    static final String ACTION_DOCUMENT_ADDED = "DocumentAdded";
```
```java
    static final String ACTION_RESCHEDULE = "Reschedule";
```
```java
    static final String ACTION_MEETING_STATUS = "MeetingStatus";
```
```java
    static final String ACTION_ROSTER_CHANGED = "RosterChanged";
```
```java
    static final String ACTION_EXCEPTION_REQUESTED = "QuorumExceptionRequested";
```
```java
    static final String ACTION_EXCEPTION_APPROVED = "QuorumExceptionApproved";
```
```java
    static final String ACTION_EXCEPTION_DECLINED = "QuorumExceptionDeclined";
```
```java
    static final String ACTION_INVITATION_SENT = "InvitationSent";
```
```java
    static final String ACTION_INVITATION_UPDATED = "InvitationUpdated";
```
```java
    static final String ACTION_INVITATION_CANCELLED = "InvitationCancelled";
```
```java
    static final String INVITATION_FAILURE = "The calendar invitation could not be sent. Nothing has been marked as sent. Try again, or contact support if the problem continues.";
```
```java
    static final String EXCEPTION_REQUESTED = "Requested";
```
```java
    static final String EXCEPTION_APPROVED = "Approved";
```
```java
    static final String EXCEPTION_DECLINED = "Declined";
```
```java
    /** Before approval an item's meeting date and quorum roster may still change (see canChangeSchedule). */
    private static final List<String> SCHEDULE_OPEN_STATUSES = Arrays.asList(
            STATUS_CAPTURED, STATUS_CONFIRMED, STATUS_SUBMITTED, STATUS_RETURNED, STATUS_REVIEWED);
```
```java
    static final String CONDITION_OPEN = "Open";
```
```java
    static final String CONDITION_CLOSED = "Closed";
```
```java
    static final String CONDITION_WAIVED = "Waived";
```
```java
    private static final int BOOKING_WEEKS_AHEAD = 3;
```
```java
    private static final LocalTime CUT_OFF_TIME = LocalTime.of(17, 0);
```
```java
    private static final DayOfWeek CUT_OFF_DAY = DayOfWeek.THURSDAY;
```
```java
    private static final int DEFAULT_MEETING_MINUTES = 240;
```
```java
 // the calendar invitation's four-hour default
    private static final LocalTime AGENDA_START_TIME = LocalTime.of(8, 0);
```
```java
 // default meeting start; secretary can adjust
    private static final int REMINDER_WINDOW_DAYS = 2;
```
```java
    // Roster columns on AGI that stand in for participants on items captured before AGP existed,
    // keyed by the committee-role name used in AGC.QuorumRoles.
    private static final String[][] LEGACY_ROSTER_ROLES = {
            {"Chair", "chair"}, {"IndependentMember", "independentMember"},
            {"PortfolioCce1", "portfolioCce1"}, {"PortfolioCce2", "portfolioCce2"},
            {"BusinessRep1", "businessRep1"}, {"SeniorBusinessRep", "seniorBusinessRep"},
            {"LecRep", "lecRep"}, {"EqMemberFrmExec", "eqMemberFrmExec"}, {"Scribe", "scribe"}}
```
```java
;
```
```java
    private final ApprovalForumAgendaRepository agendaRepository;
```
```java
    private final AgendaMailService agendaMailService;
```
```java
    private final ApprovalForumListManagementService listManagementService;
```
```java
    private final AgendaCalendarService calendarService;
```
```java
    @Inject
    AgendaServiceImpl(ApprovalForumAgendaRepository agendaRepository, AgendaMailService agendaMailService,
                      ApprovalForumListManagementService listManagementService, AgendaCalendarService calendarService) {
        this.agendaRepository = agendaRepository;
        this.agendaMailService = agendaMailService;
        this.listManagementService = listManagementService;
        this.calendarService = calendarService;
    }
```
```java
    @Override
    public List<AgendaCommitteeDTO> getCommittees() {
        return agendaRepository.getCommittees().stream().map(this::toCommitteeDTO).collect(Collectors.toList());
    }
```
```java
    @Override
    public AgendaCommitteeDTO getCommittee(int agcId) {
        ApprovalForumAgcAgendaCommitteeEntity entity = agendaRepository.getCommittee(agcId);
        return entity == null ? null : toCommitteeDTO(entity);
    }
```
```java
    @Override
    public AgendaCommitteeDTO updateCommittee(AgendaCommitteeDTO committee, String user) {
        ApprovalForumAgcAgendaCommitteeEntity entity = agendaRepository.getCommittee(committee.getAgcId());
        if (entity == null) {
            throw new IllegalArgumentException("Unknown committee: " + committee.getAgcId());
        }
        entity.setQuorumSize(committee.getQuorumSize());
        entity.setMeetingDay(committee.getMeetingDay());
        entity.setChair(committee.getChair());
        entity.setChairId(committee.getChairId());
        entity.setAltChair(committee.getAltChair());
        entity.setAltChairId(committee.getAltChairId());
        entity.setMeetingSecretary(committee.getMeetingSecretary());
        entity.setMeetingSecretaryId(committee.getMeetingSecretaryId());
        entity.setMinuteTaker(committee.getMinuteTaker());
        entity.setMinuteTakerId(committee.getMinuteTakerId());
        entity.setAdministrator(committee.getAdministrator());
        entity.setAdministratorId(committee.getAdministratorId());
        entity.setApproverComposition(committee.getApproverComposition());
        entity.setPageGuidance(committee.getPageGuidance());
        entity.setListName(committee.getListName());
        applyCommitteeConfig(entity, committee);
        return toCommitteeDTO(agendaRepository.saveCommittee(entity));
    }
```

### BRS alignment: committee & calendar administration (BR-001, BR-002, RULE-004, RULE-007)

```java
    @Override
    public List<AgendaCommitteeDTO> getAllCommittees() {
        return agendaRepository.getAllCommittees().stream().map(this::toCommitteeDTO).collect(Collectors.toList());
    }
```
```java
    @Override
    public AgendaCommitteeDTO createCommittee(AgendaCommitteeDTO committee, String user) {
        requireText(committee.getCommitteeName(), "Committee name is required");
        requireText(committee.getMandateLevel(), "Mandate level is required");
        requireText(committee.getMeetingDay(), "Meeting day is required");
        parseDay(committee.getMeetingDay());
        if (committee.getQuorumSize() <= 0) {
            throw new IllegalStateException("Quorum size must be greater than zero");
        }
        ApprovalForumAgcAgendaCommitteeEntity entity = new ApprovalForumAgcAgendaCommitteeEntity();
        entity.setCreatedBy(user);
        entity.setCreatedOn(now());
        entity.setActive(true);
        entity.setCommitteeName(committee.getCommitteeName().trim());
        entity.setMandateLevel(committee.getMandateLevel().trim());
        entity.setLevelDescription(committee.getLevelDescription());
        entity.setQuorumSize(committee.getQuorumSize());
        entity.setMeetingDay(committee.getMeetingDay());
        entity.setChair(committee.getChair());
        entity.setChairId(committee.getChairId());
        entity.setAltChair(committee.getAltChair());
        entity.setAltChairId(committee.getAltChairId());
        entity.setMeetingSecretary(committee.getMeetingSecretary());
        entity.setMeetingSecretaryId(committee.getMeetingSecretaryId());
        entity.setMinuteTaker(committee.getMinuteTaker());
        entity.setMinuteTakerId(committee.getMinuteTakerId());
        entity.setAdministrator(committee.getAdministrator());
        entity.setAdministratorId(committee.getAdministratorId());
        entity.setApproverComposition(committee.getApproverComposition());
        entity.setPageGuidance(committee.getPageGuidance());
        entity.setListName(committee.getListName());
        applyCommitteeConfig(entity, committee);
        if (entity.getCutOffDayOfWeek() == null) {
            entity.setCutOffDayOfWeek("Thursday");
        }
        if (entity.getCutOffTime() == null) {
            entity.setCutOffTime("17:00");
        }
        if (entity.getRequiredDocTypes() == null) {
            entity.setRequiredDocTypes(DOC_TYPE_CREDIT_PAPER);
        }
        return toCommitteeDTO(agendaRepository.saveCommittee(entity));
    }
```
```java
    @Override
    public AgendaCommitteeDTO deactivateCommittee(int agcId, String user) {
        ApprovalForumAgcAgendaCommitteeEntity entity = agendaRepository.getCommittee(agcId);
        if (entity == null) {
            throw new IllegalArgumentException("Unknown committee: " + agcId);
        }
        entity.setActive(false);
        if (entity.getEffectiveTo() == null) {
            entity.setEffectiveTo(now());
        }
        return toCommitteeDTO(agendaRepository.saveCommittee(entity));
    }
```
```java
    private void applyCommitteeConfig(ApprovalForumAgcAgendaCommitteeEntity entity, AgendaCommitteeDTO committee) {
        entity.setEffectiveFrom(committee.getEffectiveFrom());
        entity.setEffectiveTo(committee.getEffectiveTo());
        entity.setDefaultHeldVia(committee.getDefaultHeldVia());
        entity.setDefaultDurationMinutes(committee.getDefaultDurationMinutes());
        if (committee.getCutOffDayOfWeek() != null && !committee.getCutOffDayOfWeek().trim().isEmpty()) {
            parseDay(committee.getCutOffDayOfWeek());
            entity.setCutOffDayOfWeek(committee.getCutOffDayOfWeek().trim());
        }
        if (committee.getCutOffTime() != null && !committee.getCutOffTime().trim().isEmpty()) {
            if (toSlotMinutes(committee.getCutOffTime()) == null) {
                throw new IllegalStateException("Cut-off time must be HH:mm, got " + committee.getCutOffTime());
            }
            entity.setCutOffTime(committee.getCutOffTime().trim());
        }
        if (committee.getRequiredDocTypes() != null) {
            entity.setRequiredDocTypes(committee.getRequiredDocTypes());
        }
        if (committee.getQuorumRoles() != null) {
            entity.setQuorumRoles(committee.getQuorumRoles());
        }
    }
```
```java
    /** Meetings are never booked, created or moved into the past; today is allowed. */
    private void assertNotInPast(LocalDate date) {
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalStateException("A meeting cannot be in the past (" + date + ") - choose today or a later date");
        }
    }
```
```java
    /** A committee may only host meetings inside its effective window (RULE-007). */
    private boolean isEffectiveOn(ApprovalForumAgcAgendaCommitteeEntity committee, LocalDate date) {
        if (!committee.isActive()) {
            return false;
        }
        if (committee.getEffectiveFrom() != null && date.isBefore(committee.getEffectiveFrom().toLocalDateTime().toLocalDate())) {
            return false;
        }
        return committee.getEffectiveTo() == null || !date.isAfter(committee.getEffectiveTo().toLocalDateTime().toLocalDate());
    }
```
```java
    @Override
    public AgendaMeetingDTO createMeeting(AgendaMeetingDTO dto, String user) {
        ApprovalForumAgcAgendaCommitteeEntity committee = agendaRepository.getCommittee(dto.getAgcId());
        if (committee == null) {
            throw new IllegalArgumentException("Unknown committee: " + dto.getAgcId());
        }
        if (dto.getMeetingDate() == null) {
            throw new IllegalStateException("Meeting date is required");
        }
        Timestamp date = Timestamp.valueOf(dto.getMeetingDate().toLocalDateTime().toLocalDate().atStartOfDay());
        assertNotInPast(date.toLocalDateTime().toLocalDate());
        if (!isEffectiveOn(committee, date.toLocalDateTime().toLocalDate())) {
            throw new IllegalStateException("Committee " + committee.getCommitteeName() + " " + committee.getMandateLevel()
                    + " is not effective on " + date.toLocalDateTime().toLocalDate());
        }
        if (agendaRepository.findMeeting(committee.getAgcId(), date) != null) {
            throw new IllegalStateException("A meeting already exists for this committee on " + date.toLocalDateTime().toLocalDate());
        }
        assertVenueForMode(dto.getHeldVia() == null ? committee.getDefaultHeldVia() : dto.getHeldVia(), dto.getVenue());
        ApprovalForumAgmAgendaMeetingEntity meeting = new ApprovalForumAgmAgendaMeetingEntity();
        meeting.setAgcAgendaCommitteeByAgcId(committee);
        meeting.setMeetingDate(date);
        meeting.setHeldVia(dto.getHeldVia() == null ? committee.getDefaultHeldVia() : dto.getHeldVia());
        meeting.setStatus(MEETING_DRAFT);
        meeting.setCutOffOn(dto.getCutOffOn() != null ? dto.getCutOffOn() : cutOffFor(committee, date));
        meeting.setStartTime(dto.getStartTime() == null ? formatTime(AGENDA_START_TIME) : dto.getStartTime());
        meeting.setEndTime(defaultEndTime(meeting.getStartTime(), committee.getDefaultDurationMinutes()));
        meeting.setVenue(dto.getVenue());
        meeting.setTeamsJoinUrl(dto.getTeamsJoinUrl());
        meeting.setCreatedBy(user);
        meeting.setCreatedOn(now());
        meeting.setActive(true);
        return toMeetingDTO(agendaRepository.saveMeeting(meeting), false);
    }
```
```java
    @Override
    public AgendaMeetingDTO updateMeeting(AgendaMeetingDTO dto, String user) {
        ApprovalForumAgmAgendaMeetingEntity meeting = agendaRepository.getMeeting(dto.getAgmId());
        if (meeting == null) {
            throw new IllegalArgumentException("Unknown meeting: " + dto.getAgmId());
        }
        assertMeetingNotHeld(meeting);
        assertMeetingNotCancelled(meeting);
        boolean dateChanged = false;
        if (dto.getMeetingDate() != null) {
            Timestamp date = Timestamp.valueOf(dto.getMeetingDate().toLocalDateTime().toLocalDate().atStartOfDay());
            if (!date.equals(meeting.getMeetingDate())) {
                // RULE-004: the secretariat may move a meeting (public holidays and approved exceptions).
                assertNotInPast(date.toLocalDateTime().toLocalDate());
                ApprovalForumAgmAgendaMeetingEntity clash = agendaRepository.findMeeting(
                        meeting.getAgcAgendaCommitteeByAgcId().getAgcId(), date);
                if (clash != null && clash.getAgmId() != meeting.getAgmId()) {
                    throw new IllegalStateException("A meeting already exists for this committee on " + date.toLocalDateTime().toLocalDate());
                }
                meeting.setMeetingDate(date);
                meeting.setCutOffOn(cutOffFor(meeting.getAgcAgendaCommitteeByAgcId(), date));
                dateChanged = true;
            }
        }
        if (dto.getCutOffOn() != null) {
            meeting.setCutOffOn(dto.getCutOffOn());
        }
        if (dto.getHeldVia() != null) {
            meeting.setHeldVia(dto.getHeldVia());
        }
        if (dto.getStartTime() != null) {
            meeting.setStartTime(dto.getStartTime());
        }
        // The end time is not entered: it is the start time plus the committee's meeting duration.
        meeting.setEndTime(defaultEndTime(meeting.getStartTime(),
                meeting.getAgcAgendaCommitteeByAgcId() == null ? null
                        : meeting.getAgcAgendaCommitteeByAgcId().getDefaultDurationMinutes()));
        if (dto.getVenue() != null) {
            meeting.setVenue(dto.getVenue());
        }
        if (dto.getTeamsJoinUrl() != null) {
            meeting.setTeamsJoinUrl(dto.getTeamsJoinUrl());
        }
        assertVenueForMode(meeting.getHeldVia(), meeting.getVenue());
        meeting = agendaRepository.saveMeeting(meeting);
        // A moved or edited meeting updates every sent invitation itself, as a calendar would.
        return sendPendingUpdate(meeting, user);
    }
```
```java
    /**
     * Sends the invitation changes an edit left pending. Graph refusing leaves them pending, which the
     * Manage tab shows with Send update as the fallback; the edit itself is already saved.
     */
    private AgendaMeetingDTO sendPendingUpdate(ApprovalForumAgmAgendaMeetingEntity meeting, String user) {
        List<ApprovalForumAgiAgendaItemEntity> items = agendaRepository.getItemsForMeeting(meeting.getAgmId());
        if (!invitationNeedsUpdate(meeting, items)) return toMeetingDTO(meeting, true);
        try {
            return deliverInvitation(meeting.getAgmId(), user, true);
        } catch (RuntimeException ex) {
            logger.error("Automatic invitation update failed for meeting {}: {}", meeting.getAgmId(), ex.getMessage());
            return toMeetingDTO(meeting, true);
        }
    }
```
```java
    @Override
    public AgendaMeetingDTO cancelMeeting(int agmId, String reason, String user) {
        ApprovalForumAgmAgendaMeetingEntity meeting = agendaRepository.getMeetingForUpdate(agmId);
        if (meeting == null) {
            throw new IllegalArgumentException("Unknown meeting: " + agmId);
        }
        assertMeetingNotHeld(meeting);
        assertMeetingNotCancelled(meeting);
        requireText(reason, "A cancellation reason is required");
        // Every invitation goes: each approved item's own event and the standing roles' event. A
        // failure leaves the meeting active so nobody holds a live invitation to a cancelled meeting.
        try {
            for (ApprovalForumAgiAgendaItemEntity item : agendaRepository.getItemsForMeeting(agmId)) {
                if (!isBlank(item.getGraphEventId())) {
                    calendarService.cancelEvent(item.getGraphEventId(), reason);
                }
            }
            if (!isBlank(meeting.getGraphEventId())) {
                calendarService.cancelEvent(meeting.getGraphEventId(), reason);
            }
        } catch (Exception ex) {
            logger.error("Calendar cancellation failed for meeting {}", agmId, ex);
            throw new IllegalStateException("The calendar invitations could not all be cancelled. The meeting is still active. Try again, or contact support if the problem continues.");
        }
        String from = meeting.getStatus();
        meeting.setStatus(MEETING_CANCELLED);
        meeting.setCancelledBy(user);
        meeting.setCancelledOn(now());
        meeting.setCancelReason(reason.trim());
        meeting = agendaRepository.saveMeeting(meeting);
        recordAction(null, agmId, ACTION_CANCEL, from, MEETING_CANCELLED, reason, false, null, user);
        AgendaMeetingDTO saved = toMeetingDTO(meeting, true);
        try {
            agendaMailService.sendMeetingCancelledMail(saved, collectAttendeeEmails(agmId), reason);
        } catch (Exception ex) {
            logger.error("Meeting cancelled mail failed for meeting {}: {}", agmId, ex.getMessage(), ex);
        }
        return saved;
    }
```
```java
    @Override
    public AgendaMeetingDTO reinstateMeeting(int agmId, String reason, String user) {
        ApprovalForumAgmAgendaMeetingEntity meeting = agendaRepository.getMeetingForUpdate(agmId);
        if (meeting == null) throw new IllegalArgumentException("Unknown meeting: " + agmId);
        if (!MEETING_CANCELLED.equals(meeting.getStatus())) {
            throw new IllegalStateException("Only a cancelled meeting can be reinstated.");
        }
        requireText(reason, "Give the reason for reinstating this meeting.");
        if (reason.trim().length() > 1000) throw new IllegalStateException("The reinstatement reason must be 1000 characters or fewer.");
        // Retain cancellation metadata and audit history. Its timestamp gives the next invitation
        // a new stable transaction identity, so Graph cannot reuse the cancelled calendar event.
        if (meeting.getCancelledOn() == null) meeting.setCancelledOn(now());
        meeting.setStatus(MEETING_DRAFT);
        meeting.setLockedOn(null);
        meeting.setLockedBy(null);
        meeting.setGraphEventId(null);
        meeting.setTeamsJoinUrl(null);
        meeting.setInvitationSnapshot(null);
        meeting.setInvitationSentOn(null);
        meeting.setInvitationSentBy(null);
        meeting.setInvitationReopened(false);
        meeting = agendaRepository.saveMeeting(meeting);
        for (ApprovalForumAgiAgendaItemEntity item : agendaRepository.getItemsForMeeting(agmId)) {
            if (isBlank(item.getGraphEventId()) && isBlank(item.getInvitationSnapshot())) continue;
            clearItemInvitation(item);
            agendaRepository.saveItem(item);
        }
        recordAction(null, agmId, "Reinstate", MEETING_CANCELLED, MEETING_DRAFT, reason.trim(), false, null, user);
        // Back as Draft; Scheduled straight away if every item on it is already approved.
        refreshMeetingStatus(meeting, user);
        // Reinstatement changes no items or document decisions, and sends nothing to attendees.
        return toMeetingDTO(meeting, true);
    }
```
```java
    @Override
    public List<AgendaMeetingDTO> getMeetingsBetween(Timestamp from, Timestamp to) {
        return agendaRepository.getMeetingsBetween(from, to).stream()
                .map(m -> toMeetingDTO(m, false)).collect(Collectors.toList());
    }
```
```java
    /** Venue is required for physical or hybrid meetings (BRS section 6.2). */
    private void assertVenueForMode(String heldVia, String venue) {
        if (heldVia == null) {
            return;
        }
        String mode = heldVia.trim().toLowerCase(Locale.ENGLISH);
        if ((mode.contains("physical") || mode.contains("hybrid") || mode.contains("person"))
                && (venue == null || venue.trim().isEmpty())) {
            throw new IllegalStateException("A venue is required for a " + heldVia.trim() + " meeting");
        }
    }
```
```java
    /** Start time plus the committee's meeting duration; four hours when the committee has none. */
    private String defaultEndTime(String startTime, Integer durationMinutes) {
        Integer start = toSlotMinutes(startTime);
        if (start == null) {
            return null;
        }
        int minutes = durationMinutes == null || durationMinutes <= 0 ? DEFAULT_MEETING_MINUTES : durationMinutes;
        int end = Math.min(start + minutes, 23 * 60 + 59);
        return formatTime(LocalTime.of(end / 60, end % 60));
    }
```
```java
    private void requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(message);
        }
    }
```
```java
    /**
     * Members of the List Management list linked to this committee (per mandate level).
     * Returns null when the committee has no list assigned, so callers can fall back to
     * the committee's free-text members.
     */
    @Override
    public ListManagementList getCommitteeMembers(int agcId) {
        ApprovalForumAgcAgendaCommitteeEntity committee = agendaRepository.getCommittee(agcId);
        if (committee == null) {
            throw new IllegalArgumentException("Unknown committee: " + agcId);
        }
        String listName = committee.getListName();
        if (listName == null || listName.trim().isEmpty()) {
            return null;
        }
        return listManagementService.getListManagementListByName(listName.trim());
    }
```
```java
    @Override
    public List<Timestamp> getAvailableMeetingDates(int agcId) {
        ApprovalForumAgcAgendaCommitteeEntity committee = agendaRepository.getCommittee(agcId);
        List<Timestamp> result = new ArrayList<>();
        if (committee == null) {
            return result;
        }
        // Explicitly scheduled (secretariat) meetings first, then the regular committee day for the
        // booking horizon - both limited to the committee's effective window and to meetings that
        // have not been cancelled (RULE-004, RULE-007).
        Set<Timestamp> dates = new LinkedHashSet<>();
        LocalDate today = LocalDate.now();
        LocalDate horizon = today.plusWeeks(BOOKING_WEEKS_AHEAD);
        for (ApprovalForumAgmAgendaMeetingEntity meeting : agendaRepository.getMeetingsForCommittee(agcId)) {
            LocalDate date = meeting.getMeetingDate().toLocalDateTime().toLocalDate();
            if (!date.isBefore(today) && !date.isAfter(horizon) && !MEETING_CANCELLED.equals(meeting.getStatus())
                    && !MEETING_HELD.equals(meeting.getStatus()) && !MEETING_CLOSED.equals(meeting.getStatus())) {
                dates.add(Timestamp.valueOf(date.atStartOfDay()));
            }
        }
        DayOfWeek meetingDay = parseDay(committee.getMeetingDay());
        LocalDate candidate = today.with(TemporalAdjusters.nextOrSame(meetingDay));
        for (int week = 0; week < BOOKING_WEEKS_AHEAD; week++) {
            LocalDate date = candidate.plusWeeks(week);
            ApprovalForumAgmAgendaMeetingEntity existing = agendaRepository.findMeeting(agcId, Timestamp.valueOf(date.atStartOfDay()));
            if (existing != null && MEETING_CANCELLED.equals(existing.getStatus())) {
                continue;
            }
            if (isEffectiveOn(committee, date)) {
                dates.add(Timestamp.valueOf(date.atStartOfDay()));
            }
        }
        result.addAll(dates);
        result.sort(Comparator.naturalOrder());
        return result;
    }
```
```java
    @Override
    public List<AgendaMeetingDTO> getMeetingsForCommittee(int agcId) {
        return agendaRepository.getMeetingsForCommittee(agcId).stream()
                .map(m -> toMeetingDTO(m, false)).collect(Collectors.toList());
    }
```
```java
    @Override
    public AgendaMeetingDTO getMeeting(int agmId) {
        ApprovalForumAgmAgendaMeetingEntity entity = agendaRepository.getMeeting(agmId);
        return entity == null ? null : toMeetingDTO(entity, true);
    }
```
```java
    @Override
    public AgendaMeetingDTO getMeetingFor(int agmId, String userId, AgendaAccess access) {
        ApprovalForumAgmAgendaMeetingEntity entity = agendaRepository.getMeeting(agmId);
        return entity == null ? null : toMeetingDTO(entity, true, item -> canView(item, userId, access));
    }
```
```java
    @Override
    public AgendaItemDTO bookItem(BookAgendaItemRequest request, String user) {
        return bookItem(request, user, AgendaAccess.none());
    }
```
```java
    @Override
    public AgendaItemDTO bookItem(BookAgendaItemRequest request, String user, AgendaAccess access) {
        ApprovalForumAgcAgendaCommitteeEntity committee = agendaRepository.getCommittee(request.getAgcId());
        if (committee == null) {
            throw new IllegalArgumentException("Unknown committee: " + request.getAgcId());
        }
        if (request.getMeetingDate() == null) {
            throw new IllegalStateException("Meeting date is required");
        }
        assertNotInPast(request.getMeetingDate().toLocalDateTime().toLocalDate());
        java.time.DayOfWeek bookingDay = request.getMeetingDate().toLocalDateTime().getDayOfWeek();
        if (bookingDay == java.time.DayOfWeek.SATURDAY || bookingDay == java.time.DayOfWeek.SUNDAY)
            throw new IllegalStateException("Weekends are unavailable. Choose a weekday for the meeting date");
        AgendaItemDTO dto = request.getItem();
        AgendaTeamValidation.validate(dto, user);
        prepareBookingSlot(dto);
        agendaRepository.lockCommitteeBookings(request.getAgcId());

        ApprovalForumAgmAgendaMeetingEntity meeting = agendaRepository.findMeeting(request.getAgcId(), request.getMeetingDate());
        assertMeetingNotHeld(meeting);
        assertMeetingNotCancelled(meeting);
        assertMeetingNotLocked(meeting);
        requireLateReason(meeting == null ? cutOffFor(committee, request.getMeetingDate()) : meeting.getCutOffOn(), dto.getLateSubmissionReason());
        if (meeting == null) {
            meeting = newMeeting(committee, request.getMeetingDate(), request.getHeldVia(), user);
        }

        assertNoOverlappingSlot(meeting.getAgmId(), null, dto.getStartTime(), dto.getEndTime());
        ApprovalForumAgiAgendaItemEntity item = new ApprovalForumAgiAgendaItemEntity();
        applyItemFields(item, dto);
        applyLateSubmission(item, meeting, dto.getLateSubmissionReason());
        item.setAgmAgendaMeetingByAgmId(meeting);
        item.setItemStatus(STATUS_CAPTURED);
        item.setCreatedBy(user);
        item.setCreatedOn(now());
        item.setActive(true);
        item = agendaRepository.saveItem(item);
        if (dto.getParticipants() != null && !dto.getParticipants().isEmpty()) {
            replaceParticipants(item, dto.getParticipants(), user);
        }
        // Without full quorum, a reason given at booking asks for a quorum exception. The secretary or
        // chair of this committee decides it as they book; anyone else's request goes to them.
        boolean exceptionRequested = false;
        if (!isBlank(dto.getQuorumOverrideReason()) && !evaluateQuorum(item).isMet()) {
            String reason = limitReason(dto.getQuorumOverrideReason());
            if (decidesFor(committee, user, access)) {
                approveException(item, reason, user, null);
            } else {
                startExceptionRequest(item, reason, user);
                exceptionRequested = true;
            }
            item = agendaRepository.saveItem(item);
        }
        // A new item is waiting for its paper: a Scheduled meeting goes back to Draft.
        refreshMeetingStatus(meeting, user);

        if (request.getDraftId() != null) {
            // Booked from a saved draft: the draft has done its job.
            ApprovalForumAgbdAgendaBookingDraftEntity draft = agendaRepository.getBookingDraft(request.getDraftId());
            if (draft != null && draft.isActive() && sameUser(draft.getOwnerId(), user)) {
                draft.setActive(false);
                draft.setUpdatedOn(now());
                agendaRepository.saveBookingDraft(draft);
            }
        }

        AgendaItemDTO saved = toItemDTO(item, false);
        try {
            // The committee's meeting secretary is told of every booking on its agenda.
            agendaMailService.sendItemCapturedMail(saved,
                    isBlank(committee.getMeetingSecretaryId()) ? "" : committee.getMeetingSecretaryId().trim());
        } catch (Exception ex) {
            logger.error("Item captured mail failed for item {}: {}", saved.getAgiId(), ex.getMessage(), ex);
        }
        if (exceptionRequested) {
            mailExceptionRequested(item, saved);
        }
        return saved;
    }
```

### Quorum exception: the analyst asks, the committee's secretary or chair decides

```java
    /** Statuses in which an item has not been submitted yet, so its analyst may still ask. */
    private static final List<String> EXCEPTION_REQUEST_STATUSES =
            java.util.Arrays.asList(STATUS_CAPTURED, STATUS_CONFIRMED, STATUS_RETURNED);
```
```java
    /** Statuses in which a pending request may still be decided (before the agenda decision). */
    private static final List<String> EXCEPTION_DECISION_STATUSES =
            java.util.Arrays.asList(STATUS_CAPTURED, STATUS_CONFIRMED, STATUS_RETURNED, STATUS_SUBMITTED, STATUS_REVIEWED);
```
```java
    private boolean decidesFor(ApprovalForumAgcAgendaCommitteeEntity committee, String user, AgendaAccess access) {
        AgendaAccess roles = access == null ? AgendaAccess.none() : access;
        return (roles.isSecretary() && servesAsSecretary(committee, user))
                || (roles.isChairperson() && servesAsChair(committee, user));
    }
```
```java
    private boolean meetingOpen(ApprovalForumAgiAgendaItemEntity item) {
        return isOpenMeeting(item.getAgmAgendaMeetingByAgmId());
    }
```
```java
    /** Not yet held, closed, cancelled or (legacy) locked: Draft, Scheduled or the legacy Compiled. */
    private static boolean isOpenMeeting(ApprovalForumAgmAgendaMeetingEntity meeting) {
        return meeting != null && (MEETING_DRAFT.equals(meeting.getStatus())
                || MEETING_SCHEDULED.equals(meeting.getStatus()) || MEETING_COMPILED.equals(meeting.getStatus()));
    }
```
```java
    /**
     * A meeting is Scheduled while it has at least one approved item and no item waiting for papers,
     * review or approval; otherwise it is Draft. Called after anything that adds an item to a meeting,
     * takes one off it or changes whether an item is approved. Held, Closed, Cancelled and legacy Locked
     * meetings are left as they are; a legacy Compiled meeting becomes Scheduled once all its items are
     * approved. The change is recorded on the meeting's history.
     */
    private void refreshMeetingStatus(ApprovalForumAgmAgendaMeetingEntity meeting, String user) {
        if (!isOpenMeeting(meeting)) return;
        boolean approved = false;
        boolean waiting = false;
        for (ApprovalForumAgiAgendaItemEntity other : agendaRepository.getItemsForMeeting(meeting.getAgmId())) {
            if (!other.isActive()) continue;
            if (STATUS_APPROVED.equals(other.getItemStatus())) approved = true;
            else if (SCHEDULE_OPEN_STATUSES.contains(other.getItemStatus())) waiting = true;
        }
        String from = meeting.getStatus();
        String to = approved && !waiting ? MEETING_SCHEDULED : MEETING_DRAFT;
        if (to.equals(from) || (MEETING_COMPILED.equals(from) && MEETING_DRAFT.equals(to))) return;
        meeting.setStatus(to);
        agendaRepository.saveMeeting(meeting);
        recordAction(null, meeting.getAgmId(), ACTION_MEETING_STATUS, from, to,
                MEETING_SCHEDULED.equals(to) ? "Every item on the agenda is approved"
                        : "An item on the agenda is waiting for papers, review or approval",
                false, null, user);
    }
```
```java
    private static String limitReason(String reason) {
        String trimmed = reason == null ? "" : reason.trim();
        if (trimmed.isEmpty()) throw new IllegalStateException("Give a reason for the quorum exception");
        if (trimmed.length() > 1000) throw new IllegalStateException("Keep the reason to 1000 characters or fewer");
        return trimmed;
    }
```
```java
    private void startExceptionRequest(ApprovalForumAgiAgendaItemEntity item, String reason, String user) {
        String from = item.getQuorumExceptionStatus();
        item.setQuorumExceptionStatus(EXCEPTION_REQUESTED);
        item.setQuorumExceptionReason(reason);
        item.setQuorumExceptionRequestedBy(user);
        item.setQuorumExceptionRequestedOn(now());
        item.setQuorumExceptionDecidedBy(null);
        item.setQuorumExceptionDecidedOn(null);
        item.setQuorumExceptionDecisionNote(null);
        item.setQuorumOverrideReason(null);
        recordAction(item.getAgiId(), null, ACTION_EXCEPTION_REQUESTED, from, EXCEPTION_REQUESTED, reason, false, null, user);
    }
```
```java
    /** Records an approved exception; the reason asked for becomes the item's quorum override. */
    private void approveException(ApprovalForumAgiAgendaItemEntity item, String reason, String user, String note) {
        String from = item.getQuorumExceptionStatus();
        if (!EXCEPTION_REQUESTED.equals(from)) {
            item.setQuorumExceptionReason(reason);
            item.setQuorumExceptionRequestedBy(user);
            item.setQuorumExceptionRequestedOn(now());
        }
        String cleanNote = isBlank(note) ? null : note.trim();
        item.setQuorumExceptionStatus(EXCEPTION_APPROVED);
        item.setQuorumExceptionDecidedBy(user);
        item.setQuorumExceptionDecidedOn(now());
        item.setQuorumExceptionDecisionNote(cleanNote);
        item.setQuorumOverrideReason(item.getQuorumExceptionReason());
        recordAction(item.getAgiId(), null, ACTION_EXCEPTION_APPROVED, from, EXCEPTION_APPROVED, cleanNote,
                true, item.getQuorumOverrideReason(), user);
    }
```
```java
    /** The committee's secretary, chair and alternate chair (user ids, ';'-separated). */
    private String exceptionDeciders(ApprovalForumAgiAgendaItemEntity item) {
        Set<String> ids = new LinkedHashSet<>();
        ApprovalForumAgcAgendaCommitteeEntity committee = committeeOf(item);
        if (committee != null) {
            for (String id : new String[] { committee.getMeetingSecretaryId(), committee.getChairId(), committee.getAltChairId() }) {
                if (!isBlank(id)) ids.add(id.trim());
            }
        }
        return String.join(";", ids);
    }
```
```java
    private void mailExceptionRequested(ApprovalForumAgiAgendaItemEntity item, AgendaItemDTO dto) {
        try {
            agendaMailService.sendQuorumExceptionRequestedMail(dto, exceptionDeciders(item), evaluateQuorum(item));
        } catch (Exception ex) {
            logger.error("Quorum exception request mail failed for item {}: {}", item.getAgiId(), ex.getMessage(), ex);
        }
    }
```
```java
    @Override
    public boolean canRequestQuorumException(int agiId, String user) {
        ApprovalForumAgiAgendaItemEntity item = agendaRepository.getItem(agiId);
        return item != null && item.isActive() && isOwner(item, user)
                && EXCEPTION_REQUEST_STATUSES.contains(item.getItemStatus()) && meetingOpen(item)
                && !EXCEPTION_REQUESTED.equals(item.getQuorumExceptionStatus())
                && !EXCEPTION_APPROVED.equals(item.getQuorumExceptionStatus())
                && !evaluateQuorum(item).isMet();
    }
```
```java
    @Override
    public AgendaItemDTO requestQuorumException(int agiId, String reason, String user) {
        ApprovalForumAgiAgendaItemEntity item = requireItemForUpdate(agiId);
        if (!isOwner(item, user)) {
            throw new IllegalStateException("Only the item's analyst can ask for a quorum exception");
        }
        if (!item.isActive() || !EXCEPTION_REQUEST_STATUSES.contains(item.getItemStatus())) {
            throw new IllegalStateException("A quorum exception can only be asked for before the item is submitted for review");
        }
        if (!meetingOpen(item)) {
            throw new IllegalStateException("The meeting is no longer open, so a quorum exception can't be asked for");
        }
        if (EXCEPTION_REQUESTED.equals(item.getQuorumExceptionStatus())) {
            throw new IllegalStateException("A quorum exception has already been asked for and is waiting for the secretary or chair");
        }
        if (EXCEPTION_APPROVED.equals(item.getQuorumExceptionStatus())) {
            throw new IllegalStateException("A quorum exception has already been approved for this item");
        }
        if (evaluateQuorum(item).isMet()) {
            throw new IllegalStateException("Quorum is met, so no exception is needed");
        }
        startExceptionRequest(item, limitReason(reason), user);
        item = agendaRepository.saveItem(item);
        AgendaItemDTO saved = toItemDTO(item, true);
        mailExceptionRequested(item, saved);
        return saved;
    }
```
```java
    @Override
    public boolean canDecideQuorumException(int agiId, String user, AgendaAccess access) {
        ApprovalForumAgiAgendaItemEntity item = agendaRepository.getItem(agiId);
        return item != null && item.isActive() && EXCEPTION_REQUESTED.equals(item.getQuorumExceptionStatus())
                && EXCEPTION_DECISION_STATUSES.contains(item.getItemStatus())
                && decidesFor(committeeOf(item), user, access);
    }
```
```java
    @Override
    public AgendaItemDTO decideQuorumException(int agiId, boolean approved, String note, String user, AgendaAccess access) {
        ApprovalForumAgiAgendaItemEntity item = requireItemForUpdate(agiId);
        if (!decidesFor(committeeOf(item), user, access)) {
            throw new IllegalStateException("Only this committee's secretary or chair can decide a quorum exception");
        }
        if (!EXCEPTION_REQUESTED.equals(item.getQuorumExceptionStatus())) {
            throw new IllegalStateException("There is no quorum exception request waiting on this item");
        }
        if (!item.isActive() || !EXCEPTION_DECISION_STATUSES.contains(item.getItemStatus())) {
            throw new IllegalStateException("The item is " + item.getItemStatus() + ", so the quorum exception can no longer be decided");
        }
        if (!isBlank(note) && note.trim().length() > 1000) {
            throw new IllegalStateException("Keep the note to 1000 characters or fewer");
        }
        if (approved) {
            approveException(item, item.getQuorumExceptionReason(), user, note);
        } else {
            if (isBlank(note)) throw new IllegalStateException("Say why the quorum exception is declined");
            item.setQuorumExceptionStatus(EXCEPTION_DECLINED);
            item.setQuorumExceptionDecidedBy(user);
            item.setQuorumExceptionDecidedOn(now());
            item.setQuorumExceptionDecisionNote(note.trim());
            item.setQuorumOverrideReason(null);
            recordAction(agiId, null, ACTION_EXCEPTION_DECLINED, EXCEPTION_REQUESTED, EXCEPTION_DECLINED, note.trim(), false, null, user);
        }
        item = agendaRepository.saveItem(item);
        AgendaItemDTO saved = toItemDTO(item, true);
        try {
            agendaMailService.sendQuorumExceptionDecidedMail(saved, approved, isBlank(note) ? null : note.trim());
        } catch (Exception ex) {
            logger.error("Quorum exception decision mail failed for item {}: {}", agiId, ex.getMessage(), ex);
        }
        return saved;
    }
```
```java
    /** A Draft meeting of the committee on that date, for the first item booked (or moved) onto it. */
    private ApprovalForumAgmAgendaMeetingEntity newMeeting(ApprovalForumAgcAgendaCommitteeEntity committee, Timestamp meetingDate,
                                                          String heldVia, String user) {
        LocalDate date = meetingDate.toLocalDateTime().toLocalDate();
        if (!isEffectiveOn(committee, date)) {
            throw new IllegalStateException("Committee " + committee.getCommitteeName() + " "
                    + committee.getMandateLevel() + " is not effective on " + date);
        }
        ApprovalForumAgmAgendaMeetingEntity meeting = new ApprovalForumAgmAgendaMeetingEntity();
        meeting.setAgcAgendaCommitteeByAgcId(committee);
        meeting.setMeetingDate(meetingDate);
        meeting.setHeldVia(heldVia == null ? committee.getDefaultHeldVia() : heldVia);
        meeting.setStatus(MEETING_DRAFT);
        meeting.setCutOffOn(cutOffFor(committee, meetingDate));
        meeting.setStartTime(formatTime(AGENDA_START_TIME));
        meeting.setEndTime(defaultEndTime(meeting.getStartTime(), committee.getDefaultDurationMinutes()));
        meeting.setCreatedBy(user);
        meeting.setCreatedOn(now());
        meeting.setActive(true);
        return agendaRepository.saveMeeting(meeting);
    }
```
```java
    @Override
    public AgendaItemDTO updateItem(AgendaItemDTO dto, String user) {
        ApprovalForumAgiAgendaItemEntity item = agendaRepository.getItem(dto.getAgiId());
        if (item == null) {
            throw new IllegalArgumentException("Unknown agenda item: " + dto.getAgiId());
        }
        assertMeetingNotLocked(item.getAgmAgendaMeetingByAgmId());
        assertMeetingNotHeld(item.getAgmAgendaMeetingByAgmId());
        assertItemEditable(item);
        AgendaTeamValidation.validate(dto, item.getCreatedBy());
        if (!isBlank(dto.getStartTime()) || !isBlank(item.getStartTime())) prepareBookingSlot(dto);
        agendaRepository.lockCommitteeBookings(item.getAgmAgendaMeetingByAgmId().getAgcAgendaCommitteeByAgcId().getAgcId());
        assertNoOverlappingSlot(item.getAgmAgendaMeetingByAgmId().getAgmId(), item.getAgiId(),
                dto.getStartTime(), dto.getEndTime());
        applyItemFields(item, dto);
        applyLateSubmission(item, item.getAgmAgendaMeetingByAgmId(), dto.getLateSubmissionReason());
        item.setLateApprovedBy(dto.getLateApprovedBy());
        item.setLateApprovedOn(dto.getLateApprovedOn());
        item.setOutOfGuidanceApprovedBy(dto.getOutOfGuidanceApprovedBy());
        item.setOutOfGuidanceApprovedOn(dto.getOutOfGuidanceApprovedOn());
        item = agendaRepository.saveItem(item);
        if (dto.getParticipants() != null) {
            replaceParticipants(item, dto.getParticipants(), user);
        }
        return toItemDTO(item, true);
    }
```
```java
    /** Only the analyst-owned states may be edited; submitted/approved items go through the workflow. */
    private void assertItemEditable(ApprovalForumAgiAgendaItemEntity item) {
        String status = item.getItemStatus();
        if (STATUS_SUBMITTED.equals(status) || STATUS_REVIEWED.equals(status) || STATUS_APPROVED.equals(status)
                || STATUS_REJECTED.equals(status) || STATUS_REMOVED.equals(status)) {
            throw new IllegalStateException("Agenda item " + item.getAgiId() + " is " + status
                    + " - it must be returned or re-opened before it can be edited");
        }
    }
```
```java
    /**
     * RULE-003: late is decided by the system against the meeting cut-off, never by the user, and
     * a late submission must carry a reason.
     */
    private void requireLateReason(Timestamp cutOff, String reason) {
        if (cutOff != null && now().after(cutOff) && isBlank(reason))
            throw new IllegalStateException("This is a late submission (cut-off was "
                    + cutOff.toLocalDateTime().toLocalDate() + " " + formatTime(cutOff.toLocalDateTime().toLocalTime())
                    + ") - a late submission reason is required");
    }
```
```java
    private void applyLateSubmission(ApprovalForumAgiAgendaItemEntity item, ApprovalForumAgmAgendaMeetingEntity meeting, String reason) {
        boolean late = meeting != null && meeting.getCutOffOn() != null && now().after(meeting.getCutOffOn());
        item.setLateSubmission(late);
        if (late) {
            if (reason == null || reason.trim().isEmpty()) {
                throw new IllegalStateException("This is a late submission (cut-off was "
                        + meeting.getCutOffOn().toLocalDateTime().toLocalDate() + " "
                        + formatTime(meeting.getCutOffOn().toLocalDateTime().toLocalTime())
                        + ") - a late submission reason is required");
            }
            item.setLateSubmissionReason(reason.trim());
        }
    }
```
```java
    @Override
    public List<AgendaItemDTO> getAllItems() {
        // Post-meeting outcomes ride along so the dashboard can chart decisions.
        return agendaRepository.getAllItems().stream().map(i -> {
            AgendaItemDTO dto = toItemDTO(i, false);
            ApprovalForumAgpmAgendaPostMeetingEntity pm = agendaRepository.getPostMeetingForItem(i.getAgiId());
            if (pm != null) {
                dto.setPostMeeting(toPostMeetingDTO(pm));
            }
            return dto;
        }).collect(Collectors.toList());
    }
```
```java
    @Override
    public List<AgendaItemDTO> getItemsForUser(String userId) {
        return agendaRepository.getItemsForUser(userId).stream().map(i -> toItemDTO(i, false)).collect(Collectors.toList());
    }
```
```java
    /** BR-024: an analyst's agenda list holds the items they booked, nobody else's. */
    @Override
    public List<AgendaItemDTO> getItemsCreatedBy(String userId) {
        return agendaRepository.getItemsCreatedBy(userId).stream().map(i -> {
            AgendaItemDTO dto = toItemDTO(i, false);
            ApprovalForumAgpmAgendaPostMeetingEntity pm = agendaRepository.getPostMeetingForItem(i.getAgiId());
            if (pm != null) {
                dto.setPostMeeting(toPostMeetingDTO(pm));
            }
            return dto;
        }).collect(Collectors.toList());
    }
```

### Agenda item visibility (BR-024, R13)

```java
    // An agenda item is a confidential credit paper, so the default is no access. Exactly four
    // things open one up, and only the first grants the right to change it:
    //   owner      - the analyst who booked the item, or the primary analyst named on it
    //   reviewer   - the review analyst assigned to that item, read-only
    //   secretariat- the secretary / chair of the committee the item sits on, read-only
    //   approver   - read-only, and only once the item has been submitted for approval
    // Non-owners still act through the workflow endpoints (submit, return, approve, reject,
    // compile, lock), which carry their own role checks; what they cannot do is edit the paper.

    private static boolean sameUser(String a, String b) {
        return a != null && b != null && !a.trim().isEmpty() && a.trim().equalsIgnoreCase(b.trim());
    }
```
```java
    /** The owner rule: who booked it, or who is named as the primary analyst on it. */
    private boolean isOwner(ApprovalForumAgiAgendaItemEntity item, String userId) {
        return item != null
                && (sameUser(item.getCreatedBy(), userId) || sameUser(item.getPrimaryAnalystId(), userId));
    }
```
```java
    /** Submitted at least once, so an approver has a reason to look at it. */
    private boolean hasBeenSubmitted(ApprovalForumAgiAgendaItemEntity item) {
        String status = item == null ? null : item.getItemStatus();
        return STATUS_SUBMITTED.equals(status) || STATUS_REVIEWED.equals(status) || STATUS_APPROVED.equals(status)
                || STATUS_REJECTED.equals(status) || STATUS_RETURNED.equals(status);
    }
```
```java
    /** The secretariat of the committee this item sits on: secretary, minute taker or administrator. */
    private boolean servesAsSecretary(ApprovalForumAgcAgendaCommitteeEntity c, String userId) {
        return c != null && (sameUser(c.getMeetingSecretaryId(), userId)
                || sameUser(c.getMinuteTakerId(), userId)
                || sameUser(c.getAdministratorId(), userId));
    }
```
```java
    /** The chair of the committee this item sits on, or its alternate chair. */
    private boolean servesAsChair(ApprovalForumAgcAgendaCommitteeEntity c, String userId) {
        return c != null && (sameUser(c.getChairId(), userId) || sameUser(c.getAltChairId(), userId));
    }
```
```java
    private boolean canView(ApprovalForumAgiAgendaItemEntity item, String userId, AgendaAccess access) {
        if (item == null) {
            return false;
        }
        if (isOwner(item, userId)) {
            return true;
        }
        AgendaAccess roles = access == null ? AgendaAccess.none() : access;
        if (roles.isReviewer() && sameUser(item.getReviewAnalystId(), userId)) {
            return true;
        }
        ApprovalForumAgcAgendaCommitteeEntity committee = committeeOf(item);
        if (roles.isSecretary() && servesAsSecretary(committee, userId)) {
            return true;
        }
        if (roles.isChairperson() && servesAsChair(committee, userId)) {
            return true;
        }
        return roles.isApprover() && hasBeenSubmitted(item);
    }
```
```java
    @Override
    public List<AgendaItemDTO> getVisibleItems(String userId, AgendaAccess access) {
        return agendaRepository.getAllItems().stream()
                .filter(i -> canView(i, userId, access))
                .map(i -> toItemDTO(i, false))
                .collect(Collectors.toList());
    }
```
```java
    @Override
    public boolean canViewItem(int agiId, String userId, AgendaAccess access) {
        return canView(agendaRepository.getItem(agiId), userId, access);
    }
```
```java
    @Override
    public boolean canEditItem(int agiId, String userId) {
        return isOwner(agendaRepository.getItem(agiId), userId);
    }
```
```java
    /**
     * The participant roster has two lives. Before the meeting is Held it is the *planned* roster
     * the analyst builds to pass the quorum check at submission, so the owner may set it. Once the
     * meeting is Held it becomes the record of who actually attended, which is the secretariat's to
     * keep - from that point only the secretary or chair of the committee may change it.
     */
    @Override
    public boolean canEditParticipants(int agiId, String userId, AgendaAccess access) {
        ApprovalForumAgiAgendaItemEntity item = agendaRepository.getItem(agiId);
        if (item == null) {
            return false;
        }
        ApprovalForumAgmAgendaMeetingEntity meeting = item.getAgmAgendaMeetingByAgmId();
        boolean held = meeting != null && MEETING_HELD.equals(meeting.getStatus());
        if (!held && isOwner(item, userId)) {
            return true;
        }
        AgendaAccess roles = access == null ? AgendaAccess.none() : access;
        ApprovalForumAgcAgendaCommitteeEntity committee = committeeOf(item);
        return (roles.isSecretary() && servesAsSecretary(committee, userId))
                || (roles.isChairperson() && servesAsChair(committee, userId));
    }
```
```java
    /**
     * The meeting date and the quorum roster are logistics, not the paper: they may still change after
     * submission, until the item is approved. The owning analyst and the review analyst assigned to the
     * item may change them while the meeting is open. The item keeps its status; each change is recorded
     * in the item's audit trail and, once submitted, mailed to the reviewer and secretary.
     */
    @Override
    public boolean canChangeSchedule(int agiId, String userId, AgendaAccess access) {
        ApprovalForumAgiAgendaItemEntity item = agendaRepository.getItem(agiId);
        if (item == null || !item.isActive() || !SCHEDULE_OPEN_STATUSES.contains(item.getItemStatus())) {
            return false;
        }
        ApprovalForumAgmAgendaMeetingEntity meeting = item.getAgmAgendaMeetingByAgmId();
        if (!isOpenMeeting(meeting)) {
            return false;
        }
        AgendaAccess roles = access == null ? AgendaAccess.none() : access;
        return isOwner(item, userId) || (roles.isReviewer() && sameUser(item.getReviewAnalystId(), userId));
    }
```
```java
    /** The item's status allows its meeting date and roster to change (before approval). */
    private void assertScheduleOpen(ApprovalForumAgiAgendaItemEntity item, String what) {
        if (!SCHEDULE_OPEN_STATUSES.contains(item.getItemStatus())) {
            throw new IllegalStateException("Agenda item " + item.getAgiId() + " is " + item.getItemStatus()
                    + " - its " + what + " can no longer be changed");
        }
        ApprovalForumAgmAgendaMeetingEntity meeting = item.getAgmAgendaMeetingByAgmId();
        assertMeetingNotLocked(meeting);
        assertMeetingNotHeld(meeting);
        assertMeetingNotCancelled(meeting);
        if (meeting != null && MEETING_CLOSED.equals(meeting.getStatus())) {
            throw new IllegalStateException("Meeting " + meeting.getAgmId() + " is closed");
        }
    }
```
```java
    /** "Tue 27 Oct 2026 09:00-09:30", for the audit trail and the mails. */
    private String describeSlot(ApprovalForumAgmAgendaMeetingEntity meeting, String start, String end) {
        String date = meeting == null || meeting.getMeetingDate() == null ? "an unknown date"
                : meeting.getMeetingDate().toLocalDateTime().toLocalDate()
                .format(java.time.format.DateTimeFormatter.ofPattern("EEE d MMM yyyy", Locale.ENGLISH));
        return date + (isBlank(start) ? "" : " " + start + (isBlank(end) ? "" : "-" + end));
    }
```
```java
    @Override
    public AgendaItemDTO moveItem(int agiId, MoveAgendaItemRequest request, String user) {
        ApprovalForumAgiAgendaItemEntity item = requireItemForUpdate(agiId);
        assertScheduleOpen(item, "meeting date");
        if (request == null || request.getMeetingDate() == null) {
            throw new IllegalStateException("Choose the new meeting date");
        }
        LocalDate date = request.getMeetingDate().toLocalDateTime().toLocalDate();
        assertNotInPast(date);
        if (date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new IllegalStateException("Weekends are unavailable. Choose a weekday for the meeting date");
        }
        ApprovalForumAgmAgendaMeetingEntity from = item.getAgmAgendaMeetingByAgmId();
        ApprovalForumAgcAgendaCommitteeEntity committee = committeeOf(item);
        if (committee == null) {
            throw new IllegalStateException("Agenda item " + agiId + " has no committee");
        }
        // The slot keeps the item's duration; the start time is the new one, or the current one.
        AgendaItemDTO slot = new AgendaItemDTO();
        slot.setStartTime(isBlank(request.getStartTime()) ? item.getStartTime() : request.getStartTime().trim());
        slot.setEstimatedMinutes(item.getEstimatedMinutes());
        prepareBookingSlot(slot);
        agendaRepository.lockCommitteeBookings(committee.getAgcId());

        ApprovalForumAgmAgendaMeetingEntity to = agendaRepository.findMeeting(committee.getAgcId(), request.getMeetingDate());
        assertMeetingNotHeld(to);
        assertMeetingNotCancelled(to);
        assertMeetingNotLocked(to);
        String lateReason = isBlank(request.getLateSubmissionReason()) ? item.getLateSubmissionReason()
                : request.getLateSubmissionReason().trim();
        requireLateReason(to == null ? cutOffFor(committee, request.getMeetingDate()) : to.getCutOffOn(), lateReason);
        boolean sameMeeting = to != null && from != null && to.getAgmId() == from.getAgmId();
        if (sameMeeting && slot.getStartTime().equals(item.getStartTime()) && slot.getEndTime().equals(item.getEndTime())) {
            throw new IllegalStateException("The item is already booked for " + describeSlot(from, item.getStartTime(), item.getEndTime())
                    + ". Choose another date or start time");
        }
        if (to == null) {
            to = newMeeting(committee, request.getMeetingDate(), from == null ? null : from.getHeldVia(), user);
        }
        assertNoOverlappingSlot(to.getAgmId(), item.getAgiId(), slot.getStartTime(), slot.getEndTime());

        String was = describeSlot(from, item.getStartTime(), item.getEndTime());
        item.setAgmAgendaMeetingByAgmId(to);
        item.setStartTime(slot.getStartTime());
        item.setEndTime(slot.getEndTime());
        if (!sameMeeting) {
            // The running order number belonged to the old meeting; the new one numbers it at approval.
            item.setAgendaNumber(null);
        }
        applyLateSubmission(item, to, lateReason);
        item = agendaRepository.saveItem(item);
        refreshMeetingStatus(to, user);
        if (!sameMeeting) refreshMeetingStatus(from, user);

        String status = item.getItemStatus();
        String comment = "Moved from " + was + " to " + describeSlot(to, item.getStartTime(), item.getEndTime())
                + (request.getReason() == null || isBlank(request.getReason()) ? "" : ". Reason: " + request.getReason().trim());
        recordAction(agiId, to.getAgmId(), ACTION_RESCHEDULE, status, status, comment, false, null, user);
        AgendaItemDTO saved = toItemDTO(item, true);
        if (STATUS_SUBMITTED.equals(status) || STATUS_REVIEWED.equals(status)) {
            try {
                agendaMailService.sendItemChangedMail(saved, reviewerEmails(item), "meeting date", comment);
            } catch (Exception ex) {
                logger.error("Item changed mail failed for item {}: {}", agiId, ex.getMessage(), ex);
            }
        }
        return saved;
    }
```
```java
    @Override
    public AgendaItemDTO updateRoster(int agiId, AgendaItemDTO roster, String user) {
        ApprovalForumAgiAgendaItemEntity item = requireItemForUpdate(agiId);
        assertScheduleOpen(item, "roster");
        if (roster == null || roster.getParticipants() == null) {
            throw new IllegalStateException("The roster is required");
        }
        AgendaQuorumResultDTO before = evaluateQuorum(item);
        item.setChair(roster.getChair());
        item.setIndependentMember(roster.getIndependentMember());
        item.setPortfolioCce1(roster.getPortfolioCce1());
        item.setPortfolioCce2(roster.getPortfolioCce2());
        item.setBusinessRep1(roster.getBusinessRep1());
        item.setSeniorBusinessRep(roster.getSeniorBusinessRep());
        item.setLecRep(roster.getLecRep());
        item.setEqMemberFrmExec(roster.getEqMemberFrmExec());
        item.setScribe(roster.getScribe());
        item.setMezzOverlayAttendees(roster.getMezzOverlayAttendees());
        item.setEsgOverlayAttendees(roster.getEsgOverlayAttendees());
        item.setAdditionalTeamAttendees(roster.getAdditionalTeamAttendees());
        if (!isBlank(roster.getAttendeeEmails())) {
            // Never drops a recipient who was already invited.
            Set<String> emails = new LinkedHashSet<>();
            for (String list : new String[] { item.getAttendeeEmails(), roster.getAttendeeEmails() }) {
                if (list == null) continue;
                for (String e : list.split(";")) if (!isBlank(e)) emails.add(e.trim());
            }
            item.setAttendeeEmails(String.join(";", emails));
        }
        item = agendaRepository.saveItem(item);
        replaceParticipants(item, roster.getParticipants(), user);
        AgendaQuorumResultDTO after = evaluateQuorum(item);

        String status = item.getItemStatus();
        String comment = "Roster updated: quorum " + after.getEligibleCount() + " of " + after.getRequired()
                + " (was " + before.getEligibleCount() + " of " + before.getRequired() + ")"
                + (after.isMet() ? "" : isBlank(item.getQuorumOverrideReason())
                ? " - quorum is not met, so the item cannot be reviewed or approved until it is"
                : " - quorum is not met; the recorded quorum exception applies");
        recordAction(agiId, null, ACTION_ROSTER_CHANGED, status, status, comment, false, null, user);
        AgendaItemDTO saved = toItemDTO(item, true);
        if (STATUS_SUBMITTED.equals(status) || STATUS_REVIEWED.equals(status)) {
            try {
                agendaMailService.sendItemChangedMail(saved, reviewerEmails(item), "quorum roster", comment);
            } catch (Exception ex) {
                logger.error("Item changed mail failed for item {}: {}", agiId, ex.getMessage(), ex);
            }
        }
        return saved;
    }
```

### Booking drafts

```java
    private static final int DRAFT_PAYLOAD_LIMIT = 2_000_000;
```
```java
    @Override
    public List<AgendaBookingDraftDTO> getBookingDrafts(String user) {
        return agendaRepository.getBookingDrafts(user).stream()
                .map(d -> toDraftDTO(d, false)).collect(Collectors.toList());
    }
```
```java
    @Override
    public AgendaBookingDraftDTO getBookingDraft(int agbdId, String user) {
        return toDraftDTO(ownDraft(agbdId, user), true);
    }
```
```java
    @Override
    public AgendaBookingDraftDTO saveBookingDraft(AgendaBookingDraftDTO dto, String user) {
        if (dto == null || isBlank(dto.getPayload())) {
            throw new IllegalStateException("There is nothing to save in this draft");
        }
        if (dto.getPayload().length() > DRAFT_PAYLOAD_LIMIT) {
            throw new IllegalStateException("This draft is too large to save");
        }
        ApprovalForumAgbdAgendaBookingDraftEntity draft;
        if (dto.getAgbdId() > 0) {
            draft = ownDraft(dto.getAgbdId(), user);
            draft.setUpdatedOn(now());
        } else {
            draft = new ApprovalForumAgbdAgendaBookingDraftEntity();
            draft.setOwnerId(user);
            draft.setCreatedBy(user);
            draft.setCreatedOn(now());
            draft.setActive(true);
        }
        draft.setAgcId(dto.getAgcId());
        draft.setMeetingDate(dto.getMeetingDate());
        String name = dto.getCounterpartyName();
        draft.setCounterpartyName(isBlank(name) ? null : name.trim().length() > 500 ? name.trim().substring(0, 500) : name.trim());
        draft.setStep(Math.max(0, dto.getStep()));
        draft.setPayload(dto.getPayload());
        return toDraftDTO(agendaRepository.saveBookingDraft(draft), true);
    }
```
```java
    @Override
    public void deleteBookingDraft(int agbdId, String user) {
        ApprovalForumAgbdAgendaBookingDraftEntity draft = ownDraft(agbdId, user);
        draft.setActive(false);
        draft.setUpdatedOn(now());
        agendaRepository.saveBookingDraft(draft);
    }
```
```java
    /** The caller's own active draft; anyone else's draft is reported as not found. */
    private ApprovalForumAgbdAgendaBookingDraftEntity ownDraft(int agbdId, String user) {
        ApprovalForumAgbdAgendaBookingDraftEntity draft = agendaRepository.getBookingDraft(agbdId);
        if (draft == null || !draft.isActive() || !sameUser(draft.getOwnerId(), user)) {
            throw new IllegalArgumentException("Booking draft " + agbdId + " was not found");
        }
        return draft;
    }
```
```java
    private AgendaBookingDraftDTO toDraftDTO(ApprovalForumAgbdAgendaBookingDraftEntity draft, boolean withPayload) {
        AgendaBookingDraftDTO dto = new AgendaBookingDraftDTO();
        dto.setAgbdId(draft.getAgbdId());
        dto.setAgcId(draft.getAgcId());
        if (draft.getAgcId() != null) {
            ApprovalForumAgcAgendaCommitteeEntity committee = agendaRepository.getCommittee(draft.getAgcId());
            if (committee != null) {
                dto.setCommitteeName(committee.getCommitteeName() + " - " + committee.getMandateLevel());
            }
        }
        dto.setMeetingDate(draft.getMeetingDate());
        dto.setCounterpartyName(draft.getCounterpartyName());
        dto.setStep(draft.getStep());
        dto.setCreatedOn(draft.getCreatedOn());
        dto.setUpdatedOn(draft.getUpdatedOn());
        if (withPayload) {
            dto.setPayload(draft.getPayload());
        }
        return dto;
    }
```
```java
    /**
     * What happened at the meeting - decisions, attendance and conditions - is the secretariat's
     * record, not the analyst's. Only the secretary or chair of that committee may write it. The
     * owning analyst and the review analyst can read it (see {@link #canViewItem}) but never
     * change it, so the minute of a meeting cannot be edited by the person whose paper it was.
     */
    @Override
    public boolean canCaptureOutcome(int agiId, String userId, AgendaAccess access) {
        ApprovalForumAgiAgendaItemEntity item = agendaRepository.getItem(agiId);
        if (item == null) {
            return false;
        }
        AgendaAccess roles = access == null ? AgendaAccess.none() : access;
        ApprovalForumAgcAgendaCommitteeEntity committee = committeeOf(item);
        return (roles.isSecretary() && servesAsSecretary(committee, userId))
                || (roles.isChairperson() && servesAsChair(committee, userId));
    }
```
```java
    @Override
    public boolean decidesForMeeting(int agmId, String userId, AgendaAccess access) {
        ApprovalForumAgmAgendaMeetingEntity meeting = agendaRepository.getMeeting(agmId);
        return meeting != null && decidesFor(meeting.getAgcAgendaCommitteeByAgcId(), userId, access);
    }
```
```java
    @Override
    public boolean decidesForCommittee(int agcId, String userId, AgendaAccess access) {
        return decidesFor(agendaRepository.getCommittee(agcId), userId, access);
    }
```
```java
    @Override
    public boolean canViewDocument(int agidId, String userId, AgendaAccess access) {
        ApprovalForumAgidAgendaItemDocumentEntity document = agendaRepository.getDocument(agidId);
        return document != null && canView(document.getAgiAgendaItemByAgiId(), userId, access);
    }
```
```java
    @Override
    public boolean canCloseCondition(int agcaId, String userId, AgendaAccess access) {
        ApprovalForumAgcaAgendaConditionEntity condition = agendaRepository.getCondition(agcaId);
        return condition != null && decidesFor(committeeOf(condition.getAgiAgendaItemByAgiId()), userId, access);
    }
```
```java
    /**
     * The roster (chair, analysts, quorum roles) from the committee's most recent item, so a
     * new item can be pre-filled from the previous meeting. The values are copied onto the new
     * item as an editable snapshot - not linked - so past items keep their own record.
     */
    @Override
    public AgendaItemDTO getLastRoster(int agcId) {
        ApprovalForumAgiAgendaItemEntity item = agendaRepository.getLatestItemForCommittee(agcId);
        if (item == null) {
            return null;
        }
        // Only the roster is shared; the paper's details stay with that item's analyst.
        AgendaItemDTO full = mapItem(item, false);
        AgendaItemDTO roster = new AgendaItemDTO();
        roster.setChair(full.getChair());
        roster.setLecRep(full.getLecRep());
        roster.setEqMemberFrmExec(full.getEqMemberFrmExec());
        roster.setBusinessRep1(full.getBusinessRep1());
        roster.setSeniorBusinessRep(full.getSeniorBusinessRep());
        roster.setPortfolioCce1(full.getPortfolioCce1());
        roster.setPortfolioCce2(full.getPortfolioCce2());
        roster.setIndependentMember(full.getIndependentMember());
        roster.setScribe(full.getScribe());
        roster.setMezzOverlayAttendees(full.getMezzOverlayAttendees());
        roster.setEsgOverlayAttendees(full.getEsgOverlayAttendees());
        roster.setAdditionalTeamAttendees(full.getAdditionalTeamAttendees());
        roster.setAttendeeEmails(full.getAttendeeEmails());
        roster.setParticipants(effectiveParticipants(item).stream().map(this::toParticipantDTO).collect(Collectors.toList()));
        return roster;
    }
```
```java
    @Override
    public AgendaItemDTO getItem(int agiId) {
        ApprovalForumAgiAgendaItemEntity item = agendaRepository.getItem(agiId);
        return item == null ? null : toItemDTO(item, true);
    }
```
```java
    @Override
    public AgendaItemDTO attachDocument(int agiId, String docStashId, String fileName, String user) {
        ApprovalForumAgiAgendaItemEntity item = agendaRepository.getItem(agiId);
        if (item == null) {
            throw new IllegalArgumentException("Unknown agenda item: " + agiId);
        }
        assertMeetingNotHeld(item.getAgmAgendaMeetingByAgmId());

        ApprovalForumAgidAgendaItemDocumentEntity document = new ApprovalForumAgidAgendaItemDocumentEntity();
        document.setAgiAgendaItemByAgiId(item);
        document.setDocStashId(docStashId);
        document.setFileName(fileName);
        document.setUploadedBy(user);
        document.setUploadedOn(now());
        document.setCreatedBy(user);
        document.setCreatedOn(now());
        document.setActive(true);
        agendaRepository.saveDocument(document);

        // A booked slot is only confirmed once the credit paper is uploaded.
        item.setItemStatus(STATUS_CONFIRMED);
        item = agendaRepository.saveItem(item);
        // Gap G7: this can turn an Approved item back to Confirmed, so the meeting may no longer be Scheduled.
        refreshMeetingStatus(item.getAgmAgendaMeetingByAgmId(), user);
        AgendaItemDTO saved = toItemDTO(item, true);
        try {
            agendaMailService.sendItemConfirmedMail(saved);
        } catch (Exception ex) {
            logger.error("Item confirmed mail failed for item {}: {}", agiId, ex.getMessage(), ex);
        }
        return saved;
    }
```
```java
    @Override
    public AgendaItemDTO uploadDocument(int agiId, String docType, String fileName, String fileExtension, byte[] fileData, String user) {
        ApprovalForumAgiAgendaItemEntity item = agendaRepository.getItem(agiId);
        if (item == null) {
            throw new IllegalArgumentException("Unknown agenda item: " + agiId);
        }
        assertMeetingNotLocked(item.getAgmAgendaMeetingByAgmId());
        assertMeetingNotHeld(item.getAgmAgendaMeetingByAgmId());
        if (STATUS_REJECTED.equals(item.getItemStatus()) || STATUS_REMOVED.equals(item.getItemStatus())) {
            throw new IllegalStateException("Agenda item " + agiId + " is " + item.getItemStatus() + " - documents cannot be added");
        }

        // A new upload of the same type supersedes the previous version (BRS section 6.5).
        int version = 1;
        for (ApprovalForumAgidAgendaItemDocumentEntity previous : agendaRepository.getDocumentsForItem(agiId)) {
            if (previous.getDocType() != null && previous.getDocType().equalsIgnoreCase(docType)) {
                version = Math.max(version, previous.getVersion() + 1);
                if (!DOC_SUPERSEDED.equals(previous.getValidationStatus())) {
                    previous.setValidationStatus(DOC_SUPERSEDED);
                    agendaRepository.saveDocument(previous);
                }
            }
        }

        ApprovalForumAgidAgendaItemDocumentEntity document = new ApprovalForumAgidAgendaItemDocumentEntity();
        document.setAgiAgendaItemByAgiId(item);
        document.setDocType(docType);
        document.setFileName(fileName);
        document.setFileExtension(fileExtension);
        document.setFileData(fileData);
        document.setFileSize(fileData == null ? null : (long) fileData.length);
        document.setUploadedBy(user);
        document.setUploadedOn(now());
        document.setCreatedBy(user);
        document.setCreatedOn(now());
        document.setActive(true);
        document.setMandatory(isMandatoryDocType(committeeOf(item), docType));
        document.setValidationStatus(DOC_PENDING);
        document.setVersion(version);
        agendaRepository.saveDocument(document);

        // A document added while the item is in review has to be reviewed too: a Reviewed item goes back
        // to Submitted so the reviewer can accept or reject it, and approval waits for that (see
        // pendingDocuments). The reviewer and the secretary are told.
        String status = item.getItemStatus();
        if (STATUS_SUBMITTED.equals(status) || STATUS_REVIEWED.equals(status)) {
            String added = docType + " version " + version + " (" + fileName + ")";
            if (STATUS_REVIEWED.equals(status)) {
                item.setItemStatus(STATUS_SUBMITTED);
                item = agendaRepository.saveItem(item);
            }
            String comment = STATUS_REVIEWED.equals(status)
                    ? added + " was uploaded after the review was completed - the item is back with the reviewer"
                    : added + " was uploaded during the review - the reviewer accepts or rejects it before completing the review";
            recordAction(agiId, null, ACTION_DOCUMENT_ADDED, status, item.getItemStatus(), comment, false, null, user);
            AgendaItemDTO changed = toItemDTO(item, true);
            try {
                agendaMailService.sendItemChangedMail(changed, reviewerEmails(item), "new document", comment);
            } catch (Exception ex) {
                logger.error("Item changed mail failed for item {}: {}", agiId, ex.getMessage(), ex);
            }
            return changed;
        }

        // A booked slot is only confirmed once every mandatory paper is in (RULE-002); other
        // document types attach without changing the item status.
        if (STATUS_CAPTURED.equals(item.getItemStatus()) && mandatoryDocumentsPresent(item)) {
            item.setItemStatus(STATUS_CONFIRMED);
            AgendaItemDTO saved = toItemDTO(agendaRepository.saveItem(item), true);
            try {
                agendaMailService.sendItemConfirmedMail(saved);
            } catch (Exception ex) {
                logger.error("Item confirmed mail failed for item {}: {}", agiId, ex.getMessage(), ex);
            }
            return saved;
        }

        return toItemDTO(item, true);
    }
```
```java
    @Override
    public AgendaItemDocumentDTO validateDocument(int agidId, String status, String comment, String user) {
        ApprovalForumAgidAgendaItemDocumentEntity document = agendaRepository.getDocumentForValidation(agidId);
        if (document == null) {
            throw new IllegalArgumentException("Unknown document: " + agidId);
        }
        AgendaTeamValidation.requireIndependentReviewer(document.getAgiAgendaItemByAgiId(), user);
        if (!DOC_ACCEPTED.equals(status) && !DOC_REJECTED.equals(status) && !DOC_PENDING.equals(status)) {
            throw new IllegalStateException("Validation status must be Pending, Accepted or Rejected");
        }
        String existing = document.getValidationStatus();
        if (DOC_ACCEPTED.equals(existing) || DOC_REJECTED.equals(existing)) {
            if (existing.equals(status)) return toDocumentDTO(document); // Idempotent retries preserve the recorded decision.
            throw new IllegalStateException("This document version has already been " + existing.toLowerCase(Locale.ROOT)
                    + ". Upload a new version for another document review.");
        }
        if (DOC_SUPERSEDED.equals(existing)) {
            throw new IllegalStateException("A superseded document version cannot be reviewed");
        }
        String itemStatus = document.getAgiAgendaItemByAgiId() == null ? null : document.getAgiAgendaItemByAgiId().getItemStatus();
        if (STATUS_REVIEWED.equals(itemStatus) || STATUS_APPROVED.equals(itemStatus) || STATUS_REJECTED.equals(itemStatus) || STATUS_REMOVED.equals(itemStatus)) {
            throw new IllegalStateException("The submission review is closed. Re-open the item before reviewing a new document version.");
        }
        if (DOC_REJECTED.equals(status)) {
            requireText(comment, "A comment is required when rejecting a document");
        }
        document.setValidationStatus(status);
        document.setValidatedBy(user);
        document.setValidatedOn(now());
        document.setValidationComment(comment);
        return toDocumentDTO(agendaRepository.saveDocument(document));
    }
```
```java
    private ApprovalForumAgcAgendaCommitteeEntity committeeOf(ApprovalForumAgiAgendaItemEntity item) {
        if (item == null || item.getAgmAgendaMeetingByAgmId() == null) {
            return null;
        }
        return item.getAgmAgendaMeetingByAgmId().getAgcAgendaCommitteeByAgcId();
    }
```
```java
    private List<String> requiredDocTypes(ApprovalForumAgcAgendaCommitteeEntity committee) {
        String configured = committee == null ? null : committee.getRequiredDocTypes();
        if (configured == null || configured.trim().isEmpty()) {
            configured = DOC_TYPE_CREDIT_PAPER;
        }
        return Arrays.stream(configured.split(";")).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
    }
```
```java
    private boolean isMandatoryDocType(ApprovalForumAgcAgendaCommitteeEntity committee, String docType) {
        return docType != null && requiredDocTypes(committee).stream().anyMatch(t -> t.equalsIgnoreCase(docType.trim()));
    }
```
```java
    /** RULE-002: every configured mandatory paper has a current (not superseded/rejected) upload. */
    private boolean mandatoryDocumentsPresent(ApprovalForumAgiAgendaItemEntity item) {
        List<ApprovalForumAgidAgendaItemDocumentEntity> documents = agendaRepository.getDocumentsForItem(item.getAgiId());
        for (String required : requiredDocTypes(committeeOf(item))) {
            boolean present = documents.stream().anyMatch(d -> d.getDocType() != null
                    && d.getDocType().equalsIgnoreCase(required)
                    && !DOC_SUPERSEDED.equals(d.getValidationStatus())
                    && !DOC_REJECTED.equals(d.getValidationStatus()));
            if (!present) {
                return false;
            }
        }
        return true;
    }
```
```java
    /** Every configured required type must have a currently accepted version. */
    private boolean mandatoryDocumentsAccepted(ApprovalForumAgiAgendaItemEntity item) {
        List<ApprovalForumAgidAgendaItemDocumentEntity> documents = agendaRepository.getDocumentsForItem(item.getAgiId());
        return requiredDocTypes(committeeOf(item)).stream().allMatch(required -> documents.stream().anyMatch(document ->
                document.getDocType() != null && document.getDocType().equalsIgnoreCase(required)
                        && DOC_ACCEPTED.equals(document.getValidationStatus())));
    }
```
```java
    /** Current document versions nobody has accepted or rejected yet, e.g. "Term Sheet v2". */
    private List<String> pendingDocuments(ApprovalForumAgiAgendaItemEntity item) {
        return agendaRepository.getDocumentsForItem(item.getAgiId()).stream()
                .filter(d -> DOC_PENDING.equals(d.getValidationStatus()))
                .map(d -> (d.getDocType() == null ? "Document" : d.getDocType()) + " v" + d.getVersion())
                .collect(Collectors.toList());
    }
```
```java
    /** Every document added to the item has been reviewed (accepted or rejected) before `what`. */
    private void requireDocumentsReviewed(ApprovalForumAgiAgendaItemEntity item, String what) {
        List<String> pending = pendingDocuments(item);
        if (!pending.isEmpty()) {
            throw new IllegalStateException("Accept or reject every new document before " + what + ": "
                    + String.join(", ", pending) + " still to be reviewed");
        }
    }
```
```java
    /**
     * The roster can change after submission, so quorum is checked again before the review completes and
     * before approval: it must be met, or carry the override reason recorded at submission.
     */
    private void requireQuorumOrOverride(ApprovalForumAgiAgendaItemEntity item, String what) {
        AgendaQuorumResultDTO quorum = evaluateQuorum(item);
        if (!quorum.isMet() && isBlank(item.getQuorumOverrideReason())) {
            throw new IllegalStateException("Quorum is not met (" + quorum.getEligibleCount() + " of " + quorum.getRequired()
                    + " eligible participants" + (quorum.getMissingRoles().isEmpty() ? ""
                    : "; missing roles: " + String.join(", ", quorum.getMissingRoles()))
                    + ") - update the roster before " + what);
        }
    }
```
```java
    private List<String> missingMandatoryDocuments(ApprovalForumAgiAgendaItemEntity item) {
        List<ApprovalForumAgidAgendaItemDocumentEntity> documents = agendaRepository.getDocumentsForItem(item.getAgiId());
        List<String> missing = new ArrayList<>();
        for (String required : requiredDocTypes(committeeOf(item))) {
            boolean present = documents.stream().anyMatch(d -> d.getDocType() != null
                    && d.getDocType().equalsIgnoreCase(required)
                    && !DOC_SUPERSEDED.equals(d.getValidationStatus())
                    && !DOC_REJECTED.equals(d.getValidationStatus()));
            if (!present) {
                missing.add(required);
            }
        }
        return missing;
    }
```

### BRS alignment: review & approval workflow (BR-010, section 6.6, RULE-001, RULE-009)

```java
    @Override
    public AgendaItemDTO submitItem(int agiId, String quorumOverrideReason, String user) {
        return submitItem(agiId, quorumOverrideReason, user, AgendaAccess.none());
    }
```
```java
    @Override
    public AgendaItemDTO submitItem(int agiId, String quorumOverrideReason, String user, AgendaAccess access) {
        ApprovalForumAgiAgendaItemEntity item = requireItem(agiId);
        AgendaTeamValidation.validate(item);
        ApprovalForumAgmAgendaMeetingEntity meeting = item.getAgmAgendaMeetingByAgmId();
        assertMeetingNotLocked(meeting);
        assertMeetingNotHeld(meeting);
        assertMeetingNotCancelled(meeting);
        String from = item.getItemStatus();
        if (!STATUS_CAPTURED.equals(from) && !STATUS_CONFIRMED.equals(from) && !STATUS_RETURNED.equals(from)) {
            throw new IllegalStateException("Agenda item " + agiId + " is " + from + " and cannot be submitted");
        }
        // RULE-001: mandatory information complete.
        List<String> missingFields = new ArrayList<>();
        if (isBlank(item.getCounterpartyName())) missingFields.add("counterparty");
        if (isBlank(item.getPurposeOfSubmission())) missingFields.add("purpose of submission");
        if (isBlank(item.getBusinessUnit())) missingFields.add("business unit");
        if (isBlank(item.getPrimaryAnalyst())) missingFields.add("credit analyst");
        if (item.getEstimatedMinutes() == null || item.getEstimatedMinutes() <= 0) missingFields.add("requested duration");
        if (!missingFields.isEmpty()) {
            throw new IllegalStateException("Cannot submit - complete the mandatory fields first: " + String.join(", ", missingFields));
        }
        // RULE-002: mandatory papers uploaded.
        List<String> missingDocs = missingMandatoryDocuments(item);
        if (!missingDocs.isEmpty()) {
            throw new IllegalStateException("Cannot submit - upload the mandatory document(s) first: " + String.join(", ", missingDocs));
        }
        // RULE-003: late submissions carry a reason (recomputed at submission time).
        applyLateSubmission(item, meeting, item.getLateSubmissionReason());
        // RULE-005: role-based quorum, overridable with a recorded reason.
        AgendaQuorumResultDTO quorum = evaluateQuorum(item);
        boolean exceptionApproved = EXCEPTION_APPROVED.equals(item.getQuorumExceptionStatus())
                && !isBlank(item.getQuorumOverrideReason());
        if (!quorum.isMet()) {
            if (!isBlank(quorumOverrideReason)) {
                // Only this committee's secretary or chair may approve an exception by submitting with a reason.
                if (!decidesFor(committeeOf(item), user, access)) {
                    throw new IllegalStateException("Only this committee's secretary or chair can approve a quorum exception");
                }
                approveException(item, limitReason(quorumOverrideReason), user, null);
            } else if (!exceptionApproved) {
                throw new IllegalStateException("Cannot submit - quorum not met (" + quorum.getEligibleCount() + " of "
                        + quorum.getRequired() + " eligible participants" + (quorum.getMissingRoles().isEmpty() ? ""
                        : "; missing roles: " + String.join(", ", quorum.getMissingRoles())) + "). Add people, or ask the "
                        + "committee secretary or chair for a quorum exception"
                        + (EXCEPTION_REQUESTED.equals(item.getQuorumExceptionStatus()) ? " (your request is still waiting for them)." : "."));
            }
        } else if (!exceptionApproved) {
            item.setQuorumOverrideReason(null);
        }
        item.setItemStatus(STATUS_SUBMITTED);
        item.setSubmittedBy(user);
        item.setSubmittedOn(now());
        item = agendaRepository.saveItem(item);
        recordAction(agiId, null, ACTION_SUBMIT, from, STATUS_SUBMITTED, null,
                item.getQuorumOverrideReason() != null, item.getQuorumOverrideReason(), user);
        AgendaItemDTO saved = toItemDTO(item, true);
        try {
            agendaMailService.sendItemSubmittedMail(saved, reviewerEmails(item));
        } catch (Exception ex) {
            logger.error("Item submitted mail failed for item {}: {}", agiId, ex.getMessage(), ex);
        }
        return saved;
    }
```
```java
    @Override
    public AgendaItemDTO returnItem(int agiId, String reason, String user) {
        ApprovalForumAgiAgendaItemEntity item = requireItemForUpdate(agiId);
        AgendaTeamValidation.requireIndependentReviewer(item, user);
        assertMeetingNotHeld(item.getAgmAgendaMeetingByAgmId());
        requireText(reason, "A reason is required to return an agenda item");
        String from = item.getItemStatus();
        if (!STATUS_SUBMITTED.equals(from)) {
            throw new IllegalStateException("Only a submitted agenda item can be returned (item " + agiId + " is " + from + ")");
        }
        item.setItemStatus(STATUS_RETURNED);
        item = agendaRepository.saveItem(item);
        recordAction(agiId, null, ACTION_RETURN, from, STATUS_RETURNED, reason, false, null, user);
        AgendaItemDTO saved = toItemDTO(item, true);
        try {
            agendaMailService.sendItemReturnedMail(saved, reason);
        } catch (Exception ex) {
            logger.error("Item returned mail failed for item {}: {}", agiId, ex.getMessage(), ex);
        }
        return saved;
    }
```
```java
    @Override
    public boolean canReassignReviewer(int agiId, String user, AgendaAccess access) {
        ApprovalForumAgiAgendaItemEntity item = agendaRepository.getItem(agiId);
        if (item == null || !item.isActive() || !STATUS_SUBMITTED.equals(item.getItemStatus())) return false;
        ApprovalForumAgmAgendaMeetingEntity meeting = item.getAgmAgendaMeetingByAgmId();
        if (!isOpenMeeting(meeting)) return false;
        AgendaAccess roles = access == null ? AgendaAccess.none() : access;
        ApprovalForumAgcAgendaCommitteeEntity committee = committeeOf(item);
        return (roles.isSecretary() && servesAsSecretary(committee, user))
                || (roles.isChairperson() && servesAsChair(committee, user));
    }
```
```java
    @Override
    public AgendaItemDTO reassignReviewer(int agiId, ReassignAgendaReviewerRequest request, String user, AgendaAccess access) {
        ApprovalForumAgiAgendaItemEntity item = requireItemForUpdate(agiId);
        if (!canReassignReviewer(agiId, user, access)) {
            throw new IllegalStateException("Only this committee's secretary or chair may reassign an item awaiting review on an open agenda.");
        }
        if (request == null) throw new IllegalStateException("Choose a new reviewer and give a reason for reassignment.");
        requireText(request.getReviewerId(), "Choose the new reviewer from the directory.");
        requireText(request.getReviewerName(), "Choose the new reviewer from the directory.");
        requireText(request.getReason(), "Give a reason for reassigning the reviewer.");
        if (request.getReviewerId().length() > 255 || request.getReviewerName().length() > 255 || request.getReason().length() > 1000)
            throw new IllegalStateException("The reviewer or reason is too long.");
        String newId = request.getReviewerId().trim();
        if (AgendaTeamValidation.sameAccount(newId, item.getReviewAnalystId())) {
            if (!AgendaTeamValidation.sameAccount(request.getExpectedReviewerId(), item.getReviewAnalystId())) return toItemDTO(item, true);
            throw new IllegalStateException("Choose a different review analyst.");
        }
        if (!AgendaTeamValidation.sameAccount(request.getExpectedReviewerId(), item.getReviewAnalystId()))
            throw new IllegalStateException("The assigned reviewer has changed. Refresh the item before trying again.");
        AgendaItemDTO candidate = new AgendaItemDTO();
        candidate.setPrimaryAnalyst(item.getPrimaryAnalyst());
        candidate.setPrimaryAnalystId(item.getPrimaryAnalystId());
        candidate.setReviewAnalyst(request.getReviewerName().trim());
        candidate.setReviewAnalystId(newId);
        candidate.setCreditSponsor(item.getCreditSponsor());
        candidate.setCreditSponsorId(item.getCreditSponsorId());
        candidate.setBuHead(item.getBuHead());
        candidate.setBuHeadId(item.getBuHeadId());
        AgendaTeamValidation.validate(candidate, item.getCreatedBy());
        String from = item.getReviewAnalyst() + " (" + item.getReviewAnalystId() + ")";
        item.setReviewAnalyst(candidate.getReviewAnalyst());
        item.setReviewAnalystId(newId);
        item = agendaRepository.saveItem(item);
        recordAction(agiId, null, "ReassignReviewer", STATUS_SUBMITTED, STATUS_SUBMITTED,
                "Reviewer changed from " + from + " to " + item.getReviewAnalyst() + " (" + newId + "). Reason: " + request.getReason().trim(),
                true, request.getReason().trim(), user);
        return toItemDTO(item, true);
    }
```
```java
    @Override
    public AgendaItemDTO completeReview(int agiId, String comments, String user) {
        ApprovalForumAgiAgendaItemEntity item = requireItemForUpdate(agiId);
        AgendaTeamValidation.requireIndependentReviewer(item, user);
        assertMeetingNotHeld(item.getAgmAgendaMeetingByAgmId());
        assertMeetingNotCancelled(item.getAgmAgendaMeetingByAgmId());
        if (!STATUS_SUBMITTED.equals(item.getItemStatus())) {
            throw new IllegalStateException("Only a submitted item can complete review; resubmission starts a fresh review");
        }
        AgendaTeamValidation.validate(item);
        if (!mandatoryDocumentsAccepted(item)) {
            throw new IllegalStateException("Accept all required document versions before completing the submission review");
        }
        requireDocumentsReviewed(item, "completing the submission review");
        requireQuorumOrOverride(item, "completing the submission review");
        item.setItemStatus(STATUS_REVIEWED);
        item = agendaRepository.saveItem(item);
        recordAction(agiId, null, "Review", STATUS_SUBMITTED, STATUS_REVIEWED, comments, false, null, user);
        AgendaItemDTO saved = toItemDTO(item, true);
        ApprovalForumAgcAgendaCommitteeEntity committee = committeeOf(item);
        try {
            agendaMailService.sendItemReviewedMail(saved, committee == null ? "" :
                    (committee.getChairId() == null ? "" : committee.getChairId()) + ";"
                            + (committee.getMeetingSecretaryId() == null ? "" : committee.getMeetingSecretaryId()));
        } catch (Exception ex) {
            logger.error("Item reviewed mail failed for item {}: {}", agiId, ex.getMessage(), ex);
        }
        return saved;
    }
```
```java
    @Override
    public AgendaItemDTO approveItem(int agiId, String comments, String user) {
        ApprovalForumAgiAgendaItemEntity item = requireItem(agiId);
        AgendaTeamValidation.requireIndependentReviewer(item, user);
        assertMeetingNotHeld(item.getAgmAgendaMeetingByAgmId());
        assertMeetingNotCancelled(item.getAgmAgendaMeetingByAgmId());
        String from = item.getItemStatus();
        if (!STATUS_REVIEWED.equals(from)) {
            throw new IllegalStateException("Complete the independent submission review before this agenda item can be approved (item " + agiId + " is " + from + ")");
        }
        AgendaTeamValidation.validate(item);
        if (!mandatoryDocumentsAccepted(item)) {
            throw new IllegalStateException("Accept all required document versions before approving this agenda item");
        }
        // Documents are checked when the review completes; one uploaded after that sends the item back to
        // Submitted (uploadDocument), so approval only re-checks quorum, which the roster can still change.
        requireQuorumOrOverride(item, "approving this agenda item");
        item.setItemStatus(STATUS_APPROVED);
        if (item.isLateSubmission() && item.getLateApprovedOn() == null) {
            item.setLateApprovedBy(user);
            item.setLateApprovedOn(now());
        }
        item = agendaRepository.saveItem(item);
        // Approval puts the item on the agenda at its booked slot: numbers follow start time.
        renumberAgenda(item.getAgmAgendaMeetingByAgmId());
        recordAction(agiId, null, ACTION_APPROVE, from, STATUS_APPROVED, comments, false, null, user);
        refreshMeetingStatus(item.getAgmAgendaMeetingByAgmId(), user);
        AgendaItemDTO saved = toItemDTO(item, true);
        try {
            agendaMailService.sendItemApprovedMail(saved);
        } catch (Exception ex) {
            logger.error("Item approved mail failed for item {}: {}", agiId, ex.getMessage(), ex);
        }
        return saved;
    }
```
```java
    @Override
    public AgendaItemDTO rejectItem(int agiId, String reason, String user) {
        ApprovalForumAgiAgendaItemEntity item = requireItem(agiId);
        AgendaTeamValidation.requireIndependentReviewer(item, user);
        assertMeetingNotHeld(item.getAgmAgendaMeetingByAgmId());
        requireText(reason, "A reason is required to reject an agenda item");
        String from = item.getItemStatus();
        if (!STATUS_REVIEWED.equals(from)) {
            throw new IllegalStateException("Only a reviewed agenda item can be rejected (item " + agiId + " is " + from + ")");
        }
        cancelItemInvitation(item, reason, user);
        item.setItemStatus(STATUS_REJECTED);
        item = agendaRepository.saveItem(item);
        recordAction(agiId, null, ACTION_REJECT, from, STATUS_REJECTED, reason, false, null, user);
        refreshMeetingStatus(item.getAgmAgendaMeetingByAgmId(), user);
        AgendaItemDTO saved = toItemDTO(item, true);
        try {
            agendaMailService.sendItemRejectedMail(saved, reason);
        } catch (Exception ex) {
            logger.error("Item rejected mail failed for item {}: {}", agiId, ex.getMessage(), ex);
        }
        return saved;
    }
```
```java
    /**
     * Take an item back to the analyst. On a locked agenda this is a material change and is
     * recorded as an authorised override (RULE-009).
     */
    @Override
    public AgendaItemDTO reopenItem(int agiId, String reason, String user) {
        ApprovalForumAgiAgendaItemEntity item = requireItemForUpdate(agiId);
        ApprovalForumAgmAgendaMeetingEntity meeting = item.getAgmAgendaMeetingByAgmId();
        assertMeetingNotHeld(meeting);
        assertMeetingNotCancelled(meeting);
        requireText(reason, "A reason is required to re-open an agenda item");
        String from = item.getItemStatus();
        if (!STATUS_SUBMITTED.equals(from) && !STATUS_REVIEWED.equals(from) && !STATUS_APPROVED.equals(from) && !STATUS_REJECTED.equals(from)) {
            throw new IllegalStateException("Agenda item " + agiId + " is " + from + " and does not need re-opening");
        }
        boolean override = meeting != null && MEETING_LOCKED.equals(meeting.getStatus());
        String to = mandatoryDocumentsPresent(item) ? STATUS_CONFIRMED : STATUS_CAPTURED;
        cancelItemInvitation(item, reason, user);
        boolean wasOnAgenda = STATUS_APPROVED.equals(from);
        if (wasOnAgenda) item.setAgendaNumber(null);
        item.setItemStatus(to);
        item = agendaRepository.saveItem(item);
        if (wasOnAgenda) renumberAgenda(meeting);
        recordAction(agiId, null, ACTION_REOPEN, from, to, reason, override, override ? reason : null, user);
        refreshMeetingStatus(meeting, user);
        return toItemDTO(item, true);
    }
```
```java
    @Override
    public List<AgendaWorkflowActionDTO> getWorkflowActions(int agiId) {
        return agendaRepository.getWorkflowActionsForItem(agiId).stream().map(this::toActionDTO).collect(Collectors.toList());
    }
```
```java
    private ApprovalForumAgiAgendaItemEntity requireItemForUpdate(int agiId) {
        ApprovalForumAgiAgendaItemEntity item = agendaRepository.getItemForUpdate(agiId);
        if (item == null) throw new IllegalArgumentException("Unknown agenda item: " + agiId);
        return item;
    }
```
```java
    private ApprovalForumAgiAgendaItemEntity requireItem(int agiId) {
        ApprovalForumAgiAgendaItemEntity item = agendaRepository.getItem(agiId);
        if (item == null) {
            throw new IllegalArgumentException("Unknown agenda item: " + agiId);
        }
        return item;
    }
```
```java
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
```
```java
    /** RULE-014: every workflow action records actor, timestamp, from/to state and reason. */
    private void recordAction(Integer agiId, Integer agmId, String action, String from, String to, String comments,
                              boolean override, String overrideReason, String user) {
        ApprovalForumAgwAgendaWorkflowActionEntity entity = new ApprovalForumAgwAgendaWorkflowActionEntity();
        entity.setAgiId(agiId);
        entity.setAgmId(agmId);
        entity.setAction(action);
        entity.setFromStatus(from);
        entity.setToStatus(to);
        entity.setComments(comments);
        entity.setOverrideFlag(override);
        entity.setOverrideReason(overrideReason);
        entity.setCreatedBy(user);
        entity.setCreatedOn(now());
        entity.setActive(true);
        agendaRepository.saveWorkflowAction(entity);
    }
```
```java
    /** Reviewer audience for a submission: the review analyst on the item plus the committee secretary. */
    private String reviewerEmails(ApprovalForumAgiAgendaItemEntity item) {
        Set<String> ids = new LinkedHashSet<>();
        if (!isBlank(item.getReviewAnalystId())) {
            ids.add(item.getReviewAnalystId().trim());
        }
        ApprovalForumAgcAgendaCommitteeEntity committee = committeeOf(item);
        if (committee != null && !isBlank(committee.getMeetingSecretaryId())) {
            ids.add(committee.getMeetingSecretaryId().trim());
        }
        return String.join(";", ids);
    }
```
```java
    @Override
    public AgendaItemDocumentDTO getDocument(int agidId) {
        ApprovalForumAgidAgendaItemDocumentEntity entity = agendaRepository.getDocument(agidId);
        return entity == null ? null : toDocumentDTO(entity);
    }
```
```java
    @Override
    public byte[] getDocumentData(int agidId) {
        ApprovalForumAgidAgendaItemDocumentEntity entity = agendaRepository.getDocument(agidId);
        return entity == null ? null : entity.getFileData();
    }
```
```java
    @Override
    public AgendaItemDTO removeItem(int agiId, String user, String reason) {
        ApprovalForumAgiAgendaItemEntity item = agendaRepository.getItem(agiId);
        if (item == null) {
            throw new IllegalArgumentException("Unknown agenda item: " + agiId);
        }
        assertMeetingNotHeld(item.getAgmAgendaMeetingByAgmId());
        String from = item.getItemStatus();
        cancelItemInvitation(item, reason, user);
        boolean wasOnAgenda = STATUS_APPROVED.equals(from);
        if (wasOnAgenda) item.setAgendaNumber(null);
        item.setItemStatus(STATUS_REMOVED);
        item = agendaRepository.saveItem(item);
        if (wasOnAgenda) renumberAgenda(item.getAgmAgendaMeetingByAgmId());
        recordAction(agiId, null, ACTION_REMOVE, from, STATUS_REMOVED, reason, false, null, user);
        refreshMeetingStatus(item.getAgmAgendaMeetingByAgmId(), user);
        AgendaItemDTO saved = toItemDTO(item, false);
        try {
            agendaMailService.sendItemRemovedMail(saved);
        } catch (Exception ex) {
            logger.error("Item removed mail failed for item {}: {}", agiId, ex.getMessage(), ex);
        }
        return saved;
    }
```
```java
    private String formatTime(LocalTime time) {
        return String.format("%02d:%02d", time.getHour(), time.getMinute());
    }
```
```java
    @Override
    public AgendaMeetingDTO sendInvitation(int agmId, String user) {
        return deliverInvitation(agmId, user, false);
    }
```
```java
    @Override
    public AgendaMeetingDTO sendInvitationUpdate(int agmId, String user) {
        return deliverInvitation(agmId, user, true);
    }
```
```java
    /**
     * BR-013: one calendar event per approved item, inviting that item's participants and the
     * committee's standing roles (chair, alternate chair, secretary, minute taker, administrator) for
     * its slot with its paper. Nobody gets a second, agenda-only invitation: the standing roles open
     * the agenda in the system. Each event is sent, updated or left alone on its own; the answer
     * carries the outcome per invitation. Nothing is recorded as sent unless Graph confirmed it.
     */
    private AgendaMeetingDTO deliverInvitation(int agmId, String user, boolean update) {
        ApprovalForumAgmAgendaMeetingEntity meeting = agendaRepository.getMeetingForUpdate(agmId);
        if (meeting == null) throw new IllegalArgumentException("Unknown meeting: " + agmId);
        assertMeetingNotHeld(meeting);
        assertMeetingNotCancelled(meeting);
        List<ApprovalForumAgiAgendaItemEntity> items = agendaRepository.getItemsForMeeting(agmId);
        boolean anythingSent = !isBlank(meeting.getGraphEventId());
        for (ApprovalForumAgiAgendaItemEntity item : items) anythingSent |= !isBlank(item.getGraphEventId());
        if (update && !anythingSent) throw new IllegalStateException("Send the invitations before sending an update.");
        AgendaMeetingDTO current = toMeetingDTO(meeting, true);
        // Repeated clicks on a completed action do not notify anyone again.
        if (current.isInvitationsSent() && !current.isInvitationNeedsUpdate()) return current;

        List<ApprovalForumAgiAgendaItemEntity> approved = approvedItems(items);
        boolean anyone = false;
        for (ApprovalForumAgiAgendaItemEntity item : approved) anyone |= !itemAttendees(item).isEmpty();
        if (!anyone) throw new IllegalStateException("Add attendees with email addresses before sending the invitations.");
        if (!calendarService.isConfigured()) {
            logger.error("Calendar invitation failed for meeting {}: calendar service is unavailable", agmId);
            throw new IllegalStateException(INVITATION_FAILURE);
        }

        List<AgendaInvitationResultDTO> results = new ArrayList<>();
        int delivered = 0;
        int failed = 0;
        for (ApprovalForumAgiAgendaItemEntity item : approved) {
            String label = itemLabel(item);
            List<String> attendees = itemAttendees(item);
            if (attendees.isEmpty()) {
                results.add(new AgendaInvitationResultDTO(item.getAgiId(), label, AgendaInvitationResultDTO.SKIPPED, "No participants with email addresses."));
                continue;
            }
            String snapshot = itemSnapshot(item);
            boolean itemSent = !isBlank(item.getGraphEventId());
            if (itemSent && snapshot.equals(item.getInvitationSnapshot())) {
                results.add(new AgendaInvitationResultDTO(item.getAgiId(), label, AgendaInvitationResultDTO.UNCHANGED, "Participants already have the latest details."));
                continue;
            }
            AgendaCalendarService.CalendarEvent event = deliver(itemEvent(meeting, item, attendees), "item " + item.getAgiId());
            if (event == null) {
                failed++;
                results.add(new AgendaInvitationResultDTO(item.getAgiId(), label, AgendaInvitationResultDTO.FAILED, "The calendar invitation could not be sent. Try again."));
                continue;
            }
            item.setGraphEventId(event.getEventId());
            if (!isBlank(event.getJoinUrl())) item.setTeamsJoinUrl(event.getJoinUrl());
            item.setInvitationSnapshot(snapshot);
            item.setInvitationSentOn(now());
            item.setInvitationSentBy(user);
            agendaRepository.saveItem(item);
            recordAction(item.getAgiId(), null, itemSent ? ACTION_INVITATION_UPDATED : ACTION_INVITATION_SENT, item.getItemStatus(), item.getItemStatus(),
                    (itemSent ? "Updated calendar invitation sent to " : "Calendar invitation sent to ") + attendees.size() + " participant(s)", false, null, user);
            delivered++;
            results.add(new AgendaInvitationResultDTO(item.getAgiId(), label, itemSent ? AgendaInvitationResultDTO.UPDATED : AgendaInvitationResultDTO.SENT,
                    attendees.size() + " participant(s) invited for " + slotOf(item) + "."));
        }

        if (delivered == 0 && failed > 0) {
            // Nothing went out, so nothing is recorded: the caller sees one failure to retry.
            throw new IllegalStateException(INVITATION_FAILURE);
        }
        AgendaMeetingDTO answer = toMeetingDTO(meeting, true);
        answer.setInvitationResults(results);
        return answer;
    }
```
```java
    /** One Graph call; null means not sent (the client already logged why). */
    private AgendaCalendarService.CalendarEvent deliver(AgendaCalendarService.CalendarEventRequest request, String what) {
        try {
            AgendaCalendarService.CalendarEvent event = calendarService.createOrUpdateEvent(request);
            if (event == null || isBlank(event.getEventId())) {
                logger.error("Calendar invitation failed for {}: calendar service returned no event", what);
                return null;
            }
            return event;
        } catch (Exception ex) {
            logger.error("Calendar invitation failed for {}: {}", what, ex.getMessage(), ex);
            return null;
        }
    }
```
```java
    private List<ApprovalForumAgiAgendaItemEntity> approvedItems(List<ApprovalForumAgiAgendaItemEntity> items) {
        return items.stream().filter(i -> STATUS_APPROVED.equals(i.getItemStatus()))
                .sorted(slotOrder()).collect(Collectors.toList());
    }
```
```java
    /** Start time first, then capture order; unslotted items last. */
    private Comparator<ApprovalForumAgiAgendaItemEntity> slotOrder() {
        return Comparator
                .comparing((ApprovalForumAgiAgendaItemEntity i) -> {
                    Integer start = toSlotMinutes(i.getStartTime());
                    return start == null ? Integer.MAX_VALUE : start;
                })
                .thenComparing(i -> i.getCreatedOn() == null ? new Timestamp(0) : i.getCreatedOn())
                .thenComparingInt(ApprovalForumAgiAgendaItemEntity::getAgiId);
    }
```
```java
    /**
     * Agenda numbers follow the approved slots: <levelDigit>.<sequence> in start-time order (1.1, 1.2
     * under L1; 2.1 under L2), given when an item is approved and kept dense when one leaves the
     * agenda. Items not yet approved stay unnumbered.
     */
    private void renumberAgenda(ApprovalForumAgmAgendaMeetingEntity meeting) {
        if (meeting == null) return;
        ApprovalForumAgcAgendaCommitteeEntity committee = meeting.getAgcAgendaCommitteeByAgcId();
        String level = committee == null ? null : committee.getMandateLevel();
        String group = level == null ? "1" : level.replaceAll("\\D", "");
        if (group.isEmpty()) group = "1";
        int sequence = 1;
        for (ApprovalForumAgiAgendaItemEntity item : approvedItems(agendaRepository.getItemsForMeeting(meeting.getAgmId()))) {
            String number = group + "." + sequence++;
            if (!number.equals(item.getAgendaNumber())) {
                item.setAgendaNumber(number);
                agendaRepository.saveItem(item);
            }
        }
    }
```
```java
    /** An item leaving the agenda takes its invitation with it; a failure keeps the item where it was. */
    private void cancelItemInvitation(ApprovalForumAgiAgendaItemEntity item, String reason, String user) {
        if (isBlank(item.getGraphEventId())) return;
        try {
            calendarService.cancelEvent(item.getGraphEventId(), reason);
        } catch (Exception ex) {
            logger.error("Calendar cancellation failed for item {}", item.getAgiId(), ex);
            throw new IllegalStateException("The item's calendar invitation could not be cancelled, so the item stays as it is. Try again, or contact support if the problem continues.");
        }
        clearItemInvitation(item);
        recordAction(item.getAgiId(), null, ACTION_INVITATION_CANCELLED, item.getItemStatus(), item.getItemStatus(),
                "Calendar invitation cancelled" + (isBlank(reason) ? "" : ": " + reason.trim()), false, null, user);
    }
```
```java
    private void clearItemInvitation(ApprovalForumAgiAgendaItemEntity item) {
        item.setGraphEventId(null);
        item.setTeamsJoinUrl(null);
        item.setInvitationSnapshot(null);
        item.setInvitationSentOn(null);
        item.setInvitationSentBy(null);
    }
```
```java
    /**
     * Every approved item that has people to invite holds a sent event, and at least one went out.
     */
    private boolean invitationsSent(ApprovalForumAgmAgendaMeetingEntity meeting, List<ApprovalForumAgiAgendaItemEntity> items) {
        boolean anythingSent = !isBlank(meeting.getGraphEventId());
        for (ApprovalForumAgiAgendaItemEntity item : approvedItems(items)) {
            boolean sent = !isBlank(item.getGraphEventId());
            anythingSent |= sent;
            if (!sent && !itemAttendees(item).isEmpty()) return false;
        }
        return anythingSent;
    }
```
```java
    /** A sent invitation whose slot, people, details or paper changed since, or a newly approved item still to invite. */
    private boolean invitationNeedsUpdate(ApprovalForumAgmAgendaMeetingEntity meeting, List<ApprovalForumAgiAgendaItemEntity> items) {
        boolean anythingSent = !isBlank(meeting.getGraphEventId());
        for (ApprovalForumAgiAgendaItemEntity item : items) anythingSent |= !isBlank(item.getGraphEventId());
        if (!anythingSent) return false;
        List<ApprovalForumAgiAgendaItemEntity> approved = approvedItems(items);
        for (ApprovalForumAgiAgendaItemEntity item : approved) {
            if (itemAttendees(item).isEmpty()) continue;
            if (isBlank(item.getGraphEventId()) || !itemSnapshot(item).equals(item.getInvitationSnapshot())) return true;
        }
        return false;
    }
```
```java
    /**
     * Who is invited to the item: its participants (AGP, or the legacy roster), the attendee emails
     * captured on it, and the committee's standing roles, who sit through every slot.
     */
    private List<String> itemAttendees(ApprovalForumAgiAgendaItemEntity item) {
        Set<String> ids = new LinkedHashSet<>();
        for (ApprovalForumAgpAgendaParticipantEntity participant : effectiveParticipants(item)) {
            String address = !isBlank(participant.getEmail()) ? participant.getEmail() : participant.getPersonId();
            if (!isBlank(address)) ids.add(address.trim());
        }
        if (!isBlank(item.getAttendeeEmails())) {
            for (String email : item.getAttendeeEmails().split(";")) if (!isBlank(email)) ids.add(email.trim());
        }
        ids.addAll(standingIds(item.getAgmAgendaMeetingByAgmId()));
        return resolveAddresses(ids);
    }
```
```java
    /** The committee's standing roles: chair, alternate chair, meeting secretary, minute taker and administrator. */
    private Set<String> standingIds(ApprovalForumAgmAgendaMeetingEntity meeting) {
        Set<String> ids = new LinkedHashSet<>();
        ApprovalForumAgcAgendaCommitteeEntity committee = meeting == null ? null : meeting.getAgcAgendaCommitteeByAgcId();
        if (committee == null) return ids;
        for (String id : new String[] { committee.getChairId(), committee.getAltChairId(), committee.getMeetingSecretaryId(),
                committee.getMinuteTakerId(), committee.getAdministratorId() }) {
            if (!isBlank(id)) ids.add(id.trim());
        }
        return ids;
    }
```
```java
    /** Mail addresses pass through; user ids are looked up in AD (the id itself when AD has none). */
    private List<String> resolveAddresses(Set<String> ids) {
        Set<String> emails = new LinkedHashSet<>();
        Set<String> lookups = new LinkedHashSet<>();
        for (String id : ids) {
            if (id.contains("@")) emails.add(id.toLowerCase(Locale.ENGLISH)); else lookups.add(id);
        }
        if (!lookups.isEmpty()) {
            String resolved = null;
            try {
                resolved = agendaMailService.resolveEmails(String.join(";", lookups));
            } catch (Exception ex) {
                logger.warn("AD email lookup failed: {}", ex.getMessage());
            }
            for (String email : (isBlank(resolved) ? String.join(";", lookups) : resolved).split(";")) {
                if (!isBlank(email)) emails.add(email.trim().toLowerCase(Locale.ENGLISH));
            }
        }
        return new ArrayList<>(emails);
    }
```
```java
    private String itemLabel(ApprovalForumAgiAgendaItemEntity item) {
        return (isBlank(item.getAgendaNumber()) ? "" : item.getAgendaNumber() + " ")
                + (item.getCounterpartyName() == null ? "Item " + item.getAgiId() : item.getCounterpartyName());
    }
```
```java
    private String slotOf(ApprovalForumAgiAgendaItemEntity item) {
        if (isBlank(item.getStartTime())) return "the meeting";
        return item.getStartTime() + (isBlank(item.getEndTime()) ? "" : " - " + item.getEndTime());
    }
```
```java
    /** The item's slot; without booked times it is the meeting start and its estimated minutes. */
    private String[] itemTimes(ApprovalForumAgmAgendaMeetingEntity meeting, ApprovalForumAgiAgendaItemEntity item) {
        String start = isBlank(item.getStartTime()) ? meeting.getStartTime() : item.getStartTime();
        String end = item.getEndTime();
        Integer startMinutes = toSlotMinutes(start);
        if (isBlank(end) && startMinutes != null && item.getEstimatedMinutes() != null && item.getEstimatedMinutes() > 0) {
            int total = Math.min(23 * 60 + 59, startMinutes + item.getEstimatedMinutes());
            end = String.format(Locale.ENGLISH, "%02d:%02d", total / 60, total % 60);
        }
        return new String[] { start, end };
    }
```
```java
    private AgendaCalendarService.CalendarEventRequest itemEvent(ApprovalForumAgmAgendaMeetingEntity meeting,
                                                                 ApprovalForumAgiAgendaItemEntity item, List<String> attendees) {
        ApprovalForumAgcAgendaCommitteeEntity committee = meeting.getAgcAgendaCommitteeByAgcId();
        String[] times = itemTimes(meeting, item);
        List<AgendaCalendarService.Attachment> papers = new ArrayList<>();
        for (MeetingPapers.Paper paper : MeetingPapers.creditPapers(agendaRepository, item.getAgiId())) {
            papers.add(new AgendaCalendarService.Attachment(paper.getFileName(), paper.getData()));
        }
        return new AgendaCalendarService.CalendarEventRequest()
                .setKey("item:" + item.getAgiId())
                .setExistingEventId(item.getGraphEventId())
                .setSubject(committeeTitle(committee) + " - " + itemLabel(item))
                .setDate(meeting.getMeetingDate())
                .setStartTime(times[0])
                .setEndTime(times[1])
                .setVenue(meeting.getVenue())
                .setHeldVia(meeting.getHeldVia())
                .setLink("/agenda/item/" + item.getAgiId())
                .setCancelledOn(meeting.getCancelledOn())
                .setAttendees(attendees)
                .setHtml(itemHtml(meeting, item, !papers.isEmpty()))
                .setAttachments(papers);
    }
```
```java
    private String committeeTitle(ApprovalForumAgcAgendaCommitteeEntity committee) {
        if (committee == null) return "Credit Committee";
        return committee.getCommitteeName() + (isBlank(committee.getMandateLevel()) ? "" : " " + committee.getMandateLevel());
    }
```
```java
    private String dateOf(ApprovalForumAgmAgendaMeetingEntity meeting) {
        return meeting.getMeetingDate() == null ? null
                : new java.text.SimpleDateFormat("EEEE d MMM yyyy", Locale.ENGLISH).format(meeting.getMeetingDate());
    }
```
```java
    /** Compare the item's invitation content, people and paper versions without hashing PDF bytes. */
    private String itemSnapshot(ApprovalForumAgiAgendaItemEntity item) {
        ApprovalForumAgmAgendaMeetingEntity meeting = item.getAgmAgendaMeetingByAgmId();
        StringBuilder content = new StringBuilder();
        if (meeting != null) {
            content.append(committeeTitle(meeting.getAgcAgendaCommitteeByAgcId())).append('|')
                    .append(String.join("-", nullSafe(itemTimes(meeting, item)))).append('|')
                    .append(itemHtml(meeting, item, false)).append('|');
        }
        content.append(String.join(";", itemAttendees(item).stream().sorted().collect(Collectors.toList())));
        agendaRepository.getDocumentsForItem(item.getAgiId()).stream()
                .filter(doc -> doc.isActive() && DOC_TYPE_CREDIT_PAPER.equalsIgnoreCase(doc.getDocType())
                        && !DOC_SUPERSEDED.equalsIgnoreCase(doc.getValidationStatus()))
                .sorted(Comparator.comparingInt(ApprovalForumAgidAgendaItemDocumentEntity::getAgidId))
                .forEach(doc -> content.append('|').append(doc.getAgidId()).append(':').append(doc.getVersion()).append(':').append(doc.getFileName()));
        return sha256(content.toString());
    }
```
```java
    private String[] nullSafe(String[] values) {
        String[] out = new String[values.length];
        for (int i = 0; i < values.length; i++) out[i] = values[i] == null ? "" : values[i];
        return out;
    }
```
```java
    private String sha256(String content) {
        try {
            byte[] digest = java.security.MessageDigest.getInstance("SHA-256")
                    .digest(content.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte value : digest) hex.append(String.format(Locale.ENGLISH, "%02x", value & 0xff));
            return hex.toString();
        } catch (java.security.NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Unable to compare invitation changes", ex);
        }
    }
```
```java
    /**
     * The item's invitation body: the sitting it belongs to, then this item alone with its deal, team
     * and participants. Nothing about the other items on the agenda.
     */
    private String itemHtml(ApprovalForumAgmAgendaMeetingEntity meeting, ApprovalForumAgiAgendaItemEntity entity, boolean paperAttached) {
        AgendaItemDTO item = mapItem(entity, false);
        List<AgendaParticipantDTO> participants = effectiveParticipants(entity).stream().map(this::toParticipantDTO).collect(Collectors.toList());
        String[] times = itemTimes(meeting, entity);
        List<String> people = new ArrayList<>();
        for (AgendaParticipantDTO participant : participants) {
            people.add(participant.getPersonName()
                    + (isBlank(participant.getCommitteeRole()) ? "" : " (" + participant.getCommitteeRole() + ")"));
        }
        String purpose = item.getPurposeOfSubmission() == null ? null
                : item.getPurposeOfSubmission() + (isBlank(item.getPurposeDetails()) ? "" : ": " + item.getPurposeDetails());
        String minutes = item.getEstimatedMinutes() == null ? null : item.getEstimatedMinutes() + " mins";
        String slot = times[0] == null ? null : times[0] + (times[1] == null ? "" : " - " + times[1]) + " SAST";
        StringBuilder sb = new StringBuilder(InvitationStyle.details(new String[][]{
                {"Date", dateOf(meeting)},
                {"Your slot", slot},
                {"Held via", meeting.getHeldVia()},
                {"Venue", meeting.getVenue()},
                {"Chairperson", isBlank(item.getChair()) ? chairOf(meeting, participants) : item.getChair()},
                {"Agenda number", item.getAgendaNumber()}}));
        sb.append(InvitationStyle.item(item.getCounterpartyName() == null ? "" : item.getCounterpartyName(),
                minutes,
                InvitationStyle.details(new String[][]{
                        {"Purpose of submission", purpose},
                        {"Business unit / segment", item.getBusinessUnit()},
                        {"Rating", item.getRatingBand()},
                        {"DCP (ZAR)", item.getDcpZar() == null ? null : String.format(Locale.ENGLISH, "%,.2f", item.getDcpZar())},
                        {"Primary analyst", item.getPrimaryAnalyst()},
                        {"Review analyst", item.getReviewAnalyst()},
                        {"Credit sponsor", item.getCreditSponsor()},
                        {"BU head", item.getBuHead()},
                        {"Application type", item.getApplicationType()},
                        {"Number of pages", item.getNumberOfPages() == null ? null : String.valueOf(item.getNumberOfPages())},
                        {"Participants", people.isEmpty() ? null : String.join(", ", people), "wide"},
                        {"Comments and notes", item.getComments(), "wide"}})));
        sb.append(InvitationStyle.note(paperAttached
                ? "The credit paper for this item is attached. This invitation covers this item only; the committee's chairperson and secretary are on every item's invitation."
                : "This invitation covers this item only; the committee's chairperson and secretary are on every item's invitation."));
        return sb.toString();
    }
```
```java
    /** The committee's chair, else the item's Chair participant. */
    private String chairOf(ApprovalForumAgmAgendaMeetingEntity meeting, List<AgendaParticipantDTO> participants) {
        ApprovalForumAgcAgendaCommitteeEntity committee = meeting.getAgcAgendaCommitteeByAgcId();
        if (committee != null && !isBlank(committee.getChair())) return committee.getChair();
        for (AgendaParticipantDTO participant : participants) {
            if ("Chair".equalsIgnoreCase(participant.getCommitteeRole()) && !isBlank(participant.getPersonName())) {
                return participant.getPersonName();
            }
        }
        return null;
    }
```
```java
    @Override
    public int processCutOffs() {
        int removed = 0;
        for (ApprovalForumAgmAgendaMeetingEntity meeting : agendaRepository.getMeetingsPastCutOff(now())) {
            for (ApprovalForumAgiAgendaItemEntity item : agendaRepository.getItemsForMeeting(meeting.getAgmId())) {
                if (STATUS_CAPTURED.equals(item.getItemStatus())) {
                    removeItem(item.getAgiId(), "SYSTEM", "Credit paper not uploaded by the cut-off");
                    removed++;
                }
            }
        }
        logger.info("processCutOffs() removed {} unconfirmed item(s)", removed);
        return removed;
    }
```
```java
    /**
     * Reminders to upload the outstanding credit paper, sent to the analyst(s) at
     * T-2 and T-1 days before the meeting's cut-off (Agenda_Builder_Spec.md section 7).
     * Intended to run once each weekday morning.
     */
    @Override
    public int processReminders() {
        int sent = 0;
        Timestamp from = now();
        Timestamp to = Timestamp.valueOf(from.toLocalDateTime().plusDays(REMINDER_WINDOW_DAYS + 1L));
        LocalDate today = from.toLocalDateTime().toLocalDate();
        for (ApprovalForumAgmAgendaMeetingEntity meeting : agendaRepository.getMeetingsWithCutOffBetween(from, to)) {
            Timestamp cutOff = meeting.getCutOffOn();
            if (cutOff == null) {
                continue;
            }
            long daysToCutOff = ChronoUnit.DAYS.between(today, cutOff.toLocalDateTime().toLocalDate());
            if (daysToCutOff < 1 || daysToCutOff > REMINDER_WINDOW_DAYS) {
                continue;
            }
            for (ApprovalForumAgiAgendaItemEntity item : agendaRepository.getItemsForMeeting(meeting.getAgmId())) {
                if (STATUS_CAPTURED.equals(item.getItemStatus())) {
                    try {
                        agendaMailService.sendItemReminderMail(toItemDTO(item, false), cutOff, (int) daysToCutOff);
                        sent++;
                    } catch (Exception ex) {
                        logger.error("Reminder mail failed for item {}: {}", item.getAgiId(), ex.getMessage(), ex);
                    }
                }
            }
        }
        logger.info("processReminders() sent {} reminder(s)", sent);
        return sent;
    }
```
```java
    @Override
    public List<AgendaNotificationDTO> getNotificationsForItem(int agiId) {
        List<ApprovalForumAgwAgendaWorkflowActionEntity> actions = agendaRepository.getWorkflowActionsForItem(agiId);
        return agendaRepository.getNotificationsForItem(agiId).stream().map(notification -> {
            AgendaNotificationDTO dto = toNotificationDTO(notification);
            String type = notification.getNotificationType();
            if (STATUS_RETURNED.equals(type) || STATUS_REJECTED.equals(type)) {
                dto.setMessage(STATUS_RETURNED.equals(type)
                        ? "Make the requested corrections, upload a new PDF version if the paper changed, and submit the item for review again."
                        : "The agenda item was rejected. Review the recorded reason and contact the meeting secretary about the next steps.");
                // Notification history predates a foreign key to Workflow. Only associate a nearby
                // recorded decision; never show a reason from a different, older return cycle.
                if (notification.getSentOn() != null) {
                    long recorded = notification.getSentOn().getTime();
                    actions.stream().filter(action -> action.isActive() && type.equals(action.getToStatus())
                                    && action.getCreatedOn() != null
                                    && action.getCreatedOn().getTime() <= recorded + 1000L
                                    && recorded - action.getCreatedOn().getTime() <= 120000L)
                            .min(Comparator.comparingLong(action -> Math.abs(recorded - action.getCreatedOn().getTime())))
                            .ifPresent(action -> {
                                dto.setReason(action.getComments());
                                dto.setActionBy(action.getCreatedBy());
                                dto.setWorkflowActionId(action.getAgwId());
                            });
                }
            }
            return dto;
        }).collect(Collectors.toList());
    }
```
```java
    private AgendaNotificationDTO toNotificationDTO(ApprovalForumAgnAgendaNotificationEntity entity) {
        AgendaNotificationDTO dto = new AgendaNotificationDTO();
        dto.setAgnId(entity.getAgnId());
        dto.setAgiId(entity.getAgiId());
        dto.setAgmId(entity.getAgmId());
        dto.setNotificationType(entity.getNotificationType());
        dto.setRecipients(entity.getRecipients());
        dto.setSubject(entity.getSubject());
        dto.setStatus(entity.getStatus());
        dto.setErrorMessage(entity.getErrorMessage());
        dto.setSentOn(entity.getSentOn());
        return dto;
    }
```
```java
    // Distinct attendee e-mails captured across a meeting's active items, for the invite mails.
    private String collectAttendeeEmails(int agmId) {
        Set<String> emails = new LinkedHashSet<>();
        for (ApprovalForumAgiAgendaItemEntity item : agendaRepository.getItemsForMeeting(agmId)) {
            if (STATUS_REMOVED.equals(item.getItemStatus()) || item.getAttendeeEmails() == null) {
                continue;
            }
            for (String email : item.getAttendeeEmails().split(";")) {
                if (email != null && !email.trim().isEmpty()) {
                    emails.add(email.trim());
                }
            }
        }
        return String.join(";", emails);
    }
```
```java
    @Override
    public AgendaPostMeetingDTO getPostMeeting(int agiId) {
        ApprovalForumAgpmAgendaPostMeetingEntity entity = agendaRepository.getPostMeetingForItem(agiId);
        return entity == null ? null : toPostMeetingDTO(entity);
    }
```
```java
    @Override
    public AgendaPostMeetingDTO savePostMeeting(AgendaPostMeetingDTO dto, String user) {
        ApprovalForumAgiAgendaItemEntity item = agendaRepository.getItem(dto.getAgiId());
        if (item == null) {
            throw new IllegalArgumentException("Unknown agenda item: " + dto.getAgiId());
        }
        assertMeetingHeld(item.getAgmAgendaMeetingByAgmId());

        ApprovalForumAgpmAgendaPostMeetingEntity entity = agendaRepository.getPostMeetingForItem(dto.getAgiId());
        if (entity != null && entity.isLocked()) {
            throw new IllegalStateException("Post-meeting record for item " + dto.getAgiId()
                    + " is locked after sign-off - the chairperson or secretary must unlock it before further edits");
        }
        if (entity == null) {
            entity = new ApprovalForumAgpmAgendaPostMeetingEntity();
            entity.setAgiAgendaItemByAgiId(item);
            entity.setCreatedBy(user);
            entity.setCreatedOn(now());
            entity.setActive(true);
        }
        entity.setActualPages(dto.getActualPages());
        entity.setActualMinutes(dto.getActualMinutes());
        entity.setDecision(dto.getDecision());
        entity.setCreditConditions(dto.getCreditConditions());
        entity.setAttendeesPresent(dto.getAttendeesPresent());
        entity.setMinuteTaker(dto.getMinuteTaker());
        entity.setScribe(dto.getScribe());
        entity.setAdministrator(dto.getAdministrator());
        // A sign-off is recorded as the caller, at the server's time, the first time one is sent. The
        // names and times in the request are never stored, and a recorded sign-off is never overwritten.
        if (dto.getAnalystSignOffOn() != null && entity.getAnalystSignOffOn() == null) {
            entity.setAnalystSignOffBy(user);
            entity.setAnalystSignOffOn(now());
        }
        if (dto.getChairSignOffOn() != null && entity.getChairSignOffOn() == null) {
            entity.setChairSignOffBy(user);
            entity.setChairSignOffOn(now());
        }
        entity.setDocStashOutputId(dto.getDocStashOutputId());
        entity.setActualRating(dto.getActualRating());
        entity.setActualPurpose(dto.getActualPurpose());
        entity.setActualDcp(dto.getActualDcp());
        entity.setDateOfCc(dto.getDateOfCc());
        entity.setDecisionType(dto.getDecisionType());
        entity.setDecisionDate(dto.getDecisionDate() != null ? dto.getDecisionDate()
                : (dto.getDecisionType() != null && entity.getDecisionDate() == null ? now() : entity.getDecisionDate()));

        // Chair sign-off locks the record from further edits; the chairperson or secretary unlocks it.
        if (entity.getChairSignOffOn() != null && !entity.isLocked()) {
            entity.setLocked(true);
            entity.setLockedBy(user);
            entity.setLockedOn(now());
        }
        return toPostMeetingDTO(agendaRepository.savePostMeeting(entity));
    }
```
```java
    @Override
    public AgendaMeetingDTO markMeetingHeld(int agmId, String user) {
        return markMeetingHeld(agmId, null, null, null, user);
    }
```
```java
    @Override
    public AgendaMeetingDTO markMeetingHeld(int agmId, String actualStartTime, String actualEndTime, Boolean quorumAchieved, String user) {
        ApprovalForumAgmAgendaMeetingEntity meeting = agendaRepository.getMeeting(agmId);
        if (meeting == null) {
            throw new IllegalArgumentException("Unknown meeting: " + agmId);
        }
        assertMeetingNotCancelled(meeting);
        if (MEETING_HELD.equals(meeting.getStatus()) || MEETING_CLOSED.equals(meeting.getStatus())) {
            throw new IllegalStateException("Meeting " + agmId + " has already been marked Held");
        }
        if (!sittingEnded(meeting)) {
            throw new IllegalStateException("Meeting " + agmId + " cannot be marked Held before its scheduled end"
                    + (isBlank(meeting.getEndTime()) ? "" : " (" + meeting.getEndTime() + ")"));
        }
        String from = meeting.getStatus();
        meeting.setStatus(MEETING_HELD);
        if (actualStartTime != null) {
            meeting.setActualStartTime(actualStartTime);
        }
        if (actualEndTime != null) {
            meeting.setActualEndTime(actualEndTime);
        }
        meeting.setQuorumAchieved(quorumAchieved != null ? quorumAchieved : meetingQuorumAchieved(agmId));
        meeting = agendaRepository.saveMeeting(meeting);
        recordAction(null, agmId, ACTION_HELD, from, MEETING_HELD,
                "Quorum achieved: " + meeting.getQuorumAchieved(), false, null, user);
        return toMeetingDTO(meeting, true);
    }
```
```java
    /** The sitting has ended once its date and scheduled end time (else its start time, else the day) have passed. */
    private boolean sittingEnded(ApprovalForumAgmAgendaMeetingEntity meeting) {
        if (meeting.getMeetingDate() == null) return true;
        LocalDate date = meeting.getMeetingDate().toLocalDateTime().toLocalDate();
        String time = !isBlank(meeting.getEndTime()) ? meeting.getEndTime() : meeting.getStartTime();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        if (!isBlank(time)) {
            try {
                end = date.atTime(LocalTime.parse(time.trim()));
            } catch (java.time.format.DateTimeParseException ignored) {
                // An unparseable time falls back to the end of the day.
            }
        }
        return !end.isAfter(now().toLocalDateTime());
    }
```
```java
    /** Derived quorum outcome for a meeting: every approved item's roster met its committee quorum. */
    private Boolean meetingQuorumAchieved(int agmId) {
        boolean any = false;
        for (ApprovalForumAgiAgendaItemEntity item : agendaRepository.getItemsForMeeting(agmId)) {
            if (STATUS_APPROVED.equals(item.getItemStatus())) {
                any = true;
                if (!evaluateQuorum(item).isMet() && item.getQuorumOverrideReason() == null) {
                    return false;
                }
            }
        }
        return any ? Boolean.TRUE : null;
    }
```

### BRS alignment: close, re-open and records (BR-019, BR-020, RULE-015)

```java
    @Override
    public AgendaMeetingDTO closeMeeting(int agmId, String user) {
        ApprovalForumAgmAgendaMeetingEntity meeting = agendaRepository.getMeeting(agmId);
        if (meeting == null) {
            throw new IllegalArgumentException("Unknown meeting: " + agmId);
        }
        if (!MEETING_HELD.equals(meeting.getStatus())) {
            throw new IllegalStateException("Meeting " + agmId + " must be Held before it can be closed");
        }
        List<String> outstanding = new ArrayList<>();
        for (ApprovalForumAgiAgendaItemEntity item : agendaRepository.getItemsForMeeting(agmId)) {
            if (!STATUS_APPROVED.equals(item.getItemStatus())) {
                continue;
            }
            ApprovalForumAgpmAgendaPostMeetingEntity pm = agendaRepository.getPostMeetingForItem(item.getAgiId());
            if (pm == null || pm.getChairSignOffOn() == null || isBlank(pm.getDecision()) && isBlank(pm.getDecisionType())) {
                outstanding.add(item.getCounterpartyName());
            }
        }
        if (!outstanding.isEmpty()) {
            throw new IllegalStateException("Cannot close - decision and chair sign-off outstanding for: "
                    + String.join(", ", outstanding));
        }
        meeting.setStatus(MEETING_CLOSED);
        meeting.setClosedBy(user);
        meeting.setClosedOn(now());
        meeting = agendaRepository.saveMeeting(meeting);
        recordAction(null, agmId, ACTION_CLOSE, MEETING_HELD, MEETING_CLOSED, null, false, null, user);
        AgendaMeetingDTO saved = toMeetingDTO(meeting, true);
        try {
            agendaMailService.sendMeetingClosedMail(saved, collectAttendeeEmails(agmId));
        } catch (Exception ex) {
            logger.error("Meeting closed mail failed for meeting {}: {}", agmId, ex.getMessage(), ex);
        }
        return saved;
    }
```
```java
    /** RULE-015: a closed record only re-opens through an authorised, audited correction. */
    @Override
    public AgendaMeetingDTO reopenMeeting(int agmId, String reason, String user) {
        ApprovalForumAgmAgendaMeetingEntity meeting = agendaRepository.getMeeting(agmId);
        if (meeting == null) {
            throw new IllegalArgumentException("Unknown meeting: " + agmId);
        }
        if (!MEETING_CLOSED.equals(meeting.getStatus())) {
            throw new IllegalStateException("Meeting " + agmId + " is not closed");
        }
        requireText(reason, "A correction reason is required to re-open a closed meeting record");
        meeting.setStatus(MEETING_HELD);
        meeting.setClosedBy(null);
        meeting.setClosedOn(null);
        meeting = agendaRepository.saveMeeting(meeting);
        recordAction(null, agmId, ACTION_REOPEN, MEETING_CLOSED, MEETING_HELD, reason, true, reason, user);
        return toMeetingDTO(meeting, true);
    }
```
```java
    @Override
    public List<AgendaMeetingRecordDTO> getMeetingRecords(int agmId) {
        return agendaRepository.getRecordsForMeeting(agmId).stream().map(this::toRecordDTO).collect(Collectors.toList());
    }
```
```java
    @Override
    public AgendaMeetingRecordDTO addMeetingRecord(AgendaMeetingRecordDTO dto, String user) {
        ApprovalForumAgmAgendaMeetingEntity meeting = agendaRepository.getMeeting(dto.getAgmId());
        if (meeting == null) {
            throw new IllegalArgumentException("Unknown meeting: " + dto.getAgmId());
        }
        requireText(dto.getRecordType(), "Record type is required");
        requireText(dto.getName(), "Record name is required");
        requireText(dto.getLocation(), "Record location (URL or repository reference) is required");
        ApprovalForumAgmrAgendaMeetingRecordEntity entity = new ApprovalForumAgmrAgendaMeetingRecordEntity();
        entity.setAgmAgendaMeetingByAgmId(meeting);
        entity.setRecordType(dto.getRecordType().trim());
        entity.setName(dto.getName().trim());
        entity.setLocation(dto.getLocation().trim());
        entity.setCreatedBy(user);
        entity.setCreatedOn(now());
        entity.setActive(true);
        return toRecordDTO(agendaRepository.saveRecord(entity));
    }
```

### BRS alignment: participants & quorum (BR-008, BR-009, RULE-005, RULE-006)

```java
    @Override
    public List<AgendaParticipantDTO> getParticipants(int agiId) {
        return effectiveParticipants(requireItem(agiId)).stream().map(this::toParticipantDTO).collect(Collectors.toList());
    }
```
```java
    @Override
    public List<AgendaParticipantDTO> saveParticipants(int agiId, List<AgendaParticipantDTO> participants, String user) {
        ApprovalForumAgiAgendaItemEntity item = requireItem(agiId);
        ApprovalForumAgmAgendaMeetingEntity meeting = item.getAgmAgendaMeetingByAgmId();
        // Before the meeting the roster is editable (unless locked); after it only actual
        // attendance may be captured, and only while the record is not closed.
        boolean held = meeting != null && (MEETING_HELD.equals(meeting.getStatus()));
        if (meeting != null && MEETING_CLOSED.equals(meeting.getStatus())) {
            throw new IllegalStateException("Meeting " + meeting.getAgmId() + " is closed - participants are final");
        }
        if (held) {
            List<ApprovalForumAgpAgendaParticipantEntity> existing = effectiveParticipants(item);
            for (AgendaParticipantDTO dto : participants) {
                for (ApprovalForumAgpAgendaParticipantEntity e : existing) {
                    if (e.getAgpId() == dto.getAgpId() && e.getAgpId() != 0) {
                        e.setActualAttendance(dto.getActualAttendance());
                        agendaRepository.saveParticipant(e);
                    }
                }
            }
            return getParticipants(agiId);
        }
        assertMeetingNotLocked(meeting);
        assertMeetingNotCancelled(meeting);
        replaceParticipants(item, participants, user);
        return getParticipants(agiId);
    }
```
```java
    private void replaceParticipants(ApprovalForumAgiAgendaItemEntity item, List<AgendaParticipantDTO> participants, String user) {
        for (ApprovalForumAgpAgendaParticipantEntity existing : agendaRepository.getParticipantsForItem(item.getAgiId())) {
            existing.setActive(false);
            agendaRepository.saveParticipant(existing);
        }
        for (AgendaParticipantDTO dto : participants) {
            if (isBlank(dto.getPersonName()) || isBlank(dto.getCommitteeRole())) {
                continue;
            }
            ApprovalForumAgpAgendaParticipantEntity entity = new ApprovalForumAgpAgendaParticipantEntity();
            entity.setAgiAgendaItemByAgiId(item);
            entity.setPersonId(dto.getPersonId());
            entity.setPersonName(dto.getPersonName().trim());
            entity.setEmail(dto.getEmail());
            entity.setCommitteeRole(dto.getCommitteeRole().trim());
            entity.setAttendanceRequired(dto.isAttendanceRequired());
            entity.setQuorumEligible(dto.isQuorumEligible());
            entity.setVotingEligible(dto.isVotingEligible());
            entity.setIndependentFlag(dto.isIndependentFlag());
            entity.setPlannedAttendance(dto.getPlannedAttendance());
            entity.setInvitationStatus(dto.getInvitationStatus());
            entity.setActualAttendance(dto.getActualAttendance());
            entity.setOverrideReason(dto.getOverrideReason());
            entity.setCreatedBy(user);
            entity.setCreatedOn(now());
            entity.setActive(true);
            agendaRepository.saveParticipant(entity);
        }
    }
```
```java
    /**
     * AGP rows when the item has any; otherwise a read-only view synthesised from the legacy
     * roster columns so items captured before the participant table still evaluate.
     */
    private List<ApprovalForumAgpAgendaParticipantEntity> effectiveParticipants(ApprovalForumAgiAgendaItemEntity item) {
        List<ApprovalForumAgpAgendaParticipantEntity> rows = agendaRepository.getParticipantsForItem(item.getAgiId());
        if (!rows.isEmpty()) {
            return rows;
        }
        List<ApprovalForumAgpAgendaParticipantEntity> synthesized = new ArrayList<>();
        for (String[] role : LEGACY_ROSTER_ROLES) {
            String names = legacyRosterValue(item, role[1]);
            if (isBlank(names)) {
                continue;
            }
            for (String name : names.split(";")) {
                if (isBlank(name)) {
                    continue;
                }
                ApprovalForumAgpAgendaParticipantEntity p = new ApprovalForumAgpAgendaParticipantEntity();
                p.setAgiAgendaItemByAgiId(item);
                p.setPersonName(name.trim());
                p.setCommitteeRole(role[0]);
                p.setAttendanceRequired(true);
                p.setQuorumEligible(!"Scribe".equals(role[0]));
                p.setVotingEligible(!"Scribe".equals(role[0]));
                p.setIndependentFlag("IndependentMember".equals(role[0]));
                p.setActive(true);
                synthesized.add(p);
            }
        }
        return synthesized;
    }
```
```java
    private String legacyRosterValue(ApprovalForumAgiAgendaItemEntity item, String field) {
        switch (field) {
            case "chair": return item.getChair();
            case "independentMember": return item.getIndependentMember();
            case "portfolioCce1": return item.getPortfolioCce1();
            case "portfolioCce2": return item.getPortfolioCce2();
            case "businessRep1": return item.getBusinessRep1();
            case "seniorBusinessRep": return item.getSeniorBusinessRep();
            case "lecRep": return item.getLecRep();
            case "eqMemberFrmExec": return item.getEqMemberFrmExec();
            case "scribe": return item.getScribe();
            default: return null;
        }
    }
```
```java
    @Override
    public AgendaQuorumResultDTO evaluateQuorum(int agiId) {
        return evaluateQuorum(requireItem(agiId));
    }
```
```java
    /**
     * RULE-005: quorum = distinct quorum-eligible participants holding one of the committee's
     * configured quorum roles, compared with the committee's quorum size; roles with nobody
     * assigned are reported as missing.
     */
    private AgendaQuorumResultDTO evaluateQuorum(ApprovalForumAgiAgendaItemEntity item) {
        AgendaQuorumResultDTO result = new AgendaQuorumResultDTO();
        result.setAgiId(item.getAgiId());
        ApprovalForumAgcAgendaCommitteeEntity committee = committeeOf(item);
        int required = committee == null ? 0 : committee.getQuorumSize();
        result.setRequired(required);
        result.setOverrideReason(item.getQuorumOverrideReason());
        List<String> quorumRoles = new ArrayList<>();
        if (committee != null && !isBlank(committee.getQuorumRoles())) {
            for (String role : committee.getQuorumRoles().split(";")) {
                if (!isBlank(role)) {
                    quorumRoles.add(role.trim());
                }
            }
        }
        Set<String> counted = new LinkedHashSet<>();
        Set<String> rolesSeen = new LinkedHashSet<>();
        for (ApprovalForumAgpAgendaParticipantEntity p : effectiveParticipants(item)) {
            boolean roleCounts = quorumRoles.isEmpty()
                    || quorumRoles.stream().anyMatch(r -> r.equalsIgnoreCase(p.getCommitteeRole()));
            if (!p.isQuorumEligible() || !roleCounts) {
                continue;
            }
            String key = isBlank(p.getPersonId()) ? p.getPersonName().trim().toLowerCase(Locale.ENGLISH)
                    : p.getPersonId().trim().toLowerCase(Locale.ENGLISH);
            counted.add(key);
            rolesSeen.add(p.getCommitteeRole().trim().toLowerCase(Locale.ENGLISH));
        }
        for (String role : quorumRoles) {
            if (!rolesSeen.contains(role.toLowerCase(Locale.ENGLISH))) {
                result.getMissingRoles().add(role);
            }
        }
        result.getCountedRoles().addAll(rolesSeen);
        result.setEligibleCount(counted.size());
        result.setMet(required > 0 && counted.size() >= required);
        return result;
    }
```

### BRS alignment: conditions & actions (BR-018, section 6.8)

```java
    @Override
    public List<AgendaConditionDTO> getConditions(int agiId) {
        return agendaRepository.getConditionsForItem(agiId).stream().map(this::toConditionDTO).collect(Collectors.toList());
    }
```
```java
    @Override
    public List<AgendaConditionDTO> saveConditions(int agiId, List<AgendaConditionDTO> conditions, String user) {
        ApprovalForumAgiAgendaItemEntity item = requireItem(agiId);
        assertMeetingHeld(item.getAgmAgendaMeetingByAgmId());
        if (MEETING_CLOSED.equals(item.getAgmAgendaMeetingByAgmId().getStatus())) {
            throw new IllegalStateException("Meeting is closed - conditions can no longer be edited");
        }
        Map<Integer, ApprovalForumAgcaAgendaConditionEntity> existing = new LinkedHashMap<>();
        for (ApprovalForumAgcaAgendaConditionEntity e : agendaRepository.getConditionsForItem(agiId)) {
            existing.put(e.getAgcaId(), e);
        }
        Set<Integer> kept = new LinkedHashSet<>();
        for (AgendaConditionDTO dto : conditions) {
            if (isBlank(dto.getDescription())) {
                continue;
            }
            ApprovalForumAgcaAgendaConditionEntity entity = dto.getAgcaId() > 0 ? existing.get(dto.getAgcaId()) : null;
            if (entity == null) {
                entity = new ApprovalForumAgcaAgendaConditionEntity();
                entity.setAgiAgendaItemByAgiId(item);
                entity.setCreatedBy(user);
                entity.setCreatedOn(now());
                entity.setActive(true);
                entity.setStatus(CONDITION_OPEN);
            } else if (CONDITION_CLOSED.equals(entity.getStatus()) || CONDITION_WAIVED.equals(entity.getStatus())) {
                kept.add(entity.getAgcaId());
                continue; // closed items are only changed through closeCondition (audited)
            }
            entity.setConditionType(isBlank(dto.getConditionType()) ? "Condition" : dto.getConditionType().trim());
            entity.setDescription(dto.getDescription().trim());
            entity.setOwnerId(dto.getOwnerId());
            entity.setOwnerName(dto.getOwnerName());
            entity.setDueDate(dto.getDueDate());
            entity.setEvidenceRef(dto.getEvidenceRef());
            if (!isBlank(dto.getStatus()) && !CONDITION_CLOSED.equals(dto.getStatus()) && !CONDITION_WAIVED.equals(dto.getStatus())) {
                entity.setStatus(dto.getStatus().trim());
            }
            entity = agendaRepository.saveCondition(entity);
            kept.add(entity.getAgcaId());
        }
        for (ApprovalForumAgcaAgendaConditionEntity e : existing.values()) {
            if (!kept.contains(e.getAgcaId())) {
                e.setActive(false);
                agendaRepository.saveCondition(e);
            }
        }
        return getConditions(agiId);
    }
```
```java
    @Override
    public AgendaConditionDTO closeCondition(int agcaId, String status, String closureComments, String user) {
        ApprovalForumAgcaAgendaConditionEntity entity = agendaRepository.getCondition(agcaId);
        if (entity == null) {
            throw new IllegalArgumentException("Unknown condition: " + agcaId);
        }
        if (!CONDITION_CLOSED.equals(status) && !CONDITION_WAIVED.equals(status)) {
            throw new IllegalStateException("A condition can only be closed as Closed or Waived");
        }
        ApprovalForumAgiAgendaItemEntity item = entity.getAgiAgendaItemByAgiId();
        if (item != null && item.getAgmAgendaMeetingByAgmId() != null
                && MEETING_CLOSED.equals(item.getAgmAgendaMeetingByAgmId().getStatus())) {
            throw new IllegalStateException("Meeting is closed - conditions can no longer be changed");
        }
        requireText(closureComments, "Closure comments are required when a condition is closed or waived");
        entity.setStatus(status);
        entity.setClosureComments(closureComments.trim());
        entity.setClosedBy(user);
        entity.setClosedOn(now());
        return toConditionDTO(agendaRepository.saveCondition(entity));
    }
```

### BRS alignment: reporting (BR-021, section 10)

```java
    @Override
    public AgendaReportSummaryDTO getReportSummary(Timestamp from, Timestamp to) {
        return getReportSummary(from, to, null, AgendaAccess.none());
    }
```
```java
    @Override
    public AgendaReportSummaryDTO getReportSummary(Timestamp from, Timestamp to, String userId, AgendaAccess access) {
        AgendaReportSummaryDTO report = new AgendaReportSummaryDTO();
        report.setFrom(from);
        report.setTo(to);
        List<ApprovalForumAgmAgendaMeetingEntity> meetings = agendaRepository.getMeetingsBetween(from, to);
        report.setMeetings(meetings.size());
        for (ApprovalForumAgmAgendaMeetingEntity m : meetings) {
            bump(report.getMeetingsByStatus(), m.getStatus());
        }
        Timestamp today = now();
        for (ApprovalForumAgiAgendaItemEntity item : agendaRepository.getItemsBetween(from, to)) {
            report.setItems(report.getItems() + 1);
            bump(report.getItemsByStatus(), item.getItemStatus());
            ApprovalForumAgcAgendaCommitteeEntity committee = committeeOf(item);
            bump(report.getItemsByCommittee(), committee == null ? "Unknown"
                    : committee.getCommitteeName() + " " + committee.getMandateLevel());
            bump(report.getItemsByBusinessUnit(), item.getBusinessUnit());
            bump(report.getItemsByPurpose(), item.getPurposeOfSubmission());
            if (item.isLateSubmission()) {
                report.setLateItems(report.getLateItems() + 1);
                if (canView(item, userId, access)) {
                    report.getLateItemDetails().add(toItemDTO(item, false));
                }
            }
            if (!STATUS_REMOVED.equals(item.getItemStatus()) && !STATUS_REJECTED.equals(item.getItemStatus())
                    && !mandatoryDocumentsPresent(item)) {
                report.setOutstandingMandatoryPapers(report.getOutstandingMandatoryPapers() + 1);
            }
            report.setPlannedMinutes(report.getPlannedMinutes() + (item.getEstimatedMinutes() == null ? 0 : item.getEstimatedMinutes()));
            ApprovalForumAgpmAgendaPostMeetingEntity pm = agendaRepository.getPostMeetingForItem(item.getAgiId());
            if (pm != null) {
                report.setActualMinutes(report.getActualMinutes() + (pm.getActualMinutes() == null ? 0 : pm.getActualMinutes()));
                bump(report.getDecisions(), isBlank(pm.getDecisionType()) ? pm.getDecision() : pm.getDecisionType());
            }
            for (ApprovalForumAgpAgendaParticipantEntity p : effectiveParticipants(item)) {
                report.setInvited(report.getInvited() + 1);
                if (p.getPlannedAttendance() != null && !p.getPlannedAttendance().toLowerCase(Locale.ENGLISH).startsWith("dec")
                        && !p.getPlannedAttendance().toLowerCase(Locale.ENGLISH).startsWith("apol")) {
                    report.setPlannedAttending(report.getPlannedAttending() + 1);
                }
                if (Boolean.TRUE.equals(p.getActualAttendance())) {
                    report.setActuallyAttended(report.getActuallyAttended() + 1);
                }
            }
            if (STATUS_APPROVED.equals(item.getItemStatus())) {
                if (evaluateQuorum(item).isMet()) {
                    report.setQuorumMet(report.getQuorumMet() + 1);
                } else {
                    report.setQuorumNotMet(report.getQuorumNotMet() + 1);
                }
            }
            for (ApprovalForumAgcaAgendaConditionEntity c : agendaRepository.getConditionsForItem(item.getAgiId())) {
                if (!CONDITION_CLOSED.equals(c.getStatus()) && !CONDITION_WAIVED.equals(c.getStatus())) {
                    report.setOpenConditions(report.getOpenConditions() + 1);
                    if (c.getDueDate() != null && c.getDueDate().before(today)) {
                        report.setOverdueConditions(report.getOverdueConditions() + 1);
                    }
                }
            }
        }
        return report;
    }
```
```java
    private void bump(Map<String, Integer> map, String key) {
        String k = isBlank(key) ? "Unspecified" : key.trim();
        map.put(k, map.getOrDefault(k, 0) + 1);
    }
```
```java
    @Override
    public AgendaPostMeetingDTO unlockPostMeeting(int agiId, String user) {
        ApprovalForumAgpmAgendaPostMeetingEntity entity = agendaRepository.getPostMeetingForItem(agiId);
        if (entity == null) {
            throw new IllegalArgumentException("No post-meeting record for item: " + agiId);
        }
        entity.setLocked(false);
        entity.setLockedBy(user);
        entity.setLockedOn(now());
        return toPostMeetingDTO(agendaRepository.savePostMeeting(entity));
    }
```
```java
    /**
     * Post-meeting actuals may only be captured once the meeting has taken place and been
     * explicitly marked Held (Agenda_Builder_Spec.md section 9) - both the date must have
     * passed and the secretary must have flagged the meeting as held.
     */
    private void assertMeetingHeld(ApprovalForumAgmAgendaMeetingEntity meeting) {
        if (meeting == null) {
            throw new IllegalStateException("Agenda item is not linked to a meeting");
        }
        boolean datePassed = meeting.getMeetingDate() != null && !meeting.getMeetingDate().after(now());
        if (!MEETING_HELD.equals(meeting.getStatus()) || !datePassed) {
            throw new IllegalStateException("Post-meeting details can only be captured once meeting "
                    + meeting.getAgmId() + " has taken place and been marked Held");
        }
    }
```
```java
    private void assertMeetingNotLocked(ApprovalForumAgmAgendaMeetingEntity meeting) {
        if (meeting != null && MEETING_LOCKED.equals(meeting.getStatus())) {
            throw new IllegalStateException("Meeting " + meeting.getAgmId() + " is locked for editing");
        }
    }
```
```java
    private void assertMeetingNotCancelled(ApprovalForumAgmAgendaMeetingEntity meeting) {
        if (meeting != null && MEETING_CANCELLED.equals(meeting.getStatus())) {
            throw new IllegalStateException("Meeting " + meeting.getAgmId() + " has been cancelled");
        }
    }
```
```java
    /**
     * A discussion slot booked with explicit times may not overlap another item's slot on the
     * same meeting - a reserved time must be refused to the next analyst, not double-booked.
     * Items without (or with unparseable) times are skipped; compile proposes times for those.
     */
    /** The reservation interval is owned by the server, derived from start and requested duration. */
    private void prepareBookingSlot(AgendaItemDTO dto) {
        Integer start = toSlotMinutes(dto.getStartTime());
        if (start == null) throw new IllegalStateException("Choose a valid start time for the discussion slot");
        Integer duration = dto.getEstimatedMinutes();
        if (duration == null || duration <= 0) throw new IllegalStateException("A positive discussion duration is required");
        long end = (long) start + duration;
        if (end > 1439) throw new IllegalStateException("The discussion must finish before midnight. Choose an earlier start time");
        dto.setStartTime(String.format(java.util.Locale.ROOT, "%02d:%02d", start / 60, start % 60));
        dto.setEndTime(String.format(java.util.Locale.ROOT, "%02d:%02d", end / 60, end % 60));
    }
```
```java
    private void assertNoOverlappingSlot(int agmId, Integer excludeAgiId, String startTime, String endTime) {
        Integer start = toSlotMinutes(startTime);
        Integer end = toSlotMinutes(endTime);
        if (start == null || end == null) {
            return;
        }
        if (end <= start) {
            throw new IllegalStateException("End time " + endTime + " must be after start time " + startTime);
        }
        for (ApprovalForumAgiAgendaItemEntity other : agendaRepository.getItemsForMeeting(agmId)) {
            if (STATUS_REMOVED.equals(other.getItemStatus())) {
                continue;
            }
            if (excludeAgiId != null && other.getAgiId() == excludeAgiId.intValue()) {
                continue;
            }
            Integer otherStart = toSlotMinutes(other.getStartTime());
            Integer otherEnd = toSlotMinutes(other.getEndTime());
            if (otherStart != null && other.getEstimatedMinutes() != null && other.getEstimatedMinutes() > 0) {
                int durationEnd = otherStart + other.getEstimatedMinutes();
                if (otherEnd == null || durationEnd > otherEnd) otherEnd = durationEnd;
            }
            if (otherStart != null && otherEnd != null && start < otherEnd && otherStart < end) {
                String label = other.getAgendaNumber() != null && !other.getAgendaNumber().isEmpty()
                        ? "item " + other.getAgendaNumber() : "'" + other.getCounterpartyName() + "'";
                throw new IllegalStateException("The " + startTime + "-" + endTime + " slot is already reserved: it overlaps "
                        + label + " (" + other.getStartTime() + "-" + other.getEndTime() + ") - please pick an open slot");
            }
        }
    }
```
```java
    /** "HH:mm" to minutes since midnight; null when blank or not a valid time. */
    private Integer toSlotMinutes(String time) {
        if (time == null) {
            return null;
        }
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("^(\\d{1,2}):(\\d{2})$").matcher(time.trim());
        if (!m.matches()) {
            return null;
        }
        int hour = Integer.parseInt(m.group(1));
        int minute = Integer.parseInt(m.group(2));
        return hour > 23 || minute > 59 ? null : hour * 60 + minute;
    }
```
```java
    /**
     * Held is terminal: once the meeting has taken place the agenda is a final record - only
     * the post-meeting capture (savePostMeeting) remains open.
     */
    private void assertMeetingNotHeld(ApprovalForumAgmAgendaMeetingEntity meeting) {
        if (meeting != null && (MEETING_HELD.equals(meeting.getStatus()) || MEETING_CLOSED.equals(meeting.getStatus()))) {
            throw new IllegalStateException("Meeting " + meeting.getAgmId()
                    + " has been held - the agenda is final and can no longer be changed");
        }
    }
```
```java
    private void applyItemFields(ApprovalForumAgiAgendaItemEntity item, AgendaItemDTO dto) {
        item.setInkombaId(dto.getInkombaId());
        item.setCounterpartyName(dto.getCounterpartyName());
        item.setBusinessUnit(dto.getBusinessUnit());
        item.setPurposeOfSubmission(dto.getPurposeOfSubmission());
        item.setPurposeDetails(dto.getPurposeDetails());
        item.setDcpZar(dto.getDcpZar());
        item.setRatingBand(dto.getRatingBand());
        item.setNumberOfPages(dto.getNumberOfPages());
        item.setWithinPageGuidance(dto.isWithinPageGuidance());
        item.setEstimatedMinutes(dto.getEstimatedMinutes());
        item.setPrimaryAnalyst(dto.getPrimaryAnalyst());
        item.setPrimaryAnalystId(dto.getPrimaryAnalystId());
        item.setReviewAnalyst(dto.getReviewAnalyst());
        item.setReviewAnalystId(dto.getReviewAnalystId());
        item.setCreditTeam(dto.getCreditTeam());
        item.setBusinessTeam(dto.getBusinessTeam());
        item.setCreditSponsor(dto.getCreditSponsor());
        item.setCreditSponsorId(dto.getCreditSponsorId());
        item.setBuHead(dto.getBuHead());
        item.setBuHeadId(dto.getBuHeadId());
        item.setLateSubmission(dto.isLateSubmission());
        item.setStartTime(dto.getStartTime());
        item.setEndTime(dto.getEndTime());
        item.setRoundRobin(dto.isRoundRobin());
        item.setChair(dto.getChair());
        item.setAttendeeEmails(dto.getAttendeeEmails());
        item.setLecRep(dto.getLecRep());
        item.setEqMemberFrmExec(dto.getEqMemberFrmExec());
        item.setBusinessRep1(dto.getBusinessRep1());
        item.setSeniorBusinessRep(dto.getSeniorBusinessRep());
        item.setPortfolioCce1(dto.getPortfolioCce1());
        item.setPortfolioCce2(dto.getPortfolioCce2());
        item.setIndependentMember(dto.getIndependentMember());
        item.setScribe(dto.getScribe());
        item.setMezzOverlayAttendees(dto.getMezzOverlayAttendees());
        item.setEsgOverlayAttendees(dto.getEsgOverlayAttendees());
        item.setAdditionalTeamAttendees(dto.getAdditionalTeamAttendees());
        item.setCountryOfRisk(dto.getCountryOfRisk());
        item.setIndustryClassification(dto.getIndustryClassification());
        item.setLecCounterparty(dto.isLecCounterparty());
        item.setDistributionSensitivities(dto.getDistributionSensitivities());
        item.setApplicantRelationship(dto.getApplicantRelationship());
        item.setApplicationType(dto.getApplicationType());
        item.setProposalReceived(dto.isProposalReceived());
        item.setProposalDistributedEmail(dto.isProposalDistributedEmail());
        item.setProposalOnDiligent(dto.isProposalOnDiligent());
        item.setComments(dto.getComments());
        item.setLateSubmissionReason(dto.getLateSubmissionReason());
    }
```
```java
    /**
     * Paper submission deadline is the last Thursday 17:00 strictly before the
     * meeting date (spec section 6). Assumption to be confirmed with business.
     */
    Timestamp cutOffFor(Timestamp meetingDate) {
        LocalDate meeting = meetingDate.toLocalDateTime().toLocalDate();
        LocalDate cutOffDay = meeting.with(TemporalAdjusters.previous(CUT_OFF_DAY));
        return Timestamp.valueOf(LocalDateTime.of(cutOffDay, CUT_OFF_TIME));
    }
```
```java
    /**
     * Committee-configured cut-off (day of week + time strictly before the meeting date), falling
     * back to the Thursday 17:00 default when the committee has no configuration (BRS 6.2).
     */
    public Timestamp cutOffFor(ApprovalForumAgcAgendaCommitteeEntity committee, Timestamp meetingDate) {
        if (committee == null || isBlank(committee.getCutOffDayOfWeek())) {
            return cutOffFor(meetingDate);
        }
        DayOfWeek day;
        try {
            day = parseDay(committee.getCutOffDayOfWeek());
        } catch (IllegalArgumentException ex) {
            return cutOffFor(meetingDate);
        }
        Integer minutes = toSlotMinutes(committee.getCutOffTime());
        LocalTime time = minutes == null ? CUT_OFF_TIME : LocalTime.of(minutes / 60, minutes % 60);
        LocalDate meeting = meetingDate.toLocalDateTime().toLocalDate();
        LocalDate cutOffDay = meeting.with(TemporalAdjusters.previous(day));
        return Timestamp.valueOf(LocalDateTime.of(cutOffDay, time));
    }
```
```java
    private DayOfWeek parseDay(String day) {
        return DayOfWeek.valueOf(day.trim().toUpperCase(Locale.ENGLISH));
    }
```
```java
    private Timestamp now() {
        return new Timestamp(System.currentTimeMillis());
    }
```
```java
    private AgendaCommitteeDTO toCommitteeDTO(ApprovalForumAgcAgendaCommitteeEntity entity) {
        AgendaCommitteeDTO dto = new AgendaCommitteeDTO();
        dto.setAgcId(entity.getAgcId());
        dto.setCommitteeName(entity.getCommitteeName());
        dto.setMandateLevel(entity.getMandateLevel());
        dto.setLevelDescription(entity.getLevelDescription());
        dto.setQuorumSize(entity.getQuorumSize());
        dto.setMeetingDay(entity.getMeetingDay());
        dto.setChair(entity.getChair());
        dto.setChairId(entity.getChairId());
        dto.setAltChair(entity.getAltChair());
        dto.setAltChairId(entity.getAltChairId());
        dto.setMeetingSecretary(entity.getMeetingSecretary());
        dto.setMeetingSecretaryId(entity.getMeetingSecretaryId());
        dto.setMinuteTaker(entity.getMinuteTaker());
        dto.setMinuteTakerId(entity.getMinuteTakerId());
        dto.setAdministrator(entity.getAdministrator());
        dto.setAdministratorId(entity.getAdministratorId());
        dto.setApproverComposition(entity.getApproverComposition());
        dto.setPageGuidance(entity.getPageGuidance());
        dto.setListName(entity.getListName());
        dto.setActive(entity.isActive());
        dto.setEffectiveFrom(entity.getEffectiveFrom());
        dto.setEffectiveTo(entity.getEffectiveTo());
        dto.setDefaultHeldVia(entity.getDefaultHeldVia());
        dto.setDefaultDurationMinutes(entity.getDefaultDurationMinutes());
        dto.setCutOffDayOfWeek(entity.getCutOffDayOfWeek());
        dto.setCutOffTime(entity.getCutOffTime());
        dto.setRequiredDocTypes(entity.getRequiredDocTypes());
        dto.setQuorumRoles(entity.getQuorumRoles());
        return dto;
    }
```
```java
    private AgendaWorkflowActionDTO toActionDTO(ApprovalForumAgwAgendaWorkflowActionEntity entity) {
        AgendaWorkflowActionDTO dto = new AgendaWorkflowActionDTO();
        dto.setAgwId(entity.getAgwId());
        dto.setAgiId(entity.getAgiId());
        dto.setAgmId(entity.getAgmId());
        dto.setAction(entity.getAction());
        dto.setFromStatus(entity.getFromStatus());
        dto.setToStatus(entity.getToStatus());
        dto.setComments(entity.getComments());
        dto.setOverrideFlag(entity.isOverrideFlag());
        dto.setOverrideReason(entity.getOverrideReason());
        dto.setActionBy(entity.getCreatedBy());
        dto.setActionOn(entity.getCreatedOn());
        return dto;
    }
```
```java
    private AgendaParticipantDTO toParticipantDTO(ApprovalForumAgpAgendaParticipantEntity entity) {
        AgendaParticipantDTO dto = new AgendaParticipantDTO();
        dto.setAgpId(entity.getAgpId());
        dto.setAgiId(entity.getAgiAgendaItemByAgiId() == null ? 0 : entity.getAgiAgendaItemByAgiId().getAgiId());
        dto.setPersonId(entity.getPersonId());
        dto.setPersonName(entity.getPersonName());
        dto.setEmail(entity.getEmail());
        dto.setCommitteeRole(entity.getCommitteeRole());
        dto.setAttendanceRequired(entity.isAttendanceRequired());
        dto.setQuorumEligible(entity.isQuorumEligible());
        dto.setVotingEligible(entity.isVotingEligible());
        dto.setIndependentFlag(entity.isIndependentFlag());
        dto.setPlannedAttendance(entity.getPlannedAttendance());
        dto.setInvitationStatus(entity.getInvitationStatus());
        dto.setActualAttendance(entity.getActualAttendance());
        dto.setOverrideReason(entity.getOverrideReason());
        return dto;
    }
```
```java
    private AgendaConditionDTO toConditionDTO(ApprovalForumAgcaAgendaConditionEntity entity) {
        AgendaConditionDTO dto = new AgendaConditionDTO();
        dto.setAgcaId(entity.getAgcaId());
        dto.setAgiId(entity.getAgiAgendaItemByAgiId().getAgiId());
        dto.setConditionType(entity.getConditionType());
        dto.setDescription(entity.getDescription());
        dto.setOwnerId(entity.getOwnerId());
        dto.setOwnerName(entity.getOwnerName());
        dto.setDueDate(entity.getDueDate());
        dto.setStatus(entity.getStatus());
        dto.setEvidenceRef(entity.getEvidenceRef());
        dto.setClosureComments(entity.getClosureComments());
        dto.setClosedBy(entity.getClosedBy());
        dto.setClosedOn(entity.getClosedOn());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setCreatedOn(entity.getCreatedOn());
        return dto;
    }
```
```java
    private AgendaMeetingRecordDTO toRecordDTO(ApprovalForumAgmrAgendaMeetingRecordEntity entity) {
        AgendaMeetingRecordDTO dto = new AgendaMeetingRecordDTO();
        dto.setAgmrId(entity.getAgmrId());
        dto.setAgmId(entity.getAgmAgendaMeetingByAgmId().getAgmId());
        dto.setRecordType(entity.getRecordType());
        dto.setName(entity.getName());
        dto.setLocation(entity.getLocation());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setCreatedOn(entity.getCreatedOn());
        return dto;
    }
```
```java
    private AgendaMeetingDTO toMeetingDTO(ApprovalForumAgmAgendaMeetingEntity entity, boolean withItems) {
        return toMeetingDTO(entity, withItems, item -> true);
    }
```
```java
    /** Items the caller may not open are reduced to their slot, so a booking page can still avoid clashes. */
    private AgendaMeetingDTO toMeetingDTO(ApprovalForumAgmAgendaMeetingEntity entity, boolean withItems,
                                          java.util.function.Predicate<ApprovalForumAgiAgendaItemEntity> visible) {
        AgendaMeetingDTO dto = new AgendaMeetingDTO();
        dto.setAgmId(entity.getAgmId());
        ApprovalForumAgcAgendaCommitteeEntity committee = entity.getAgcAgendaCommitteeByAgcId();
        if (committee != null) {
            dto.setAgcId(committee.getAgcId());
            dto.setCommitteeName(committee.getCommitteeName());
            dto.setMandateLevel(committee.getMandateLevel());
            dto.setQuorumSize(committee.getQuorumSize());
            dto.setChair(committee.getChair());
        }
        dto.setMeetingDate(entity.getMeetingDate());
        dto.setHeldVia(entity.getHeldVia());
        dto.setStatus(entity.getStatus());
        dto.setCutOffOn(entity.getCutOffOn());
        dto.setLockedBy(entity.getLockedBy());
        dto.setLockedOn(entity.getLockedOn());
        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        dto.setVenue(entity.getVenue());
        dto.setTeamsJoinUrl(entity.getTeamsJoinUrl());
        dto.setGraphEventId(entity.getGraphEventId());
        dto.setInvitationSentOn(entity.getInvitationSentOn());
        dto.setInvitationSentBy(entity.getInvitationSentBy());
        dto.setActualStartTime(entity.getActualStartTime());
        dto.setActualEndTime(entity.getActualEndTime());
        dto.setQuorumAchieved(entity.getQuorumAchieved());
        dto.setCancelledBy(entity.getCancelledBy());
        dto.setCancelledOn(entity.getCancelledOn());
        dto.setCancelReason(entity.getCancelReason());
        dto.setClosedBy(entity.getClosedBy());
        dto.setClosedOn(entity.getClosedOn());
        if (withItems) {
            dto.setRecords(agendaRepository.getRecordsForMeeting(entity.getAgmId()).stream()
                    .map(this::toRecordDTO).collect(Collectors.toList()));
            dto.setActions(agendaRepository.getWorkflowActionsForMeeting(entity.getAgmId()).stream()
                    .map(this::toActionDTO).collect(Collectors.toList()));
            dto.setItems(agendaRepository.getItemsForMeeting(entity.getAgmId()).stream()
                    .map(i -> {
                        if (!visible.test(i)) {
                            return slotOnly(i);
                        }
                        AgendaItemDTO itemDto = toItemDTO(i, false);
                        ApprovalForumAgpmAgendaPostMeetingEntity pm =
                                agendaRepository.getPostMeetingForItem(i.getAgiId());
                        if (pm != null) {
                            itemDto.setPostMeeting(toPostMeetingDTO(pm));
                        }
                        return itemDto;
                    }).collect(Collectors.toList()));
            List<ApprovalForumAgiAgendaItemEntity> items = agendaRepository.getItemsForMeeting(entity.getAgmId());
            dto.setInvitationNeedsUpdate(invitationNeedsUpdate(entity, items));
            dto.setInvitationsSent(invitationsSent(entity, items));
        }
        return dto;
    }
```
```java
    /** The slot an item occupies and nothing of the paper: for callers who may not open the item. */
    private AgendaItemDTO slotOnly(ApprovalForumAgiAgendaItemEntity entity) {
        AgendaItemDTO dto = new AgendaItemDTO();
        dto.setAgiId(entity.getAgiId());
        ApprovalForumAgmAgendaMeetingEntity meeting = entity.getAgmAgendaMeetingByAgmId();
        if (meeting != null) {
            dto.setAgmId(meeting.getAgmId());
            dto.setMeetingDate(meeting.getMeetingDate());
            dto.setMeetingStatus(meeting.getStatus());
        }
        dto.setItemStatus(entity.getItemStatus());
        dto.setAgendaNumber(entity.getAgendaNumber());
        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        dto.setEstimatedMinutes(entity.getEstimatedMinutes());
        return dto;
    }
```
```java
    private AgendaItemDTO toItemDTO(ApprovalForumAgiAgendaItemEntity entity, boolean withDocuments) {
        AgendaItemDTO dto = mapItem(entity, withDocuments);
        dto.setGraphEventId(entity.getGraphEventId());
        dto.setTeamsJoinUrl(entity.getTeamsJoinUrl());
        dto.setInvitationSentOn(entity.getInvitationSentOn());
        dto.setInvitationSentBy(entity.getInvitationSentBy());
        dto.setInvitationNeedsUpdate(!isBlank(entity.getGraphEventId())
                && !itemSnapshot(entity).equals(entity.getInvitationSnapshot()));
        return dto;
    }
```
```java
    /** The item's fields, without its invitation state (which compares against this mapping). */
    private AgendaItemDTO mapItem(ApprovalForumAgiAgendaItemEntity entity, boolean withDocuments) {
        AgendaItemDTO dto = new AgendaItemDTO();
        dto.setAgiId(entity.getAgiId());
        ApprovalForumAgmAgendaMeetingEntity meeting = entity.getAgmAgendaMeetingByAgmId();
        if (meeting != null) {
            dto.setAgmId(meeting.getAgmId());
            dto.setMeetingDate(meeting.getMeetingDate());
            dto.setMeetingStatus(meeting.getStatus());
            ApprovalForumAgcAgendaCommitteeEntity committee = meeting.getAgcAgendaCommitteeByAgcId();
            if (committee != null) {
                dto.setCommitteeName(committee.getCommitteeName());
                dto.setMandateLevel(committee.getMandateLevel());
            }
        }
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setCreatedOn(entity.getCreatedOn());
        dto.setInkombaId(entity.getInkombaId());
        dto.setCounterpartyName(entity.getCounterpartyName());
        dto.setBusinessUnit(entity.getBusinessUnit());
        dto.setPurposeOfSubmission(entity.getPurposeOfSubmission());
        dto.setPurposeDetails(entity.getPurposeDetails());
        dto.setDcpZar(entity.getDcpZar());
        dto.setRatingBand(entity.getRatingBand());
        dto.setNumberOfPages(entity.getNumberOfPages());
        dto.setWithinPageGuidance(entity.isWithinPageGuidance());
        dto.setEstimatedMinutes(entity.getEstimatedMinutes());
        dto.setPrimaryAnalyst(entity.getPrimaryAnalyst());
        dto.setPrimaryAnalystId(entity.getPrimaryAnalystId());
        dto.setReviewAnalyst(entity.getReviewAnalyst());
        dto.setReviewAnalystId(entity.getReviewAnalystId());
        dto.setCreditTeam(entity.getCreditTeam());
        dto.setBusinessTeam(entity.getBusinessTeam());
        dto.setCreditSponsor(entity.getCreditSponsor());
        dto.setCreditSponsorId(entity.getCreditSponsorId());
        dto.setBuHead(entity.getBuHead());
        dto.setBuHeadId(entity.getBuHeadId());
        dto.setLateSubmission(entity.isLateSubmission());
        dto.setLateApprovedBy(entity.getLateApprovedBy());
        dto.setLateApprovedOn(entity.getLateApprovedOn());
        dto.setOutOfGuidanceApprovedBy(entity.getOutOfGuidanceApprovedBy());
        dto.setOutOfGuidanceApprovedOn(entity.getOutOfGuidanceApprovedOn());
        dto.setItemStatus(entity.getItemStatus());
        dto.setAgendaNumber(entity.getAgendaNumber());
        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        dto.setRoundRobin(entity.isRoundRobin());
        dto.setChair(entity.getChair());
        dto.setAttendeeEmails(entity.getAttendeeEmails());
        dto.setLecRep(entity.getLecRep());
        dto.setEqMemberFrmExec(entity.getEqMemberFrmExec());
        dto.setBusinessRep1(entity.getBusinessRep1());
        dto.setSeniorBusinessRep(entity.getSeniorBusinessRep());
        dto.setPortfolioCce1(entity.getPortfolioCce1());
        dto.setPortfolioCce2(entity.getPortfolioCce2());
        dto.setIndependentMember(entity.getIndependentMember());
        dto.setScribe(entity.getScribe());
        dto.setMezzOverlayAttendees(entity.getMezzOverlayAttendees());
        dto.setEsgOverlayAttendees(entity.getEsgOverlayAttendees());
        dto.setAdditionalTeamAttendees(entity.getAdditionalTeamAttendees());
        dto.setCountryOfRisk(entity.getCountryOfRisk());
        dto.setIndustryClassification(entity.getIndustryClassification());
        dto.setLecCounterparty(entity.isLecCounterparty());
        dto.setDistributionSensitivities(entity.getDistributionSensitivities());
        dto.setApplicantRelationship(entity.getApplicantRelationship());
        dto.setApplicationType(entity.getApplicationType());
        dto.setProposalReceived(entity.isProposalReceived());
        dto.setProposalDistributedEmail(entity.isProposalDistributedEmail());
        dto.setProposalOnDiligent(entity.isProposalOnDiligent());
        dto.setComments(entity.getComments());
        dto.setLateSubmissionReason(entity.getLateSubmissionReason());
        dto.setSubmittedBy(entity.getSubmittedBy());
        dto.setSubmittedOn(entity.getSubmittedOn());
        dto.setQuorumOverrideReason(entity.getQuorumOverrideReason());
        dto.setQuorumExceptionStatus(entity.getQuorumExceptionStatus());
        dto.setQuorumExceptionReason(entity.getQuorumExceptionReason());
        dto.setQuorumExceptionRequestedBy(entity.getQuorumExceptionRequestedBy());
        dto.setQuorumExceptionRequestedOn(entity.getQuorumExceptionRequestedOn());
        dto.setQuorumExceptionDecidedBy(entity.getQuorumExceptionDecidedBy());
        dto.setQuorumExceptionDecidedOn(entity.getQuorumExceptionDecidedOn());
        dto.setQuorumExceptionDecisionNote(entity.getQuorumExceptionDecisionNote());
        if (meeting != null) {
            dto.setCutOffOn(meeting.getCutOffOn());
        }
        List<ApprovalForumAgwAgendaWorkflowActionEntity> itemActions = withDocuments || STATUS_APPROVED.equals(entity.getItemStatus())
                ? agendaRepository.getWorkflowActionsForItem(entity.getAgiId()) : java.util.Collections.emptyList();
        itemActions.stream().filter(action -> action.isActive() && ACTION_APPROVE.equals(action.getAction()) && action.getCreatedOn() != null)
                .map(ApprovalForumAgwAgendaWorkflowActionEntity::getCreatedOn).max(Comparator.naturalOrder()).ifPresent(dto::setApprovedOn);
        if (withDocuments) {
            dto.setRequiredDocumentTypes(requiredDocTypes(committeeOf(entity)));
            dto.setDocuments(agendaRepository.getDocumentsForItem(entity.getAgiId()).stream()
                    .map(this::toDocumentDTO).collect(Collectors.toList()));
            dto.setParticipants(effectiveParticipants(entity).stream().map(this::toParticipantDTO).collect(Collectors.toList()));
            dto.setActions(itemActions.stream()
                    .map(this::toActionDTO).collect(Collectors.toList()));
            dto.setConditions(agendaRepository.getConditionsForItem(entity.getAgiId()).stream()
                    .map(this::toConditionDTO).collect(Collectors.toList()));
            dto.setQuorum(evaluateQuorum(entity));
        }
        return dto;
    }
```
```java
    private AgendaItemDocumentDTO toDocumentDTO(ApprovalForumAgidAgendaItemDocumentEntity entity) {
        AgendaItemDocumentDTO dto = new AgendaItemDocumentDTO();
        dto.setAgidId(entity.getAgidId());
        dto.setAgiId(entity.getAgiAgendaItemByAgiId().getAgiId());
        dto.setDocStashId(entity.getDocStashId());
        dto.setDocType(entity.getDocType());
        dto.setFileName(entity.getFileName());
        dto.setUploadedBy(entity.getUploadedBy());
        dto.setUploadedOn(entity.getUploadedOn());
        dto.setFileSize(entity.getFileSize());
        dto.setFileExtension(entity.getFileExtension());
        dto.setMandatory(entity.isMandatory());
        dto.setValidationStatus(entity.getValidationStatus());
        dto.setValidatedBy(entity.getValidatedBy());
        dto.setValidatedOn(entity.getValidatedOn());
        dto.setValidationComment(entity.getValidationComment());
        dto.setVersion(entity.getVersion());
        return dto;
    }
```
```java
    private AgendaPostMeetingDTO toPostMeetingDTO(ApprovalForumAgpmAgendaPostMeetingEntity entity) {
        AgendaPostMeetingDTO dto = new AgendaPostMeetingDTO();
        dto.setAgpmId(entity.getAgpmId());
        dto.setAgiId(entity.getAgiAgendaItemByAgiId().getAgiId());
        dto.setActualPages(entity.getActualPages());
        dto.setActualMinutes(entity.getActualMinutes());
        dto.setDecision(entity.getDecision());
        dto.setCreditConditions(entity.getCreditConditions());
        dto.setAttendeesPresent(entity.getAttendeesPresent());
        dto.setMinuteTaker(entity.getMinuteTaker());
        dto.setScribe(entity.getScribe());
        dto.setAdministrator(entity.getAdministrator());
        dto.setAnalystSignOffBy(entity.getAnalystSignOffBy());
        dto.setAnalystSignOffOn(entity.getAnalystSignOffOn());
        dto.setChairSignOffBy(entity.getChairSignOffBy());
        dto.setChairSignOffOn(entity.getChairSignOffOn());
        dto.setDocStashOutputId(entity.getDocStashOutputId());
        dto.setActualRating(entity.getActualRating());
        dto.setActualPurpose(entity.getActualPurpose());
        dto.setActualDcp(entity.getActualDcp());
        dto.setDateOfCc(entity.getDateOfCc());
        dto.setLocked(entity.isLocked());
        dto.setLockedBy(entity.getLockedBy());
        dto.setLockedOn(entity.getLockedOn());
        dto.setDecisionType(entity.getDecisionType());
        dto.setDecisionDate(entity.getDecisionDate());
        return dto;
    }
```

## Team independence

Source: `api/src/main/java/za/co/rmb/approvalforum/service/impl/AgendaTeamValidation.java`. SHA-256: `310acb5b32d81b046da6030541a8c54736091acbf5df80fd4a8f74ce6e6ebe7b`.

```java
/** Separation of duties is enforced on the server, independently of picker restrictions. */
public final class AgendaTeamValidation {
    private AgendaTeamValidation() { }
    private static final String[] LABELS = { "Primary analyst", "Review analyst", "Credit sponsor", "BU head" };

    public static String accountKey(String value) {
        if (value == null) return "";
        String key = value.trim().toLowerCase(Locale.ROOT);
        if (key.startsWith("rmb\\")) key = key.substring(4);
        if (key.endsWith("@rmb.co.za")) key = key.substring(0, key.length() - "@rmb.co.za".length());
        return key;
    }
    public static boolean sameAccount(String a, String b) {
        return !accountKey(a).isEmpty() && accountKey(a).equals(accountKey(b));
    }
    public static void validate(AgendaItemDTO item, String bookingAnalyst) {
        if (item == null) throw new IllegalStateException("Agenda item is required");
        validate(new String[] { item.getPrimaryAnalyst(), item.getReviewAnalyst(), item.getCreditSponsor(), item.getBuHead() },
            new String[] { item.getPrimaryAnalystId(), item.getReviewAnalystId(), item.getCreditSponsorId(), item.getBuHeadId() }, bookingAnalyst);
    }
    public static void validate(ApprovalForumAgiAgendaItemEntity item) {
        validate(new String[] { item.getPrimaryAnalyst(), item.getReviewAnalyst(), item.getCreditSponsor(), item.getBuHead() },
            new String[] { item.getPrimaryAnalystId(), item.getReviewAnalystId(), item.getCreditSponsorId(), item.getBuHeadId() }, item.getCreatedBy());
    }
    private static void validate(String[] names, String[] ids, String bookingAnalyst) {
        if (names[1] == null || names[1].trim().isEmpty())
            throw new IllegalStateException("Select an independent review analyst before continuing");
        for (int i = 0; i < ids.length; i++) {
            if (names[i] != null && !names[i].trim().isEmpty() && accountKey(ids[i]).isEmpty())
                throw new IllegalStateException("Select the " + LABELS[i].toLowerCase(Locale.ROOT) + " from the directory to verify their account");
            for (int j = 0; j < i; j++) {
                // The sponsor and BU head may be the same person; analysts remain independent.
                if (!(i == 3 && j == 2) && sameAccount(ids[i], ids[j]))
                    throw new IllegalStateException(LABELS[j] + " and " + LABELS[i].toLowerCase(Locale.ROOT) + " must be different people");
            }
        }
        if (sameAccount(ids[1], bookingAnalyst))
            throw new IllegalStateException("The booking analyst cannot review their own item. Choose an independent review analyst");
    }
    public static void requireIndependentReviewer(ApprovalForumAgiAgendaItemEntity item, String actor) {
        if (sameAccount(item.getPrimaryAnalystId(), actor) || sameAccount(item.getCreatedBy(), actor))
            throw new IllegalStateException("You cannot review, approve or validate your own agenda item. An independent reviewer is required");
    }
}
```

## Credit paper selection

Source: `api/src/main/java/za/co/rmb/approvalforum/service/impl/MeetingPapers.java`. SHA-256: `aad820574bd3d157eb3ced7f09e130d676976012cd9dbe8d9bc1b4898aa1363e`.

```java
/**
 * The credit paper that goes out with an item's notifications and its own calendar invitation. No
 * pack of every item's paper is built: nobody receives another item's paper (BR-013, NFR-001).
 */
final class MeetingPapers {

    private static final Logger logger = LoggerFactory.getLogger(MeetingPapers.class);

    /** A file to attach: its name and contents. */
    static final class Paper {
        private final String fileName;
        private final byte[] data;

        Paper(String fileName, byte[] data) {
            this.fileName = fileName;
            this.data = data;
        }

        String getFileName() { return fileName; }
        byte[] getData() { return data; }
    }

    private MeetingPapers() {
    }

    /** The item's uploaded credit paper (empty when none is uploaded); superseded versions are left out. */
    static List<Paper> creditPapers(ApprovalForumAgendaRepository agendaRepository, Integer agiId) {
        List<Paper> papers = new ArrayList<>();
        if (agiId == null) {
            return papers;
        }
        try {
            for (ApprovalForumAgidAgendaItemDocumentEntity doc : agendaRepository.getDocumentsForItem(agiId)) {
                if ("Credit Paper".equalsIgnoreCase(doc.getDocType()) && doc.getFileData() != null && doc.isActive()
                        && !"Superseded".equalsIgnoreCase(doc.getValidationStatus())) {
                    papers.add(new Paper(doc.getFileName(), doc.getFileData()));
                }
            }
        } catch (Exception ex) {
            logger.warn("Could not load the credit paper for item {}: {}", agiId, ex.getMessage());
        }
        return papers;
    }
}
```
