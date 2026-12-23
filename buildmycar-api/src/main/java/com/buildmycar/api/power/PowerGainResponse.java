package com.buildmycar.api.power;

import java.time.LocalDate;
import java.util.List;

/** Una mejora de potencia, con las piezas a las que se debe y lo que ha costado. */
public record PowerGainResponse(Long id, Long carId, PowerSource source, LocalDate measuredOn, PowerPerEuro result,
		List<PowerPart> parts) {
}
