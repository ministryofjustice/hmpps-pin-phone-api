package uk.gov.justice.digital.hmpps.pinphoneapi.model.callhistory

import java.time.LocalDate
import java.time.LocalTime

data class ContactCallHistoryResponse(
  val type: Int?,
  val relation: String?,
  val phoneNumber: String?,
  val callHistory: List<ContactCallHistory>,
)

data class ContactCallHistory(
  val date: LocalDate,
  val time: LocalTime,
  val duration: Double,
  val cost: Double,
)
