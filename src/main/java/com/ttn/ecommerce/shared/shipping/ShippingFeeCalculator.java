package com.ttn.ecommerce.shared.shipping;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class ShippingFeeCalculator {

    // Phí ship theo vùng — đơn giản hóa theo miền
    private static final Map<String, BigDecimal> ZONE_FEES =
        new LinkedHashMap<>() {{
            // Nội thành HCM
            put("hcm",   BigDecimal.valueOf(20_000));
            // Nội thành HN
            put("hn",    BigDecimal.valueOf(20_000));
            // Miền Nam
            put("south", BigDecimal.valueOf(30_000));
            // Miền Trung
            put("central", BigDecimal.valueOf(35_000));
            // Miền Bắc
            put("north", BigDecimal.valueOf(40_000));
            // Mặc định
            put("default", BigDecimal.valueOf(35_000));
        }};

    // Miễn phí ship nếu đơn >= 500k
    private static final BigDecimal FREE_SHIP_THRESHOLD =
        BigDecimal.valueOf(500_000);

    public BigDecimal calculate(String province, BigDecimal subtotal) {
        // Miễn phí ship nếu đơn đủ lớn
        if (subtotal.compareTo(FREE_SHIP_THRESHOLD) >= 0) {
            return BigDecimal.ZERO;
        }

        String zone = detectZone(province);
        return ZONE_FEES.getOrDefault(zone,
            ZONE_FEES.get("default"));
    }

    // Estimate shipping fee — dùng cho cart preview
    public BigDecimal estimate(String province) {
        String zone = detectZone(province);
        return ZONE_FEES.getOrDefault(zone,
            ZONE_FEES.get("default"));
    }

    private String detectZone(String province) {
        if (province == null) return "default";
        String p = province.toLowerCase()
            .replaceAll("\\s+", "")
            .replaceAll("tphcm|hồchíminh|hochiminhcity", "hcm")
            .replaceAll("hànội|hanoi", "hn");

        if (p.contains("hcm") || p.contains("hochiminhcity")) return "hcm";
        if (p.contains("hanoi") || p.contains("hànội"))       return "hn";

        // Miền Nam
        if (containsAny(p, "bìnhdương", "đồngnai", "vũngtàu",
                "longán", "tiềngiang", "bếntre", "vĩnhlong",
                "cầnthơ", "anlgiang", "kiêngiang")) return "south";

        // Miền Trung
        if (containsAny(p, "đànẵng", "huế", "quảngnam",
                "quảngngãi", "bìnhđịnh", "phúyên",
                "khánhhòa", "ninhtuận", "bìnhthuận")) return "central";

        // Miền Bắc
        if (containsAny(p, "hảiphòng", "quảngninh", "bắcninh",
                "hưngyên", "hảidương", "thábình",
                "namđịnh", "ninhbình")) return "north";

        return "default";
    }

    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) return true;
        }
        return false;
    }
}