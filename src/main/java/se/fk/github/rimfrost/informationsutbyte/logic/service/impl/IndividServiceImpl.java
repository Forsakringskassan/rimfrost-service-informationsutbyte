package se.fk.github.rimfrost.informationsutbyte.logic.service.impl;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import se.fk.github.rimfrost.informationsutbyte.logic.dto.*;
import se.fk.github.rimfrost.informationsutbyte.logic.exception.IndividNotFoundException;
import se.fk.github.rimfrost.informationsutbyte.logic.exception.PersonnummerConflictException;
import se.fk.github.rimfrost.informationsutbyte.logic.repository.IndividRepository;
import se.fk.github.rimfrost.informationsutbyte.logic.repository.InformationsutbyteshandelseRepository;
import se.fk.github.rimfrost.informationsutbyte.logic.service.IndividService;
import se.fk.github.rimfrost.informationsutbyte.logic.util.LogicMapper;

@ApplicationScoped
public class IndividServiceImpl implements IndividService
{
   @Inject
   IndividRepository individRepository;

   @Inject
   InformationsutbyteshandelseRepository informationsutbyteshandelseRepository;

   @Inject
   LogicMapper mapper;

   @Override
   public IndividSokResponse searchIndivid(IndividSokRequest request)
   {
      // Personnummer is the only identifier an individ carries, so the search matches varde against it.
      var individ = individRepository.findByPnr(request.identifierare().varde())
            .orElseThrow(() -> new IndividNotFoundException(
                  "Individ not found for identifierare of typ: " + request.identifierare().typId()));
      return ImmutableIndividSokResponse.builder()
            .id(individ.id())
            .fornamn(individ.fysiskPerson().fornamn())
            .efternamn(individ.fysiskPerson().efternamn())
            .build();
   }

   @Override
   public IndividGetResponse getIndivid(IndividGetRequest request)
   {
      var individ = individRepository.findById(request.individId())
            .orElseThrow(() -> new IndividNotFoundException("Individ not found for id: " + request.individId()));
      return ImmutableIndividGetResponse.builder()
            .individ(mapper.toIndividDTO(individ))
            .build();
   }

   @Override
   // synchronized so that two concurrent PUTs cannot both claim the same personnummer
   // between the check and the save.
   public synchronized IndividPutResponse putIndivid(IndividPutRequest request)
   {
      var individId = request.individ().id();
      individRepository.findByPnr(request.individ().fysiskPerson().pnr())
            .filter(existing -> !existing.id().equals(individId))
            .ifPresent(existing -> {
               throw new PersonnummerConflictException(
                     "Personnummer already belongs to another individ, rejected put for id: " + individId);
            });

      var individ = individRepository.save(mapper.toIndividEntity(request.individ()));
      informationsutbyteshandelseRepository.save(
            mapper.toInformationsutbyteshandelseEntity(individ.id(), request.informationsutbyteshandelse()));
      return ImmutableIndividPutResponse.builder()
            .individ(mapper.toIndividDTO(individ))
            .build();
   }
}
