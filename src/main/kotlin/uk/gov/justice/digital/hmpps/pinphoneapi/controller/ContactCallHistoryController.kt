import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import uk.gov.justice.digital.hmpps.pinphoneapi.mapping.callhistory.CallHistoryPayload
import uk.gov.justice.digital.hmpps.pinphoneapi.service.contactcallhistory.ContactCallHistoryService

@RestController
@PreAuthorize("hasRole('ROLE_PIN_PHONE_CREDIT_API')")
@RequestMapping("/api")
@Tag(
  name = "Prisoner's contact call history",
  description = "Prisoner's contact call history API",
)
class ContactCallHistoryController(
  private val contactCallHistoryService: ContactCallHistoryService,
) {

  @PostMapping("/prisoner/call-record/{contactId}")
  @Operation(summary = "Process prisoner specific contact call history payload")
  @ApiResponses(
    value = [
      ApiResponse(responseCode = "200", description = "Call records processed successfully"),
      ApiResponse(responseCode = "400", description = "Invalid payload"),
    ],
  )
  fun receiveCallHistory(
    @PathVariable @Parameter(
      name = "contactId",
      description = "The prisoner's contact id",
      example = "123456",
      required = true,
    ) contactId: String,
    @RequestBody payload: CallHistoryPayload,
  ) = contactCallHistoryService.processContactCallHistory(payload, contactId)
}
