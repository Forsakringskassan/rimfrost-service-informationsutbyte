package se.fk.github.rimfrost.informationsutbyte.logic.dto;

import java.util.List;
import org.immutables.value.Value;

@Value.Immutable
public interface FysiskPersonDTO
{
   String pnr();

   String fornamn();

   String efternamn();

   String kon();

   List<InkomstDTO> inkomster();
}
