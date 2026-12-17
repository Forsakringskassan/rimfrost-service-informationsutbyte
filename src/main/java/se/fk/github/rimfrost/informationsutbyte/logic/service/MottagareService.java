package se.fk.github.rimfrost.informationsutbyte.logic.service;

import java.util.UUID;

/** Determines the mottagare, the handläggare behind a request. */
public interface MottagareService
{
   /**
    * @param authorization the request's Authorization header, or null if it has none
    * @return the individ id of the handläggare
    * @throws se.fk.github.rimfrost.informationsutbyte.logic.exception.MottagareFailedException if it cannot be determined
    */
   UUID getMottagare(String authorization);
}
