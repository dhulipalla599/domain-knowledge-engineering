package com.dke.retail.loyalty_program.api;

import com.dke.retail.loyalty_program.domain.LedgerEntry;
import com.dke.retail.loyalty_program.domain.Member;
import com.dke.retail.loyalty_program.domain.Redemption;
import com.dke.retail.loyalty_program.domain.RedemptionStatus;
import com.dke.retail.loyalty_program.domain.Tier;
import com.dke.retail.loyalty_program.service.LoyaltyService.EarnResult;
import com.dke.retail.loyalty_program.service.LoyaltyService.ReserveResult;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.Instant;

/** Request and response records for the REST API. */
public final class LoyaltyDtos {

    private LoyaltyDtos() {
    }

    public record EarnRequest(
            @NotBlank String orderId,
            @NotNull @DecimalMin("0.00") @Digits(integer = 7, fraction = 2) BigDecimal eligibleAmount) {
    }

    public record RedeemRequest(@NotBlank String orderId, @Positive int points) {
    }

    public record MemberResponse(String id, String name, Tier tier, int pointsBalance, boolean suspended) {
        static MemberResponse from(Member m) {
            return new MemberResponse(m.getId(), m.getName(), m.getTier(), m.getPointsBalance(), m.isSuspended());
        }
    }

    public record LedgerEntryResponse(String id, LedgerEntry.Type type, int points, String orderId, Instant createdAt) {
        static LedgerEntryResponse from(LedgerEntry e) {
            return new LedgerEntryResponse(e.getId(), e.getType(), e.getPoints(), e.getOrderId(), e.getCreatedAt());
        }
    }

    public record EarnResponse(String entryId, String memberId, String orderId, int pointsEarned, int balanceAfter) {
        static EarnResponse from(EarnResult r) {
            return new EarnResponse(r.entry().getId(), r.entry().getMemberId(), r.entry().getOrderId(),
                    r.entry().getPoints(), r.balanceAfter());
        }
    }

    public record RedemptionResponse(String id, String memberId, String orderId, int points,
                                     BigDecimal discountValue, RedemptionStatus status) {
        static RedemptionResponse from(Redemption r) {
            return new RedemptionResponse(r.getId(), r.getMemberId(), r.getOrderId(), r.getPoints(),
                    r.discountValue(), r.getStatus());
        }
    }

    public record ReserveResponse(RedemptionResponse redemption, int balanceAfter) {
        static ReserveResponse from(ReserveResult r) {
            return new ReserveResponse(RedemptionResponse.from(r.redemption()), r.balanceAfter());
        }
    }
}
