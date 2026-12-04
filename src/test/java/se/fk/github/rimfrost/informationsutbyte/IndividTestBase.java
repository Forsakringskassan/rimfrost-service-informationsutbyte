package se.fk.github.rimfrost.informationsutbyte;

import static io.restassured.RestAssured.given;
import static io.restassured.config.ObjectMapperConfig.objectMapperConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.util.UUID;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Idtyp;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Individ;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.PutIndividRequest;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.SokIndividResponse;

public abstract class IndividTestBase
{
   static
   {
      RestAssured.config = RestAssured.config().objectMapperConfig(
            objectMapperConfig().jackson2ObjectMapperFactory((cls, charset) -> new ObjectMapper()
                  .registerModule(new JavaTimeModule())
                  .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)));
   }

   protected static Individ putIndivid(PutIndividRequest request)
   {
      return given().contentType(ContentType.JSON).body(request)
            .put("/individ/" + request.getIndivid().getId())
            .then().statusCode(200).extract().body().as(Individ.class);
   }

   protected static void putIndivid(UUID id, Object body, int expectedStatusCode)
   {
      var request = given().contentType(ContentType.JSON);
      if (body != null)
      {
         request.body(body);
      }
      request.put("/individ/" + id).then().statusCode(expectedStatusCode);
   }

   protected static Individ getIndivid(UUID id)
   {
      return given().get("/individ/" + id)
            .then().statusCode(200).extract().body().as(Individ.class);
   }

   protected static void getIndivid(UUID id, int expectedStatusCode)
   {
      given().get("/individ/" + id).then().statusCode(expectedStatusCode);
   }

   protected static SokIndividResponse searchIndivid(Idtyp idtyp)
   {
      return given().contentType(ContentType.JSON).body(idtyp)
            .post("/individ/sok")
            .then().statusCode(200).extract().body().as(SokIndividResponse.class);
   }

   protected static void searchIndivid(Object body, int expectedStatusCode)
   {
      var request = given().contentType(ContentType.JSON);
      if (body != null)
      {
         request.body(body);
      }
      request.post("/individ/sok").then().statusCode(expectedStatusCode);
   }
}
