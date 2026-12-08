package kz.university.spring.repository;

import kz.university.spring.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcUserRepository implements UserRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void save(User user) {

        String sql = """
                INSERT INTO users (username, created_at)
                VALUES (?, ?)
                """;

        jdbcTemplate.update(
                sql,
                user.username(),
                user.createdAt()
        );

        System.out.println("User saved: " + user.username());
    }
}
