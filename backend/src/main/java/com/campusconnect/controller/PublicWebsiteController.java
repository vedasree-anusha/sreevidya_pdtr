package com.campusconnect.controller;

import com.campusconnect.dto.*;
import com.campusconnect.repository.PublicWebsiteRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class PublicWebsiteController {

    private final PublicWebsiteRepository repository;

    public PublicWebsiteController(PublicWebsiteRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/college")
    public ResponseEntity<CollegeProfile> getCollegeProfile() {
        return repository.findCollegeProfile()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/streams")
    public List<AcademicStream> getStreams() {
        return repository.findActiveStreams();
    }

    @GetMapping("/faculty")
    public List<FacultyProfile> getFaculty() {
        return repository.findPublishedFaculty();
    }

    @GetMapping("/announcements")
    public List<Announcement> getAnnouncements() {
        return repository.findActiveAnnouncements();
    }

    @PostMapping("/admission-enquiries")
    public ResponseEntity<Map<String, String>> submitEnquiry(
            @Valid @RequestBody AdmissionEnquiryRequest request) {

        repository.saveAdmissionEnquiry(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                        "message",
                        "Your admission enquiry has been submitted successfully."
                ));
    }
}