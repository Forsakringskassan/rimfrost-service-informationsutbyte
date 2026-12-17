package se.fk.github.rimfrost.informationsutbyte.presentation.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import se.fk.github.rimfrost.informationsutbyte.logic.exception.InformationsregistreringFailedException;

/** Answers with the status informationsregistrering gave, or 503 or 500 when it could not answer properly. */
@Provider
public class InformationsregistreringFailedExceptionMapper
      implements ExceptionMapper<InformationsregistreringFailedException>
{
   private static final Logger LOGGER = LoggerFactory.getLogger(InformationsregistreringFailedExceptionMapper.class);

   @Override
   public Response toResponse(InformationsregistreringFailedException exception)
   {
      // @formatter:off
      var status = switch (exception.getErrorType())
      {
         case NOT_FOUND -> Response.Status.NOT_FOUND;
         case BAD_REQUEST -> Response.Status.BAD_REQUEST;
         case SERVICE_UNAVAILABLE -> Response.Status.SERVICE_UNAVAILABLE;
         case UNEXPECTED_ERROR -> Response.Status.INTERNAL_SERVER_ERROR;
      };
      if (status.getFamily() == Response.Status.Family.SERVER_ERROR)
      {
         LOGGER.error("Call to informationsregistrering failed", exception);
      }
      else
      {
         LOGGER.info("Informationsregistrering rejected the request: {}", exception.getMessage());
      }
      return Response.status(status).build();
      // @formatter:on
   }
}
