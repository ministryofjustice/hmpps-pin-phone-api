package uk.gov.justice.digital.hmpps.pinphoneapi.service

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import uk.gov.justice.digital.hmpps.pinphoneapi.client.medusaapiclient.generated.SarRequestContent
import uk.gov.justice.digital.hmpps.pinphoneapi.client.medusaapiclient.generated.SarRequestResponse
import uk.gov.justice.digital.hmpps.pinphoneapi.client.medusaclient.MedusaInternalClient
import uk.gov.justice.digital.hmpps.pinphoneapi.service.transactions.TransactionHistoryService
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

@ExtendWith(MockitoExtension::class)
class TransactionHistoryServiceTest {
  private val medusaStoreClient: MedusaInternalClient = mock()

  private lateinit var service: TransactionHistoryService

  @BeforeEach
  fun setUp() {
    service = TransactionHistoryService(
      medusaStoreClient,
    )
  }

  @Test
  fun `Get Transaction history for the prisoner`() {
    whenever(
      medusaStoreClient.getTransactionHistory(
        "MDI",
        LocalDate.of(2025, 12, 1),
        LocalDate.of(2025, 12, 31),
      ),
    ).thenReturn(
      SarRequestResponse(
        listOf(
          SarRequestContent(
            prisonCode = "MDI",
            orderStatus = SarRequestContent.OrderStatus.completed,
            orderCreatedAt = LocalDateTime.now(),
            orderUpdatedAt = LocalDateTime.now(),
            amountInPounds = "5",
            rawAmount = "value : 0.01 and precison : 20",
            paymentStatus = SarRequestContent.PaymentStatus.AUTHORIZED,
            paymentAuthorizedAt = LocalDateTime.now(),
            paymentCreatedAt = LocalDateTime.now(),
            paymentUpdatedAt = LocalDateTime.now(),
            amountInPence = "500",
            paymentOutcome = SarRequestContent.PaymentOutcome.AUTHORIZED,
            btCreditLimit = "500",
            btBalanceBeforeTransaction = "1000",
            btBalanceAfterTransaction = "1500",
            errorCode = "",
            errorDescription = "",
          ),
        ),
      ),
    )
    val result = service.getPrisonTransactionHistory(
      "MDI",
      12,
      2025,
    )

    assertNotNull(result)

    assertEquals("£5.00", result[0].amount)
  }

  @Test
  fun `Get empty Transaction history for the prisoner`() {
    val currentDate = LocalDate.now()

    val yearMonth = YearMonth.of(currentDate.year, currentDate.monthValue)
    val from = yearMonth.atDay(1)
    val to = yearMonth.atEndOfMonth()
    whenever(
      medusaStoreClient.getTransactionHistory(
        "CKI",
        from,
        to,
      ),
    ).thenReturn(
      SarRequestResponse(
        emptyList(),
      ),
    )
    val result = service.getPrisonTransactionHistory(
      "CKI",
      null,
      null,
    )
    assertEquals(0, result.size)
  }
}
