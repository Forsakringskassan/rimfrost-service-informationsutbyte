package se.fk.github.rimfrost.informationsutbyte.logic.exception;

import se.fk.rimfrost.adapter.informationsregistrering.exception.InformationsregistreringException;

/** A call to informationsregistrering failed. Unchecked, so it can pass through the generated API interfaces. */
public class InformationsregistreringFailedException extends RuntimeException
{
   private final InformationsregistreringException.ErrorType errorType;

   public InformationsregistreringFailedException(InformationsregistreringException cause)
   {
      super(cause.getMessage(), cause);
      this.errorType = cause.getErrorType();
   }

   public InformationsregistreringException.ErrorType getErrorType()
   {
      return errorType;
   }
}
