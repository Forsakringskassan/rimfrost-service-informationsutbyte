package se.fk.github.rimfrost.informationsutbyte.logic.dto;

import java.util.UUID;
import org.immutables.value.Value;

@Value.Immutable
public interface IndividSokResponse
{
   UUID id();

   String fornamn();

   String efternamn();
}
