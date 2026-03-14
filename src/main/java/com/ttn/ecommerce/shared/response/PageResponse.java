package com.ttn.ecommerce.shared.response;

import java.util.List;

import org.springframework.data.domain.Page;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class PageResponse<T> {

  private List<T> content;
  private int page;
  private int size;
  private long totalElements;
  private int totalPages;
  private boolean first;
  private boolean last;

  public static <T> PageResponse<T> from(Page<T> page) {
    PageResponse<T> response = new PageResponse<>();
    response.content       = page.getContent();
    response.page          = page.getNumber();
    response.size          = page.getSize();
    response.totalElements = page.getTotalElements();
    response.totalPages    = page.getTotalPages();
    response.first         = page.isFirst();
    response.last          = page.isLast();
    return response;
  }
}