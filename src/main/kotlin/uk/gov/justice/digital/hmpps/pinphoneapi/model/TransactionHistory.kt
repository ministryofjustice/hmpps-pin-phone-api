package uk.gov.justice.digital.hmpps.pinphoneapi.model

import io.swagger.v3.oas.annotations.media.Schema

data class TransactionHistory(
  @Schema(description = "The date of transaction", example = "15 March 2026")
  val date: String,
  @Schema(description = "The time of transaction", example = "3:45 pm")
  val timer: String,
  @Schema(description = "The Credit bought", example = "10")
  val amount: String?,
)
