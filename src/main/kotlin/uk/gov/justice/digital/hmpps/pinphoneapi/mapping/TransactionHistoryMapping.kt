package uk.gov.justice.digital.hmpps.pinphoneapi.mapping

import uk.gov.justice.digital.hmpps.pinphoneapi.client.medusaapiclient.generated.SarRequestContent
import uk.gov.justice.digital.hmpps.pinphoneapi.model.TransactionHistory
import java.time.format.DateTimeFormatter

fun SarRequestContent.toTransactionHistory() = TransactionHistory(
  date = orderCreatedAt?.format(DateTimeFormatter.ofPattern("d MMMM yyyy")) ?: "",
  time = orderCreatedAt?.format(DateTimeFormatter.ofPattern("h:mm a")) ?: "",
  amount = "£$amountInPounds",
)

fun List<SarRequestContent>.toTransactionHistoryList(): List<TransactionHistory> = this.map { it.toTransactionHistory() }
