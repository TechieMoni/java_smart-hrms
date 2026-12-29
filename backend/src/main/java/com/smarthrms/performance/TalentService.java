package com.smarthrms.performance;

import com.smarthrms.asset.Asset;
import com.smarthrms.asset.AssetRepository;
import com.smarthrms.audit.AuditService;
import com.smarthrms.common.ApiException;
import com.smarthrms.common.Ids;
import com.smarthrms.display.DisplayIdService;
import com.smarthrms.employee.PeopleService;
import com.smarthrms.recruitment.Candidate;
import com.smarthrms.recruitment.CandidateEvent;
import com.smarthrms.recruitment.CandidateEventRepository;
import com.smarthrms.recruitment.CandidateRepository;
import com.smarthrms.recruitment.JobOpening;
import com.smarthrms.recruitment.JobOpeningRepository;
import com.smarthrms.security.Access;
import com.smarthrms.survey.*;
import com.smarthrms.training.TrainingCompletion;
import com.smarthrms.training.TrainingCompletionRepository;
import com.smarthrms.training.TrainingCourse;
import com.smarthrms.training.TrainingCourseRepository;
import com.smarthrms.user.AppUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Service
public class TalentService {
    private final PerformanceGoalRepository goals;
    private final PerformanceReviewRepository reviews;
    private final JobOpeningRepository jobs;
    private final CandidateRepository candidates;
    private final CandidateEventRepository events;
    private final AssetRepository assets;
    private final TrainingCourseRepository courses;
    private final TrainingCompletionRepository completions;
    private final SurveyRepository surveys;
    private final SurveyQuestionRepository questions;
    private final SurveyResponseRepository responses;
    private final SurveyAnswerRepository answers;
    private final Access access;
    private final PeopleService people;
    private final AuditService audit;
    private final DisplayIdService displayIds;

    public TalentService(PerformanceGoalRepository goals, PerformanceReviewRepository reviews, JobOpeningRepository jobs,
                         CandidateRepository candidates, CandidateEventRepository events, AssetRepository assets,
                         TrainingCourseRepository courses, TrainingCompletionRepository completions, SurveyRepository surveys,
                         SurveyQuestionRepository questions, SurveyResponseRepository responses, SurveyAnswerRepository answers,
                         Access access, PeopleService people, AuditService audit, DisplayIdService displayIds) {
        this.goals = goals;
        this.reviews = reviews;
        this.jobs = jobs;
        this.candidates = candidates;
        this.events = events;
        this.assets = assets;
        this.courses = courses;
        this.completions = completions;
        this.surveys = surveys;
        this.questions = questions;
        this.responses = responses;
        this.answers = answers;
        this.access = access;
        this.people = people;
        this.audit = audit;
        this.displayIds = displayIds;
    }

    public List<PerformanceGoal> myGoals() {
        return goals.findByCompanyIdAndUserId(access.companyId(), access.me().userId());
    }

