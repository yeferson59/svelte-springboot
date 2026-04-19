package com.main.api.modules.users;

import com.main.api.modules.users.dtos.CreateUserDTO;
import com.main.api.modules.users.dtos.FilterPaginationDTO;
import com.main.api.modules.users.dtos.PaginationSimple;
import com.main.api.modules.users.dtos.UpdateUserDTO;
import com.main.api.modules.users.entities.User;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/users")
public class UserController {

  private final UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  @GetMapping("")
  public List<User> getAllUsers() {
    return this.userService.getAllUsers();
  }

  @GetMapping("/pagination")
  public Page<User> getUsersWithPagination(
    @Valid @ModelAttribute FilterPaginationDTO filterPagination
  ) {
    return this.userService.getUsersFiltersPagination(filterPagination);
  }

  @GetMapping("/simple-pagination")
  public PaginationSimple getUsersWithPaginationOffset(
    @Valid @ModelAttribute FilterPaginationDTO filterPaginationDto
  ) {
    return this.userService.simplePagination(
      filterPaginationDto.getPage(),
      filterPaginationDto.getLimit()
    );
  }

  @GetMapping("/search")
  public Page<User> searchUsers(
    @RequestParam String search,
    @Valid @ModelAttribute FilterPaginationDTO filterPagination
  ) {
    return this.userService.searchUsers(search, filterPagination);
  }

  @GetMapping("/search-by-name")
  public Page<User> searchUsersByName(
    @RequestParam String name,
    @Valid @ModelAttribute FilterPaginationDTO filterPagination
  ) {
    return this.userService.searchUsersByName(name, filterPagination);
  }

  @GetMapping("/search-by-email")
  public Page<User> searchUsersByEmail(
    @RequestParam String email,
    @Valid @ModelAttribute FilterPaginationDTO filterPagination
  ) {
    return this.userService.searchUsersByEmail(email, filterPagination);
  }

  @GetMapping("/{id}")
  public User getUserById(@PathVariable Long id) {
    return this.userService.getUserById(id);
  }

  @PostMapping("")
  public User createUser(@Valid @RequestBody CreateUserDTO userDto) {
    return this.userService.createUser(userDto);
  }

  @PatchMapping("/{id}")
  public User updateUser(
    @PathVariable Long id,
    @Valid @RequestBody UpdateUserDTO updateDto
  ) {
    return this.userService.updateUser(id, updateDto);
  }

  @DeleteMapping("/{id}")
  public void deleteUser(@PathVariable Long id) {
    this.userService.deleteUser(id);
  }
}
