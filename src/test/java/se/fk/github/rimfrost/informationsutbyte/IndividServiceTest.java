package se.fk.github.rimfrost.informationsutbyte;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.HANDELSESTATUS;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.HANDLAGGARE_ID;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createIndivid;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createInkomstPatch;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createInkomstAvKapital;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createInkomstAvTjanst;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createPatchInkomstRequest;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createPatchPeriodiseringRequest;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createPeriodisering;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createPeriodiseringPatch;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createPostInkomstRequestKapital;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createPostInkomstRequestTjanst;
import static se.fk.github.rimfrost.informationsutbyte.IndividTestData.createPostPeriodiseringRequest;

import io.quarkus.test.junit.QuarkusTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import se.fk.rimfrost.adapter.informationsregistrering.exception.InformationsregistreringException;
import se.fk.rimfrost.adapter.informationsregistrering.exception.InformationsregistreringException.ErrorType;
import se.fk.rimfrost.adapter.informationsregistrering.model.InkomstPatch;
import se.fk.rimfrost.adapter.informationsregistrering.model.Informationsutbyteshandelse;
import se.fk.rimfrost.adapter.informationsregistrering.model.NyInkomst;
import se.fk.rimfrost.adapter.informationsregistrering.model.NyInkomstAvKapital;
import se.fk.rimfrost.adapter.informationsregistrering.model.NyInkomstAvTjanst;
import se.fk.rimfrost.adapter.informationsregistrering.model.NyPeriodisering;
import se.fk.rimfrost.adapter.informationsregistrering.model.PeriodiseringPatch;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Individ;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Inkomst;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.InkomstAvTjanst;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Periodisering;

/** Each operation is passed on to informationsregistrering, with the request and the answer mapped. */
@QuarkusTest
public class IndividServiceTest extends IndividTestBase
{
   @Test
   void should_return_individ_from_informationsregistrering_on_get() throws Exception
   {
      var individ = createIndivid();
      when(adapter.readIndivid(individ.id())).thenReturn(individ);

      var response = given().get(individPath(individ.id()))
            .then().statusCode(200).extract().as(Individ.class);

      assertEquals(individ.id(), response.getId());
      assertEquals(individ.fysiskPerson().pnr(), response.getFysiskPerson().getPnr());
      assertEquals(individ.fysiskPerson().fornamn(), response.getFysiskPerson().getFornamn());
      var tjanst = (InkomstAvTjanst) response.getFysiskPerson().getInkomster().getFirst();
      var tjanstSource = (se.fk.rimfrost.adapter.informationsregistrering.model.InkomstAvTjanst) individ
            .fysiskPerson().inkomster().getFirst();
      assertEquals(tjanstSource.id(), tjanst.getId());
      assertEquals(tjanstSource.version(), tjanst.getVersion());
      assertEquals(tjanstSource.periodiseringar().getFirst().id(), tjanst.getPeriodiseringar().getFirst().getId());
   }

   @Test
   void should_return_inkomst_typ_as_discriminator_value_on_get() throws Exception
   {
      var individ = createIndivid();
      when(adapter.readIndivid(individ.id())).thenReturn(individ);

      given().get(individPath(individ.id()))
            .then().statusCode(200)
            .body("fysiskPerson.inkomster.typ", contains("TJANST", "KAPITAL", "NARINGSVERKSAMHET"))
            .body(not(containsString("InkomstAv")));
   }

   @ParameterizedTest(name = "{0} gives {1}")
   @CsvSource(
   {
         "NOT_FOUND, 404", "BAD_REQUEST, 400", "SERVICE_UNAVAILABLE, 503", "UNEXPECTED_ERROR, 500"
   })
   void should_map_informationsregistrering_error_to_status(ErrorType errorType, int status) throws Exception
   {
      when(adapter.readIndivid(any())).thenThrow(new InformationsregistreringException(errorType, "fel"));

      given().get(individPath(UUID.randomUUID())).then().statusCode(status);
   }

   @Test
   void should_pass_on_inkomst_av_tjanst_on_post() throws Exception
   {
      var individId = UUID.randomUUID();
      var request = createPostInkomstRequestTjanst();
      var created = createInkomstAvTjanst();
      when(adapter.createInkomst(eq(individId), any(), any())).thenReturn(created);

      var response = authorized(request).post(inkomstPath(individId))
            .then().statusCode(201).extract().as(Inkomst.class);

      var inkomst = ArgumentCaptor.forClass(NyInkomst.class);
      verify(adapter).createInkomst(eq(individId), inkomst.capture(), any());
      var sent = assertInstanceOf(NyInkomstAvTjanst.class, inkomst.getValue());
      assertEquals(request.getInkomst().getBelopp(), sent.belopp());
      assertEquals(request.getInkomst().getDatum(), sent.datum());
      assertEquals(request.getInkomst().getFrom(), sent.from());
      assertEquals(request.getInkomst().getTom(), sent.tom());
      assertEquals(request.getInkomst().getBeskrivning(), sent.beskrivning());

      assertEquals(Inkomst.TypEnum.TJANST, response.getTyp());
      assertEquals(created.id(), response.getId());
      assertEquals(created.version(), response.getVersion());
   }

   @Test
   void should_pass_on_inkomst_av_kapital_on_post() throws Exception
   {
      var individId = UUID.randomUUID();
      when(adapter.createInkomst(eq(individId), any(), any())).thenReturn(createInkomstAvKapital());

      var response = authorized(createPostInkomstRequestKapital()).post(inkomstPath(individId))
            .then().statusCode(201).extract().as(Inkomst.class);

      var inkomst = ArgumentCaptor.forClass(NyInkomst.class);
      verify(adapter).createInkomst(eq(individId), inkomst.capture(), any());
      assertInstanceOf(NyInkomstAvKapital.class, inkomst.getValue());
      assertNull(inkomst.getValue().tom());
      assertEquals(Inkomst.TypEnum.KAPITAL, response.getTyp());
   }

