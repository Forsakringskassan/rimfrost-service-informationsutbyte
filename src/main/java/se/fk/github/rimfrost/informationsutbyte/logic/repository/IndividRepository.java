package se.fk.github.rimfrost.informationsutbyte.logic.repository;

import java.util.Optional;
import java.util.UUID;
import se.fk.github.rimfrost.informationsutbyte.logic.entity.IndividEntity;

public interface IndividRepository
{
   IndividEntity save(IndividEntity individ);

   Optional<IndividEntity> findById(UUID id);

   Optional<IndividEntity> findByPnr(String pnr);
}
