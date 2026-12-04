package se.fk.github.rimfrost.informationsutbyte;

import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createPersonnummer;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createPutIndividRequest;

import io.quarkus.test.junit.QuarkusTest;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.FysiskPerson;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Idtyp;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Informationsutbyteshandelse;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Inkomst;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.InkomstAvTjanst;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Periodisering;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.PutIndividRequest;

@QuarkusTest
public class IndividControllerValidationTest extends IndividTestBase
{
   @Test
   void should_return_400_when_body_missing_on_put()
   {
      putIndivid(UUID.randomUUID(), null, 400);
   }

   @Test
   void should_return_400_when_path_id_differs_from_individ_id_on_put()
   {
      putIndivid(UUID.randomUUID(), createPutIndividRequest(), 400);
   }

   @Test
   void should_return_400_when_inkomst_typ_unknown_on_put()
   {
      var id = UUID.randomUUID();
      var body = """
            {"individ":{"id":"%s","fysiskPerson":{"pnr":"19900101-1234","fornamn":"A","efternamn":"B","kon":"K",
            "inkomster":[{"typ":"OKAND","id":"%s","version":1,"belopp":1.0,"datum":"2026-01-01","from":"2026-01-01"}]}},
            "informationsutbyteshandelse":{"uppgiftslamnandeTypId":"%s","mottagare":{"typId":"%s","varde":"x"},
            "kanaltypId":"%s","orsak":"o","handelsedatum":"2026-01-01T00:00:00Z"}}
            """.formatted(id, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
      putIndivid(id, body, 400);
   }

   @ParameterizedTest(name = "{0}")
   @MethodSource("invalidPutIndividRequests")
   void should_return_400_on_invalid_put(String description, Consumer<PutIndividRequest> invalidate)
   {
      var request = createPutIndividRequest();
      var id = request.getIndivid().getId();
      invalidate.accept(request);
      putIndivid(id, request, 400);
   }

   static Stream<Arguments> invalidPutIndividRequests()
   {
      return Stream.of(
            put("individ null", r -> r.setIndivid(null)),
            put("individ.id null", r -> r.getIndivid().setId(null)),
            put("fysiskPerson null", r -> r.getIndivid().setFysiskPerson(null)),
            put("pnr null", r -> fysiskPerson(r).setPnr(null)),
            put("fornamn null", r -> fysiskPerson(r).setFornamn(null)),
            put("efternamn null", r -> fysiskPerson(r).setEfternamn(null)),
            put("kon null", r -> fysiskPerson(r).setKon(null)),
            put("inkomster null", r -> fysiskPerson(r).setInkomster(null)),
            put("inkomst.typ null", r -> inkomst(r).setTyp(null)),
            put("inkomst.id null", r -> inkomst(r).setId(null)),
            put("inkomst.version null", r -> inkomst(r).setVersion(null)),
            put("inkomst.belopp null", r -> inkomst(r).setBelopp(null)),
            put("inkomst.datum null", r -> inkomst(r).setDatum(null)),
            put("inkomst.from null", r -> inkomst(r).setFrom(null)),
            put("periodiseringar null", r -> ((InkomstAvTjanst) inkomst(r)).setPeriodiseringar(null)),
            put("periodisering.id null", r -> periodisering(r).setId(null)),
            put("periodisering.version null", r -> periodisering(r).setVersion(null)),
            put("periodisering.from null", r -> periodisering(r).setFrom(null)),
            put("periodisering.tom null", r -> periodisering(r).setTom(null)),
            put("periodisering.summaForPeriod null", r -> periodisering(r).setSummaForPeriod(null)),
            put("informationsutbyteshandelse null", r -> r.setInformationsutbyteshandelse(null)),
            put("uppgiftslamnandeTypId null", r -> handelse(r).setUppgiftslamnandeTypId(null)),
            put("mottagare null", r -> handelse(r).setMottagare(null)),
            put("mottagare.typId null", r -> handelse(r).getMottagare().setTypId(null)),
            put("mottagare.varde null", r -> handelse(r).getMottagare().setVarde(null)),
            put("kanaltypId null", r -> handelse(r).setKanaltypId(null)),
            put("orsak null", r -> handelse(r).setOrsak(null)),
            put("handelsedatum null", r -> handelse(r).setHandelsedatum(null)));
   }

   @Test
   void should_return_400_when_body_missing_on_search()
   {
      searchIndivid(null, 400);
   }

   @ParameterizedTest(name = "{0}")
   @MethodSource("invalidSearchRequests")
   void should_return_400_on_invalid_search(String description, Consumer<Idtyp> invalidate)
   {
      var idtyp = createPersonnummer("19900101-1234");
      invalidate.accept(idtyp);
      searchIndivid(idtyp, 400);
   }

   static Stream<Arguments> invalidSearchRequests()
   {
      return Stream.of(
            Arguments.of("typId null", (Consumer<Idtyp>) idtyp -> idtyp.setTypId(null)),
            Arguments.of("varde null", (Consumer<Idtyp>) idtyp -> idtyp.setVarde(null)));
   }

   private static Arguments put(String description, Consumer<PutIndividRequest> invalidate)
   {
      return Arguments.of(description, invalidate);
   }

   private static FysiskPerson fysiskPerson(PutIndividRequest request)
   {
      return request.getIndivid().getFysiskPerson();
   }

   private static Inkomst inkomst(PutIndividRequest request)
   {
      return fysiskPerson(request).getInkomster().getFirst();
   }

   private static Periodisering periodisering(PutIndividRequest request)
   {
      return ((InkomstAvTjanst) inkomst(request)).getPeriodiseringar().getFirst();
   }

   private static Informationsutbyteshandelse handelse(PutIndividRequest request)
   {
      return request.getInformationsutbyteshandelse();
   }
}
