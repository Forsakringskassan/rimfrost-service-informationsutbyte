package se.fk.github.rimfrost.informationsutbyte;

import static io.restassured.RestAssured.given;
import static io.restassured.config.ObjectMapperConfig.objectMapperConfig;
import static org.mockito.Mockito.when;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.AUTHORIZATION;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.HANDLAGGARE_ID;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.HANDLAGGARE_PNR;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.PNR_TYP_ID;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.quarkus.test.InjectMock;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import se.fk.rimfrost.adapter.individ.adapter.IndividAdapter;
import se.fk.rimfrost.adapter.individ.model.ImmutableIdtyp;
import se.fk.rimfrost.adapter.individ.model.ImmutableIndivid;
import se.fk.rimfrost.adapter.informationsregistrering.adapter.InformationsregistreringAdapter;

public abstract class IndividTestBase
{
   static
   {
      RestAssured.config = RestAssured.config().objectMapperConfig(
            objectMapperConfig().jackson2ObjectMapperFactory((cls, charset) -> new ObjectMapper()
                  .registerModule(new JavaTimeModule())
                  .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)));
   }

   /** Informationsregistrering; its HTTP behaviour is tested in the adapter's own repository. */
   @InjectMock
   InformationsregistreringAdapter adapter;

   /** The individ service, which knows the handläggare in {@link IndividTestData#AUTHORIZATION}. */
   @InjectMock
   IndividAdapter individAdapter;

   @BeforeEach
   void individ_service_knows_handlaggare()
   {
      when(individAdapter.searchIndivid(ImmutableIdtyp.builder().typId(PNR_TYP_ID).varde(HANDLAGGARE_PNR).build()))
            .thenReturn(ImmutableIndivid.builder().id(HANDLAGGARE_ID).build());
   }

   protected static String individPath(UUID individId)
   {
      return "/individ/" + individId;
   }

   protected static String inkomstPath(UUID individId)
   {
      return individPath(individId) + "/inkomst";
   }

   protected static String inkomstPath(UUID individId, UUID inkomstId)
   {
      return inkomstPath(individId) + "/" + inkomstId;
   }

   protected static String periodiseringPath(UUID individId, UUID inkomstId)
   {
      return inkomstPath(individId, inkomstId) + "/periodisering";
   }

   protected static String periodiseringPath(UUID individId, UUID inkomstId, UUID periodiseringId)
   {
      return periodiseringPath(individId, inkomstId) + "/" + periodiseringId;
   }

   /** A JSON request with a valid Authorization header and the body, if not null. */
   protected static RequestSpecification authorized(Object body)
   {
      var request = given().contentType(ContentType.JSON).header("Authorization", AUTHORIZATION);
      return body == null ? request : request.body(body);
   }
}
