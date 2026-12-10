package uk.gov.justice.digital.hmpps.pinphoneapi.service.transactions

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import uk.gov.justice.digital.hmpps.pinphoneapi.client.medusaclient.MedusaInternalClient
import uk.gov.justice.digital.hmpps.pinphoneapi.mapping.toTransactionHistoryList
import uk.gov.justice.digital.hmpps.pinphoneapi.model.TransactionHistory
import java.time.LocalDate
import java.time.YearMonth

@Service
open class TransactionHistoryService(
  private val medusaStoreClient: MedusaInternalClient,
) {
  companion object {
    private val log = LoggerFactory.getLogger(this::class.java)
  }

  fun getPrisonTransactionHistory(prn: String, month: Int?, year: Int?): List<TransactionHistory> {
    // get all transaction for the month of the year passed as a parameter
    val currentDate = LocalDate.now()

    val yearValue = year ?: currentDate.year
    val monthValue = month ?: currentDate.monthValue

    val yearMonth = YearMonth.of(yearValue, monthValue)

    val from = yearMonth.atDay(1)
    val to = yearMonth.atEndOfMonth()
    log.info("Transaction history request for prisoner $prn")
    val response = medusaStoreClient.getTransactionHistory(prn, from, to)

    log.info("Transaction history response for prisoner $prn")

    if (response.sarContent.isNullOrEmpty()) {
      log.info("Transaction history : no matches found for prisoner $prn")
      return emptyList()
    }
    // fetch only completed orders
    return response.sarContent.orEmpty().sortedByDescending { it.orderCreatedAt }.filter { it.orderStatus?.value == "completed" }.toTransactionHistoryList()
  }
}
