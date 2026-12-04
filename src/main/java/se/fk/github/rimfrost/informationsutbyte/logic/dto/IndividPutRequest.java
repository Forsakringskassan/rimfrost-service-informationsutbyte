package se.fk.github.rimfrost.informationsutbyte.logic.dto;

import org.immutables.value.Value;

@Value.Immutable
public interface IndividPutRequest
{
   IndividDTO individ();

   InformationsutbyteshandelseDTO informationsutbyteshandelse();
}
