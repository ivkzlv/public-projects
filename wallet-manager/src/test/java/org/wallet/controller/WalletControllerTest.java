package org.wallet.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.wallet.AbstractApplicationTest;
import org.wallet.domain.OperationType;
import org.wallet.domain.Wallet;
import org.wallet.dto.AdjustBalanceRequest;
import org.wallet.repository.WalletRepository;
import org.wallet.service.MessageService;

public class WalletControllerTest extends AbstractApplicationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private WalletRepository walletRepository;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private MessageService messageService;

  @BeforeEach
  public void setUp() throws Exception {
    int walletsCount = 1;

    List<Wallet> wallets = Stream.iterate(0, i -> i + 1)
        .limit(walletsCount)
        .map(n -> Wallet.builder()
            .balance(new BigDecimal(0))
            .createdAt(ZonedDateTime.now())
            .build())
        .toList();

    walletRepository.saveAll(wallets);
  }

  @AfterEach
  public void tearDown() {
    walletRepository.deleteAll();
  }

  @Test
  @Tag("POSITIVE")
  public void shouldReturnBalanceWhenWalletDefined() throws Exception {
    UUID walletId = walletRepository.findAll().stream()
        .findFirst().get().getId();

    mockMvc.perform(get("/api/v1/wallet/{walletId}", walletId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isNotEmpty())
        .andExpect(jsonPath("$.balance").value(0));
  }

  @Test
  @Tag("NEGATIVE")
  public void shouldReturnErrorWhenWalletNotDefined() throws Exception {
    String walletId = "00000000-0000-0000-0000-000000000000";
    mockMvc.perform(get("/api/v1/wallet/{walletId}", walletId))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$").isNotEmpty())
        .andExpect(jsonPath("$.message")
            .value(messageService.render("error.wallet.not_found", walletId)));
  }

  @Test
  @Tag("NEGATIVE")
  public void shouldReturnErrorWhenInvalidWalletId() throws Exception {
    String invalidId = "invalid-id";
    mockMvc.perform(get("/api/v1/wallet/{walletId}", invalidId))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$").isNotEmpty())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].message")
            .value(messageService.render("validation.adjust_wallet_request.id.not_uuid")));
  }

  @Test
  @Tag("POSITIVE")
  public void shouldDepositAmountToBalanceWhenWalletDefined() throws Exception {
    String walletId = walletRepository.findAll().stream()
        .findFirst().get().getId().toString();

    var request = new AdjustBalanceRequest(walletId, OperationType.DEPOSIT, new BigDecimal("100.01"));

    mockMvc.perform(post("/api/v1/wallet")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsBytes(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isNotEmpty())
        .andExpect(jsonPath("$.walletId").value(walletId))
        .andExpect(jsonPath("$.operationType").value(OperationType.DEPOSIT.name()))
        .andExpect(jsonPath("$.amount").value(100.01))
        .andExpect(jsonPath("$.timestamp").isNotEmpty())
        .andExpect(jsonPath("$.balance").value(100.01));
  }

  @Test
  @Tag("POSITIVE")
  public void shouldWithdrawAmountToBalanceWhenWalletDefined() throws Exception {
    Wallet wallet = walletRepository.findAll().stream()
        .findFirst().get();

    wallet.setBalance(new BigDecimal("100.01"));
    walletRepository.save(wallet);

    var request = new AdjustBalanceRequest(wallet.getId().toString(), OperationType.WITHDRAW, new BigDecimal("100.01"));

    mockMvc.perform(post("/api/v1/wallet")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsBytes(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isNotEmpty())
        .andExpect(jsonPath("$.walletId").value(wallet.getId().toString()))
        .andExpect(jsonPath("$.operationType").value(OperationType.WITHDRAW.name()))
        .andExpect(jsonPath("$.amount").value(100.01))
        .andExpect(jsonPath("$.timestamp").isNotEmpty())
        .andExpect(jsonPath("$.balance").value(0));
  }

  @Test
  @Tag("NEGATIVE")
  public void shouldReturnErrorWhenBalanceBelowZeroAfterOperation() throws Exception {
    String walletId = walletRepository.findAll().stream()
        .findFirst().get().getId().toString();

    var request = new AdjustBalanceRequest(walletId, OperationType.WITHDRAW, new BigDecimal("100.01"));

    mockMvc.perform(post("/api/v1/wallet")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsBytes(request)))
        .andExpect(status().is(409))
        .andExpect(jsonPath("$").isNotEmpty())
        .andExpect(jsonPath("$.message")
            .value(messageService.render("error.wallet.negative_balance_after_operation", walletId, 0, 100.01)));
  }

  @Test
  @Tag("NEGATIVE")
  public void shouldReturnErrorWhenWalletNotFound() throws Exception {
    String walletId = "00000000-0000-0000-0000-000000000000";
    var request = new AdjustBalanceRequest(walletId, OperationType.WITHDRAW, new BigDecimal("100.01"));

    mockMvc.perform(post("/api/v1/wallet")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsBytes(request)))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$").isNotEmpty())
        .andExpect(jsonPath("$.message")
            .value(messageService.render("error.wallet.not_found", walletId)));
  }

  @Test
  @Tag("NEGATIVE")
  public void shouldReturnErrorWhenInvalidOperationType() throws Exception {
    String request = "{\"walletId\":\"00000000-0000-0000-0000-000000000000\", "
        + "\"operationType\":\"INVALID\", \"amount\":\"100.01\"}";

    mockMvc.perform(post("/api/v1/wallet")
            .contentType(MediaType.APPLICATION_JSON)
            .content(request))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$").isNotEmpty())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$.message")
            .value(messageService.render("error.operation_type.invalid_definition", "INVALID",
                Arrays.toString(OperationType.values()))));
  }

  @Test
  @Tag("NEGATIVE")
  public void shouldReturnErrorsWhenInvalidAdjustBalanceRequest() throws Exception {
    var request = new AdjustBalanceRequest("invalid-id", OperationType.DEPOSIT, new BigDecimal("-100.01"));

    mockMvc.perform(post("/api/v1/wallet")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsBytes(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$").isNotEmpty())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[*].message").value(Matchers.hasItems(
            messageService.render("validation.adjust_wallet_request.amount.less_or_equal_to_zero"),
            messageService.render("validation.adjust_wallet_request.id.not_uuid"))));
  }
}
