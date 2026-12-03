package se.fk.github.rimfrost.informationsutbyte;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.FysiskPerson;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Idtyp;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Individ;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Informationsutbyteshandelse;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Inkomst;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.InkomstAvKapital;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.InkomstAvNaringsverksamhet;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.InkomstAvTjanst;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Periodisering;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.PutIndividRequest;

public class IndividTestData
{
   public static final UUID PERSONNUMMER_TYP_ID = UUID.fromString("4c34906c-03d9-425f-9a1a-062ef6eb88c7");

   public static PutIndividRequest createPutIndividRequest()
   {
      var request = new PutIndividRequest();
      request.setIndivid(createIndivid());
      request.setInformationsutbyteshandelse(createInformationsutbyteshandelse());
      return request;
   }

   public static Idtyp createPersonnummer(String pnr)
   {
      var idtyp = new Idtyp();
      idtyp.setTypId(PERSONNUMMER_TYP_ID);
      idtyp.setVarde(pnr);
      return idtyp;
   }

   private static Individ createIndivid()
   {
      var fysiskPerson = new FysiskPerson();
      fysiskPerson.setPnr(randomPnr());
      fysiskPerson.setFornamn("Anna");
      fysiskPerson.setEfternamn("Andersson");
      fysiskPerson.setKon("K");
      fysiskPerson.setInkomster(List.of(createInkomstAvTjanst(), createInkomstAvKapital(),
            createInkomstAvNaringsverksamhet()));

      var individ = new Individ();
      individ.setId(UUID.randomUUID());
      individ.setFysiskPerson(fysiskPerson);
      return individ;
   }

   private static InkomstAvTjanst createInkomstAvTjanst()
   {
      var periodisering = new Periodisering();
      periodisering.setId(UUID.randomUUID());
      periodisering.setVersion(1);
      periodisering.setFrom(LocalDate.of(2026, 1, 1));
      periodisering.setTom(LocalDate.of(2026, 1, 31));
      periodisering.setSummaForPeriod(35000.0);

      var inkomst = new InkomstAvTjanst();
      setInkomst(inkomst, Inkomst.TypEnum.TJANST, 35000.0);
      inkomst.setTom(LocalDate.of(2026, 12, 31));
      inkomst.setBeskrivning("Lön");
      inkomst.setPeriodiseringar(List.of(periodisering));
      return inkomst;
   }

   private static InkomstAvKapital createInkomstAvKapital()
   {
      var inkomst = new InkomstAvKapital();
      setInkomst(inkomst, Inkomst.TypEnum.KAPITAL, 1200.5);
      return inkomst;
   }

   private static InkomstAvNaringsverksamhet createInkomstAvNaringsverksamhet()
   {
      var inkomst = new InkomstAvNaringsverksamhet();
      setInkomst(inkomst, Inkomst.TypEnum.NARINGSVERKSAMHET, 80000.0);
      inkomst.setBeskrivning("Enskild firma");
      return inkomst;
   }

   private static void setInkomst(Inkomst inkomst, Inkomst.TypEnum typ, double belopp)
   {
      inkomst.setTyp(typ);
      inkomst.setId(UUID.randomUUID());
      inkomst.setVersion(1);
      inkomst.setBelopp(belopp);
      inkomst.setDatum(LocalDate.of(2026, 2, 1));
      inkomst.setFrom(LocalDate.of(2026, 1, 1));
   }

   private static Informationsutbyteshandelse createInformationsutbyteshandelse()
   {
      var mottagare = new Idtyp();
      mottagare.setTypId(UUID.randomUUID());
      mottagare.setVarde("mottagare");

      var handelse = new Informationsutbyteshandelse();
      handelse.setUppgiftslamnandeTypId(UUID.randomUUID());
      handelse.setMottagare(mottagare);
      handelse.setKanaltypId(UUID.randomUUID());
      handelse.setOrsak("Ny inkomstuppgift");
      handelse.setHandelsedatum(OffsetDateTime.now());
      return handelse;
   }

   private static String randomPnr()
   {
      return String.format("19%06d-%04d", ThreadLocalRandom.current().nextInt(1_000_000),
            ThreadLocalRandom.current().nextInt(10_000));
   }
}
