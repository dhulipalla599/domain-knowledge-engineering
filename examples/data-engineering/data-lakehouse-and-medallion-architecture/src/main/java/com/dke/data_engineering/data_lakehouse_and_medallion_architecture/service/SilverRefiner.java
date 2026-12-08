package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.service;

import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.SilverSale;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Bronze-to-Silver rules for one raw POS line:
 * order_line_id,store_id,sku,quantity,unit_price,currency,sold_at
 */
@Component
public class SilverRefiner {

    static final Set<String> CURRENCIES = Set.of("USD");

    public record Refined(SilverSale sale, String rejectReason) {
        public boolean rejected() {
            return rejectReason != null;
        }
    }

    public Refined refine(String rawLine, Instant now) {
        String[] f = rawLine.split(",", -1);
        if (f.length != 7) {
            return reject("WRONG_COLUMN_COUNT");
        }
        String orderLineId = f[0].trim();
        String storeId = f[1].trim();
        String sku = f[2].trim();
        if (orderLineId.isEmpty() || storeId.isEmpty() || sku.isEmpty()) {
            return reject("MISSING_KEY_FIELD");
        }
        int quantity;
        try {
            quantity = Integer.parseInt(f[3].trim());
        } catch (NumberFormatException e) {
            return reject("BAD_QUANTITY");
        }
        if (quantity == 0) {
            return reject("BAD_QUANTITY");
        }
        BigDecimal unitPrice;
        try {
            unitPrice = new BigDecimal(f[4].trim());
        } catch (NumberFormatException e) {
            return reject("BAD_PRICE");
        }
        if (unitPrice.signum() < 0 || unitPrice.scale() > 2) {
            return reject("BAD_PRICE");
        }
        if (!CURRENCIES.contains(f[5].trim())) {
            return reject("UNSUPPORTED_CURRENCY");
        }
        Instant soldAt;
        try {
            soldAt = Instant.parse(f[6].trim());
        } catch (DateTimeParseException e) {
            return reject("BAD_TIMESTAMP");
        }
        if (soldAt.isAfter(now)) {
            return reject("FUTURE_TIMESTAMP");
        }
        return new Refined(new SilverSale(orderLineId, storeId, sku, quantity, unitPrice,
                soldAt, soldAt.atZone(ZoneOffset.UTC).toLocalDate()), null);
    }

    private static Refined reject(String reason) {
        return new Refined(null, reason);
    }
}
