package com.main.api.modules.users;

import com.main.api.modules.users.entities.User;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
  User findByEmail(String email);

  Page<User> findByNameContainingIgnoreCase(String name, Pageable pageable);

  Page<User> findByEmailContainingIgnoreCase(String email, Pageable pageable);

  @Query(
    "SELECT u FROM User u WHERE " +
      "LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
      "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))"
  )
  Page<User> searchUsers(@Param("search") String search, Pageable pageable);

  List<User> findByRoleId(Long roleId);

  @Query(
    value = "SELECT * FROM users ORDER BY id LIMIT :limit OFFSET :offset",
    nativeQuery = true
  )
  List<User> findPaginationUsers(
    @Param("offset") Integer offset,
    @Param("limit") Integer limit
  );
}
