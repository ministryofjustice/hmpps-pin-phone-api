package uk.gov.justice.digital.hmpps.pinphoneapi.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import jakarta.validation.Valid
import org.springframework.http.MediaType
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import uk.gov.justice.digital.hmpps.pinphoneapi.client.btPinPhoneClient.generated.BtCallRecordsRequest
import uk.gov.justice.digital.hmpps.pinphoneapi.service.callrecords.BtPinPhoneCallRecordsService

@RestController
@Validated
@PreAuthorize("hasRole('ROLE_PIN_PHONE_CREDIT_API')")
@RequestMapping(
  value = ["/api"],
  produces = [MediaType.APPLICATION_JSON_VALUE],
)
class BtCallRecordsController(
  private val btPinPhoneCallRecordsService: BtPinPhoneCallRecordsService,
) {

  @Operation(
    summary = "Retrieves prisoner call records from BT",
    responses = [
      ApiResponse(responseCode = "200", description = "Prisoner call records returned successfully"),
      ApiResponse(responseCode = "404", description = "Prisoner not found"),
      ApiResponse(responseCode = "400", description = "Bad request or upstream error"),
      ApiResponse(responseCode = "500", description = "Internal server error"),
    ],
  )
  @PostMapping("/call-records")
  fun getCallRecords(
    @Valid
    @RequestBody
    request: BtCallRecordsRequest,
  ) = btPinPhoneCallRecordsService.getCallRecords(
    prisonerNumber = request.prisonerId,
    startDate = request.startDate,
    endDate = request.endDate,
    pageSize = request.pageSize,
    pageNumber = request.pageNumber,
  )
}
