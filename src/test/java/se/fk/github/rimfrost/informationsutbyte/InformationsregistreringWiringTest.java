package se.fk.github.rimfrost.informationsutbyte;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.QuarkusTestProfile;
import io.quarkus.test.junit.TestProfile;
import jakarta.inject.Inject;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import se.fk.rimfrost.adapter.informationsregistrering.adapter.InformationsregistreringAdapter;
import se.fk.rimfrost.adapter.informationsregistrering.exception.InformationsregistreringException;

/**
 * Runs the real adapter, not a mock, against a port nobody listens on: checks that its Jersey client starts inside
 * this Quarkus REST application and that an unreachable informationsregistrering gives 503.
 */
@QuarkusTest
@TestProfile(InformationsregistreringWiringTest.ClosedPort.class)
public class InformationsregistreringWiringTest
{
   public static class ClosedPort implements QuarkusTestProfile
   {
      @Override
      public Map<String, String> getConfigOverrides()
      {
         return Map.of("informationsregistrering.api.base-url", "http://localhost:1");
      }
   }

   @Inject
   InformationsregistreringAdapter adapter;

   @Test
   void should_report_unreachable_informationsregistrering_from_real_adapter()
   {
      var e = assertThrows(InformationsregistreringException.class, () -> adapter.readIndivid(UUID.randomUUID()));
      assertEquals(InformationsregistreringException.ErrorType.SERVICE_UNAVAILABLE, e.getErrorType());
   }

   @Test
   void should_return_503_when_informationsregistrering_unreachable()
   {
      given().get("/individ/" + UUID.randomUUID()).then().statusCode(503);
   }
}
