package com.dke.capital_markets.portfolio_accounting_and_positions.api;

import com.dke.capital_markets.portfolio_accounting_and_positions.api.ApiModels.BookTransactionRequest;
import com.dke.capital_markets.portfolio_accounting_and_positions.api.ApiModels.LotResponse;
import com.dke.capital_markets.portfolio_accounting_and_positions.api.ApiModels.TransactionResponse;
import com.dke.capital_markets.portfolio_accounting_and_positions.service.AccountingService;
import com.dke.capital_markets.portfolio_accounting_and_positions.service.AccountingService.Booking;
import com.dke.capital_markets.portfolio_accounting_and_positions.service.AccountingService.Position;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PositionController {

    private final AccountingService accounting;

    public PositionController(AccountingService accounting) {
        this.accounting = accounting;
    }

    /** 201 when booked, 200 when the same externalId is replayed. */
    @PostMapping("/transactions")
    public ResponseEntity<TransactionResponse> book(@Valid @RequestBody BookTransactionRequest request) {
        Booking booking = accounting.book(request.toCommand());
        return ResponseEntity.status(booking.replay() ? HttpStatus.OK : HttpStatus.CREATED)
                .body(TransactionResponse.of(booking.transaction()));
    }

    @PostMapping("/transactions/{id}/reverse")
    public TransactionResponse reverse(@PathVariable long id) {
        return TransactionResponse.of(accounting.reverse(id));
    }

    @GetMapping("/portfolios/{code}/positions")
    public List<Position> positions(@PathVariable String code) {
        return accounting.positions(code).stream()
                .map(p -> new Position(p.symbol(), ApiModels.plain(p.quantity()), p.costBasis(), p.averageCost(),
                        p.marketPrice(), p.marketValue(), p.unrealizedPnl()))
                .toList();
    }

    @GetMapping("/portfolios/{code}/lots")
    public List<LotResponse> lots(@PathVariable String code) {
        return accounting.openLots(code).stream().map(LotResponse::of).toList();
    }

    @GetMapping("/portfolios/{code}/transactions")
    public List<TransactionResponse> transactions(@PathVariable String code) {
        return accounting.transactions(code).stream().map(TransactionResponse::of).toList();
    }
}
