package se.fk.github.rimfrost.informationsutbyte.logic.entity;

import java.time.LocalDate;
import java.util.UUID;
import jakarta.annotation.Nullable;

public sealed

interface InkomstEntity
permits InkomstAvTjanstEntity, InkomstAvKapitalEntity, InkomstAvNaringsverksamhetEntity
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
