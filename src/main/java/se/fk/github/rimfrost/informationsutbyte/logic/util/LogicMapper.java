package se.fk.github.rimfrost.informationsutbyte.logic.util;

import jakarta.enterprise.context.ApplicationScoped;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.FysiskPersonDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.ImmutableFysiskPersonDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.ImmutableIndividDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.ImmutableInkomstAvKapitalDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.ImmutableInkomstAvNaringsverksamhetDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.ImmutableInkomstAvTjanstDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.ImmutablePeriodiseringDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.IndividDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.InkomstDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.InkomstPatchDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.NyInkomstAvKapitalDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.NyInkomstAvNaringsverksamhetDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.NyInkomstAvTjanstDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.NyInkomstDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.NyPeriodiseringDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.PeriodiseringDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.PeriodiseringPatchDTO;
import se.fk.rimfrost.adapter.informationsregistrering.model.FysiskPerson;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableInkomstPatch;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableNyInkomstAvKapital;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableNyInkomstAvNaringsverksamhet;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableNyInkomstAvTjanst;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableNyPeriodisering;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutablePeriodiseringPatch;
import se.fk.rimfrost.adapter.informationsregistrering.model.Individ;
import se.fk.rimfrost.adapter.informationsregistrering.model.Inkomst;
import se.fk.rimfrost.adapter.informationsregistrering.model.InkomstAvKapital;
import se.fk.rimfrost.adapter.informationsregistrering.model.InkomstAvNaringsverksamhet;
import se.fk.rimfrost.adapter.informationsregistrering.model.InkomstAvTjanst;
import se.fk.rimfrost.adapter.informationsregistrering.model.InkomstPatch;
import se.fk.rimfrost.adapter.informationsregistrering.model.NyInkomst;
import se.fk.rimfrost.adapter.informationsregistrering.model.NyPeriodisering;
import se.fk.rimfrost.adapter.informationsregistrering.model.Periodisering;
import se.fk.rimfrost.adapter.informationsregistrering.model.PeriodiseringPatch;

/** Maps between the logic layer's DTOs and the informationsregistrering adapter models. */
@ApplicationScoped
public class LogicMapper
{
   public NyInkomst toNyInkomst(NyInkomstDTO inkomst)
   {
      // @formatter:off
      return switch (inkomst)
      {
         case NyInkomstAvTjanstDTO tjanst -> ImmutableNyInkomstAvTjanst.builder()
                  .belopp(tjanst.belopp())
                  .datum(tjanst.datum())
                  .from(tjanst.from())
                  .tom(tjanst.tom())
                  .beskrivning(tjanst.beskrivning())
                  .build();
         case NyInkomstAvKapitalDTO kapital -> ImmutableNyInkomstAvKapital.builder()
                  .belopp(kapital.belopp())
                  .datum(kapital.datum())
                  .from(kapital.from())
                  .tom(kapital.tom())
                  .beskrivning(kapital.beskrivning())
                  .build();
         case NyInkomstAvNaringsverksamhetDTO naringsverksamhet -> ImmutableNyInkomstAvNaringsverksamhet.builder()
                  .belopp(naringsverksamhet.belopp())
                  .datum(naringsverksamhet.datum())
                  .from(naringsverksamhet.from())
                  .tom(naringsverksamhet.tom())
                  .beskrivning(naringsverksamhet.beskrivning())
                  .build();
      };
      // @formatter:on
   }

   public InkomstPatch toInkomstPatch(InkomstPatchDTO patch)
   {
      return ImmutableInkomstPatch.builder()
            .belopp(patch.belopp())
            .datum(patch.datum())
            .from(patch.from())
            .tom(patch.tom())
            .beskrivning(patch.beskrivning())
            .build();
   }

   public NyPeriodisering toNyPeriodisering(NyPeriodiseringDTO periodisering)
   {
      return ImmutableNyPeriodisering.builder()
            .from(periodisering.from())
            .tom(periodisering.tom())
            .summaForPeriod(periodisering.summaForPeriod())
            .build();
   }

   public PeriodiseringPatch toPeriodiseringPatch(PeriodiseringPatchDTO patch)
   {
      return ImmutablePeriodiseringPatch.builder()
            .from(patch.from())
            .tom(patch.tom())
            .summaForPeriod(patch.summaForPeriod())
            .build();
   }

   public IndividDTO toIndividDTO(Individ individ)
   {
      return ImmutableIndividDTO.builder()
            .id(individ.id())
            .fysiskPerson(toFysiskPersonDTO(individ.fysiskPerson()))
            .build();
   }

   private FysiskPersonDTO toFysiskPersonDTO(FysiskPerson fysiskPerson)
   {
      return ImmutableFysiskPersonDTO.builder()
            .pnr(fysiskPerson.pnr())
            .fornamn(fysiskPerson.fornamn())
            .efternamn(fysiskPerson.efternamn())
            .kon(fysiskPerson.kon())
            .inkomster(fysiskPerson.inkomster().stream().map(this::toInkomstDTO).toList())
            .build();
   }

   public InkomstDTO toInkomstDTO(Inkomst inkomst)
   {
      // @formatter:off
      return switch (inkomst)
      {
         case InkomstAvTjanst tjanst -> ImmutableInkomstAvTjanstDTO.builder()
                  .id(tjanst.id())
                  .version(tjanst.version())
                  .belopp(tjanst.belopp())
                  .datum(tjanst.datum())
                  .from(tjanst.from())
                  .tom(tjanst.tom())
                  .beskrivning(tjanst.beskrivning())
                  .periodiseringar(tjanst.periodiseringar().stream().map(this::toPeriodiseringDTO).toList())
                  .build();
         case InkomstAvKapital kapital -> ImmutableInkomstAvKapitalDTO.builder()
                  .id(kapital.id())
                  .version(kapital.version())
                  .belopp(kapital.belopp())
                  .datum(kapital.datum())
                  .from(kapital.from())
                  .tom(kapital.tom())
                  .beskrivning(kapital.beskrivning())
                  .build();
         case InkomstAvNaringsverksamhet naringsverksamhet -> ImmutableInkomstAvNaringsverksamhetDTO.builder()
                  .id(naringsverksamhet.id())
                  .version(naringsverksamhet.version())
                  .belopp(naringsverksamhet.belopp())
                  .datum(naringsverksamhet.datum())
                  .from(naringsverksamhet.from())
                  .tom(naringsverksamhet.tom())
                  .beskrivning(naringsverksamhet.beskrivning())
                  .build();
      };
      // @formatter:on
   }

   public PeriodiseringDTO toPeriodiseringDTO(Periodisering periodisering)
   {
      return ImmutablePeriodiseringDTO.builder()
            .id(periodisering.id())
            .version(periodisering.version())
            .from(periodisering.from())
            .tom(periodisering.tom())
            .summaForPeriod(periodisering.summaForPeriod())
            .build();
   }
}
