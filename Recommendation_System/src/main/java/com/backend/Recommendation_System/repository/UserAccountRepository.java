package com.backend.Recommendation_System.repository;

import com.backend.Recommendation_System.entity.UserAccount;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByEmail(String email);
    Optional<UserAccount> findByGoogleSubject(String googleSubject);
    boolean existsByEmail(String email);
}
