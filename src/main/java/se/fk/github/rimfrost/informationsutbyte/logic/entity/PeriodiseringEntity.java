package se.fk.github.rimfrost.informationsutbyte.logic.entity;

import java.time.LocalDate;
import java.util.UUID;
import org.immutables.value.Value;

@Value.Immutable
public interface PeriodiseringEntity
{
   UUID id();

   int version();

   LocalDate from();

   LocalDate tom();

   double summaForPeriod();
}
