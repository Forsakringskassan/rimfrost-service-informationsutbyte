package se.fk.github.rimfrost.informationsutbyte.logic.service;

import java.util.UUID;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.HandelseUnderlag;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.IndividDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.InkomstDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.InkomstPatchDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.NyInkomstDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.NyPeriodiseringDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.PeriodiseringDTO;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.PeriodiseringPatchDTO;

/**
 * Passes each operation on to informationsregistrering. Every method throws
 * {@link se.fk.github.rimfrost.informationsutbyte.logic.exception.InformationsregistreringFailedException} when that
 * call fails.
 */
public interface InformationsutbyteService
{
   IndividDTO getIndivid(UUID individId);

   InkomstDTO postInkomst(UUID individId, NyInkomstDTO inkomst, HandelseUnderlag handelse);

   InkomstDTO patchInkomst(UUID individId, UUID inkomstId, InkomstPatchDTO patch, HandelseUnderlag handelse);

   PeriodiseringDTO postPeriodisering(UUID individId, UUID inkomstId, NyPeriodiseringDTO periodisering,
         HandelseUnderlag handelse);

   PeriodiseringDTO patchPeriodisering(UUID individId, UUID inkomstId, UUID periodiseringId, PeriodiseringPatchDTO patch,
         HandelseUnderlag handelse);
}
