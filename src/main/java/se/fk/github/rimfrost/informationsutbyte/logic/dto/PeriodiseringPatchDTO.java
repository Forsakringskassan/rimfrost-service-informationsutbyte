package se.fk.github.rimfrost.informationsutbyte.logic.dto;

import java.time.LocalDate;
import jakarta.annotation.Nullable;
import org.immutables.value.Value;

/** Fields to update on a periodisering. Null fields are left unchanged. */
@Value.Immutable
public interface PeriodiseringPatchDTO
{
   @Nullable
   LocalDate from();

   @Nullable
   LocalDate tom();

   @Nullable
   Double summaForPeriod();
}
