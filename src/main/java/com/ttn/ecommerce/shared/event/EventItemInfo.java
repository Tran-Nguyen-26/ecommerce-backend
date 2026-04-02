package com.ttn.ecommerce.shared.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class EventItemInfo {
  private String sku;
  private int quantity;
}