package se.fk.github.rimfrost.informationsutbyte.presentation.exception;

import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import se.fk.github.rimfrost.informationsutbyte.logic.exception.MottagareFailedException;

/** Answers 401 or 403 when the caller is the cause, 503 or 500 when the identity or individ service is. */
@Provider
public class MottagareFailedExceptionMapper implements ExceptionMapper<MottagareFailedException>
{
   private static final Logger LOGGER = LoggerFactory.getLogger(MottagareFailedExceptionMapper.class);

   @Override
   public Response toResponse(MottagareFailedException exception)
   {
      // @formatter:off
      var status = switch (exception.getErrorType())
      {
         case UNAUTHORIZED -> Response.Status.UNAUTHORIZED;
         case UNKNOWN_IDENTITY -> Response.Status.FORBIDDEN;
         case SERVICE_UNAVAILABLE -> Response.Status.SERVICE_UNAVAILABLE;
         case UNEXPECTED_ERROR -> Response.Status.INTERNAL_SERVER_ERROR;
      };
      // @formatter:on
      if (status.getFamily() == Response.Status.Family.SERVER_ERROR)
      {
         LOGGER.error("Could not determine mottagare", exception);
      }
      else
      {
         LOGGER.info("Could not determine mottagare: {}", exception.getMessage());
      }

      var response = Response.status(status);
      if (status == Response.Status.UNAUTHORIZED)
      {
         response.header(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
      }
      return response.build();
   }
}
