package se.fk.github.rimfrost.informationsutbyte.logic.repository.impl;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import jakarta.enterprise.context.ApplicationScoped;
import se.fk.github.rimfrost.informationsutbyte.logic.entity.IndividEntity;
import se.fk.github.rimfrost.informationsutbyte.logic.repository.IndividRepository;

@ApplicationScoped
public class IndividRepositoryImpl implements IndividRepository
{
   private final Map<UUID, IndividEntity> store = new ConcurrentHashMap<>();

   @Override
   public IndividEntity save(IndividEntity individ)
   {
      store.put(individ.id(), individ);
      return individ;
   }

   @Override
   public Optional<IndividEntity> findById(UUID id)
   {
      return Optional.ofNullable(store.get(id));
   }

   @Override
   public Optional<IndividEntity> findByPnr(String pnr)
   {
      return store.values().stream()
            .filter(individ -> individ.fysiskPerson().pnr().equals(pnr))
            .findFirst();
   }
}
