package com.ledgerFlow.ledger.Controller;

import com.ledgerFlow.ledger.dto.TransactionHistoryResponse;
import com.ledgerFlow.ledger.service.LedgerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/wallets")
public class TransactionController {

    private final LedgerService ledgerService;
    @GetMapping("/me/transactions")
    public Page<TransactionHistoryResponse> getHistory(Authentication authentication,
                                                       @RequestParam(name = "page", defaultValue = "0") int page ,
                                                       @RequestParam(name = "size", defaultValue = "10") int size){
        return ledgerService.getHistory(authentication.getName(),page,size);
    }

}
