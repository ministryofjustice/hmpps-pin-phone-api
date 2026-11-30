package uk.gov.justice.digital.hmpps.pinphoneapi.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.ArraySchema
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import uk.gov.justice.digital.hmpps.pinphoneapi.model.TransactionHistory
import uk.gov.justice.digital.hmpps.pinphoneapi.service.transactions.TransactionHistoryService

@RestController
@PreAuthorize("hasRole('ROLE_PIN_PHONE_CREDIT_API')")
@RequestMapping("/api")
@Tag(
  name = "Transaction history",
  description = "Transaction history API",
)
class TransactionController(private val transactionHistoryService: TransactionHistoryService) {

  @GetMapping("/transaction-history/prisoners/{prisonerNumber}")
  @Operation(
    summary = "Get the pin phone transaction history for a prisoner",
    description = "Fetch the pin phone transaction history for a prisoner, returns empty list if there are no transaction associated with prisoner",
  )
  @ApiResponses(
    value = [
      ApiResponse(
        responseCode = "200",
        description = "Returns the list of transactions history",
        content = [
          Content(
            mediaType = "application/json",
            array = ArraySchema(schema = Schema(implementation = TransactionHistory::class)),
          ),
        ],
      ),
      ApiResponse(responseCode = "404", description = "Prisoner not found"),
      ApiResponse(responseCode = "400", description = "Invalid request"),
      ApiResponse(responseCode = "500", description = "Internal server error"),
    ],
  )
  fun getTransactionHistory(
    @PathVariable @Parameter(
      name = "prisonerNumber",
      description = "The prisoner number",
      example = "123456",
      required = true,
    ) prisonerNumber: String,
    @RequestParam(required = false) month: Int?,
    @RequestParam(required = false) year: Int?,
  ): List<TransactionHistory> = transactionHistoryService.getPrisonTransactionHistory(prisonerNumber, month, year)
}
