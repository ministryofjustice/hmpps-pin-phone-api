package uk.gov.justice.digital.hmpps.pinphoneapi.service.callrecords

import org.springframework.stereotype.Service
import reactor.core.publisher.Mono
import uk.gov.justice.digital.hmpps.pinphoneapi.client.btPinPhoneClient.BtPinPhoneClient
import uk.gov.justice.digital.hmpps.pinphoneapi.client.btPinPhoneClient.generated.BtCallRecordsRequest
import uk.gov.justice.digital.hmpps.pinphoneapi.client.btPinPhoneClient.generated.BtPinPhoneControlledNumbersRequest
import uk.gov.justice.digital.hmpps.pinphoneapi.mapping.prisonerenrichment.BtPinPhoneCallRecordDto
import uk.gov.justice.digital.hmpps.pinphoneapi.mapping.prisonerenrichment.toDto
import uk.gov.justice.digital.hmpps.pinphoneapi.service.pinphonecontacts.BtRelationshipType
import java.time.LocalDate
import java.util.UUID

@Service
class BtPinPhoneCallRecordsService(
  private val btPinPhoneClient: BtPinPhoneClient,
) {

  private fun generateReference(): String = UUID.randomUUID()
    .toString()
    .replace("-", "")
    .take(20)

  /**
   * @param prisonerNumber The unique identifier for the prisoner
   * @param startDate Start of the search period
   * @param endDate End of the search period
   * @param pageSize Number of records per page
   * @param pageNumber Page number to retrieve
   * @return A Mono emitting a list of enriched prisoner call records
   *
   *
   */
  fun getCallRecords(
    prisonerNumber: String,
    startDate: LocalDate,
    endDate: LocalDate,
    pageSize: Int,
    pageNumber: Int,
  ): Mono<List<BtPinPhoneCallRecordDto>> {
    val callRecordsMono = btPinPhoneClient.getCallRecords(
      BtCallRecordsRequest(
        reference = generateReference(),
        prisonerId = prisonerNumber,
        startDate = startDate,
        endDate = endDate,
        pageSize = pageSize,
        pageNumber = pageNumber,
      ),
    )

    val contactsMono = btPinPhoneClient.getPrisonerContacts(
      btPinPhoneControlledNumbersRequest = BtPinPhoneControlledNumbersRequest(
        generateReference(),
        prisonerNumber,
      ),
    )

    return Mono.zip(callRecordsMono, contactsMono)
      .map { tuple ->
        val callRecords = tuple.t1
        val contactsResponse = tuple.t2

        val contactMap = contactsResponse.controlledNumbers
          .associateBy { it.phoneNumber }

        callRecords.map { record ->
          val contact = contactMap[record.phoneNumber]

          val relationship = contact?.let {
            BtRelationshipType.fromId(it.relationshipId)
          }

          record.toDto(
            contactName = contact?.name ?: "",
            contactTypeDescription = relationship?.description ?: "",
          )
        }
      }
  }
}
