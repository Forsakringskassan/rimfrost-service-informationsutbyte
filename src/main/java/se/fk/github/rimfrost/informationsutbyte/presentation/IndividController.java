package se.fk.github.rimfrost.informationsutbyte.presentation;

import java.util.UUID;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import se.fk.github.rimfrost.informationsutbyte.logic.service.InformationsutbyteService;
import se.fk.github.rimfrost.informationsutbyte.presentation.util.PresentationMapper;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.IndividControllerApi;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Individ;

@ApplicationScoped
@Path("")
@Produces(MediaType.APPLICATION_JSON)
public class IndividController implements IndividControllerApi
{
   @Inject
   InformationsutbyteService service;

   @Inject
   PresentationMapper mapper;

   @Override
   @GET
   @Path("/individ/{id}")
   public Individ getIndivid(@PathParam("id") UUID id)
   {
      return mapper.toIndivid(service.getIndivid(id));
   }
}
