package se.fk.github.rimfrost.informationsutbyte.logic.util;

import java.util.UUID;
import jakarta.enterprise.context.ApplicationScoped;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.*;
import se.fk.github.rimfrost.informationsutbyte.logic.entity.*;

@ApplicationScoped
public class LogicMapper
{
   public IndividDTO toIndividDTO(IndividEntity individ)
   {
      return ImmutableIndividDTO.builder()
            .id(individ.id())
            .fysiskPerson(toFysiskPersonDTO(individ.fysiskPerson()))
            .build();
   }

   public IndividEntity toIndividEntity(IndividDTO individ)
   {
      return ImmutableIndividEntity.builder()
            .id(individ.id())
            .fysiskPerson(toFysiskPersonEntity(individ.fysiskPerson()))
            .build();
   }

   public InformationsutbyteshandelseEntity toInformationsutbyteshandelseEntity(UUID individId,
         InformationsutbyteshandelseDTO handelse)
   {
      return ImmutableInformationsutbyteshandelseEntity.builder()
            .individId(individId)
            .uppgiftslamnandeTypId(handelse.uppgiftslamnandeTypId())
            .mottagare(toIdtypEntity(handelse.mottagare()))
            .kanaltypId(handelse.kanaltypId())
            .orsak(handelse.orsak())
            .handelsedatum(handelse.handelsedatum())
            .build();
   }

   private FysiskPersonDTO toFysiskPersonDTO(FysiskPersonEntity fysiskPerson)
   {
      return ImmutableFysiskPersonDTO.builder()
            .pnr(fysiskPerson.pnr())
            .fornamn(fysiskPerson.fornamn())
            .efternamn(fysiskPerson.efternamn())
            .kon(fysiskPerson.kon())
            .inkomster(fysiskPerson.inkomster().stream().map(this::toInkomstDTO).toList())
            .build();
   }

   private FysiskPersonEntity toFysiskPersonEntity(FysiskPersonDTO fysiskPerson)
   {
      return ImmutableFysiskPersonEntity.builder()
            .pnr(fysiskPerson.pnr())
            .fornamn(fysiskPerson.fornamn())
            .efternamn(fysiskPerson.efternamn())
            .kon(fysiskPerson.kon())
            .inkomster(fysiskPerson.inkomster().stream().map(this::toInkomstEntity).toList())
            .build();
   }

   private InkomstDTO toInkomstDTO(InkomstEntity inkomst)
   {
      // @formatter:off
      return switch (inkomst)
      {
         case InkomstAvTjanstEntity tjanst -> ImmutableInkomstAvTjanstDTO.builder()
                  .id(tjanst.id())
                  .version(tjanst.version())
                  .belopp(tjanst.belopp())
                  .datum(tjanst.datum())
                  .from(tjanst.from())
                  .tom(tjanst.tom())
                  .beskrivning(tjanst.beskrivning())
                  .periodiseringar(tjanst.periodiseringar().stream().map(this::toPeriodiseringDTO).toList())
                  .build();
         case InkomstAvKapitalEntity kapital -> ImmutableInkomstAvKapitalDTO.builder()
                  .id(kapital.id())
                  .version(kapital.version())
                  .belopp(kapital.belopp())
                  .datum(kapital.datum())
                  .from(kapital.from())
                  .tom(kapital.tom())
                  .beskrivning(kapital.beskrivning())
                  .build();
         case InkomstAvNaringsverksamhetEntity naringsverksamhet -> ImmutableInkomstAvNaringsverksamhetDTO.builder()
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

   private InkomstEntity toInkomstEntity(InkomstDTO inkomst)
   {
      // @formatter:off
      return switch (inkomst)
      {
         case InkomstAvTjanstDTO tjanst -> ImmutableInkomstAvTjanstEntity.builder()
                  .id(tjanst.id())
                  .version(tjanst.version())
                  .belopp(tjanst.belopp())
                  .datum(tjanst.datum())
                  .from(tjanst.from())
                  .tom(tjanst.tom())
                  .beskrivning(tjanst.beskrivning())
                  .periodiseringar(tjanst.periodiseringar().stream().map(this::toPeriodiseringEntity).toList())
                  .build();
         case InkomstAvKapitalDTO kapital -> ImmutableInkomstAvKapitalEntity.builder()
                  .id(kapital.id())
                  .version(kapital.version())
                  .belopp(kapital.belopp())
                  .datum(kapital.datum())
                  .from(kapital.from())
                  .tom(kapital.tom())
                  .beskrivning(kapital.beskrivning())
                  .build();
         case InkomstAvNaringsverksamhetDTO naringsverksamhet -> ImmutableInkomstAvNaringsverksamhetEntity.builder()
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

   private PeriodiseringDTO toPeriodiseringDTO(PeriodiseringEntity periodisering)
   {
      return ImmutablePeriodiseringDTO.builder()
            .id(periodisering.id())
            .version(periodisering.version())
            .from(periodisering.from())
            .tom(periodisering.tom())
            .summaForPeriod(periodisering.summaForPeriod())
            .build();
   }

   private PeriodiseringEntity toPeriodiseringEntity(PeriodiseringDTO periodisering)
   {
      return ImmutablePeriodiseringEntity.builder()
            .id(periodisering.id())
            .version(periodisering.version())
            .from(periodisering.from())
            .tom(periodisering.tom())
            .summaForPeriod(periodisering.summaForPeriod())
            .build();
   }

   private IdtypEntity toIdtypEntity(IdtypDTO idtyp)
   {
      return ImmutableIdtypEntity.builder()
            .typId(idtyp.typId())
            .varde(idtyp.varde())
            .build();
   }
}
