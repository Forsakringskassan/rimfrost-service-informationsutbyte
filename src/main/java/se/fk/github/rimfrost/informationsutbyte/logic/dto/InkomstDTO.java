package se.fk.github.rimfrost.informationsutbyte.logic.dto;

import java.time.LocalDate;
import java.util.UUID;
import jakarta.annotation.Nullable;

public sealed

interface InkomstDTO
permits InkomstAvTjanstDTO, InkomstAvKapitalDTO, InkomstAvNaringsverksamhetDTO
{

   UUID id();

   int version();

   double belopp();

   LocalDate datum();

   LocalDate from();

   @Nullable
   LocalDate tom();

   @Nullable
   String beskrivning();
}
