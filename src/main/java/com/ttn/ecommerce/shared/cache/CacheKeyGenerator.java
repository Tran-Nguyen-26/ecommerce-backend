package com.ttn.ecommerce.shared.cache;

public class CacheKeyGenerator {

  // catalog:categories:all
  // catalog:product:ao-thun-basic
  // inventory:stock:ATN-TRANG-L

  public static String categories() {
    return "catalog:categories:all";
  }

  public static String product(String slug) {
    return "catalog:product:" + slug;
  }

  public static String products(String params) {
    return "catalog:products:" + params;
  }

  public static String stock(String slugOrsku) {
    return "inventory:stock:" + slugOrsku;
  }

  public static String recommended() {
    return "catalog:recommended";
  }

  public static String related(String slug) {
    return "catalog:related:" + slug;
  }
} 