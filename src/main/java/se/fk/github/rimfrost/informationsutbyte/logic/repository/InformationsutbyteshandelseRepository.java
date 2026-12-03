package se.fk.github.rimfrost.informationsutbyte.logic.repository;

import java.util.List;
import java.util.UUID;
import se.fk.github.rimfrost.informationsutbyte.logic.entity.InformationsutbyteshandelseEntity;

public interface InformationsutbyteshandelseRepository
{
   InformationsutbyteshandelseEntity save(InformationsutbyteshandelseEntity handelse);

   List<InformationsutbyteshandelseEntity> findByIndividId(UUID individId);
}
