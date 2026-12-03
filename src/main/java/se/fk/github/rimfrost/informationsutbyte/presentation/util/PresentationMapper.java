package se.fk.github.rimfrost.informationsutbyte.presentation.util;

import java.util.UUID;
import jakarta.enterprise.context.ApplicationScoped;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.*;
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
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.SokIndividResponse;

@ApplicationScoped
public class PresentationMapper
{
   public IndividSokRequest toIndividSokRequest(Idtyp idtyp)
   {
      return ImmutableIndividSokRequest.builder()
            .identifierare(toIdtypDTO(idtyp))
            .build();
   }

   public SokIndividResponse toSokIndividResponse(IndividSokResponse response)
   {
      var sokIndividResponse = new SokIndividResponse();
      sokIndividResponse.setId(response.id());
      sokIndividResponse.setFornamn(response.fornamn());
      sokIndividResponse.setEfternamn(response.efternamn());
      return sokIndividResponse;
   }

   public IndividGetRequest toIndividGetRequest(UUID individId)
   {
      return ImmutableIndividGetRequest.builder()
            .individId(individId)
            .build();
   }

   public IndividPutRequest toIndividPutRequest(PutIndividRequest putIndividRequest)
   {
      return ImmutableIndividPutRequest.builder()
            .individ(toIndividDTO(putIndividRequest.getIndivid()))
            .informationsutbyteshandelse(
                  toInformationsutbyteshandelseDTO(putIndividRequest.getInformationsutbyteshandelse()))
            .build();
   }

   public Individ toIndivid(IndividDTO individDTO)
   {
      var individ = new Individ();
      individ.setId(individDTO.id());
      individ.setFysiskPerson(toFysiskPerson(individDTO.fysiskPerson()));
      return individ;
   }

   private IndividDTO toIndividDTO(Individ individ)
   {
      return ImmutableIndividDTO.builder()
            .id(individ.getId())
            .fysiskPerson(toFysiskPersonDTO(individ.getFysiskPerson()))
            .build();
   }

   private FysiskPerson toFysiskPerson(FysiskPersonDTO fysiskPersonDTO)
   {
      var fysiskPerson = new FysiskPerson();
      fysiskPerson.setPnr(fysiskPersonDTO.pnr());
      fysiskPerson.setFornamn(fysiskPersonDTO.fornamn());
      fysiskPerson.setEfternamn(fysiskPersonDTO.efternamn());
      fysiskPerson.setKon(fysiskPersonDTO.kon());
      fysiskPerson.setInkomster(fysiskPersonDTO.inkomster().stream().map(this::toInkomst).toList());
      return fysiskPerson;
   }

   private FysiskPersonDTO toFysiskPersonDTO(FysiskPerson fysiskPerson)
   {
      return ImmutableFysiskPersonDTO.builder()
            .pnr(fysiskPerson.getPnr())
            .fornamn(fysiskPerson.getFornamn())
            .efternamn(fysiskPerson.getEfternamn())
            .kon(fysiskPerson.getKon())
            .inkomster(fysiskPerson.getInkomster().stream().map(this::toInkomstDTO).toList())
            .build();
   }

   private Inkomst toInkomst(InkomstDTO inkomstDTO)
   {
      // @formatter:off
      Inkomst inkomst = switch (inkomstDTO)
      {
         case InkomstAvTjanstDTO tjanstDTO ->
         {
            var tjanst = new InkomstAvTjanst();
            tjanst.setTyp(Inkomst.TypEnum.TJANST);
            tjanst.setPeriodiseringar(tjanstDTO.periodiseringar().stream().map(this::toPeriodisering).toList());
            yield tjanst;
         }
         case InkomstAvKapitalDTO kapitalDTO ->
         {
            var kapital = new InkomstAvKapital();
            kapital.setTyp(Inkomst.TypEnum.KAPITAL);
            yield kapital;
         }
         case InkomstAvNaringsverksamhetDTO naringsverksamhetDTO ->
         {
            var naringsverksamhet = new InkomstAvNaringsverksamhet();
            naringsverksamhet.setTyp(Inkomst.TypEnum.NARINGSVERKSAMHET);
            yield naringsverksamhet;
         }
      };
      inkomst.setId(inkomstDTO.id());
      inkomst.setVersion(inkomstDTO.version());
      inkomst.setBelopp(inkomstDTO.belopp());
      inkomst.setDatum(inkomstDTO.datum());
      inkomst.setFrom(inkomstDTO.from());
      inkomst.setTom(inkomstDTO.tom());
      inkomst.setBeskrivning(inkomstDTO.beskrivning());
      return inkomst;
      // @formatter:on
   }

