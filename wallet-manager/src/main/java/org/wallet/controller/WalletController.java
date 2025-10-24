package org.wallet.controller;

import lombok.RequiredArgsConstructor;
import org.hibernate.validator.constraints.UUID;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.wallet.dto.AdjustBalanceRequest;
import org.wallet.dto.AdjustBalanceResponse;
import org.wallet.dto.GetWalletBalanceResponse;
import org.wallet.service.WalletService;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class WalletController {

  private final WalletService walletService;

  @PostMapping("/wallet")
  public AdjustBalanceResponse adjustBalance(@Validated @RequestBody AdjustBalanceRequest request) {
    return walletService.adjustBalance(request);
  }

  @GetMapping("/wallet/{walletId}")
  public GetWalletBalanceResponse getBalance(
      @UUID(message = "{validation.adjust_wallet_request.id.not_uuid}") @PathVariable String walletId) {

    return walletService.getWalletById(walletId);
  }
}
