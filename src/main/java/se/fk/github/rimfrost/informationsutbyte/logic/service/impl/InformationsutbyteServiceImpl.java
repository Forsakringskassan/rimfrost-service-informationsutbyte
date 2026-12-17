package se.fk.github.rimfrost.informationsutbyte.logic.service.impl;

import java.time.OffsetDateTime;
import java.util.UUID;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.HandelseUnderlag;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.IndividDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.InkomstDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.InkomstPatchDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.NyInkomstDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.NyPeriodiseringDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.PeriodiseringDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.PeriodiseringPatchDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.exception.InformationsregistreringFailedException;
import se.fk.github.rimfrost.informationsutbyte.logic.service.InformationsutbyteService;
import se.fk.github.rimfrost.informationsutbyte.logic.util.LogicMapper;
import se.fk.rimfrost.adapter.informationsregistrering.adapter.InformationsregistreringAdapter;
import se.fk.rimfrost.adapter.informationsregistrering.exception.InformationsregistreringException;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableInformationsutbyteshandelse;
import se.fk.rimfrost.adapter.informationsregistrering.model.Informationsutbyteshandelse;

@ApplicationScoped
public class InformationsutbyteServiceImpl implements InformationsutbyteService
{
   @Inject
   InformationsregistreringAdapter adapter;

   @Inject
   LogicMapper mapper;

   /** The händelsestatus every händelse registered by this service gets. */
   @ConfigProperty(name = "informationsutbyte.handelsestatus")
   UUID handelsestatus;

   @Override
   public IndividDTO getIndivid(UUID individId)
   {
      return mapper.toIndividDTO(call(() -> adapter.readIndivid(individId)));
   }

   @Override
   public InkomstDTO postInkomst(UUID individId, NyInkomstDTO inkomst, HandelseUnderlag handelse)
   {
      return mapper.toInkomstDTO(
            call(() -> adapter.createInkomst(individId, mapper.toNyInkomst(inkomst), toHandelse(handelse))));
   }

   @Override
   public InkomstDTO patchInkomst(UUID individId, UUID inkomstId, InkomstPatchDTO patch, HandelseUnderlag handelse)
   {
      return mapper.toInkomstDTO(call(() -> adapter.updateInkomst(individId, inkomstId, mapper.toInkomstPatch(patch),
            toHandelse(handelse))));
   }

   @Override
   public PeriodiseringDTO postPeriodisering(UUID individId, UUID inkomstId, NyPeriodiseringDTO periodisering,
         HandelseUnderlag handelse)
   {
      return mapper.toPeriodiseringDTO(call(() -> adapter.createPeriodisering(individId, inkomstId,
            mapper.toNyPeriodisering(periodisering), toHandelse(handelse))));
   }

   @Override
   public PeriodiseringDTO patchPeriodisering(UUID individId, UUID inkomstId, UUID periodiseringId,
         PeriodiseringPatchDTO patch, HandelseUnderlag handelse)
   {
      return mapper.toPeriodiseringDTO(call(() -> adapter.updatePeriodisering(individId, inkomstId, periodiseringId,
            mapper.toPeriodiseringPatch(patch), toHandelse(handelse))));
   }

   private Informationsutbyteshandelse toHandelse(HandelseUnderlag handelse)
   {
      return ImmutableInformationsutbyteshandelse.builder()
            .id(UUID.randomUUID())
            .handelsedatum(OffsetDateTime.now())
            .handelsestatus(handelsestatus)
            .mottagare(handelse.mottagare())
            .externreferensId(UUID.randomUUID())
            .uppgiftslamnandeTypId(handelse.uppgiftslamnandeTypId())
            .kanaltypId(handelse.kanaltypId())
            .orsak(handelse.orsak())
            .build();
   }

   private static <T> T call(AdapterCall<T> adapterCall)
   {
      try
      {
         return adapterCall.call();
      }
      catch (InformationsregistreringException e)
      {
         throw new InformationsregistreringFailedException(toErrorType(e.getErrorType()), e);
      }
   }

   private static InformationsregistreringFailedException.ErrorType toErrorType(
         InformationsregistreringException.ErrorType errorType)
   {
      // @formatter:off
      return switch (errorType)
      {
         case NOT_FOUND -> InformationsregistreringFailedException.ErrorType.NOT_FOUND;
         case BAD_REQUEST -> InformationsregistreringFailedException.ErrorType.BAD_REQUEST;
         case SERVICE_UNAVAILABLE -> InformationsregistreringFailedException.ErrorType.SERVICE_UNAVAILABLE;
         case UNEXPECTED_ERROR -> InformationsregistreringFailedException.ErrorType.UNEXPECTED_ERROR;
      };
      // @formatter:on
   }

   @FunctionalInterface
   private interface AdapterCall<T>
   {
      T call() throws InformationsregistreringException;
   }
}