   private InkomstDTO toInkomstDTO(Inkomst inkomst)
   {
      // The subclass decides the DTO type; typ is the discriminator Jackson already used to pick the subclass.
      // @formatter:off
      return switch (inkomst)
      {
         case InkomstAvTjanst tjanst -> ImmutableInkomstAvTjanstDTO.builder()
                  .id(tjanst.getId())
                  .version(tjanst.getVersion())
                  .belopp(tjanst.getBelopp())
                  .datum(tjanst.getDatum())
                  .from(tjanst.getFrom())
                  .tom(tjanst.getTom())
                  .beskrivning(tjanst.getBeskrivning())
                  .periodiseringar(tjanst.getPeriodiseringar().stream().map(this::toPeriodiseringDTO).toList())
                  .build();
         case InkomstAvKapital kapital -> ImmutableInkomstAvKapitalDTO.builder()
                  .id(kapital.getId())
                  .version(kapital.getVersion())
                  .belopp(kapital.getBelopp())
                  .datum(kapital.getDatum())
                  .from(kapital.getFrom())
                  .tom(kapital.getTom())
                  .beskrivning(kapital.getBeskrivning())
                  .build();
         case InkomstAvNaringsverksamhet naringsverksamhet -> ImmutableInkomstAvNaringsverksamhetDTO.builder()
                  .id(naringsverksamhet.getId())
                  .version(naringsverksamhet.getVersion())
                  .belopp(naringsverksamhet.getBelopp())
                  .datum(naringsverksamhet.getDatum())
                  .from(naringsverksamhet.getFrom())
                  .tom(naringsverksamhet.getTom())
                  .beskrivning(naringsverksamhet.getBeskrivning())
                  .build();
         default -> throw new IllegalArgumentException("Okänd typ av inkomst: " + inkomst.getTyp());
      };
      // @formatter:on
   }

   private Periodisering toPeriodisering(PeriodiseringDTO periodiseringDTO)
   {
      var periodisering = new Periodisering();
      periodisering.setId(periodiseringDTO.id());
      periodisering.setVersion(periodiseringDTO.version());
      periodisering.setFrom(periodiseringDTO.from());
      periodisering.setTom(periodiseringDTO.tom());
      periodisering.setSummaForPeriod(periodiseringDTO.summaForPeriod());
      return periodisering;
   }

   private PeriodiseringDTO toPeriodiseringDTO(Periodisering periodisering)
   {
      return ImmutablePeriodiseringDTO.builder()
            .id(periodisering.getId())
            .version(periodisering.getVersion())
            .from(periodisering.getFrom())
            .tom(periodisering.getTom())
            .summaForPeriod(periodisering.getSummaForPeriod())
            .build();
   }

   private InformationsutbyteshandelseDTO toInformationsutbyteshandelseDTO(Informationsutbyteshandelse handelse)
   {
      return ImmutableInformationsutbyteshandelseDTO.builder()
            .uppgiftslamnandeTypId(handelse.getUppgiftslamnandeTypId())
            .mottagare(toIdtypDTO(handelse.getMottagare()))
            .kanaltypId(handelse.getKanaltypId())
            .orsak(handelse.getOrsak())
            .handelsedatum(handelse.getHandelsedatum())
            .build();
   }

   private IdtypDTO toIdtypDTO(Idtyp idtyp)
   {
      return ImmutableIdtypDTO.builder()
            .typId(idtyp.getTypId())
            .varde(idtyp.getVarde())
            .build();
   }
}
