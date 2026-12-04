package se.fk.github.rimfrost.informationsutbyte.logic.repository.impl;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import jakarta.enterprise.context.ApplicationScoped;
import se.fk.github.rimfrost.informationsutbyte.logic.entity.InformationsutbyteshandelseEntity;
import se.fk.github.rimfrost.informationsutbyte.logic.repository.InformationsutbyteshandelseRepository;

@ApplicationScoped
public class InformationsutbyteshandelseRepositoryImpl implements InformationsutbyteshandelseRepository
{
   private final Map<UUID, List<InformationsutbyteshandelseEntity>> store = new ConcurrentHashMap<>();

   @Override
   public InformationsutbyteshandelseEntity save(InformationsutbyteshandelseEntity handelse)
   {
      store.computeIfAbsent(handelse.individId(), id -> new CopyOnWriteArrayList<>()).add(handelse);
      return handelse;
   }

   @Override
   public List<InformationsutbyteshandelseEntity> findByIndividId(UUID individId)
   {
      return List.copyOf(store.getOrDefault(individId, List.of()));
   }
}
