package com.main.api.modules.users.dtos;

import jakarta.validation.constraints.*;

public class FilterPaginationDTO {

  @Positive
  @Min(1)
  private Integer page;

  @Positive
  @Min(1)
  @Max(100)
  private Integer limit;

  public FilterPaginationDTO() {
    this.page = 1;
    this.limit = 10;
  }

  public FilterPaginationDTO(Integer page, Integer limit) {
    this.page = page != null ? page : 1;
    this.limit = limit != null ? limit : 10;
  }

  public Integer getPage() {
    return this.page != null ? this.page : 1;
  }

  public void setPage(Integer page) {
    this.page = page;
  }

  public Integer getLimit() {
    return this.limit != null ? this.limit : 10;
  }

  public void setLimit(Integer limit) {
    this.limit = limit;
  }
}
