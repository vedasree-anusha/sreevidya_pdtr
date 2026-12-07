package com.campusconnect.user;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<User> findByEmail(String email) {

        String sql = """
            SELECT id, email, password_hash, status
            FROM app_user
            WHERE LOWER(email) = LOWER(?)
            """;

        try {
            UserRow userRow = jdbcTemplate.queryForObject(
                    sql,
                    (rs, rowNum) -> new UserRow(
                            rs.getObject("id", UUID.class),
                            rs.getString("email"),
                            rs.getString("password_hash"),
                            rs.getString("status")
                    ),
                    email
            );

            if (userRow == null) {
                return Optional.empty();
            }

            List<String> roles = findRolesByUserId(userRow.id());

            User user = new User(
                    userRow.id(),
                    userRow.email(),
                    userRow.passwordHash(),
                    userRow.status(),
                    roles
            );

            return Optional.of(user);

        } catch (EmptyResultDataAccessException exception) {
            return Optional.empty();
        }
    }

    public void lockRoleForProvisioning(Role role) {
        String sql = """
            SELECT id
            FROM app_role
            WHERE name = ?
            FOR UPDATE
            """;

        jdbcTemplate.queryForObject(sql, Long.class, role.name());
    }

    public boolean existsByRole(Role role) {
        String sql = """
            SELECT EXISTS (
                SELECT 1
                FROM app_user_role ur
                JOIN app_role r ON r.id = ur.role_id
                WHERE r.name = ?
            )
            """;

        return Boolean.TRUE.equals(
                jdbcTemplate.queryForObject(sql, Boolean.class, role.name())
        );
    }

    private List<String> findRolesByUserId(UUID userId) {

        String sql = """
            SELECT r.name
            FROM app_role r
            JOIN app_user_role ur ON r.id = ur.role_id
            WHERE ur.user_id = ?
            """;

        return jdbcTemplate.queryForList(
                sql,
                String.class,
                userId
        );
    }

    @Transactional 
    public void createUser(
            UUID userId,
            String email,
            String passwordHash,
            Role role
    ) {

        String insertUserSql = """
            INSERT INTO app_user (id, email, password_hash, status)
            VALUES (?, ?, ?, 'ACTIVE')
            """;

        jdbcTemplate.update(
                insertUserSql,
                userId,
                email,
                passwordHash
        );

        String assignRoleSql = """
            INSERT INTO app_user_role (user_id, role_id)
            SELECT ?, id
            FROM app_role
            WHERE name = ?
            """;

        int updatedRows = jdbcTemplate.update(
                assignRoleSql,
                userId,
                role.name()
        );

        if (updatedRows != 1) {
            throw new IllegalStateException(
                    "Role not found: " + role.name()
            );
        }
    }

    private record UserRow(
            UUID id,
            String email,
            String passwordHash,
            String status
    ) {}
}
