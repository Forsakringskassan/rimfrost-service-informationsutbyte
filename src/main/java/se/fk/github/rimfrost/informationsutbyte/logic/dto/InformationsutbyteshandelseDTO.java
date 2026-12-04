package se.fk.github.rimfrost.informationsutbyte.logic.dto;

import java.time.OffsetDateTime;
import java.util.UUID;
import org.immutables.value.Value;

@Value.Immutable
public interface InformationsutbyteshandelseDTO
{
   UUID uppgiftslamnandeTypId();

   IdtypDTO mottagare();

   UUID kanaltypId();

   String orsak();

   OffsetDateTime handelsedatum();
}
