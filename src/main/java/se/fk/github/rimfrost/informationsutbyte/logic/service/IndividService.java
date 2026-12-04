package se.fk.github.rimfrost.informationsutbyte.logic.service;

import se.fk.github.rimfrost.informationsutbyte.logic.dto.*;

public interface IndividService
{
   IndividSokResponse searchIndivid(IndividSokRequest request);

   IndividGetResponse getIndivid(IndividGetRequest request);

   IndividPutResponse putIndivid(IndividPutRequest request);
}
