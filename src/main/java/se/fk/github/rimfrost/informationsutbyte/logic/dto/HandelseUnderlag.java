package se.fk.github.rimfrost.informationsutbyte.logic.dto;

import java.util.UUID;
import org.immutables.value.Value;

/**
 * What the caller tells about the informationsutbyteshändelse. The service adds id, händelsedatum, händelsestatus and
 * externreferens before passing it on to informationsregistrering.
 */
@Value.Immutable
public interface HandelseUnderlag
{
   UUID uppgiftslamnandeTypId();

   /** The handläggare, resolved by the identity service. */
   UUID mottagare();

   UUID kanaltypId();

   String orsak();
}
