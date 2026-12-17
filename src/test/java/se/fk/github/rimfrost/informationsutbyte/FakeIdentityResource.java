package se.fk.github.rimfrost.informationsutbyte;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Map;

/**
 * Stands in for the identity service in tests; the identity rest client points at the application's own port.
 * <p>
 * The token {@code Bearer <typId>:<varde>} resolves to that identity, {@link #UNAVAILABLE_TOKEN} answers 503 and
 * anything else answers 401.
 */
@Path("/identity")
public class FakeIdentityResource
{
   public static final String UNAVAILABLE_TOKEN = "Bearer identity-unavailable";

   private static final String BEARER_PREFIX = "Bearer ";

   @GET
   @Produces(MediaType.APPLICATION_JSON)
   public Response getIdentity(@HeaderParam(HttpHeaders.AUTHORIZATION) String authorization)
   {
      if (UNAVAILABLE_TOKEN.equals(authorization))
      {
         return Response.status(Response.Status.SERVICE_UNAVAILABLE).build();
      }
      if (authorization == null || !authorization.startsWith(BEARER_PREFIX))
      {
         return Response.status(Response.Status.UNAUTHORIZED).build();
      }
      var token = authorization.substring(BEARER_PREFIX.length());
      var separator = token.indexOf(':');
      if (separator <= 0 || separator == token.length() - 1)
      {
         return Response.status(Response.Status.UNAUTHORIZED).build();
      }
      return Response.ok(Map.of("identity",
            Map.of("typId", token.substring(0, separator), "varde", token.substring(separator + 1)))).build();
   }
}
