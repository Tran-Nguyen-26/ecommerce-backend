package com.ttn.ecommerce.shared.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class EventItemInfo {
  private final String sku;
  private final int    quantity;
}