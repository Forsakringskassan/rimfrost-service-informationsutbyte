package se.fk.github.rimfrost.informationsutbyte.logic.entity;

import java.util.List;
import org.immutables.value.Value;

@Value.Immutable
public interface FysiskPersonEntity
{
   String pnr();

   String fornamn();

   String efternamn();

   String kon();

   List<InkomstEntity> inkomster();
}
