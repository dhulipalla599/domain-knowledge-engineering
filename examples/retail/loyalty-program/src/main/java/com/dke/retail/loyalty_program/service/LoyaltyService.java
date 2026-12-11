package com.dke.retail.loyalty_program.service;

import com.dke.retail.loyalty_program.domain.LedgerEntry;
import com.dke.retail.loyalty_program.domain.LoyaltyEvent;
import com.dke.retail.loyalty_program.domain.LoyaltyException;
import com.dke.retail.loyalty_program.domain.Member;
import com.dke.retail.loyalty_program.domain.Redemption;
import com.dke.retail.loyalty_program.repository.LedgerEntryRepository;
import com.dke.retail.loyalty_program.repository.MemberRepository;
import com.dke.retail.loyalty_program.repository.RedemptionRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Earns, reserves, confirms and releases points. Every balance change writes a ledger entry in the same transaction. */
@Service
public class LoyaltyService {

    public record EarnResult(LedgerEntry entry, int balanceAfter, boolean created) {
    }

    public record ReserveResult(Redemption redemption, int balanceAfter, boolean created) {
    }

    private final MemberRepository members;
    private final LedgerEntryRepository ledger;
    private final RedemptionRepository redemptions;
    private final ApplicationEventPublisher events;

    public LoyaltyService(MemberRepository members, LedgerEntryRepository ledger,
                          RedemptionRepository redemptions, ApplicationEventPublisher events) {
        this.members = members;
        this.ledger = ledger;
        this.redemptions = redemptions;
        this.events = events;
    }

    /** Credits points for a completed purchase. Idempotent per order: a replay returns the original entry. */
    @Transactional
    public EarnResult earn(String memberId, String orderId, BigDecimal eligibleAmount) {
        Member member = member(memberId);
        var existing = ledger.findByIdempotencyKey("EARN:" + orderId);
        if (existing.isPresent()) {
            if (!existing.get().getMemberId().equals(memberId)) {
                throw new LoyaltyException.DuplicateOrder(orderId);
            }
            return new EarnResult(existing.get(), member.getPointsBalance(), false);
        }
        int points = member.getTier().pointsFor(eligibleAmount);
        member.credit(points);
        var entry = ledger.save(new LedgerEntry(memberId, LedgerEntry.Type.EARN, points, orderId, "EARN:" + orderId));
        events.publishEvent(new LoyaltyEvent.PointsEarned(memberId, orderId, points, member.getPointsBalance()));
        return new EarnResult(entry, member.getPointsBalance(), true);
    }

    /** Holds points against an order at checkout. Idempotent per order for the same member and points. */
    @Transactional
    public ReserveResult reserve(String memberId, String orderId, int points) {
        Member member = member(memberId);
        var existing = redemptions.findByOrderId(orderId);
        if (existing.isPresent()) {
            var r = existing.get();
            if (!r.getMemberId().equals(memberId) || r.getPoints() != points) {
                throw new LoyaltyException.DuplicateOrder(orderId);
            }
            return new ReserveResult(r, member.getPointsBalance(), false);
        }
        member.reserve(points); // throws if suspended, below minimum, not a whole block, or not enough points
        var redemption = redemptions.save(new Redemption(memberId, orderId, points));
        ledger.save(new LedgerEntry(memberId, LedgerEntry.Type.REDEEM, -points, orderId,
                "REDEEM:" + redemption.getId()));
        events.publishEvent(new LoyaltyEvent.PointsReserved(memberId, redemption.getId(), orderId, points));
        return new ReserveResult(redemption, member.getPointsBalance(), true);
    }

    /** Payment captured: the hold becomes final. */
    @Transactional
    public Redemption confirm(String redemptionId) {
        Redemption redemption = redemption(redemptionId);
        redemption.confirm();
        events.publishEvent(new LoyaltyEvent.RedemptionConfirmed(redemption.getMemberId(), redemption.getId(),
                redemption.getOrderId(), redemption.getPoints()));
        return redemption;
    }

    /** Checkout abandoned or payment failed: the held points go back to the member. */
    @Transactional
    public Redemption release(String redemptionId) {
        Redemption redemption = redemption(redemptionId);
        redemption.release();
        member(redemption.getMemberId()).credit(redemption.getPoints());
        ledger.save(new LedgerEntry(redemption.getMemberId(), LedgerEntry.Type.RELEASE, redemption.getPoints(),
                redemption.getOrderId(), "RELEASE:" + redemption.getId()));
        events.publishEvent(new LoyaltyEvent.RedemptionReleased(redemption.getMemberId(), redemption.getId(),
                redemption.getOrderId(), redemption.getPoints()));
        return redemption;
    }

    @Transactional(readOnly = true)
    public Member member(String memberId) {
        return members.findById(memberId).orElseThrow(() -> new LoyaltyException.NotFound("Member", memberId));
    }

    @Transactional(readOnly = true)
    public List<LedgerEntry> ledger(String memberId) {
        member(memberId);
        return ledger.findByMemberIdOrderByCreatedAtAsc(memberId);
    }

    private Redemption redemption(String redemptionId) {
        return redemptions.findById(redemptionId)
                .orElseThrow(() -> new LoyaltyException.NotFound("Redemption", redemptionId));
    }
}
