package se.fk.github.rimfrost.informationsutbyte.logic.dto;

import java.util.List;
import org.immutables.value.Value;

@Value.Immutable
public non-sealed interface InkomstAvTjanstDTO extends InkomstDTO
{
   List<PeriodiseringDTO> periodiseringar();
}
