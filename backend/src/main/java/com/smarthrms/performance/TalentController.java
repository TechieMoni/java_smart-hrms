package com.smarthrms.performance;

import com.smarthrms.common.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class TalentController {
    private final TalentService talent;

    public TalentController(TalentService talent) {
        this.talent = talent;
    }

    @GetMapping("/performance/goals")
    public ApiResponse<?> goals() { return ApiResponse.ok(talent.myGoals()); }

    @PostMapping("/performance/goals")
    public ApiResponse<?> addGoal(@RequestBody Map<String, Object> body) { return ApiResponse.ok(talent.saveGoal(null, body)); }

    @PatchMapping("/performance/goals/{id}")
    public ApiResponse<?> patchGoal(@PathVariable String id, @RequestBody Map<String, Object> body) { return ApiResponse.ok(talent.saveGoal(id, body)); }

    @DeleteMapping("/performance/goals/{id}")
    public ApiResponse<Void> deleteGoal(@PathVariable String id) { talent.deleteGoal(id); return ApiResponse.ok("Deleted", null); }

    @GetMapping("/performance/team")
    public ApiResponse<?> team() { return ApiResponse.ok(talent.teamPerformance()); }

    @PutMapping("/performance/reviews/{userId}")
    public ApiResponse<?> review(@PathVariable String userId, @RequestBody Map<String, Object> body) { return ApiResponse.ok(talent.review(userId, body)); }

    @GetMapping("/recruitment/jobs")
    public ApiResponse<?> jobs() { return ApiResponse.ok(talent.jobList()); }

    @PostMapping("/recruitment/jobs")
    public ApiResponse<?> addJob(@RequestBody Map<String, Object> body) { return ApiResponse.ok(talent.saveJob(null, body)); }

    @PutMapping("/recruitment/jobs/{id}")
    public ApiResponse<?> saveJob(@PathVariable String id, @RequestBody Map<String, Object> body) { return ApiResponse.ok(talent.saveJob(id, body)); }

    @GetMapping("/recruitment/candidates")
    public ApiResponse<?> candidates() { return ApiResponse.ok(talent.candidateList()); }

    @PostMapping("/recruitment/candidates")
    public ApiResponse<?> addCandidate(@RequestBody Map<String, Object> body) { return ApiResponse.ok(talent.saveCandidate(body)); }

    @PutMapping("/recruitment/candidates/{id}")
    public ApiResponse<?> saveCandidate(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(talent.saveCandidateDetails(id, body));
    }

    @PostMapping("/recruitment/candidates/{id}/stage")
    public ApiResponse<?> stage(@PathVariable String id, @RequestBody Map<String, Object> body) { return ApiResponse.ok(talent.moveCandidate(id, body)); }

    @PostMapping("/recruitment/candidates/{id}/convert")
    public ApiResponse<?> convert(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) {
        return ApiResponse.ok(talent.convertCandidate(id, body == null ? Map.of() : body));
    }

    @GetMapping("/assets")
    public ApiResponse<?> assets() { return ApiResponse.ok(talent.assetList()); }

    @GetMapping("/assets/mine")
    public ApiResponse<?> myAssets() { return ApiResponse.ok(talent.myAssets()); }

    @PostMapping("/assets")
    public ApiResponse<?> addAsset(@RequestBody Map<String, Object> body) { return ApiResponse.ok(talent.addAsset(body)); }

    @PostMapping("/assets/{id}/assign")
    public ApiResponse<?> assign(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(talent.assignAsset(id, String.valueOf(body.get("userId"))));
    }

    @PostMapping("/assets/{id}/return")
    public ApiResponse<?> ret(@PathVariable String id) { return ApiResponse.ok(talent.returnAsset(id)); }

    @PostMapping("/assets/{id}/retire")
    public ApiResponse<?> retire(@PathVariable String id) { return ApiResponse.ok(talent.retireAsset(id)); }

    @GetMapping("/training/mine")
    public ApiResponse<?> myTraining() { return ApiResponse.ok(talent.myTraining()); }

    @GetMapping("/training")
    public ApiResponse<?> training() { return ApiResponse.ok(talent.allTraining()); }

    @GetMapping("/training/completions")
    public ApiResponse<?> completions() { return ApiResponse.ok(talent.completions()); }

    @PostMapping("/training")
    public ApiResponse<?> addTraining(@RequestBody Map<String, Object> body) { return ApiResponse.ok(talent.addCourse(body)); }

    @DeleteMapping("/training/{id}")
    public ApiResponse<Void> deleteTraining(@PathVariable String id) { talent.deleteCourse(id); return ApiResponse.ok("Deleted", null); }

    @PostMapping("/training/{id}/complete")
    public ApiResponse<Void> complete(@PathVariable String id) { talent.completeCourse(id); return ApiResponse.ok("Completed", null); }

    @GetMapping("/surveys/open")
    public ApiResponse<?> surveys() { return ApiResponse.ok(talent.openSurveys()); }

    @GetMapping("/surveys")
    public ApiResponse<?> allSurveys() { return ApiResponse.ok(talent.allSurveys()); }

    @PostMapping("/surveys")
    public ApiResponse<?> addSurvey(@RequestBody Map<String, Object> body) { return ApiResponse.ok(talent.addSurvey(body)); }

    @PostMapping("/surveys/{id}/responses")
    public ApiResponse<Void> respond(@PathVariable String id, @RequestBody Map<String, Object> body) {
        talent.respond(id, body);
        return ApiResponse.ok("Submitted", null);
    }

    @PostMapping("/surveys/{id}/close")
    public ApiResponse<Void> close(@PathVariable String id) { talent.closeSurvey(id); return ApiResponse.ok("Closed", null); }

    @GetMapping("/surveys/{id}/results")
    public ApiResponse<?> results(@PathVariable String id) { return ApiResponse.ok(talent.surveyResults(id)); }
}
