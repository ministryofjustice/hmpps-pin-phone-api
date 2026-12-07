package uk.gov.justice.digital.hmpps.pinphoneapi.mapping.callhistory

import java.time.Instant

data class CallHistoryPayload(
  val reference: String,
  val prisonerId: String,
  val callRecords: List<CallRecord>,
)

data class CallRecord(
  val id: Long,
  val phoneNumber: String,
  val callTime: Instant,
  val type: Int,
  val duration: Double,
  val costPence: Double,
  val balancePence: Double,
  val prisonCode: String,
)
