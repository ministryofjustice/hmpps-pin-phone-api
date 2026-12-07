package uk.gov.justice.digital.hmpps.pinphoneapi.service.contactcallhistory;

import org.springframework.stereotype.Service
import uk.gov.justice.digital.hmpps.pinphoneapi.mapping.callhistory.CallHistoryPayload
import uk.gov.justice.digital.hmpps.pinphoneapi.model.callhistory.ContactCallHistory
import uk.gov.justice.digital.hmpps.pinphoneapi.model.callhistory.ContactCallHistoryResponse
import java.time.ZoneId
import java.time.temporal.ChronoUnit

@Service
class ContactCallHistoryService(
) {

  fun processContactCallHistory(payload: CallHistoryPayload, contactId: String): ContactCallHistoryResponse {
    val ukZone = ZoneId.of("Europe/London")
    val targetContactId = contactId.toLongOrNull()

    val matchingRecords = payload.callRecords.filter { it.id == targetContactId }
    val phoneNumber = matchingRecords.firstOrNull()?.phoneNumber
    val type = matchingRecords.firstOrNull()?.type

    val callHistory = matchingRecords
      .map { record ->
        val zoned = record.callTime.atZone(ukZone)
        ContactCallHistory(
          date = zoned.toLocalDate(),
          time = zoned.toLocalTime().truncatedTo(ChronoUnit.SECONDS),
          duration = record.duration,
          cost = record.costPence,
        )
      }
    return ContactCallHistoryResponse(
      phoneNumber = phoneNumber,
      type = type,
      relation = null,
      callHistory = callHistory,
    )
  }
}
