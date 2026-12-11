package uk.gov.justice.digital.hmpps.pinphoneapi.mapping.prisonerenrichment

import uk.gov.justice.digital.hmpps.pinphoneapi.client.btPinPhoneClient.generated.CallRecord
import java.time.LocalDateTime

fun CallRecord.toDto(
  contactType: String?,
  contactName: String?,
  contactTypeDescription: String?,
) = BtPinPhoneCallRecordDto(
  id = id,
  phoneNumber = phoneNumber,
  contactName = contactName,
  contactTypeDescription = contactTypeDescription,
  transactionStartTime = transactionStartTime,
  contactType = contactType,
  duration = duration,
  costPence = costPence,
  balancePence = balancePence,
  type = type,
)

data class BtPinPhoneCallRecordDto(
  val id: Long,
  val phoneNumber: String,
  val transactionStartTime: LocalDateTime?,
  val duration: Int,
  val costPence: Int,
  val balancePence: Int,
  val type: Int,
  val contactType: String?,
  val contactName: String?,
  val contactTypeDescription: String?,
)
