package se.fk.github.rimfrost.informationsutbyte.presentation.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import se.fk.github.rimfrost.informationsutbyte.logic.exception.IndividNotFoundException;

@Provider
public class IndividNotFoundExceptionMapper implements ExceptionMapper<IndividNotFoundException>
{
   @Override
   public Response toResponse(IndividNotFoundException exception)
   {
      return Response.status(Response.Status.NOT_FOUND).build();
   }
}
