package se.fk.github.rimfrost.informationsutbyte.logic.entity;

import java.time.OffsetDateTime;
import java.util.UUID;
import org.immutables.value.Value;

@Value.Immutable
public interface InformationsutbyteshandelseEntity
{
   UUID individId();

   UUID uppgiftslamnandeTypId();

   IdtypEntity mottagare();

   UUID kanaltypId();

   String orsak();

   OffsetDateTime handelsedatum();
}
