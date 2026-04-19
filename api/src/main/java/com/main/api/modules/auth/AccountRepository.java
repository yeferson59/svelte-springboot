package com.main.api.modules.auth;

import com.main.api.modules.auth.entities.Account;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
  Optional<Account> findByUserIdAndProviderId(Long userId, String providerId);

  Optional<Account> findByUserEmailAndProviderId(
    String email,
    String providerId
  );
}
