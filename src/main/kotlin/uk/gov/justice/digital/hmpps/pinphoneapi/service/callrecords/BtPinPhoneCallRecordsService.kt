// package uk.gov.justice.digital.hmpps.pinphoneapi.service.callrecords
//
// import org.springframework.stereotype.Service
// import reactor.core.publisher.Mono
// import uk.gov.justice.digital.hmpps.pinphoneapi.client.btPinPhoneClient.BtPinPhoneClient
// import uk.gov.justice.digital.hmpps.pinphoneapi.client.btPinPhoneClient.generated.BtCallRecordsRequest
// import uk.gov.justice.digital.hmpps.pinphoneapi.client.btPinPhoneClient.generated.BtPinPhoneControlledNumbersRequest
// import uk.gov.justice.digital.hmpps.pinphoneapi.mapping.prisonerenrichment.BtPinPhoneCallRecordDto
// import uk.gov.justice.digital.hmpps.pinphoneapi.mapping.prisonerenrichment.toDto
// import uk.gov.justice.digital.hmpps.pinphoneapi.service.pinphonecontacts.BtRelationshipType
// import java.time.LocalDate
// import java.util.UUID
//
// @Service
// class BtPinPhoneCallRecordsService(
//  private val btPinPhoneClient: BtPinPhoneClient,
// ) {
//
//  private fun generateReference(): String = UUID.randomUUID()
//    .toString()
//    .replace("-", "")
//    .take(20)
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
//    val callRecordsMono = btPinPhoneClient.getCallRecords(
//      BtCallRecordsRequest(
//        reference = generateReference(),
//        prisonerId = prisonerNumber,
//        startDate = startDate,
//        endDate = endDate,
//        pageSize = pageSize,
//        pageNumber = pageNumber,
//      ),
//    )
//
//    val contactsMono = btPinPhoneClient.getPrisonerContacts(
//      btPinPhoneControlledNumbersRequest = BtPinPhoneControlledNumbersRequest(
//        generateReference(),
//        prisonerNumber,
//      ),
//    )
//
//    return callRecordsMono
//      .zipWith(contactsMono)
//      .map { tuple ->
//        val callRecords = tuple.t1
//        val contactsResponse = tuple.t2
//
//        val contactMap = contactsResponse.controlledNumbers
//          .associateBy { it.id }
//
//        callRecords.map { record ->
//          val contact = contactMap[record.id.toInt()]
//
//          val relationship = contact?.let { BtRelationshipType.fromId(it.relationshipId) }
//          record.toDto(
//            contactName = contact?.name ?: "",
//            contactType = relationship?.category?.name,
//            contactTypeDescription = relationship?.description ?: "",
//          )
//        }
//      }
//  }
// }
package uk.gov.justice.digital.hmpps.pinphoneapi.service.callrecords

import org.springframework.stereotype.Service
import reactor.core.publisher.Mono
import uk.gov.justice.digital.hmpps.pinphoneapi.client.btPinPhoneClient.BtPinPhoneClient
import uk.gov.justice.digital.hmpps.pinphoneapi.client.btPinPhoneClient.generated.BtCallRecordsRequest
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
   * @return A Mono emitting the raw BT API response as a String
   */
  fun getCallRecords(
    prisonerNumber: String,
    startDate: LocalDate,
    endDate: LocalDate,
    pageSize: Int,
    pageNumber: Int,
  ): Mono<String> = btPinPhoneClient.getCallRecords(
    BtCallRecordsRequest(
      reference = generateReference(),
      prisonerId = prisonerNumber,
      startDate = startDate,
      endDate = endDate,
      pageSize = pageSize,
      pageNumber = pageNumber,
    ),
  )
}
