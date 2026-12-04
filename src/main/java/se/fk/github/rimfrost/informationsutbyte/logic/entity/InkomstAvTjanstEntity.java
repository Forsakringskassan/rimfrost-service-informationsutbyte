package se.fk.github.rimfrost.informationsutbyte.logic.entity;

import java.util.List;
import org.immutables.value.Value;

@Value.Immutable
public non-sealed interface InkomstAvTjanstEntity extends InkomstEntity
{
   List<PeriodiseringEntity> periodiseringar();
}
