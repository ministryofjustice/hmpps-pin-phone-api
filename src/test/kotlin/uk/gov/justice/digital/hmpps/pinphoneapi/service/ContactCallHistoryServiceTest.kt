package uk.gov.justice.digital.hmpps.pinphoneapi.service

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import uk.gov.justice.digital.hmpps.pinphoneapi.mapping.callhistory.CallHistoryPayload
import uk.gov.justice.digital.hmpps.pinphoneapi.mapping.callhistory.CallRecord
import uk.gov.justice.digital.hmpps.pinphoneapi.model.callhistory.ContactCallHistory
import uk.gov.justice.digital.hmpps.pinphoneapi.service.contactcallhistory.ContactCallHistoryService
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

class ContactCallHistoryServiceTest {

  private val service = ContactCallHistoryService() // Or call processCallHistory directly if top-level

  @Test
  fun `should filter call records by contactId, set phoneNumber once, and split callTime in GMT`() {
    val payload = CallHistoryPayload(
      reference = "REF-123",
      prisonerId = "A1234BC",
      callRecords = listOf(
        CallRecord(
          id = 101L,
          phoneNumber = "07700900001",
          callTime = Instant.parse("2026-12-04T14:44:54.412Z"), // Winter (GMT = UTC+0)
          type = 1,
          duration = 60.0,
          costPence = 10.0,
          balancePence = 500.0,
          prisonCode = "MDI",
        ),
        CallRecord(
          id = 101L,
          phoneNumber = "07700900001",
          callTime = Instant.parse("2026-12-05T09:15:30.999Z"),
          type = 1,
          duration = 54.0,
          costPence = 0.1,
          balancePence = 490.0,
          prisonCode = "MDI",
        ),
        CallRecord(
          id = 999L, // Different contactId - should be filtered out
          phoneNumber = "07700900999",
          callTime = Instant.parse("2026-12-05T10:00:00.000Z"),
          type = 1,
          duration = 30.0,
          costPence = 5.0,
          balancePence = 485.0,
          prisonCode = "MDI",
        ),
      ),
    )

    val result = service.processContactCallHistory(payload, "101")

    assertThat(result.phoneNumber).isEqualTo("07700900001")
    assertThat(result.callHistory).containsExactly(
      ContactCallHistory(
        date = LocalDate.of(2026, 12, 4),
        time = LocalTime.of(14, 44, 54), // Milliseconds .412 truncated
        duration = 60.0,
        cost = 10.0,
      ),
      ContactCallHistory(
        date = LocalDate.of(2026, 12, 5),
        time = LocalTime.of(9, 15, 30),
        duration = 54.0,
        cost = 00.1,
      ),
    )
  }

  @Test
  fun `should convert UTC timestamp to British Summer Time (BST) during summer`() {
    val payload = CallHistoryPayload(
      reference = "REF-123",
      prisonerId = "A1234BC",
      callRecords = listOf(
        CallRecord(
          id = 101L,
          phoneNumber = "07700900001",
          callTime = Instant.parse("2026-07-15T14:44:54.412Z"), // Summer (BST = UTC+1)
          type = 1,
          duration = 54.0,
          costPence = 0.1,
          balancePence = 500.1,
          prisonCode = "MDI",
        ),
      ),
    )

    val result = service.processContactCallHistory(payload, "101")

    assertThat(result.callHistory).containsExactly(
      ContactCallHistory(
        date = LocalDate.of(2026, 7, 15),
        time = LocalTime.of(15, 44, 54), // 14:44 UTC -> 15:44 BST
        duration = 54.0,
        cost = 00.1,
      ),
    )
  }

  @Test
  fun `should return null phoneNumber and empty list when contactId is not found`() {
    val payload = CallHistoryPayload(
      reference = "REF-123",
      prisonerId = "A1234BC",
      callRecords = listOf(
        CallRecord(
          id = 999L,
          phoneNumber = "07700900999",
          callTime = Instant.parse("2026-12-04T14:44:54.412Z"),
          type = 1,
          duration = 30.5,
          costPence = 5.5,
          balancePence = 485.5,
          prisonCode = "MDI",
        ),
      ),
    )

    val result = service.processContactCallHistory(payload, "101")

    assertThat(result.phoneNumber).isNull()
    assertThat(result.callHistory).isEmpty()
  }

  @Test
  fun `should return null phoneNumber and empty list when contactId is not a valid number`() {
    val payload = CallHistoryPayload(
      reference = "REF-123",
      prisonerId = "A1234BC",
      callRecords = emptyList(),
    )

    val result = service.processContactCallHistory(payload, "not-a-number")

    assertThat(result.phoneNumber).isNull()
    assertThat(result.callHistory).isEmpty()
  }
}
