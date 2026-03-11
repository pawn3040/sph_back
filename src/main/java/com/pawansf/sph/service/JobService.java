package com.pawansf.sph.service;

import com.pawansf.sph.dto.*;
import com.pawansf.sph.entity.*;
import com.pawansf.sph.exception.BadRequestException;
import com.pawansf.sph.exception.ResourceNotFoundException;
import com.pawansf.sph.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final JobItemRepository jobItemRepository;
    private final CompanyItemRepository companyItemRepository;
    private final JobItemAssignmentRepository assignmentRepository;
    private final SubContractorRepository subContractorRepository;
    private final DailyProgressRepository dailyProgressRepository;
    private final PermissionService permissionService;

    @Transactional
    public JobResponse createJob(User user, JobRequest request) {
        permissionService.checkPermission(user, UserPermission.ResourceType.JOBS, "add");

        Job job = Job.builder()
                .company(user.getCompany())
                .siteName(request.getSiteName())
                .description(request.getDescription())
                .client(request.getClient())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .createdBy(user)
                .build();
        job = jobRepository.save(job);

        if (request.getItems() != null) {
            for (JobItemDto itemDto : request.getItems()) {
                CompanyItem ci = companyItemRepository.findById(itemDto.getCompanyItemId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Company item not found: " + itemDto.getCompanyItemId()));
                if (!ci.getCompany().getId().equals(user.getCompany().getId())) {
                    throw new BadRequestException("Item does not belong to your company");
                }

                JobItem jobItem = JobItem.builder()
                        .job(job)
                        .companyItem(ci)
                        .quantity(itemDto.getQuantity())
                        .build();
                jobItemRepository.save(jobItem);
            }
        }

        return mapToResponse(job);
    }

    public List<JobResponse> getJobs(User user) {
        permissionService.checkPermission(user, UserPermission.ResourceType.JOBS, "show");
        return jobRepository.findByCompanyId(user.getCompany().getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public JobResponse getJob(User user, Long jobId) {
        permissionService.checkPermission(user, UserPermission.ResourceType.JOBS, "show");
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        validateCompany(user, job);
        return mapToResponse(job);
    }

    @Transactional
    public JobResponse updateJob(User user, Long jobId, JobRequest request) {
        permissionService.checkPermission(user, UserPermission.ResourceType.JOBS, "edit");
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        validateCompany(user, job);

        job.setSiteName(request.getSiteName());
        job.setDescription(request.getDescription());
        job.setClient(request.getClient());
        job.setStartDate(request.getStartDate());
        job.setEndDate(request.getEndDate());
        job = jobRepository.save(job);
        return mapToResponse(job);
    }

    @Transactional
    public void deleteJob(User user, Long jobId) {
        permissionService.checkPermission(user, UserPermission.ResourceType.JOBS, "delete");
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        validateCompany(user, job);
        jobRepository.delete(job);
    }

    @Transactional
    public JobResponse addJobItem(User user, Long jobId, JobItemDto itemDto) {
        permissionService.checkPermission(user, UserPermission.ResourceType.JOBS, "edit");
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        validateCompany(user, job);

        CompanyItem ci = companyItemRepository.findById(itemDto.getCompanyItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Company item not found"));

        JobItem jobItem = JobItem.builder()
                .job(job)
                .companyItem(ci)
                .quantity(itemDto.getQuantity())
                .build();
        jobItemRepository.save(jobItem);

        return mapToResponse(job);
    }

    @Transactional
    public AssignmentResponse assignItem(User user, AssignmentRequest request) {
        permissionService.checkPermission(user, UserPermission.ResourceType.JOBS, "edit");

        JobItem jobItem = jobItemRepository.findById(request.getJobItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Job item not found"));

        // Check total assigned doesn't exceed quantity
        List<JobItemAssignment> existing = assignmentRepository.findByJobItemId(jobItem.getId());
        int totalAssigned = existing.stream().mapToInt(JobItemAssignment::getAssignedQuantity).sum();
        if (totalAssigned + request.getQuantity() > jobItem.getQuantity()) {
            throw new BadRequestException("Cannot assign more than available quantity. Available: " +
                    (jobItem.getQuantity() - totalAssigned));
        }

        SubContractor sc = subContractorRepository.findById(request.getSubContractorId())
                .orElseThrow(() -> new ResourceNotFoundException("Sub contractor not found"));

        JobItemAssignment assignment = JobItemAssignment.builder()
                .jobItem(jobItem)
                .subContractor(sc)
                .assignedQuantity(request.getQuantity())
                .assignedDate(LocalDate.now())
                .build();
        assignment = assignmentRepository.save(assignment);

        return mapToAssignmentResponse(assignment);
    }

    @Transactional
    public AssignmentResponse updateProgress(User user, Long assignmentId, DailyProgressRequest request) {
        permissionService.checkPermission(user, UserPermission.ResourceType.JOBS, "edit");

        JobItemAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        DailyProgress progress = DailyProgress.builder()
                .jobItemAssignment(assignment)
                .date(request.getDate() != null ? request.getDate() : LocalDate.now())
                .quantityCompleted(request.getQuantityCompleted())
                .notes(request.getNotes())
                .build();
        dailyProgressRepository.save(progress);

        // Update completed quantity
        int totalCompleted = assignment.getCompletedQuantity() + request.getQuantityCompleted();
        assignment.setCompletedQuantity(totalCompleted);

        if (totalCompleted >= assignment.getAssignedQuantity()) {
            assignment.setStatus(JobItemAssignment.AssignmentStatus.COMPLETED);
            assignment.setCompletedDate(request.getDate() != null ? request.getDate() : LocalDate.now());
        }

        assignment = assignmentRepository.save(assignment);
        return mapToAssignmentResponse(assignment);
    }

    @Transactional
    public AssignmentResponse completeAssignment(User user, Long assignmentId) {
        permissionService.checkPermission(user, UserPermission.ResourceType.JOBS, "edit");

        JobItemAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        assignment.setStatus(JobItemAssignment.AssignmentStatus.COMPLETED);
        assignment.setCompletedQuantity(assignment.getAssignedQuantity());
        assignment.setCompletedDate(LocalDate.now());
        assignment = assignmentRepository.save(assignment);
        return mapToAssignmentResponse(assignment);
    }

    private void validateCompany(User user, Job job) {
        if (!job.getCompany().getId().equals(user.getCompany().getId())) {
            throw new ResourceNotFoundException("Job not found");
        }
    }

    private JobResponse mapToResponse(Job job) {
        List<JobItem> items = jobItemRepository.findByJobId(job.getId());
        List<JobItemResponse> itemResponses = items.stream()
                .map(this::mapToJobItemResponse)
                .collect(Collectors.toList());

        return JobResponse.builder()
                .id(job.getId())
                .siteName(job.getSiteName())
                .description(job.getDescription())
                .client(job.getClient())
                .startDate(job.getStartDate())
                .endDate(job.getEndDate())
                .status(job.getStatus().name())
                .createdByName(job.getCreatedBy() != null ? job.getCreatedBy().getName() : null)
                .items(itemResponses)
                .createdAt(job.getCreatedAt() != null ? job.getCreatedAt().toString() : null)
                .build();
    }

    private JobItemResponse mapToJobItemResponse(JobItem ji) {
        List<JobItemAssignment> assignments = assignmentRepository.findByJobItemId(ji.getId());
        List<AssignmentResponse> assignmentResponses = assignments.stream()
                .map(this::mapToAssignmentResponse)
                .collect(Collectors.toList());

        return JobItemResponse.builder()
                .id(ji.getId())
                .companyItemId(ji.getCompanyItem().getId())
                .itemName(ji.getCompanyItem().getItem().getName())
                .sizeDescription(ji.getCompanyItem().getItem().getSizeDescription())
                .quantity(ji.getQuantity())
                .clientCost(ji.getCompanyItem().getClientCost())
                .subcontractorCost(ji.getCompanyItem().getSubcontractorCost())
                .assignments(assignmentResponses)
                .build();
    }

    private AssignmentResponse mapToAssignmentResponse(JobItemAssignment a) {
        List<DailyProgress> progressList = dailyProgressRepository.findByJobItemAssignmentId(a.getId());
        List<DailyProgressResponse> progressResponses = progressList.stream()
                .map(p -> DailyProgressResponse.builder()
                        .id(p.getId())
                        .date(p.getDate())
                        .quantityCompleted(p.getQuantityCompleted())
                        .notes(p.getNotes())
                        .build())
                .collect(Collectors.toList());

        return AssignmentResponse.builder()
                .id(a.getId())
                .subContractorId(a.getSubContractor().getId())
                .subContractorName(a.getSubContractor().getName())
                .assignedQuantity(a.getAssignedQuantity())
                .completedQuantity(a.getCompletedQuantity())
                .status(a.getStatus().name())
                .assignedDate(a.getAssignedDate())
                .completedDate(a.getCompletedDate())
                .progressList(progressResponses)
                .build();
    }
}
