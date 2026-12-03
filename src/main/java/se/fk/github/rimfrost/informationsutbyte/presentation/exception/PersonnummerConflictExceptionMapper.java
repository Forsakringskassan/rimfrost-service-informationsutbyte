package se.fk.github.rimfrost.informationsutbyte.presentation.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import se.fk.github.rimfrost.informationsutbyte.logic.exception.PersonnummerConflictException;

@Provider
public class PersonnummerConflictExceptionMapper implements ExceptionMapper<PersonnummerConflictException>
{
   @Override
   public Response toResponse(PersonnummerConflictException exception)
   {
      return Response.status(Response.Status.CONFLICT).build();
   }
}
