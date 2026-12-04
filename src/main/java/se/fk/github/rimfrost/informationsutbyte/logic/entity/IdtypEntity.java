package se.fk.github.rimfrost.informationsutbyte.logic.entity;

import java.util.UUID;
import org.immutables.value.Value;

@Value.Immutable
public interface IdtypEntity
{
   UUID typId();

   String varde();
}
