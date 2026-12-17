package se.fk.github.rimfrost.informationsutbyte;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableFysiskPerson;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableIndivid;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableInkomstAvKapital;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableInkomstAvNaringsverksamhet;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableInkomstAvTjanst;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutablePeriodisering;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Informationsutbyteshandelse;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.InkomstPatch;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.NyInkomst;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.NyInkomstAvKapital;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.NyInkomstAvTjanst;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.NyPeriodisering;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.PatchInkomstRequest;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.PatchPeriodiseringRequest;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.PeriodiseringPatch;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.PostInkomstRequest;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.PostPeriodiseringRequest;

/**
 * Requests are informationsutbyte API models; what the mocked adapter returns are informationsregistrering adapter
 * models.
 */
public class IndividTestData
{
   public static final UUID PNR_TYP_ID = UUID.fromString("4c34906c-03d9-425f-9a1a-062ef6eb88c7");

   public static final String HANDLAGGARE_PNR = "19700101-1234";

   /** The individ id the individ service gives for the handläggare. */
   public static final UUID HANDLAGGARE_ID = UUID.fromString("ed7a3aba-7ba7-4639-b92f-87a8bb26989b");

   public static final String AUTHORIZATION = "Bearer " + PNR_TYP_ID + ":" + HANDLAGGARE_PNR;

   /** Matches %test.informationsutbyte.handelsestatus. */
   public static final UUID HANDELSESTATUS = UUID.fromString("00000000-0000-0000-0000-000000000001");

   /** An individ with one inkomst of each typ, in the order TJANST, KAPITAL, NARINGSVERKSAMHET. */
   public static ImmutableIndivid createIndivid()
   {
      return ImmutableIndivid.builder()
            .id(UUID.randomUUID())
            .fysiskPerson(ImmutableFysiskPerson.builder()
                  .pnr("19900101-1234")
                  .fornamn("Anna")
                  .efternamn("Andersson")
                  .kon("K")
                  .inkomster(List.of(createInkomstAvTjanst(), createInkomstAvKapital(),
                        ImmutableInkomstAvNaringsverksamhet.builder()
                              .id(UUID.randomUUID())
                              .version(1)
                              .belopp(80000.0)
                              .datum(LocalDate.of(2026, 2, 1))
                              .from(LocalDate.of(2026, 1, 1))
                              .beskrivning("Enskild firma")
                              .build()))
                  .build())
            .build();
   }

   public static ImmutableInkomstAvTjanst createInkomstAvTjanst()
   {
      return ImmutableInkomstAvTjanst.builder()
            .id(UUID.randomUUID())
            .version(2)
            .belopp(35000.0)
            .datum(LocalDate.of(2026, 2, 1))
            .from(LocalDate.of(2026, 1, 1))
            .tom(LocalDate.of(2026, 12, 31))
            .beskrivning("Lön")
            .periodiseringar(List.of(createPeriodisering()))
            .build();
   }

   public static ImmutableInkomstAvKapital createInkomstAvKapital()
   {
      return ImmutableInkomstAvKapital.builder()
            .id(UUID.randomUUID())
            .version(1)
            .belopp(1200.5)
            .datum(LocalDate.of(2026, 2, 1))
            .from(LocalDate.of(2026, 1, 1))
            .build();
   }

   public static ImmutablePeriodisering createPeriodisering()
   {
      return ImmutablePeriodisering.builder()
            .id(UUID.randomUUID())
            .version(1)
            .from(LocalDate.of(2026, 1, 1))
            .tom(LocalDate.of(2026, 1, 31))
            .summaForPeriod(35000.0)
            .build();
   }

   public static PostInkomstRequest createPostInkomstRequestTjanst()
   {
      var inkomst = new NyInkomstAvTjanst();
      setNyInkomst(inkomst, NyInkomst.TypEnum.TJANST, 42000.0);
      inkomst.setTom(LocalDate.of(2026, 6, 30));
      inkomst.setBeskrivning("Ny lön");
      return createPostInkomstRequest(inkomst);
   }

   public static PostInkomstRequest createPostInkomstRequestKapital()
   {
      var inkomst = new NyInkomstAvKapital();
      setNyInkomst(inkomst, NyInkomst.TypEnum.KAPITAL, 500.0);
      return createPostInkomstRequest(inkomst);
   }

   /** An informationsutbyte API PeriodiseringPatch (its name clashes with the adapter model in the tests). */
   public static PeriodiseringPatch createPeriodiseringPatch()
   {
      return new PeriodiseringPatch();
   }

   /** An informationsutbyte API InkomstPatch (its name clashes with the adapter model in the tests). */
   public static InkomstPatch createInkomstPatch()
   {
      return new InkomstPatch();
   }

   public static PatchInkomstRequest createPatchInkomstRequest(InkomstPatch patch)
   {
      var request = new PatchInkomstRequest();
      request.setInkomst(patch);
      request.setInformationsutbyteshandelse(createInformationsutbyteshandelse());
      return request;
   }

   public static PostPeriodiseringRequest createPostPeriodiseringRequest()
   {
      var request = new PostPeriodiseringRequest();
      request.setPeriodisering(createNyPeriodisering());
      request.setInformationsutbyteshandelse(createInformationsutbyteshandelse());
      return request;
   }

   public static PatchPeriodiseringRequest createPatchPeriodiseringRequest(PeriodiseringPatch patch)
   {
      var request = new PatchPeriodiseringRequest();
      request.setPeriodisering(patch);
      request.setInformationsutbyteshandelse(createInformationsutbyteshandelse());
      return request;
   }

   public static Informationsutbyteshandelse createInformationsutbyteshandelse()
   {
      var handelse = new Informationsutbyteshandelse();
      handelse.setUppgiftslamnandeTypId(UUID.randomUUID());
      handelse.setKanaltypId(UUID.randomUUID());
      handelse.setOrsak("Ny inkomstuppgift");
      return handelse;
   }

   private static PostInkomstRequest createPostInkomstRequest(NyInkomst inkomst)
   {
      var request = new PostInkomstRequest();
      request.setInkomst(inkomst);
      request.setInformationsutbyteshandelse(createInformationsutbyteshandelse());
      return request;
   }

   private static void setNyInkomst(NyInkomst inkomst, NyInkomst.TypEnum typ, double belopp)
   {
      inkomst.setTyp(typ);
      inkomst.setBelopp(belopp);
      inkomst.setDatum(LocalDate.of(2026, 3, 1));
      inkomst.setFrom(LocalDate.of(2026, 3, 1));
   }

   private static NyPeriodisering createNyPeriodisering()
   {
      var periodisering = new NyPeriodisering();
      periodisering.setFrom(LocalDate.of(2026, 3, 1));
      periodisering.setTom(LocalDate.of(2026, 3, 31));
      periodisering.setSummaForPeriod(14000.0);
      return periodisering;
   }
}
