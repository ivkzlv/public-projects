package org.wallet.mapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.wallet.domain.OperationType;
import org.wallet.domain.Wallet;
import org.wallet.dto.AdjustBalanceResponse;
import org.wallet.dto.GetWalletBalanceResponse;

@Mapper(componentModel = "spring")
public interface WalletMapper {

  @Mapping(target = "walletId", source = "wallet.id")
  AdjustBalanceResponse walletToAdjustBalanceResponse(Wallet wallet, BigDecimal amount, OperationType operationType, LocalDateTime timestamp);

  @Mapping(target = "walletId", source = "id")
  GetWalletBalanceResponse walletToGetWalletBalanceResponse(Wallet wallet);
}
