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
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.PeriodiseringControllerApi;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.PatchPeriodiseringRequest;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.Periodisering;
import se.fk.rimfrost.informationsutbyte.jaxrsspec.controllers.generatedsource.model.PostPeriodiseringRequest;

@ApplicationScoped
@Path("")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class PeriodiseringController implements PeriodiseringControllerApi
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
   @Path("/individ/{individId}/inkomst/{inkomstId}/periodisering")
   @ResponseStatus(201)
   public Periodisering postPeriodisering(@PathParam("individId") UUID individId,
         @PathParam("inkomstId") UUID inkomstId, @Valid @NotNull PostPeriodiseringRequest postPeriodiseringRequest)
   {
      var mottagare = mottagareService.getMottagare(headers.getHeaderString(HttpHeaders.AUTHORIZATION));
      var periodisering = service.postPeriodisering(individId, inkomstId,
            mapper.toNyPeriodiseringDTO(postPeriodiseringRequest.getPeriodisering()),
            mapper.toHandelseUnderlag(postPeriodiseringRequest.getInformationsutbyteshandelse(), mottagare));
      return mapper.toPeriodisering(periodisering);
   }

   @Override
   @PATCH
   @Path("/individ/{individId}/inkomst/{inkomstId}/periodisering/{periodiseringId}")
   public Periodisering patchPeriodisering(@PathParam("individId") UUID individId,
         @PathParam("inkomstId") UUID inkomstId, @PathParam("periodiseringId") UUID periodiseringId,
         @Valid @NotNull PatchPeriodiseringRequest patchPeriodiseringRequest)
   {
      var mottagare = mottagareService.getMottagare(headers.getHeaderString(HttpHeaders.AUTHORIZATION));
      var periodisering = service.patchPeriodisering(individId, inkomstId, periodiseringId,
            mapper.toPeriodiseringPatchDTO(patchPeriodiseringRequest.getPeriodisering()),
            mapper.toHandelseUnderlag(patchPeriodiseringRequest.getInformationsutbyteshandelse(), mottagare));
      return mapper.toPeriodisering(periodisering);
   }
}
