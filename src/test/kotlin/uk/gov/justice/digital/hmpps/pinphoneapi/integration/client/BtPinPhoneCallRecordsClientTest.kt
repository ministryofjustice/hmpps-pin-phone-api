package uk.gov.justice.digital.hmpps.pinphoneapi.integration.client

import com.github.tomakehurst.wiremock.client.WireMock.aResponse
import com.github.tomakehurst.wiremock.client.WireMock.post
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.web.reactive.function.client.WebClient
import tools.jackson.databind.json.JsonMapper
import uk.gov.justice.digital.hmpps.pinphoneapi.client.WebClientErrorHandler
import uk.gov.justice.digital.hmpps.pinphoneapi.client.btPinPhoneClient.BtPinPhoneClient
import uk.gov.justice.digital.hmpps.pinphoneapi.client.btPinPhoneClient.generated.BtCallRecordsRequest
import uk.gov.justice.digital.hmpps.pinphoneapi.config.UpstreamException
import uk.gov.justice.digital.hmpps.pinphoneapi.integration.BT_CLIENT_ID
import uk.gov.justice.digital.hmpps.pinphoneapi.integration.BT_CLIENT_SECRET
import uk.gov.justice.digital.hmpps.pinphoneapi.integration.wiremock.BtMockServer
import java.time.LocalDate
import java.time.LocalDateTime

class BtPinPhoneCallRecordsClientTest {

  private lateinit var client: BtPinPhoneClient

  @BeforeEach
  fun resetMocks() {
    server.resetRequests()

    val webClient = WebClient.create(
      "http://localhost:${server.port()}",
    )

    val mapper = JsonMapper.builder()
      .findAndAddModules()
      .build()

    val webClientErrorHandler = WebClientErrorHandler(mapper)

    client = BtPinPhoneClient(
      webClient,
      BT_CLIENT_ID,
      BT_CLIENT_SECRET,
      webClientErrorHandler,
    )
  }

  @Nested
  inner class GetCallRecords {

    private fun createRequest() = BtCallRecordsRequest(
      reference = "testReference",
      prisonerId = "xyz",
      startDate = LocalDate.of(2026, 11, 1),
      endDate = LocalDate.of(2026, 11, 30),
      pageSize = 10,
      pageNumber = 1,
    )

    @Test
    fun `getCallRecords successfully returns BT prisoner call records`() {
      server.stubBtGetCallRecords()

      val result = client.getCallRecords(
        BtCallRecordsRequest(
          reference = "testReference",
          prisonerId = "xyz",
          startDate = LocalDate.of(2026, 11, 1),
          endDate = LocalDate.of(2026, 11, 30),
          pageSize = 10,
          pageNumber = 1,
        ),
      ).block()

      assertThat(result).isNotNull
      assertThat(result).hasSize(2)

      val firstRecord = result!!.first()

      assertThat(firstRecord.id).isEqualTo(1)
      assertThat(firstRecord.phoneNumber).isEqualTo("07123456789")
      assertThat(firstRecord.callTime)
        .isEqualTo(LocalDateTime.of(2026, 11, 20, 14, 30))
      assertThat(firstRecord.type).isEqualTo(1)
      assertThat(firstRecord.duration).isEqualTo(300)
      assertThat(firstRecord.costPence).isEqualTo(150)
      assertThat(firstRecord.balancePence).isEqualTo(5000)
      assertThat(firstRecord.prisonCode).isEqualTo("DIHI")

      val secondRecord = result[1]

      assertThat(secondRecord.id).isEqualTo(2)
      assertThat(secondRecord.phoneNumber).isEqualTo("07000000000")
      assertThat(secondRecord.callTime)
        .isEqualTo(LocalDateTime.of(2026, 11, 19, 14, 30))
      assertThat(secondRecord.type).isEqualTo(2)
      assertThat(secondRecord.duration).isEqualTo(120)
      assertThat(secondRecord.costPence).isEqualTo(60)
      assertThat(secondRecord.balancePence).isEqualTo(4940)
      assertThat(secondRecord.prisonCode).isEqualTo("DIHI")
    }

    @Test
    fun `getCallRecords returns empty list when BT has no call records`() {
      server.stubGetBtAuthToken()

      server.stubFor(
        post("/pcs/CallRecords")
          .willReturn(
            aResponse()
              .withStatus(200)
              .withHeader("Content-Type", "application/json")
              .withBody(
                """
                {
                  "reference": "testReference",
                  "prisonerId": "xyz",
                  "callRecords": []
                }
                """.trimIndent(),
              ),
          ),
      )

      val result = client.getCallRecords(
        createRequest(),
      ).block()

      assertThat(result).isNotNull
      assertThat(result).isEmpty()
    }

    @Test
    fun `getCallRecords throws UpstreamException on 404`() {
      server.stubGetBtAuthToken()

      server.stubFor(
        post("/pcs/CallRecords")
          .willReturn(
            aResponse()
              .withStatus(404)
              .withHeader("Content-Type", "application/json")
              .withBody(
                """
                {
                  "status": 404,
                  "userMessage": "Prisoner not found"
                }
                """.trimIndent(),
              ),
          ),
      )

      assertThatThrownBy {
        client.getCallRecords(
          createRequest(),
        ).block()
      }
        .isInstanceOf(UpstreamException::class.java)
        .hasMessageContaining("Prisoner not found")
    }

    @Test
    fun `getCallRecords throws UpstreamException on 500`() {
      server.stubGetBtAuthToken()

      server.stubFor(
        post("/pcs/CallRecords")
          .willReturn(
            aResponse()
              .withStatus(500)
              .withHeader("Content-Type", "application/json")
              .withBody(
                """
                {
                  "status": 500,
                  "userMessage": "BT service error"
                }
                """.trimIndent(),
              ),
          ),
      )

      assertThatThrownBy {
        client.getCallRecords(
          createRequest(),
        ).block()
      }
        .isInstanceOf(UpstreamException::class.java)
        .hasMessageContaining("BT service error")
    }
  }

  companion object {

    @JvmField
    internal val server = BtMockServer()

    @BeforeAll
    @JvmStatic
    fun startMocks() {
      server.start()
    }

    @AfterAll
    @JvmStatic
    fun stopMocks() {
      server.stop()
    }
  }
}
