package se.fk.github.rimfrost.informationsutbyte.presentation.util;

import java.util.UUID;
import jakarta.enterprise.context.ApplicationScoped;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.HandelseUnderlag;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.ImmutableHandelseUnderlag;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableInkomstPatch;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableNyInkomstAvKapital;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableNyInkomstAvNaringsverksamhet;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableNyInkomstAvTjanst;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableNyPeriodisering;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutablePeriodiseringPatch;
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

/**
 * Maps between the informationsutbyte API models (imported) and the informationsregistrering adapter models (written
 * out in full, since the two share class names).
 */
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

   public se.fk.rimfrost.adapter.informationsregistrering.model.NyInkomst toNyInkomst(NyInkomst inkomst)
   {
      // The subclass decides the typ; typ is the discriminator Jackson already used to pick the subclass.
      // @formatter:off
      return switch (inkomst)
      {
         case NyInkomstAvTjanst tjanst -> ImmutableNyInkomstAvTjanst.builder()
                  .belopp(tjanst.getBelopp())
                  .datum(tjanst.getDatum())
                  .from(tjanst.getFrom())
                  .tom(tjanst.getTom())
                  .beskrivning(tjanst.getBeskrivning())
                  .build();
         case NyInkomstAvKapital kapital -> ImmutableNyInkomstAvKapital.builder()
                  .belopp(kapital.getBelopp())
                  .datum(kapital.getDatum())
                  .from(kapital.getFrom())
                  .tom(kapital.getTom())
                  .beskrivning(kapital.getBeskrivning())
                  .build();
         case NyInkomstAvNaringsverksamhet naringsverksamhet -> ImmutableNyInkomstAvNaringsverksamhet.builder()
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

   public se.fk.rimfrost.adapter.informationsregistrering.model.InkomstPatch toInkomstPatch(InkomstPatch patch)
   {
      return ImmutableInkomstPatch.builder()
            .belopp(patch.getBelopp())
            .datum(patch.getDatum())
            .from(patch.getFrom())
            .tom(patch.getTom())
            .beskrivning(patch.getBeskrivning())
            .build();
   }

   public se.fk.rimfrost.adapter.informationsregistrering.model.NyPeriodisering toNyPeriodisering(
         NyPeriodisering periodisering)
   {
      return ImmutableNyPeriodisering.builder()
            .from(periodisering.getFrom())
            .tom(periodisering.getTom())
            .summaForPeriod(periodisering.getSummaForPeriod())
            .build();
   }

   public se.fk.rimfrost.adapter.informationsregistrering.model.PeriodiseringPatch toPeriodiseringPatch(
         PeriodiseringPatch patch)
   {
      return ImmutablePeriodiseringPatch.builder()
            .from(patch.getFrom())
            .tom(patch.getTom())
            .summaForPeriod(patch.getSummaForPeriod())
            .build();
   }

   public Individ toIndivid(se.fk.rimfrost.adapter.informationsregistrering.model.Individ source)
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

   public Inkomst toInkomst(se.fk.rimfrost.adapter.informationsregistrering.model.Inkomst source)
   {
      // @formatter:off
      Inkomst inkomst = switch (source)
      {
         case se.fk.rimfrost.adapter.informationsregistrering.model.InkomstAvTjanst tjanstSource ->
         {
            var tjanst = new InkomstAvTjanst();
            tjanst.setTyp(Inkomst.TypEnum.TJANST);
            tjanst.setPeriodiseringar(tjanstSource.periodiseringar().stream().map(this::toPeriodisering).toList());
            yield tjanst;
         }
         case se.fk.rimfrost.adapter.informationsregistrering.model.InkomstAvKapital kapitalSource ->
         {
            var kapital = new InkomstAvKapital();
            kapital.setTyp(Inkomst.TypEnum.KAPITAL);
            yield kapital;
         }
         case se.fk.rimfrost.adapter.informationsregistrering.model.InkomstAvNaringsverksamhet naringSource ->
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

   public Periodisering toPeriodisering(se.fk.rimfrost.adapter.informationsregistrering.model.Periodisering source)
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
