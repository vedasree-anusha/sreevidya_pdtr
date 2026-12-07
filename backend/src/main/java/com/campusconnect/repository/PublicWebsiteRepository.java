
package com.campusconnect.repository;

import com.campusconnect.dto.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PublicWebsiteRepository {

    private final JdbcTemplate jdbcTemplate;

    public PublicWebsiteRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<CollegeProfile> findCollegeProfile() {
        String sql = """
            SELECT id, college_name, tagline, description,
                   address, phone, email, principal_name
            FROM college_profile
            ORDER BY id
            LIMIT 1
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new CollegeProfile(
                        rs.getLong("id"),
                        rs.getString("college_name"),
                        rs.getString("tagline"),
                        rs.getString("description"),
                        rs.getString("address"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("principal_name")
                )
        ).stream().findFirst();
    }

    public List<AcademicStream> findActiveStreams() {
        String sql = """
            SELECT id, name, description, display_order
            FROM academic_streams
            WHERE active = TRUE
            ORDER BY display_order
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new AcademicStream(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getInt("display_order")
                )
        );
    }

    public List<FacultyProfile> findPublishedFaculty() {
        String sql = """
            SELECT id, full_name, designation, qualification,
                   subjects, biography, photo_url
            FROM faculty_profiles
            WHERE published = TRUE
            ORDER BY display_order
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new FacultyProfile(
                        rs.getLong("id"),
                        rs.getString("full_name"),
                        rs.getString("designation"),
                        rs.getString("qualification"),
                        rs.getString("subjects"),
                        rs.getString("biography"),
                        rs.getString("photo_url")
                )
        );
    }

    public List<Announcement> findActiveAnnouncements() {
        String sql = """
            SELECT id, title, description, published_on
            FROM announcements
            WHERE active = TRUE
            ORDER BY published_on DESC, id DESC
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Announcement(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getDate("published_on").toLocalDate()
                )
        );
    }

    public void saveAdmissionEnquiry(AdmissionEnquiryRequest request) {
        String sql = """
            INSERT INTO admission_enquiries
                (student_name, phone, email, interested_stream, message)
            VALUES (?, ?, ?, ?, ?)
            """;

        jdbcTemplate.update(
                sql,
                request.studentName(),
                request.phone(),
                request.email(),
                request.interestedStream(),
                request.message()
        );
    }
}
