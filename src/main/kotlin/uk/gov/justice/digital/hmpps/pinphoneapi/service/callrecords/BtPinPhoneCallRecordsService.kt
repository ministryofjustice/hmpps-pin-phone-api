package uk.gov.justice.digital.hmpps.pinphoneapi.service.callrecords

import org.springframework.stereotype.Service
import reactor.core.publisher.Mono
import uk.gov.justice.digital.hmpps.pinphoneapi.client.btPinPhoneClient.BtPinPhoneClient
import uk.gov.justice.digital.hmpps.pinphoneapi.client.btPinPhoneClient.generated.BtCallRecordsRequest
import uk.gov.justice.digital.hmpps.pinphoneapi.client.btPinPhoneClient.generated.BtPinPhoneControlledNumbersRequest
import uk.gov.justice.digital.hmpps.pinphoneapi.mapping.prisonerenrichment.BtPinPhoneCallRecordDto
import uk.gov.justice.digital.hmpps.pinphoneapi.mapping.prisonerenrichment.toDto
import java.time.LocalDate
import java.util.UUID

// @Service
// class BtPinPhoneCallRecordsService(
//  private val btPinPhoneClient: BtPinPhoneClient,
// ) {
//
//
//  /**
//   * @param prisonerNumber The unique identifier for the prisoner
//   * @param startDate Start of the search period
//   * @param endDate End of the search period
//   * @return A Mono emitting a list of prisoner call records
//   */
//  fun getCallRecords(
//    prisonerNumber: String,
//    startDate: LocalDate,
//    endDate: LocalDate,
//    pageSize: Int,
//    pageNumber: Int,
//  ): Mono<List<BtPinPhoneCallRecordDto>> {
//    val reference = UUID.randomUUID()
//      .toString()
//      .replace("-", "")
//      .take(20)
//
//    val callRecordsMono = btPinPhoneClient.getCallRecords(
//      BtCallRecordsRequest(
//        reference = reference,
//        prisonerId = prisonerNumber,
//        startDate = startDate,
//        endDate = endDate,
//        pageSize = pageSize,
//        pageNumber = pageNumber,
//      ),
//    )
//
//    val contactsMono = btPinPhoneClient.getPrisonerContacts(BtPinPhoneControlledNumbersRequest(reference = reference,prisonerNumber))
//
// //    return btPinPhoneClient.getCallRecords(
// //      BtCallRecordsRequest(
// //        reference = reference,
// //        prisonerId = prisonerNumber,
// //        startDate = startDate,
// //        endDate = endDate,
// //        pageSize = pageSize,
// //        pageNumber = pageNumber,
// //      ),
// //    ).map { records ->
// //      records.map { it.toDto() }
// //    }
//    return callRecordsMono.zipWith(contactsMono)
//      .map { (callRecords, contactsResponse) ->
//        val contactMap = contactsResponse.controlledNumbers.associateBy
//      }
//  }
// }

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
   * @return A Mono emitting a list of prisoner call records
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

    return callRecordsMono
      .zipWith(contactsMono)
      .map { tuple ->
        val callRecords = tuple.t1
        val contactsResponse = tuple.t2

        val contactMap = contactsResponse.controlledNumbers
          .associateBy { it.id }

        callRecords.map { record ->
          record.toDto(
            contactName = contactMap[record.id]?.name,
            contactTypeDescription = contactMap[record.id]?.relationshipId?.toString(),
          )
        }
      }
  }
}
