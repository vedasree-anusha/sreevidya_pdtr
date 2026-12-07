package com.campusconnect.admin;

import com.campusconnect.admin.dto.AdminAnnouncement;
import com.campusconnect.admin.dto.AdminFaculty;
import com.campusconnect.admin.dto.AdminStream;
import com.campusconnect.admin.dto.AnnouncementRequest;
import com.campusconnect.admin.dto.CollegeProfileRequest;
import com.campusconnect.admin.dto.FacultyRequest;
import com.campusconnect.admin.dto.StreamRequest;
import com.campusconnect.dto.CollegeProfile;
import com.campusconnect.repository.PublicWebsiteRepository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

@Repository
public class AdminContentRepository {

    private final JdbcTemplate jdbcTemplate;
    private final PublicWebsiteRepository publicWebsiteRepository;

    public AdminContentRepository(
            JdbcTemplate jdbcTemplate,
            PublicWebsiteRepository publicWebsiteRepository
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.publicWebsiteRepository = publicWebsiteRepository;
    }

    public Optional<CollegeProfile> findCollegeProfile() {
        return publicWebsiteRepository.findCollegeProfile();
    }

    @Transactional
    public CollegeProfile saveCollegeProfile(CollegeProfileRequest request) {
        String updateSql = """
            UPDATE college_profile
            SET college_name = ?, tagline = ?, description = ?, address = ?,
                phone = ?, email = ?, principal_name = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = (SELECT MIN(id) FROM college_profile)
            """;

        int updated = jdbcTemplate.update(
                updateSql,
                request.collegeName(),
                request.tagline(),
                request.description(),
                request.address(),
                request.phone(),
                request.email(),
                request.principalName()
        );

        if (updated == 0) {
            jdbcTemplate.update(
                    """
                    INSERT INTO college_profile
                        (college_name, tagline, description, address, phone, email, principal_name)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """,
                    request.collegeName(),
                    request.tagline(),
                    request.description(),
                    request.address(),
                    request.phone(),
                    request.email(),
                    request.principalName()
            );
        }

        return findCollegeProfile().orElseThrow(() ->
                new IllegalStateException("College profile was saved but could not be loaded.")
        );
    }

    public List<AdminFaculty> findAllFaculty() {
        return jdbcTemplate.query(
                """
                SELECT id, full_name, designation, qualification, subjects,
                       biography, photo_url, display_order, published
                FROM faculty_profiles
                ORDER BY display_order, id
                """,
                (rs, rowNum) -> new AdminFaculty(
                        rs.getLong("id"),
                        rs.getString("full_name"),
                        rs.getString("designation"),
                        rs.getString("qualification"),
                        rs.getString("subjects"),
                        rs.getString("biography"),
                        rs.getString("photo_url"),
                        rs.getInt("display_order"),
                        rs.getBoolean("published")
                )
        );
    }

    public AdminFaculty createFaculty(FacultyRequest request) {
        Long id = jdbcTemplate.queryForObject(
                """
                INSERT INTO faculty_profiles
                    (full_name, designation, qualification, subjects, biography,
                     photo_url, display_order, published)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """,
                Long.class,
                request.fullName(),
                request.designation(),
                request.qualification(),
                request.subjects(),
                request.biography(),
                request.photoUrl(),
                request.displayOrder(),
                request.published()
        );

        return findFacultyById(id);
    }

    public AdminFaculty updateFaculty(long id, FacultyRequest request) {
        int updated = jdbcTemplate.update(
                """
                UPDATE faculty_profiles
                SET full_name = ?, designation = ?, qualification = ?, subjects = ?,
                    biography = ?, photo_url = ?, display_order = ?, published = ?
                WHERE id = ?
                """,
                request.fullName(),
                request.designation(),
                request.qualification(),
                request.subjects(),
                request.biography(),
                request.photoUrl(),
                request.displayOrder(),
                request.published(),
                id
        );
        requireUpdated(updated, "Faculty profile", id);
        return findFacultyById(id);
    }

    public void deleteFaculty(long id) {
        requireUpdated(
                jdbcTemplate.update(
                        "UPDATE faculty_profiles SET published = FALSE WHERE id = ?",
                        id
                ),
                "Faculty profile",
                id
        );
    }

