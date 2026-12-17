package se.fk.github.rimfrost.informationsutbyte.logic.dto;

import java.time.LocalDate;
import jakarta.annotation.Nullable;

/** An inkomst to create. The subtype decides its typ; id and version are set by informationsregistrering. */
public sealed

interface NyInkomstDTO
permits NyInkomstAvTjanstDTO, NyInkomstAvKapitalDTO, NyInkomstAvNaringsverksamhetDTO
{

   double belopp();

   LocalDate datum();

   LocalDate from();

   /** Null if the period is open-ended. */
   @Nullable
   LocalDate tom();

   @Nullable
   String beskrivning();
}
