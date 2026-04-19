package com.main.api.modules.users.dtos;

import com.main.api.modules.users.entities.User;
import java.util.List;

public class PaginationSimple {

  private List<User> users;
  private Integer page;
  private Integer limit;
  private Integer totalPages;
  private Integer totalItems;

  public PaginationSimple() {}

  public PaginationSimple(
    List<User> users,
    Integer page,
    Integer limit,
    Integer totalPages,
    Integer totalItems
  ) {
    this.users = users;
    this.page = page;
    this.limit = limit;
    this.totalPages = totalPages;
    this.totalItems = totalItems;
  }

  public List<User> getUsers() {
    return this.users;
  }

  public void setUsers(List<User> users) {
    this.users = users;
  }

  public Integer getPage() {
    return this.page;
  }

  public void setPage(Integer page) {
    this.page = page;
  }

  public Integer getLimit() {
    return this.limit;
  }

  public void setLimit(Integer limit) {
    this.limit = limit;
  }

  public Integer getTotalPages() {
    return this.totalPages;
  }

  public void setTotalPages(Integer totalPages) {
    this.totalPages = totalPages;
  }

  public Integer getTotalItems() {
    return this.totalItems;
  }

  public void setTotalItems(Integer totalItems) {
    this.totalItems = totalItems;
  }
}
