package com.campusconnect.admin;

import com.campusconnect.admin.dto.AdminContentResponse;
import com.campusconnect.admin.dto.AdminAnnouncement;
import com.campusconnect.admin.dto.AdminFaculty;
import com.campusconnect.admin.dto.AdminStream;
import com.campusconnect.admin.dto.AnnouncementRequest;
import com.campusconnect.admin.dto.CollegeProfileRequest;
import com.campusconnect.admin.dto.FacultyRequest;
import com.campusconnect.admin.dto.StreamRequest;
import com.campusconnect.dto.CollegeProfile;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminContentRepository contentRepository;

    public AdminController(AdminContentRepository contentRepository) {
        this.contentRepository = contentRepository;
    }

    @GetMapping("/dashboard")
    public Map<String, String> dashboard() {
        return Map.of(
                "message", "Admin dashboard access granted",
                "role", "ADMIN"
        );
    }

    @GetMapping("/content")
    public AdminContentResponse content() {
        CollegeProfile college = contentRepository.findCollegeProfile()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "College profile not found"
                ));

        return new AdminContentResponse(
                college,
                contentRepository.findAllFaculty(),
                contentRepository.findAllStreams(),
                contentRepository.findAllAnnouncements()
        );
    }

    @PutMapping("/college")
    public CollegeProfile updateCollege(
            @Valid @RequestBody CollegeProfileRequest request
    ) {
        return contentRepository.saveCollegeProfile(request);
    }

    @GetMapping("/faculty")
    public List<AdminFaculty> faculty() {
        return contentRepository.findAllFaculty();
    }

    @PostMapping("/faculty")
    public ResponseEntity<AdminFaculty> createFaculty(
            @Valid @RequestBody FacultyRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(contentRepository.createFaculty(request));
    }

    @PutMapping("/faculty/{id}")
    public AdminFaculty updateFaculty(
            @PathVariable long id,
            @Valid @RequestBody FacultyRequest request
    ) {
        return contentRepository.updateFaculty(id, request);
    }

    @DeleteMapping("/faculty/{id}")
    public ResponseEntity<Void> deleteFaculty(@PathVariable long id) {
        contentRepository.deleteFaculty(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/streams")
    public List<AdminStream> streams() {
        return contentRepository.findAllStreams();
    }

    @PostMapping("/streams")
    public ResponseEntity<AdminStream> createStream(
            @Valid @RequestBody StreamRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(contentRepository.createStream(request));
    }

    @PutMapping("/streams/{id}")
    public AdminStream updateStream(
            @PathVariable long id,
            @Valid @RequestBody StreamRequest request
    ) {
        return contentRepository.updateStream(id, request);
    }

    @DeleteMapping("/streams/{id}")
    public ResponseEntity<Void> deleteStream(@PathVariable long id) {
        contentRepository.deleteStream(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/announcements")
    public List<AdminAnnouncement> announcements() {
        return contentRepository.findAllAnnouncements();
    }

    @PostMapping("/announcements")
    public ResponseEntity<AdminAnnouncement> createAnnouncement(
            @Valid @RequestBody AnnouncementRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(contentRepository.createAnnouncement(request));
    }

    @PutMapping("/announcements/{id}")
    public AdminAnnouncement updateAnnouncement(
            @PathVariable long id,
            @Valid @RequestBody AnnouncementRequest request
    ) {
        return contentRepository.updateAnnouncement(id, request);
    }

    @DeleteMapping("/announcements/{id}")
    public ResponseEntity<Void> deleteAnnouncement(@PathVariable long id) {
        contentRepository.deleteAnnouncement(id);
        return ResponseEntity.noContent().build();
    }
}