    public List<AdminStream> findAllStreams() {
        return jdbcTemplate.query(
                """
                SELECT id, name, description, display_order, active
                FROM academic_streams
                ORDER BY display_order, id
                """,
                (rs, rowNum) -> new AdminStream(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getInt("display_order"),
                        rs.getBoolean("active")
                )
        );
    }

    public AdminStream createStream(StreamRequest request) {
        Long id = jdbcTemplate.queryForObject(
                """
                INSERT INTO academic_streams (name, description, display_order, active)
                VALUES (?, ?, ?, ?)
                RETURNING id
                """,
                Long.class,
                request.name(),
                request.description(),
                request.displayOrder(),
                request.active()
        );
        return findStreamById(id);
    }

    public AdminStream updateStream(long id, StreamRequest request) {
        int updated = jdbcTemplate.update(
                """
                UPDATE academic_streams
                SET name = ?, description = ?, display_order = ?, active = ?
                WHERE id = ?
                """,
                request.name(),
                request.description(),
                request.displayOrder(),
                request.active(),
                id
        );
        requireUpdated(updated, "Academic stream", id);
        return findStreamById(id);
    }

    public void deleteStream(long id) {
        requireUpdated(
                jdbcTemplate.update(
                        "UPDATE academic_streams SET active = FALSE WHERE id = ?",
                        id
                ),
                "Academic stream",
                id
        );
    }

    public List<AdminAnnouncement> findAllAnnouncements() {
        return jdbcTemplate.query(
                """
                SELECT id, title, description, published_on, active
                FROM announcements
                ORDER BY published_on DESC, id DESC
                """,
                (rs, rowNum) -> new AdminAnnouncement(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getDate("published_on").toLocalDate(),
                        rs.getBoolean("active")
                )
        );
    }

    public AdminAnnouncement createAnnouncement(AnnouncementRequest request) {
        Long id = jdbcTemplate.queryForObject(
                """
                INSERT INTO announcements (title, description, published_on, active)
                VALUES (?, ?, ?, ?)
                RETURNING id
                """,
                Long.class,
                request.title(),
                request.description(),
                request.publishedOn(),
                request.active()
        );
        return findAnnouncementById(id);
    }

    public AdminAnnouncement updateAnnouncement(
            long id,
            AnnouncementRequest request
    ) {
        int updated = jdbcTemplate.update(
                """
                UPDATE announcements
                SET title = ?, description = ?, published_on = ?, active = ?
                WHERE id = ?
                """,
                request.title(),
                request.description(),
                request.publishedOn(),
                request.active(),
                id
        );
        requireUpdated(updated, "Announcement", id);
        return findAnnouncementById(id);
    }

    public void deleteAnnouncement(long id) {
        requireUpdated(
                jdbcTemplate.update(
                        "UPDATE announcements SET active = FALSE WHERE id = ?",
                        id
                ),
                "Announcement",
                id
        );
    }

    private AdminFaculty findFacultyById(long id) {
        return jdbcTemplate.queryForObject(
                """
                SELECT id, full_name, designation, qualification, subjects,
                       biography, photo_url, display_order, published
                FROM faculty_profiles
                WHERE id = ?
                """,
                (rs, rowNum) -> new AdminFaculty(
                        rs.getLong("id"),
                        rs.getString("full_name"),
                        rs.getString("designation"),
                        rs.getString("qualification"),
                        rs.getString("subjects"),
                        rs.getString("biography"),
                        rs.getString("photo_url"),
                        rs.getInt("display_order"),
                        rs.getBoolean("published")
                ),
                id
        );
    }

    private AdminStream findStreamById(long id) {
        return jdbcTemplate.queryForObject(
                """
                SELECT id, name, description, display_order, active
                FROM academic_streams
                WHERE id = ?
                """,
                (rs, rowNum) -> new AdminStream(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getInt("display_order"),
                        rs.getBoolean("active")
                ),
                id
        );
    }

    private AdminAnnouncement findAnnouncementById(long id) {
        return jdbcTemplate.queryForObject(
                """
                SELECT id, title, description, published_on, active
                FROM announcements
                WHERE id = ?
                """,
                (rs, rowNum) -> new AdminAnnouncement(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getDate("published_on").toLocalDate(),
                        rs.getBoolean("active")
                ),
                id
        );
    }

    private void requireUpdated(int updated, String entity, long id) {
        if (updated == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    entity + " not found: " + id
            );
        }
    }
}
