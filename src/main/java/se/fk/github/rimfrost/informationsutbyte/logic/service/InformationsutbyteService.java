package se.fk.github.rimfrost.informationsutbyte.logic.service;

import java.util.UUID;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.HandelseUnderlag;
import se.fk.rimfrost.adapter.informationsregistrering.model.Individ;
import se.fk.rimfrost.adapter.informationsregistrering.model.Inkomst;
import se.fk.rimfrost.adapter.informationsregistrering.model.InkomstPatch;
import se.fk.rimfrost.adapter.informationsregistrering.model.NyInkomst;
import se.fk.rimfrost.adapter.informationsregistrering.model.NyPeriodisering;
import se.fk.rimfrost.adapter.informationsregistrering.model.Periodisering;
import se.fk.rimfrost.adapter.informationsregistrering.model.PeriodiseringPatch;

/**
 * Passes each operation on to informationsregistrering.
 *
 * @throws se.fk.github.rimfrost.informationsutbyte.logic.exception.InformationsregistreringFailedException when the
 *            call to informationsregistrering fails
 */
public interface InformationsutbyteService
{
   Individ getIndivid(UUID individId);

   Inkomst postInkomst(UUID individId, NyInkomst inkomst, HandelseUnderlag handelse);

   Inkomst patchInkomst(UUID individId, UUID inkomstId, InkomstPatch patch, HandelseUnderlag handelse);

   Periodisering postPeriodisering(UUID individId, UUID inkomstId, NyPeriodisering periodisering,
         HandelseUnderlag handelse);

   Periodisering patchPeriodisering(UUID individId, UUID inkomstId, UUID periodiseringId, PeriodiseringPatch patch,
         HandelseUnderlag handelse);
}
