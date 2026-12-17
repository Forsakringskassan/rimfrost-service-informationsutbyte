package se.fk.github.rimfrost.informationsutbyte.logic.dto;

import java.time.LocalDate;
import jakarta.annotation.Nullable;
import org.immutables.value.Value;

/** Fields to update on an inkomst. Null fields are left unchanged. */
@Value.Immutable
public interface InkomstPatchDTO
{
   @Nullable
   Double belopp();

   @Nullable
   LocalDate datum();

   @Nullable
   LocalDate from();

   @Nullable
   LocalDate tom();

   @Nullable
   String beskrivning();
}
