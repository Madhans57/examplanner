package com.examplanner.repository;

import com.examplanner.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    /**
     * Fetches all users with their associated student/invigilator profiles eagerly.
     * Prevents N+1 queries when iterating and mapping to UserResponse.
     */
    @Query("""
            select u from User u
            left join fetch u.studentProfile
            left join fetch u.invigilatorProfile
            order by u.id
            """)
    List<User> findAllWithProfiles();
}
