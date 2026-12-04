package se.fk.github.rimfrost.informationsutbyte;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createPersonnummer;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createPutIndividRequest;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class IndividServiceTest extends IndividTestBase
{
   @Test
   void should_create_individ_on_put_with_unknown_id()
   {
      var request = createPutIndividRequest();

      var response = putIndivid(request);

      assertEquals(request.getIndivid(), response);
   }

   @Test
   void should_return_individ_on_get_after_put()
   {
      var request = createPutIndividRequest();
      putIndivid(request);

      var response = getIndivid(request.getIndivid().getId());

      assertEquals(request.getIndivid(), response);
   }

   @Test
   void should_update_existing_individ_on_put()
   {
      var request = createPutIndividRequest();
      putIndivid(request);

      request.getIndivid().getFysiskPerson().setEfternamn("Berg");
      request.getIndivid().getFysiskPerson().setInkomster(List.of());
      putIndivid(request);

      assertEquals(request.getIndivid(), getIndivid(request.getIndivid().getId()));
   }

   @Test
   void should_return_409_on_put_with_personnummer_of_another_individ()
   {
      var existing = createPutIndividRequest();
      putIndivid(existing);

      var request = createPutIndividRequest();
      request.getIndivid().getFysiskPerson().setPnr(existing.getIndivid().getFysiskPerson().getPnr());
      putIndivid(request.getIndivid().getId(), request, 409);

      getIndivid(request.getIndivid().getId(), 404);
      assertEquals(existing.getIndivid().getId(),
            searchIndivid(createPersonnummer(existing.getIndivid().getFysiskPerson().getPnr())).getId());
   }

   @Test
   void should_free_old_personnummer_when_individ_changes_personnummer()
   {
      var first = createPutIndividRequest();
      putIndivid(first);
      var oldPnr = first.getIndivid().getFysiskPerson().getPnr();
      first.getIndivid().getFysiskPerson().setPnr(
            createPutIndividRequest().getIndivid().getFysiskPerson().getPnr());
      putIndivid(first);

      var second = createPutIndividRequest();
      second.getIndivid().getFysiskPerson().setPnr(oldPnr);

      assertEquals(second.getIndivid(), putIndivid(second));
   }

   @Test
   void should_create_individ_on_put_without_optional_inkomst_fields()
   {
      var request = createPutIndividRequest();
      request.getIndivid().getFysiskPerson().getInkomster().forEach(inkomst -> {
         inkomst.setTom(null);
         inkomst.setBeskrivning(null);
      });

      assertEquals(request.getIndivid(), putIndivid(request));
   }

   @Test
   void should_return_404_on_get_with_unknown_id()
   {
      getIndivid(UUID.randomUUID(), 404);
   }

   @Test
   void should_find_individ_by_personnummer_on_search()
   {
      var request = createPutIndividRequest();
      putIndivid(request);
      var fysiskPerson = request.getIndivid().getFysiskPerson();

      var response = searchIndivid(createPersonnummer(fysiskPerson.getPnr()));

      assertEquals(request.getIndivid().getId(), response.getId());
      assertEquals(fysiskPerson.getFornamn(), response.getFornamn());
      assertEquals(fysiskPerson.getEfternamn(), response.getEfternamn());
   }

   @Test
   void should_return_404_on_search_with_unknown_personnummer()
   {
      searchIndivid(createPersonnummer("18000101-0000"), 404);
   }

   @Test
   void should_return_inkomst_typ_as_discriminator_value_on_put()
   {
      var request = createPutIndividRequest();
      given().contentType(ContentType.JSON).body(request)
            .put("/individ/" + request.getIndivid().getId())
            .then().statusCode(200)
            .body("fysiskPerson.inkomster.typ", contains("TJANST", "KAPITAL", "NARINGSVERKSAMHET"))
            .body(not(containsString("InkomstAv")));
   }
}
