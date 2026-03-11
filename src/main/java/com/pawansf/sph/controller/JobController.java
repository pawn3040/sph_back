package com.pawansf.sph.controller;

import com.pawansf.sph.dto.*;
import com.pawansf.sph.entity.User;
import com.pawansf.sph.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @PostMapping
    public ResponseEntity<ApiResponse> createJob(Authentication authentication,
            @RequestBody JobRequest request) {
        User user = (User) authentication.getPrincipal();
        JobResponse response = jobService.createJob(user, request);
        return ResponseEntity.ok(ApiResponse.success("Job created", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getJobs(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        List<JobResponse> responses = jobService.getJobs(user);
        return ResponseEntity.ok(ApiResponse.success("Jobs list", responses));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getJob(Authentication authentication, @PathVariable Long id) {
        User user = (User) authentication.getPrincipal();
        JobResponse response = jobService.getJob(user, id);
        return ResponseEntity.ok(ApiResponse.success("Job details", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateJob(Authentication authentication,
            @PathVariable Long id,
            @RequestBody JobRequest request) {
        User user = (User) authentication.getPrincipal();
        JobResponse response = jobService.updateJob(user, id, request);
        return ResponseEntity.ok(ApiResponse.success("Job updated", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteJob(Authentication authentication, @PathVariable Long id) {
        User user = (User) authentication.getPrincipal();
        jobService.deleteJob(user, id);
        return ResponseEntity.ok(ApiResponse.success("Job deleted"));
    }

    @PostMapping("/{id}/items")
    public ResponseEntity<ApiResponse> addJobItem(Authentication authentication,
            @PathVariable Long id,
            @RequestBody JobItemDto request) {
        User user = (User) authentication.getPrincipal();
        JobResponse response = jobService.addJobItem(user, id, request);
        return ResponseEntity.ok(ApiResponse.success("Job item added", response));
    }

    @PostMapping("/assign")
    public ResponseEntity<ApiResponse> assignItem(Authentication authentication,
            @RequestBody AssignmentRequest request) {
        User user = (User) authentication.getPrincipal();
        AssignmentResponse response = jobService.assignItem(user, request);
        return ResponseEntity.ok(ApiResponse.success("Item assigned", response));
    }

    @PostMapping("/assignments/{id}/progress")
    public ResponseEntity<ApiResponse> updateProgress(Authentication authentication,
            @PathVariable Long id,
            @RequestBody DailyProgressRequest request) {
        User user = (User) authentication.getPrincipal();
        AssignmentResponse response = jobService.updateProgress(user, id, request);
        return ResponseEntity.ok(ApiResponse.success("Progress updated", response));
    }

    @PostMapping("/assignments/{id}/complete")
    public ResponseEntity<ApiResponse> completeAssignment(Authentication authentication,
            @PathVariable Long id) {
        User user = (User) authentication.getPrincipal();
        AssignmentResponse response = jobService.completeAssignment(user, id);
        return ResponseEntity.ok(ApiResponse.success("Assignment completed", response));
    }
}
