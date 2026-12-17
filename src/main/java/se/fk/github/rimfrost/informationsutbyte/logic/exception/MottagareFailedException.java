package se.fk.github.rimfrost.informationsutbyte.logic.exception;

/** The mottagare behind a request could not be determined. */
public class MottagareFailedException extends RuntimeException
{
   public enum ErrorType
   {
      /** Credentials are missing or rejected. */
      UNAUTHORIZED,
      /** The identity is valid, but no individ matches it. */
      UNKNOWN_IDENTITY, SERVICE_UNAVAILABLE, UNEXPECTED_ERROR
   }

   private final ErrorType errorType;

   public MottagareFailedException(ErrorType errorType, String message)
   {
      this(errorType, message, null);
   }

   public MottagareFailedException(ErrorType errorType, String message, Throwable cause)
   {
      super(message, cause);
      this.errorType = errorType;
   }

   public ErrorType getErrorType()
   {
      return errorType;
   }
}
