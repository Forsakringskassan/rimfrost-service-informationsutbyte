package se.fk.github.rimfrost.informationsutbyte.presentation;

import java.util.UUID;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.ResponseStatus;
import se.fk.github.rimfrost.informationsutbyte.logic.service.InformationsutbyteService;
import se.fk.github.rimfrost.informationsutbyte.logic.service.MottagareService;
import se.fk.github.rimfrost.informationsutbyte.presentation.util.PresentationMapper;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.InkomstControllerApi;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Inkomst;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.PatchInkomstRequest;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.PostInkomstRequest;

@ApplicationScoped
@Path("")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class InkomstController implements InkomstControllerApi
{
   @Inject
   InformationsutbyteService service;

   @Inject
   PresentationMapper mapper;

   @Inject
   MottagareService mottagareService;

   @Context
   HttpHeaders headers;

   @Override
   @POST
   @Path("/individ/{individId}/inkomst")
   @ResponseStatus(201)
   public Inkomst postInkomst(@PathParam("individId") UUID individId,
         @Valid @NotNull PostInkomstRequest postInkomstRequest)
   {
      var mottagare = mottagareService.getMottagare(headers.getHeaderString(HttpHeaders.AUTHORIZATION));
      var inkomst = service.postInkomst(individId, mapper.toNyInkomstDTO(postInkomstRequest.getInkomst()),
            mapper.toHandelseUnderlag(postInkomstRequest.getInformationsutbyteshandelse(), mottagare));
      return mapper.toInkomst(inkomst);
   }

   @Override
   @PATCH
   @Path("/individ/{individId}/inkomst/{inkomstId}")
   public Inkomst patchInkomst(@PathParam("individId") UUID individId, @PathParam("inkomstId") UUID inkomstId,
         @Valid @NotNull PatchInkomstRequest patchInkomstRequest)
   {
      var mottagare = mottagareService.getMottagare(headers.getHeaderString(HttpHeaders.AUTHORIZATION));
      var inkomst = service.patchInkomst(individId, inkomstId, mapper.toInkomstPatchDTO(patchInkomstRequest.getInkomst()),
            mapper.toHandelseUnderlag(patchInkomstRequest.getInformationsutbyteshandelse(), mottagare));
      return mapper.toInkomst(inkomst);
   }
}
