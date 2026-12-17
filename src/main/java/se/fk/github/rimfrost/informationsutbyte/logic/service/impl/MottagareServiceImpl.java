package se.fk.github.rimfrost.informationsutbyte.logic.service.impl;

import java.util.UUID;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import se.fk.github.rimfrost.informationsutbyte.logic.exception.MottagareFailedException;
import se.fk.github.rimfrost.informationsutbyte.logic.exception.MottagareFailedException.ErrorType;
import se.fk.github.rimfrost.informationsutbyte.logic.service.MottagareService;
import se.fk.rimfrost.adapter.identity.adapter.IdentityAdapter;
import se.fk.rimfrost.adapter.identity.exception.IdentityException;
import se.fk.rimfrost.adapter.individ.adapter.IndividAdapter;
import se.fk.rimfrost.adapter.individ.model.Idtyp;
import se.fk.rimfrost.adapter.individ.model.ImmutableIdtyp;
import se.fk.rimfrost.adapter.individ.model.Individ;

/**
 * Passes the Authorization header to the identity service and looks up the resulting identity in the individ service.
 * <p>
 * An identity's varde can be a personnummer, so it must not end up in exception messages, which are logged.
 */
@ApplicationScoped
public class MottagareServiceImpl implements MottagareService
{
   private static final int HTTP_SERVICE_UNAVAILABLE = 503;

   @Inject
   IdentityAdapter identityAdapter;

   @Inject
   IndividAdapter individAdapter;

   @Override
   public UUID getMottagare(String authorization)
   {
      if (authorization == null || authorization.isBlank())
      {
         throw new MottagareFailedException(ErrorType.UNAUTHORIZED, "Authorization header missing");
      }

      var identity = getIdentity(authorization);
      var individ = searchIndivid(toIndividIdtyp(identity));
      if (individ == null)
      {
         throw new MottagareFailedException(ErrorType.UNKNOWN_IDENTITY,
               "The individ service does not know the identity, typId: " + identity.typId());
      }
      return individ.id();
   }

   private se.fk.rimfrost.adapter.identity.model.Idtyp getIdentity(String authorization)
   {
      try
      {
         return identityAdapter.getIdentity(authorization);
      }
      catch (IdentityException e)
      {
         // @formatter:off
         var errorType = switch (e.getErrorType())
         {
            case UNAUTHORIZED -> ErrorType.UNAUTHORIZED;
            case SERVICE_UNAVAILABLE -> ErrorType.SERVICE_UNAVAILABLE;
            case NOT_FOUND, BAD_REQUEST, UNEXPECTED_ERROR -> ErrorType.UNEXPECTED_ERROR;
         };
         // @formatter:on
         throw new MottagareFailedException(errorType, "Identity service: " + e.getMessage(), e);
      }
   }

   /** Returns null if no individ matches. */
   private Individ searchIndivid(Idtyp idtyp)
   {
      try
      {
         return individAdapter.searchIndivid(idtyp);
      }
      catch (ProcessingException e)
      {
         throw new MottagareFailedException(ErrorType.SERVICE_UNAVAILABLE, "Could not reach the individ service", e);
      }
      catch (WebApplicationException e)
      {
         var status = e.getResponse().getStatus();
         throw new MottagareFailedException(
               status == HTTP_SERVICE_UNAVAILABLE ? ErrorType.SERVICE_UNAVAILABLE : ErrorType.UNEXPECTED_ERROR,
               "The individ service answered " + status, e);
      }
   }

   /** Maps the identity adapter's Idtyp to the individ adapter's, whose typId is a UUID. */
   private static Idtyp toIndividIdtyp(se.fk.rimfrost.adapter.identity.model.Idtyp identity)
   {
      try
      {
         return ImmutableIdtyp.builder()
               .typId(UUID.fromString(identity.typId()))
               .varde(identity.varde())
               .build();
      }
      catch (IllegalArgumentException e)
      {
         throw new MottagareFailedException(ErrorType.UNEXPECTED_ERROR,
               "Identity service returned a typId that is not a UUID: " + identity.typId(), e);
      }
   }
}