    @Transactional
    public PerformanceGoal saveGoal(String id, Map<String, Object> body) {
        PerformanceGoal g = id == null ? new PerformanceGoal() : goals.findById(displayIds.resolve("goal", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Goal not found."));
        if (g.getId() == null) {
            g.setId(Ids.next());
            g.setCompanyId(access.companyId());
            g.setUserId(access.me().userId());
            g.setStatus("Open");
        } else if (!g.getUserId().equals(access.me().userId()) && !access.me().can("employees.all")) {
            throw ApiException.forbidden("Your role does not allow this.");
        }
        if (body.containsKey("title")) g.setTitle(str(body.get("title")));
        if (body.containsKey("detail")) g.setDetail(str(body.get("detail")));
        if (body.containsKey("progress")) g.setProgress(num(body.get("progress")));
        if (body.containsKey("status")) g.setStatus(str(body.get("status")));
        if (body.containsKey("due") || body.containsKey("dueDate")) {
            String due = str(body.getOrDefault("due", body.get("dueDate")));
            g.setDueDate(due.isBlank() ? null : LocalDate.parse(due.substring(0, Math.min(10, due.length()))));
        }
        if (g.getTitle() == null || g.getTitle().isBlank()) throw ApiException.badRequest("Enter a goal title.");
        PerformanceGoal saved = goals.save(g);
        displayIds.assign("goal", access.companyId(), saved.getId());
        return saved;
    }

    @Transactional
    public void deleteGoal(String id) {
        PerformanceGoal g = goals.findById(displayIds.resolve("goal", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Goal not found."));
        if (!g.getUserId().equals(access.me().userId()) && !access.me().can("employees.all")) throw ApiException.forbidden("Your role does not allow this.");
        goals.delete(g);
    }

    public List<Map<String, Object>> teamPerformance() {
        access.needAny("employees", "performance");
        List<AppUser> peopleList = access.me().can("employees.all") ? access.companyUsers() : access.scope();
        String period = String.valueOf(LocalDate.now().getYear());
        return peopleList.stream().map(u -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("userId", u.getId());
            m.put("name", u.getName());
            m.put("goals", goals.findByCompanyIdAndUserId(access.companyId(), u.getId()));
            m.put("review", reviews.findByUserIdAndPeriod(u.getId(), period).orElse(null));
            return m;
        }).toList();
    }

    @Transactional
    public PerformanceReview review(String userId, Map<String, Object> body) {
        access.needAny("employees", "leave.approve");
        userId = access.sameCompany(userId).getId();
        String period = str(body.getOrDefault("period", String.valueOf(LocalDate.now().getYear())));
        PerformanceReview r = reviews.findByUserIdAndPeriod(userId, period).orElseGet(PerformanceReview::new);
        if (r.getId() == null) r.setId(Ids.next());
        r.setCompanyId(access.companyId());
        r.setUserId(userId);
        r.setPeriod(period);
        r.setRating(num(body.get("rating")));
        r.setComment(str(body.get("comment")));
        r.setReviewerId(access.me().userId());
        return reviews.save(r);
    }

    public List<JobOpening> jobList() {
        access.need("recruitment");
        return jobs.findByCompanyIdOrderByTitleAsc(access.companyId());
    }

    @Transactional
    public JobOpening saveJob(String id, Map<String, Object> body) {
        access.need("recruitment");
        JobOpening j = id == null ? new JobOpening() : jobs.findById(displayIds.resolve("job", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Job not found."));
        if (j.getId() == null) { j.setId(Ids.next()); j.setCompanyId(access.companyId()); j.setStatus("Open"); }
        j.setTitle(str(body.get("title")));
        j.setDept(str(body.get("dept")));
        j.setLocation(str(body.get("location")));
        j.setOpenings(Math.max(1, num(body.getOrDefault("openings", 1))));
        if (body.containsKey("status")) j.setStatus(str(body.get("status")));
        if (j.getTitle().isBlank()) throw ApiException.badRequest("Enter a job title.");
        JobOpening saved = jobs.save(j);
        displayIds.assign("job", access.companyId(), saved.getId());
        return saved;
    }

    public List<Map<String, Object>> candidateList() {
        access.need("recruitment");
        return candidates.findByCompanyId(access.companyId()).stream().map(this::candidateView).toList();
    }

    @Transactional
    public Candidate saveCandidate(Map<String, Object> body) {
        access.need("recruitment");
        Candidate c = new Candidate();
        c.setId(Ids.next());
        c.setCompanyId(access.companyId());
        c.setJobId(str(body.get("jobId")));
        c.setName(str(body.get("name")));
        c.setEmail(str(body.get("email")));
        c.setPhone(str(body.get("phone")));
        c.setSource(str(body.get("source")));
        c.setStage("Applied");
        if (c.getName().isBlank() || c.getEmail().isBlank() || c.getJobId().isBlank()) throw ApiException.badRequest("Enter candidate name, email and job.");
        candidates.save(c);
        displayIds.assign("candidate", access.companyId(), c.getId());
        event(c, "Applied", "Added");
        return c;
    }

    @Transactional
    public Candidate moveCandidate(String id, Map<String, Object> body) {
        access.need("recruitment");
        Candidate c = candidates.findById(displayIds.resolve("candidate", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Candidate not found."));
        String stage = str(body.get("stage"));
        if ("Interview".equals(stage)) {
            if (str(body.get("interviewDate")).isBlank() && str(body.get("interview")).isBlank() && c.getInterviewDate() == null) throw ApiException.badRequest("Interview date is required.");
            String interview = str(body.getOrDefault("interviewDate", body.get("interview")));
            if (!interview.isBlank()) c.setInterviewDate(LocalDate.parse(interview.substring(0, Math.min(10, interview.length()))));
        }
        if ("Hired".equals(stage)) {
            if (body.get("ctc") == null && c.getCtc() == null) throw ApiException.badRequest("CTC is required before hiring.");
            if (body.get("ctc") != null) c.setCtc(parseCtc(body.get("ctc")));
        }
        c.setStage(stage);
        candidates.save(c);
        event(c, stage, str(body.get("note")));
        return c;
    }

    @Transactional
    public Map<String, Object> saveCandidateDetails(String id, Map<String, Object> body) {
        access.need("recruitment");
        Candidate c = candidates.findById(displayIds.resolve("candidate", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Candidate not found."));
        if (!access.companyId().equals(c.getCompanyId())) throw ApiException.forbidden("Your role does not allow this.");
        String interview = str(body.getOrDefault("interviewDate", body.get("interview")));
        if (!interview.isBlank()) c.setInterviewDate(LocalDate.parse(interview.substring(0, Math.min(10, interview.length()))));
        if (body.get("ctc") != null && !str(body.get("ctc")).isBlank()) c.setCtc(parseCtc(body.get("ctc")));
        candidates.save(c);
        event(c, c.getStage(), str(body.getOrDefault("note", "Details updated")));
        return candidateView(c);
    }

    @Transactional
    public Map<String, Object> convertCandidate(String id, Map<String, Object> body) {
        access.need("recruitment");
        Candidate c = candidates.findById(displayIds.resolve("candidate", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Candidate not found."));
        if (!"Hired".equals(c.getStage())) throw ApiException.badRequest("Only a hired candidate can be converted.");
        Map<String, Object> emp = new HashMap<>();
        emp.put("name", c.getName());
        emp.put("email", c.getEmail());
        emp.put("password", str(body.getOrDefault("password", "Welcome@123")));
        emp.put("roleId", str(body.getOrDefault("roleId", "employee")));
        emp.put("title", jobs.findById(c.getJobId()).map(JobOpening::getTitle).orElse(""));
        emp.put("dept", jobs.findById(c.getJobId()).map(JobOpening::getDept).orElse(""));
        emp.put("joinDate", str(body.get("joinDate")));
        emp.put("managerId", str(body.get("managerId")));
        emp.put("phone", c.getPhone());
        return people.addEmployee(emp);
    }

    public List<Asset> assetList() {
        access.needAny("assets", "employees.manage");
        if (access.me().can("employees.manage") || access.me().can("employees.all")) return assets.findByCompanyIdOrderByNameAsc(access.companyId());
        return assets.findByCompanyIdAndAssignedTo(access.companyId(), access.me().userId());
    }

    public List<Asset> myAssets() {
        return assets.findByCompanyIdAndAssignedTo(access.companyId(), access.me().userId());
    }

    @Transactional
    public Asset addAsset(Map<String, Object> body) {
        access.need("employees.manage");
        Asset a = new Asset();
        a.setId(Ids.next());
        a.setCompanyId(access.companyId());
        a.setType(str(body.get("type")));
        a.setName(str(body.get("name")));
        a.setSerialNo(str(body.get("serialNo")));
        a.setStatus("Available");
        if (a.getName().isBlank()) throw ApiException.badRequest("Enter an asset name.");
        audit.log("Asset added", a.getName());
        Asset saved = assets.save(a);
        displayIds.assign("asset", access.companyId(), saved.getId());
        return saved;
    }

    @Transactional
    public Asset assignAsset(String id, String userId) {
        access.need("employees.manage");
        Asset a = assets.findById(displayIds.resolve("asset", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Asset not found."));
        userId = access.sameCompany(userId).getId();
        a.setAssignedTo(userId);
        a.setStatus("Assigned");
        return assets.save(a);
    }

    @Transactional
    public Asset returnAsset(String id) {
        access.need("employees.manage");
        Asset a = assets.findById(displayIds.resolve("asset", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Asset not found."));
        a.setAssignedTo(null);
        a.setStatus("Available");
        return assets.save(a);
    }

    @Transactional
    public Asset retireAsset(String id) {
        access.need("employees.manage");
        Asset a = assets.findById(displayIds.resolve("asset", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Asset not found."));
        a.setAssignedTo(null);
        a.setStatus("Retired");
        return assets.save(a);
    }

    public List<Map<String, Object>> myTraining() {
        AppUser me = access.user(access.me().userId());
        return courses.findByCompanyIdOrderByTitleAsc(access.companyId()).stream()
                .filter(c -> c.getDept() == null || c.getDept().isBlank() || c.getDept().equals(me.getDept()))
                .map(c -> courseView(c, completions.findByCourseIdAndUserId(c.getId(), me.getId()).isPresent()))
                .toList();
    }

    public List<Map<String, Object>> allTraining() {
        access.needAny("training", "employees.manage");
        return courses.findByCompanyIdOrderByTitleAsc(access.companyId()).stream()
                .map(c -> {
                    Map<String, Object> m = courseView(c, completions.findByCourseIdAndUserId(c.getId(), access.me().userId()).isPresent());
                    Map<String, String> done = new LinkedHashMap<>();
                    completions.findByCourseId(c.getId()).forEach(x -> done.put(x.getUserId(), x.getAt() == null ? "" : x.getAt().toString().substring(0, 10)));
                    m.put("done", done);
                    return m;
                }).toList();
    }

    public List<TrainingCompletion> completions() {
        return completions.findByCompanyId(access.companyId());
    }

    public List<Map<String, Object>> allSurveys() {
        if (access.me().can("employees.manage")) {
            return surveys.findByCompanyId(access.companyId()).stream().map(this::surveyView).toList();
        }
        return openSurveys();
    }

    @Transactional
    public TrainingCourse addCourse(Map<String, Object> body) {
        access.need("employees.manage");
        TrainingCourse c = new TrainingCourse();
        c.setId(Ids.next());
        c.setCompanyId(access.companyId());
        c.setTitle(str(body.get("title")));
        c.setDescription(str(body.get("description")));
        if (!str(body.get("dueDate")).isBlank()) c.setDueDate(LocalDate.parse(str(body.get("dueDate"))));
        c.setMandatory(Boolean.TRUE.equals(body.get("mandatory")));
        c.setDept(str(body.get("dept")));
        if (c.getTitle().isBlank()) throw ApiException.badRequest("Enter a course title.");
        audit.log("Training added", c.getTitle());
        TrainingCourse saved = courses.save(c);
        displayIds.assign("training", access.companyId(), saved.getId());
        return saved;
    }

    @Transactional
    public void deleteCourse(String id) {
        access.need("employees.manage");
        courses.deleteById(displayIds.resolve("training", access.companyId(), id));
    }

    @Transactional
    public void completeCourse(String id) {
        id = displayIds.resolve("training", access.companyId(), id);
        if (completions.findByCourseIdAndUserId(id, access.me().userId()).isPresent()) return;
        TrainingCompletion c = new TrainingCompletion();
        c.setId(Ids.next());
        c.setCourseId(id);
        c.setUserId(access.me().userId());
        c.setCompanyId(access.companyId());
        c.setAt(Instant.now());
        completions.save(c);
    }

    public List<Map<String, Object>> openSurveys() {
        return surveys.findByCompanyId(access.companyId()).stream()
                .filter(s -> "Open".equals(s.getStatus()))
                .map(this::surveyView).toList();
    }

    @Transactional
    public Map<String, Object> addSurvey(Map<String, Object> body) {
        access.need("employees.manage");
        Survey s = new Survey();
        s.setId(Ids.next());
        s.setCompanyId(access.companyId());
        s.setTitle(str(body.get("title")));
        s.setAnonymous(Boolean.TRUE.equals(body.get("anonymous")));
        s.setStatus("Open");
        surveys.save(s);
        displayIds.assign("survey", access.companyId(), s.getId());
        Object raw = body.get("questions");
        int i = 0;
        if (raw instanceof List<?> list) {
            for (Object item : list) {
                @SuppressWarnings("unchecked")
                Map<String, Object> q = item instanceof Map<?, ?> m ? (Map<String, Object>) m : Map.of("text", String.valueOf(item), "type", "text");
                SurveyQuestion question = new SurveyQuestion();
                question.setId(Ids.next());
                question.setSurveyId(s.getId());
                question.setCompanyId(access.companyId());
                question.setText(str(q.get("text")));
                question.setType(str(q.getOrDefault("type", "text")));
                question.setSortOrder(i++);
                questions.save(question);
            }
        }
        audit.log("Survey created", s.getTitle());
        return surveyView(s);
    }

    @Transactional
    public void respond(String surveyId, Map<String, Object> body) {
        Survey s = surveys.findById(displayIds.resolve("survey", access.companyId(), surveyId)).orElseThrow(() -> ApiException.notFound("Survey not found."));
        surveyId = s.getId();
        if (!"Open".equals(s.getStatus())) throw ApiException.badRequest("This survey is closed.");
        if (responses.findBySurveyIdAndUserId(surveyId, access.me().userId()).isPresent()) throw ApiException.badRequest("You already submitted this survey.");
        SurveyResponse r = new SurveyResponse();
        r.setId(Ids.next());
        r.setSurveyId(surveyId);
        r.setUserId(access.me().userId());
        r.setCompanyId(access.companyId());
        r.setAt(Instant.now());
        responses.save(r);
        @SuppressWarnings("unchecked")
        Map<String, Object> ans = (Map<String, Object>) body.getOrDefault("answers", body);
        ans.forEach((qid, value) -> {
            SurveyAnswer a = new SurveyAnswer();
            a.setId(Ids.next());
            a.setResponseId(r.getId());
            a.setQuestionId(qid);
            a.setCompanyId(access.companyId());
            a.setValue(String.valueOf(value));
            answers.save(a);
        });
    }

    @Transactional
    public void closeSurvey(String id) {
        access.need("employees.manage");
        Survey s = surveys.findById(displayIds.resolve("survey", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Survey not found."));
        s.setStatus("Closed");
        surveys.save(s);
    }

    public Map<String, Object> surveyResults(String id) {
        access.need("employees.manage");
        Survey s = surveys.findById(displayIds.resolve("survey", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Survey not found."));
        List<Map<String, Object>> qs = new ArrayList<>();
        for (SurveyQuestion q : questions.findBySurveyIdOrderBySortOrderAsc(s.getId())) {
            List<SurveyAnswer> ans = answers.findByQuestionId(q.getId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", q.getId());
            row.put("text", q.getText());
            row.put("type", q.getType());
            if ("rating".equals(q.getType())) {
                row.put("average", ans.stream().mapToDouble(a -> {
                    try { return Double.parseDouble(a.getValue()); } catch (Exception e) { return 0; }
                }).average().orElse(0));
            } else {
                row.put("answers", ans.stream().map(SurveyAnswer::getValue).toList());
            }
            qs.add(row);
        }
        Map<String, Object> m = surveyView(s);
        m.put("results", qs);
        m.put("responses", responses.findBySurveyId(id).size());
        return m;
    }

    private void event(Candidate c, String stage, String note) {
        CandidateEvent e = new CandidateEvent();
        e.setId(Ids.next());
        e.setCandidateId(c.getId());
        e.setCompanyId(c.getCompanyId());
        e.setStage(stage);
        e.setNote(note);
        e.setAt(Instant.now());
        events.save(e);
    }

    private Map<String, Object> candidateView(Candidate c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("jobId", c.getJobId());
        m.put("name", c.getName());
        m.put("email", c.getEmail());
        m.put("phone", c.getPhone());
        m.put("source", c.getSource());
        m.put("stage", c.getStage());
        m.put("interviewDate", c.getInterviewDate());
        m.put("ctc", c.getCtc());
        m.put("log", events.findByCandidateIdOrderByAtAsc(c.getId()).stream().map(e -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("at", e.getAt());
            row.put("text", (e.getNote() == null || e.getNote().isBlank() ? e.getStage() : e.getNote()));
            return row;
        }).toList());
        return m;
    }

    private int parseCtc(Object v) {
        if (v instanceof Number n) return n.intValue();
        String digits = String.valueOf(v).replaceAll("[^0-9]", "");
        try { return digits.isBlank() ? 0 : Integer.parseInt(digits); } catch (Exception e) { return 0; }
    }

    private Map<String, Object> courseView(TrainingCourse c, boolean done) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("title", c.getTitle());
        m.put("description", c.getDescription());
        m.put("dueDate", c.getDueDate());
        m.put("mandatory", c.isMandatory());
        m.put("dept", c.getDept());
        m.put("completed", done);
        return m;
    }

    private Map<String, Object> surveyView(Survey s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.getId());
        m.put("title", s.getTitle());
        m.put("anonymous", s.isAnonymous());
        m.put("status", s.getStatus());
        m.put("submitted", responses.findBySurveyIdAndUserId(s.getId(), access.me().userId()).isPresent());
        m.put("questions", questions.findBySurveyIdOrderBySortOrderAsc(s.getId()));
        return m;
    }

    private String str(Object v) { return v == null ? "" : String.valueOf(v); }
    private int num(Object v) {
        if (v instanceof Number n) return n.intValue();
        try { return Integer.parseInt(String.valueOf(v)); } catch (Exception e) { return 0; }
    }
}
