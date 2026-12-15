package uk.gov.justice.digital.hmpps.pinphoneapi.mapping.prisonerenrichment

import uk.gov.justice.digital.hmpps.pinphoneapi.client.btPinPhoneClient.generated.CallRecord
import java.time.LocalDateTime

fun CallRecord.toDto(
  contactName: String?,
  contactTypeDescription: String?,
) = BtPinPhoneCallRecordDto(
  id = id,
  phoneNumber = phoneNumber,
  callTime = callTime,
  type = type,
  duration = duration,
  costPence = costPence,
  balancePence = balancePence,
  prisonCode = prisonCode,
  contactName = contactName,
  contactTypeDescription = contactTypeDescription,
)

data class BtPinPhoneCallRecordDto(
  val id: Long,
  val phoneNumber: String,
  val callTime: LocalDateTime?,
  val duration: Int,
  val costPence: Int,
  val balancePence: Int,
  val type: Int,
  val contactName: String?,
  val contactTypeDescription: String?,
  val prisonCode: String?,
)
