package se.fk.github.rimfrost.informationsutbyte.presentation;

import java.util.UUID;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.ValidationException;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import se.fk.github.rimfrost.informationsutbyte.logic.service.IndividService;
import se.fk.github.rimfrost.informationsutbyte.presentation.util.PresentationMapper;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.IndividControllerApi;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Idtyp;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Individ;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.PutIndividRequest;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.SokIndividResponse;

@ApplicationScoped
@Path("")
public class IndividController implements IndividControllerApi
{
   @Inject
   IndividService individService;

   @Inject
   PresentationMapper mapper;

   @Override
   @POST
   @Path("/individ/sok")
   @Consumes(
   {
         "application/json"
   })
   @Produces(
   {
         "application/json"
   })
   public SokIndividResponse searchIndivid(@Valid @NotNull Idtyp idtyp)
   {
      var response = individService.searchIndivid(mapper.toIndividSokRequest(idtyp));
      return mapper.toSokIndividResponse(response);
   }

   @Override
   @GET
   @Path("/individ/{id}")
   @Produces(
   {
         "application/json"
   })
   public Individ getIndivid(UUID id)
   {
      var response = individService.getIndivid(mapper.toIndividGetRequest(id));
      return mapper.toIndivid(response.individ());
   }

   @Override
   @PUT
   @Path("/individ/{id}")
   @Consumes(
   {
         "application/json"
   })
   @Produces(
   {
         "application/json"
   })
   public Individ putIndivid(UUID id, @Valid @NotNull PutIndividRequest putIndividRequest)
   {
      if (!id.equals(putIndividRequest.getIndivid().getId()))
      {
         throw new ValidationException("id in path does not match individ id in request body");
      }

      var response = individService.putIndivid(mapper.toIndividPutRequest(putIndividRequest));
      return mapper.toIndivid(response.individ());
   }
}
