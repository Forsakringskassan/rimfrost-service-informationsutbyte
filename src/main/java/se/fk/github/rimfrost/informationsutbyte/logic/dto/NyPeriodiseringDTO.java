package se.fk.github.rimfrost.informationsutbyte.logic.dto;

import java.time.LocalDate;
import org.immutables.value.Value;

/** A periodisering to create. Id and version are set by informationsregistrering. */
@Value.Immutable
public interface NyPeriodiseringDTO
{
   LocalDate from();

   LocalDate tom();

   double summaForPeriod();
}
