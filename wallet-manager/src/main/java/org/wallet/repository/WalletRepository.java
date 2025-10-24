package org.wallet.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.wallet.domain.Wallet;

public interface WalletRepository extends JpaRepository<Wallet, UUID> {

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT a FROM Wallet a WHERE a.id = :id")
  Optional<Wallet> findByIdForUpdate(UUID id);
}
