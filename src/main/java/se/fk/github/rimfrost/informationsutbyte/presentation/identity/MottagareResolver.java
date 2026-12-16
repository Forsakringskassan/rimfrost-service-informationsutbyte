package se.fk.github.rimfrost.informationsutbyte.presentation.identity;

import java.util.UUID;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.ServiceUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import se.fk.rimfrost.adapter.identity.adapter.IdentityAdapter;
import se.fk.rimfrost.adapter.identity.exception.IdentityException;

/**
 * Resolves the handläggare (mottagare) behind a request by passing its Authorization header to the identity service.
 * The mottagare is the identity's varde, which must be a UUID.
 */
@ApplicationScoped
public class MottagareResolver
{
   private static final Logger LOGGER = LoggerFactory.getLogger(MottagareResolver.class);

   private static final String CHALLENGE = "Bearer";

   @Inject
   IdentityAdapter identityAdapter;

   /**
    * @throws NotAuthorizedException if the header is missing or the identity service rejects it (401)
    * @throws ServiceUnavailableException if the identity service is unavailable (503)
    * @throws InternalServerErrorException on any other identity service error, or if its varde is not a UUID (500)
    */
   public UUID resolve(String authorization)
   {
      if (authorization == null || authorization.isBlank())
      {
         throw new NotAuthorizedException(CHALLENGE);
      }

      se.fk.rimfrost.adapter.identity.model.Idtyp identity;
      try
      {
         identity = identityAdapter.getIdentity(authorization);
      }
      catch (IdentityException e)
      {
         if (e.getErrorType() == IdentityException.ErrorType.UNAUTHORIZED)
         {
            LOGGER.info("Could not resolve mottagare from request: {}", e.getMessage());
            throw new NotAuthorizedException(CHALLENGE);
         }
         LOGGER.error("Error fetching mottagare from identity service", e);
         if (e.getErrorType() == IdentityException.ErrorType.SERVICE_UNAVAILABLE)
         {
            throw new ServiceUnavailableException();
         }
         throw new InternalServerErrorException();
      }

      try
      {
         return UUID.fromString(identity.varde());
      }
      catch (IllegalArgumentException e)
      {
         // The varde itself is not logged: it can be a personnummer.
         LOGGER.error("Identity service returned a varde that is not a UUID, typId: {}", identity.typId());
         throw new InternalServerErrorException();
      }
   }
}
