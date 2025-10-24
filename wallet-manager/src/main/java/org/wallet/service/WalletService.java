package org.wallet.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.wallet.domain.OperationType;
import org.wallet.domain.Wallet;
import org.wallet.dto.AdjustBalanceRequest;
import org.wallet.dto.AdjustBalanceResponse;
import org.wallet.dto.GetWalletBalanceResponse;
import org.wallet.exception.wallet.NegativeWalletBalanceAfterOperationException;
import org.wallet.exception.wallet.WalletNotFoundException;
import org.wallet.mapper.WalletMapper;
import org.wallet.repository.WalletRepository;

@Service
@RequiredArgsConstructor
public class WalletService {

  private final WalletRepository repository;
  private final WalletMapper mapper;

  private static final Map<OperationType, BiConsumer<Wallet, BigDecimal>> OPERATIONS = new HashMap<>();

  static {
    OPERATIONS.put(OperationType.DEPOSIT, (wallet, amount) ->
        wallet.setBalance(wallet.getBalance().add(amount)));

    OPERATIONS.put(OperationType.WITHDRAW, (wallet, amount) ->
        wallet.setBalance(wallet.getBalance().subtract(amount)));
  }

  @Transactional
  public AdjustBalanceResponse adjustBalance(AdjustBalanceRequest request) {
    String walletId = request.getWalletId();

    Wallet wallet = repository.findByIdForUpdate(UUID.fromString(walletId))
        .orElseThrow(() -> new WalletNotFoundException(walletId));

    BigDecimal amount = request.getAmount();
    BigDecimal walletBalance = wallet.getBalance();

    OperationType operationType = request.getOperationType();
    if (operationType == OperationType.WITHDRAW && walletBalance.compareTo(amount) < 0) {
      throw new NegativeWalletBalanceAfterOperationException(walletId, walletBalance, amount);
    }

    OPERATIONS.get(operationType)
        .accept(wallet, amount);

    return mapper.walletToAdjustBalanceResponse(
        repository.save(wallet), amount, operationType, LocalDateTime.now());
  }

  @Transactional(readOnly = true)
  public GetWalletBalanceResponse getWalletById(String id) {
    return repository.findById(UUID.fromString(id))
        .map(mapper::walletToGetWalletBalanceResponse)
        .orElseThrow(() -> new WalletNotFoundException(id));
  }
}
