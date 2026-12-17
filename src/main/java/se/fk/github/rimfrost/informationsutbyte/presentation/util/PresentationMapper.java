package se.fk.github.rimfrost.informationsutbyte.presentation.util;

import java.util.UUID;
import jakarta.enterprise.context.ApplicationScoped;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.HandelseUnderlag;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.ImmutableHandelseUnderlag;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.ImmutableInkomstPatchDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.ImmutableNyInkomstAvKapitalDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.ImmutableNyInkomstAvNaringsverksamhetDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.ImmutableNyInkomstAvTjanstDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.ImmutableNyPeriodiseringDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.ImmutablePeriodiseringPatchDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.IndividDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.InkomstAvKapitalDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.InkomstAvNaringsverksamhetDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.InkomstAvTjanstDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.InkomstDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.InkomstPatchDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.NyInkomstDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.NyPeriodiseringDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.PeriodiseringDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.PeriodiseringPatchDTO;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.FysiskPerson;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Individ;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Informationsutbyteshandelse;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Inkomst;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.InkomstAvKapital;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.InkomstAvNaringsverksamhet;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.InkomstAvTjanst;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.InkomstPatch;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.NyInkomst;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.NyInkomstAvKapital;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.NyInkomstAvNaringsverksamhet;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.NyInkomstAvTjanst;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.NyPeriodisering;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Periodisering;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.PeriodiseringPatch;

/** Maps between the informationsutbyte API models and the logic layer's DTOs. */
@ApplicationScoped
public class PresentationMapper
{
   public HandelseUnderlag toHandelseUnderlag(Informationsutbyteshandelse handelse, UUID mottagare)
   {
      return ImmutableHandelseUnderlag.builder()
            .uppgiftslamnandeTypId(handelse.getUppgiftslamnandeTypId())
            .mottagare(mottagare)
            .kanaltypId(handelse.getKanaltypId())
            .orsak(handelse.getOrsak())
            .build();
   }

   public NyInkomstDTO toNyInkomstDTO(NyInkomst inkomst)
   {
      // The subclass decides the typ; typ is the discriminator Jackson already used to pick the subclass.
      // @formatter:off
      return switch (inkomst)
      {
         case NyInkomstAvTjanst tjanst -> ImmutableNyInkomstAvTjanstDTO.builder()
                  .belopp(tjanst.getBelopp())
                  .datum(tjanst.getDatum())
                  .from(tjanst.getFrom())
                  .tom(tjanst.getTom())
                  .beskrivning(tjanst.getBeskrivning())
                  .build();
         case NyInkomstAvKapital kapital -> ImmutableNyInkomstAvKapitalDTO.builder()
                  .belopp(kapital.getBelopp())
                  .datum(kapital.getDatum())
                  .from(kapital.getFrom())
                  .tom(kapital.getTom())
                  .beskrivning(kapital.getBeskrivning())
                  .build();
         case NyInkomstAvNaringsverksamhet naringsverksamhet -> ImmutableNyInkomstAvNaringsverksamhetDTO.builder()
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

   public InkomstPatchDTO toInkomstPatchDTO(InkomstPatch patch)
   {
      return ImmutableInkomstPatchDTO.builder()
            .belopp(patch.getBelopp())
            .datum(patch.getDatum())
            .from(patch.getFrom())
            .tom(patch.getTom())
            .beskrivning(patch.getBeskrivning())
            .build();
   }

   public NyPeriodiseringDTO toNyPeriodiseringDTO(NyPeriodisering periodisering)
   {
      return ImmutableNyPeriodiseringDTO.builder()
            .from(periodisering.getFrom())
            .tom(periodisering.getTom())
            .summaForPeriod(periodisering.getSummaForPeriod())
            .build();
   }

   public PeriodiseringPatchDTO toPeriodiseringPatchDTO(PeriodiseringPatch patch)
   {
      return ImmutablePeriodiseringPatchDTO.builder()
            .from(patch.getFrom())
            .tom(patch.getTom())
            .summaForPeriod(patch.getSummaForPeriod())
            .build();
   }

   public Individ toIndivid(IndividDTO source)
   {
      var fysiskPerson = new FysiskPerson();
      fysiskPerson.setPnr(source.fysiskPerson().pnr());
      fysiskPerson.setFornamn(source.fysiskPerson().fornamn());
      fysiskPerson.setEfternamn(source.fysiskPerson().efternamn());
      fysiskPerson.setKon(source.fysiskPerson().kon());
      fysiskPerson.setInkomster(source.fysiskPerson().inkomster().stream().map(this::toInkomst).toList());

      var individ = new Individ();
      individ.setId(source.id());
      individ.setFysiskPerson(fysiskPerson);
      return individ;
   }

   public Inkomst toInkomst(InkomstDTO source)
   {
      // @formatter:off
      Inkomst inkomst = switch (source)
      {
         case InkomstAvTjanstDTO tjanstSource ->
         {
            var tjanst = new InkomstAvTjanst();
            tjanst.setTyp(Inkomst.TypEnum.TJANST);
            tjanst.setPeriodiseringar(tjanstSource.periodiseringar().stream().map(this::toPeriodisering).toList());
            yield tjanst;
         }
         case InkomstAvKapitalDTO kapitalSource ->
         {
            var kapital = new InkomstAvKapital();
            kapital.setTyp(Inkomst.TypEnum.KAPITAL);
            yield kapital;
         }
         case InkomstAvNaringsverksamhetDTO naringSource ->
         {
            var naringsverksamhet = new InkomstAvNaringsverksamhet();
            naringsverksamhet.setTyp(Inkomst.TypEnum.NARINGSVERKSAMHET);
            yield naringsverksamhet;
         }
      };
      inkomst.setId(source.id());
      inkomst.setVersion(source.version());
      inkomst.setBelopp(source.belopp());
      inkomst.setDatum(source.datum());
      inkomst.setFrom(source.from());
      inkomst.setTom(source.tom());
      inkomst.setBeskrivning(source.beskrivning());
      return inkomst;
      // @formatter:on
   }

   public Periodisering toPeriodisering(PeriodiseringDTO source)
   {
      var periodisering = new Periodisering();
      periodisering.setId(source.id());
      periodisering.setVersion(source.version());
      periodisering.setFrom(source.from());
      periodisering.setTom(source.tom());
      periodisering.setSummaForPeriod(source.summaForPeriod());
      return periodisering;
   }
}
