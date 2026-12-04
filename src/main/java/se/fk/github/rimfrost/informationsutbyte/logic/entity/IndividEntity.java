package se.fk.github.rimfrost.informationsutbyte.logic.entity;

import java.util.UUID;
import org.immutables.value.Value;

@Value.Immutable
public interface IndividEntity
{
   UUID id();

   FysiskPersonEntity fysiskPerson();
}