   @Test
   void should_build_informationsutbyteshandelse_from_request_identity_and_config() throws Exception
   {
      var individId = UUID.randomUUID();
      var request = createPostInkomstRequestKapital();
      when(adapter.createInkomst(eq(individId), any(), any())).thenReturn(createInkomstAvKapital());

      authorized(request).post(inkomstPath(individId)).then().statusCode(201);

      var handelse = ArgumentCaptor.forClass(Informationsutbyteshandelse.class);
      verify(adapter).createInkomst(eq(individId), any(), handelse.capture());
      var sent = handelse.getValue();
      var fromRequest = request.getInformationsutbyteshandelse();
      assertEquals(fromRequest.getUppgiftslamnandeTypId(), sent.uppgiftslamnandeTypId());
      assertEquals(fromRequest.getKanaltypId(), sent.kanaltypId());
      assertEquals(fromRequest.getOrsak(), sent.orsak());
      assertEquals(HANDLAGGARE_ID, sent.mottagare());
      assertEquals(HANDELSESTATUS, sent.handelsestatus());
      assertNotNull(sent.id());
      assertNotNull(sent.externreferensId());
      assertNotNull(sent.handelsedatum());
   }

   @Test
   void should_give_each_informationsutbyteshandelse_new_id_and_externreferens() throws Exception
   {
      var individId = UUID.randomUUID();
      when(adapter.createInkomst(eq(individId), any(), any())).thenReturn(createInkomstAvKapital());

      authorized(createPostInkomstRequestKapital()).post(inkomstPath(individId)).then().statusCode(201);
      authorized(createPostInkomstRequestKapital()).post(inkomstPath(individId)).then().statusCode(201);

      var handelse = ArgumentCaptor.forClass(Informationsutbyteshandelse.class);
      verify(adapter, times(2)).createInkomst(eq(individId), any(), handelse.capture());
      var first = handelse.getAllValues().get(0);
      var second = handelse.getAllValues().get(1);
      assertNotEquals(first.id(), second.id());
      assertNotEquals(first.externreferensId(), second.externreferensId());
   }

   @Test
   void should_pass_on_only_sent_fields_on_patch_inkomst() throws Exception
   {
      var individId = UUID.randomUUID();
      var inkomstId = UUID.randomUUID();
      var patch = createInkomstPatch();
      patch.setBelopp(40000.0);
      var updated = createInkomstAvTjanst();
      when(adapter.updateInkomst(eq(individId), eq(inkomstId), any(), any())).thenReturn(updated);

      var response = authorized(createPatchInkomstRequest(patch)).patch(inkomstPath(individId, inkomstId))
            .then().statusCode(200).extract().as(Inkomst.class);

      var sent = ArgumentCaptor.forClass(InkomstPatch.class);
      verify(adapter).updateInkomst(eq(individId), eq(inkomstId), sent.capture(), any());
      assertEquals(40000.0, sent.getValue().belopp());
      assertNull(sent.getValue().datum());
      assertNull(sent.getValue().from());
      assertNull(sent.getValue().tom());
      assertNull(sent.getValue().beskrivning());
      assertEquals(updated.id(), response.getId());
   }

   @Test
   void should_pass_on_periodisering_on_post() throws Exception
   {
      var individId = UUID.randomUUID();
      var inkomstId = UUID.randomUUID();
      var request = createPostPeriodiseringRequest();
      var created = createPeriodisering();
      when(adapter.createPeriodisering(eq(individId), eq(inkomstId), any(), any())).thenReturn(created);

      var response = authorized(request).post(periodiseringPath(individId, inkomstId))
            .then().statusCode(201).extract().as(Periodisering.class);

      var sent = ArgumentCaptor.forClass(NyPeriodisering.class);
      verify(adapter).createPeriodisering(eq(individId), eq(inkomstId), sent.capture(), any());
      assertEquals(request.getPeriodisering().getFrom(), sent.getValue().from());
      assertEquals(request.getPeriodisering().getTom(), sent.getValue().tom());
      assertEquals(request.getPeriodisering().getSummaForPeriod(), sent.getValue().summaForPeriod());
      assertEquals(created.id(), response.getId());
      assertEquals(created.summaForPeriod(), response.getSummaForPeriod());
   }

   @Test
   void should_pass_on_only_sent_fields_on_patch_periodisering() throws Exception
   {
      var individId = UUID.randomUUID();
      var inkomstId = UUID.randomUUID();
      var periodiseringId = UUID.randomUUID();
      var patch = createPeriodiseringPatch();
      patch.setSummaForPeriod(123.0);
      var updated = createPeriodisering();
      when(adapter.updatePeriodisering(eq(individId), eq(inkomstId), eq(periodiseringId), any(), any()))
            .thenReturn(updated);

      var response = authorized(createPatchPeriodiseringRequest(patch))
            .patch(periodiseringPath(individId, inkomstId, periodiseringId))
            .then().statusCode(200).extract().as(Periodisering.class);

      var sent = ArgumentCaptor.forClass(PeriodiseringPatch.class);
      verify(adapter).updatePeriodisering(eq(individId), eq(inkomstId), eq(periodiseringId), sent.capture(), any());
      assertEquals(123.0, sent.getValue().summaForPeriod());
      assertNull(sent.getValue().from());
      assertNull(sent.getValue().tom());
      assertEquals(updated.id(), response.getId());
   }
}
