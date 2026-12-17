package se.fk.github.rimfrost.informationsutbyte.logic.exception;

/** A call to informationsregistrering failed. Unchecked, so it can pass through the generated API interfaces. */
public class InformationsregistreringFailedException extends RuntimeException
{
   public enum ErrorType
   {
      NOT_FOUND, BAD_REQUEST, SERVICE_UNAVAILABLE, UNEXPECTED_ERROR
   }

   private final ErrorType errorType;

   public InformationsregistreringFailedException(ErrorType errorType, Throwable cause)
   {
      super(cause.getMessage(), cause);
      this.errorType = errorType;
   }

   public ErrorType getErrorType()
   {
      return errorType;
   }
}
