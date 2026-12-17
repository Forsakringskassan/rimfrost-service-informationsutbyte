package se.fk.github.rimfrost.informationsutbyte;

import static io.restassured.RestAssured.given;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.AUTHORIZATION;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createPatchInkomstRequest;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createPatchPeriodiseringRequest;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createPostInkomstRequestKapital;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createPostInkomstRequestTjanst;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createPostPeriodiseringRequest;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import jakarta.ws.rs.WebApplicationException;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.InkomstPatch;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.PeriodiseringPatch;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.PostInkomstRequest;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.PostPeriodiseringRequest;

/** Requests rejected before informationsregistrering is called. */
@QuarkusTest
public class IndividControllerValidationTest extends IndividTestBase
{
   @AfterEach
   void should_not_call_informationsregistrering()
   {
      verifyNoInteractions(adapter);
   }

   @Test
   void should_return_400_when_body_missing_on_post_inkomst()
   {
      authorized(null).post(inkomstPath(UUID.randomUUID())).then().statusCode(400);
   }

   @Test
   void should_return_400_when_body_missing_on_patch_inkomst()
   {
      authorized(null).patch(inkomstPath(UUID.randomUUID(), UUID.randomUUID())).then().statusCode(400);
   }

   @Test
   void should_return_400_when_body_missing_on_post_periodisering()
   {
      authorized(null).post(periodiseringPath(UUID.randomUUID(), UUID.randomUUID())).then().statusCode(400);
   }

   @Test
   void should_return_400_when_body_missing_on_patch_periodisering()
   {
      authorized(null).patch(periodiseringPath(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID()))
            .then().statusCode(400);
   }

   @Test
   void should_return_400_when_inkomst_typ_unknown_on_post()
   {
      var body = """
            {"inkomst":{"typ":"OKAND","belopp":1.0,"datum":"2026-01-01","from":"2026-01-01"},
            "informationsutbyteshandelse":{"uppgiftslamnandeTypId":"%s","kanaltypId":"%s","orsak":"o"}}
            """.formatted(UUID.randomUUID(), UUID.randomUUID());
      authorized(body).post(inkomstPath(UUID.randomUUID())).then().statusCode(400);
   }

   @ParameterizedTest(name = "{0}")
   @MethodSource("invalidPostInkomstRequests")
   void should_return_400_on_invalid_post_inkomst(String description, Consumer<PostInkomstRequest> invalidate)
   {
      var request = createPostInkomstRequestTjanst();
      invalidate.accept(request);
      authorized(request).post(inkomstPath(UUID.randomUUID())).then().statusCode(400);
   }

   static Stream<Arguments> invalidPostInkomstRequests()
   {
      return Stream.of(
            postInkomst("inkomst null", r -> r.setInkomst(null)),
            postInkomst("inkomst.belopp null", r -> r.getInkomst().setBelopp(null)),
            postInkomst("inkomst.datum null", r -> r.getInkomst().setDatum(null)),
            postInkomst("inkomst.from null", r -> r.getInkomst().setFrom(null)),
            postInkomst("informationsutbyteshandelse null", r -> r.setInformationsutbyteshandelse(null)),
            postInkomst("uppgiftslamnandeTypId null",
                  r -> r.getInformationsutbyteshandelse().setUppgiftslamnandeTypId(null)),
            postInkomst("kanaltypId null", r -> r.getInformationsutbyteshandelse().setKanaltypId(null)),
            postInkomst("orsak null", r -> r.getInformationsutbyteshandelse().setOrsak(null)));
   }

   @ParameterizedTest(name = "{0}")
   @MethodSource("invalidPostPeriodiseringRequests")
   void should_return_400_on_invalid_post_periodisering(String description,
         Consumer<PostPeriodiseringRequest> invalidate)
   {
      var request = createPostPeriodiseringRequest();
      invalidate.accept(request);
      authorized(request).post(periodiseringPath(UUID.randomUUID(), UUID.randomUUID())).then().statusCode(400);
   }

   static Stream<Arguments> invalidPostPeriodiseringRequests()
   {
      return Stream.of(
            postPeriodisering("periodisering null", r -> r.setPeriodisering(null)),
            postPeriodisering("periodisering.from null", r -> r.getPeriodisering().setFrom(null)),
            postPeriodisering("periodisering.tom null", r -> r.getPeriodisering().setTom(null)),
            postPeriodisering("periodisering.summaForPeriod null", r -> r.getPeriodisering().setSummaForPeriod(null)),
            postPeriodisering("informationsutbyteshandelse null", r -> r.setInformationsutbyteshandelse(null)));
   }

   @Test
   void should_return_400_on_patch_inkomst_without_inkomst()
   {
      var request = createPatchInkomstRequest(new InkomstPatch());
      request.setInkomst(null);
      authorized(request).patch(inkomstPath(UUID.randomUUID(), UUID.randomUUID())).then().statusCode(400);
   }

   @Test
   void should_return_400_on_patch_periodisering_without_informationsutbyteshandelse()
   {
      var request = createPatchPeriodiseringRequest(new PeriodiseringPatch());
      request.setInformationsutbyteshandelse(null);
      authorized(request).patch(periodiseringPath(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID()))
            .then().statusCode(400);
   }

   @ParameterizedTest(name = "Authorization: {0}")
   @NullSource
   @ValueSource(strings =
   {
         "", "Basic abc", "Bearer ", "Bearer no-separator", "Bearer userId:",
         "Bearer :varde"
   })
   void should_return_401_on_post_inkomst_when_identity_cannot_be_resolved(String authorization)
   {
      var request = given().contentType(ContentType.JSON).body(createPostInkomstRequestKapital());
      if (authorization != null)
      {
         request.header("Authorization", authorization);
      }
      request.post(inkomstPath(UUID.randomUUID())).then().statusCode(401);
   }

   @Test
   void should_return_503_on_post_inkomst_when_identity_service_unavailable()
   {
      postInkomstWithAuthorization(FakeIdentityResource.UNAVAILABLE_TOKEN).then().statusCode(503);
   }

   @Test
   void should_return_500_on_post_inkomst_when_identity_typ_id_is_not_uuid()
   {
      postInkomstWithAuthorization("Bearer not-a-uuid:varde").then().statusCode(500);
   }

   @Test
   void should_return_403_on_post_inkomst_when_individ_service_does_not_know_identity()
   {
      postInkomstWithAuthorization("Bearer " + UUID.randomUUID() + ":unknown").then().statusCode(403);
   }

   @ParameterizedTest(name = "{0} gives {1}")
   @CsvSource(
   {
         "400, 500", "500, 500", "503, 503"
   })
   void should_map_individ_service_error_to_status_on_post_inkomst(int individStatus, int status)
   {
      when(individAdapter.searchIndivid(any())).thenThrow(new WebApplicationException(individStatus));

      postInkomstWithAuthorization(AUTHORIZATION).then().statusCode(status);
   }

   private Response postInkomstWithAuthorization(String authorization)
   {
      return given().contentType(ContentType.JSON).body(createPostInkomstRequestKapital())
            .header("Authorization", authorization)
            .post(inkomstPath(UUID.randomUUID()));
   }

   private static Arguments postInkomst(String description, Consumer<PostInkomstRequest> invalidate)
   {
      return Arguments.of(description, invalidate);
   }

   private static Arguments postPeriodisering(String description, Consumer<PostPeriodiseringRequest> invalidate)
   {
      return Arguments.of(description, invalidate);
   }
}
