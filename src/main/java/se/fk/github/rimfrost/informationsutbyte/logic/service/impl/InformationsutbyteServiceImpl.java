package se.fk.github.rimfrost.informationsutbyte.logic.service.impl;

import java.time.OffsetDateTime;
import java.util.UUID;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.HandelseUnderlag;
import se.fk.github.rimfrost.informationsutbyte.logic.exception.InformationsregistreringFailedException;
import se.fk.github.rimfrost.informationsutbyte.logic.service.InformationsutbyteService;
import se.fk.rimfrost.adapter.informationsregistrering.adapter.InformationsregistreringAdapter;
import se.fk.rimfrost.adapter.informationsregistrering.exception.InformationsregistreringException;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableInformationsutbyteshandelse;
import se.fk.rimfrost.adapter.informationsregistrering.model.Individ;
import se.fk.rimfrost.adapter.informationsregistrering.model.Informationsutbyteshandelse;
import se.fk.rimfrost.adapter.informationsregistrering.model.Inkomst;
import se.fk.rimfrost.adapter.informationsregistrering.model.InkomstPatch;
import se.fk.rimfrost.adapter.informationsregistrering.model.NyInkomst;
import se.fk.rimfrost.adapter.informationsregistrering.model.NyPeriodisering;
import se.fk.rimfrost.adapter.informationsregistrering.model.Periodisering;
import se.fk.rimfrost.adapter.informationsregistrering.model.PeriodiseringPatch;

@ApplicationScoped
public class InformationsutbyteServiceImpl implements InformationsutbyteService
{
   @Inject
   InformationsregistreringAdapter adapter;

   /** The händelsestatus every händelse registered by this service gets. */
   @ConfigProperty(name = "informationsutbyte.handelsestatus")
   UUID handelsestatus;

   @Override
   public Individ getIndivid(UUID individId)
   {
      return call(() -> adapter.readIndivid(individId));
   }

   @Override
   public Inkomst postInkomst(UUID individId, NyInkomst inkomst, HandelseUnderlag handelse)
   {
      return call(() -> adapter.createInkomst(individId, inkomst, toHandelse(handelse)));
   }

   @Override
   public Inkomst patchInkomst(UUID individId, UUID inkomstId, InkomstPatch patch, HandelseUnderlag handelse)
   {
      return call(() -> adapter.updateInkomst(individId, inkomstId, patch, toHandelse(handelse)));
   }

   @Override
   public Periodisering postPeriodisering(UUID individId, UUID inkomstId, NyPeriodisering periodisering,
         HandelseUnderlag handelse)
   {
      return call(() -> adapter.createPeriodisering(individId, inkomstId, periodisering, toHandelse(handelse)));
   }

   @Override
   public Periodisering patchPeriodisering(UUID individId, UUID inkomstId, UUID periodiseringId,
         PeriodiseringPatch patch, HandelseUnderlag handelse)
   {
      return call(() -> adapter.updatePeriodisering(individId, inkomstId, periodiseringId, patch,
            toHandelse(handelse)));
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
         throw new InformationsregistreringFailedException(e);
      }
   }

   @FunctionalInterface
   private interface AdapterCall<T>
   {
      T call() throws InformationsregistreringException;
   }
}
