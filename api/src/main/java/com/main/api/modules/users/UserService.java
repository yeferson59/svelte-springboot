package com.main.api.modules.users;

import com.main.api.modules.users.dtos.CreateUserDTO;
import com.main.api.modules.users.dtos.FilterPaginationDTO;
import com.main.api.modules.users.dtos.PaginationSimple;
import com.main.api.modules.users.dtos.UpdateUserDTO;
import com.main.api.modules.users.entities.User;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class UserService {

  private final UserRepository userRepository;
  private final RoleRepository roleRepository;

  public UserService(
    UserRepository userRepository,
    RoleRepository roleRepository
  ) {
    this.userRepository = userRepository;
    this.roleRepository = roleRepository;
  }

  public User createUser(CreateUserDTO createUserDTO) {
    var role = this.roleRepository.findById(createUserDTO.getRoleId());
    var user = new User(
      createUserDTO.getName(),
      createUserDTO.getEmail(),
      role.get()
    );

    return this.userRepository.save(user);
  }

  public User getUserById(Long id) {
    return this.userRepository.findById(id).orElse(null);
  }

  public List<User> getAllUsers() {
    return this.userRepository.findAll();
  }

  public Page<User> getUsersFiltersPagination(
    FilterPaginationDTO filterPagination
  ) {
    Pageable pageable = PageRequest.of(
      filterPagination.getPage() - 1,
      filterPagination.getLimit(),
      Sort.by("id").descending()
    );

    return this.userRepository.findAll(pageable);
  }

  public PaginationSimple simplePagination(Integer page, Integer limit) {
    Integer offset = (page - 1) * limit;
    Long totalItems = this.userRepository.count();

    Integer totalPages = (int) Math.ceil((double) totalItems / limit);

    List<User> users = this.userRepository.findPaginationUsers(offset, limit);

    return new PaginationSimple(
      users,
      page,
      limit,
      totalPages,
      totalItems.intValue()
    );
  }

  public Page<User> searchUsersByName(
    String name,
    FilterPaginationDTO filterPagination
  ) {
    Pageable pageable = PageRequest.of(
      filterPagination.getPage() - 1,
      filterPagination.getLimit(),
      Sort.by("name").ascending()
    );

    return this.userRepository.findByNameContainingIgnoreCase(name, pageable);
  }

  public Page<User> searchUsersByEmail(
    String email,
    FilterPaginationDTO filterPagination
  ) {
    Pageable pageable = PageRequest.of(
      filterPagination.getPage() - 1,
      filterPagination.getLimit(),
      Sort.by("email").ascending()
    );

    return this.userRepository.findByEmailContainingIgnoreCase(email, pageable);
  }

  public Page<User> searchUsers(
    String search,
    FilterPaginationDTO filterPagination
  ) {
    Pageable pageable = PageRequest.of(
      filterPagination.getPage() - 1,
      filterPagination.getLimit(),
      Sort.by("id").descending()
    );

    return this.userRepository.searchUsers(search, pageable);
  }

  public User updateUser(Long id, UpdateUserDTO updateDto) {
    User user = this.userRepository.findById(id).orElse(null);
    if (user == null) {
      return null;
    }

    if (updateDto.getName() != null) {
      user.setName(updateDto.getName());
    }

    if (updateDto.getEmail() != null) {
      user.setEmail(updateDto.getEmail());
    }

    if (updateDto.getRoleId() != null) {
      var role = roleRepository.findById(updateDto.getRoleId()).orElse(null);

      if (role != null) {
        user.setRole(role);
      }
    }

    return this.userRepository.save(user);
  }

  public void deleteUser(Long id) {
    this.userRepository.deleteById(id);
  }

  public User getUserByEmail(String email) {
    return this.userRepository.findByEmail(email);
  }
}
