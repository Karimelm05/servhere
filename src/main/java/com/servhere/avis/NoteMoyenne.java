package com.servhere.avis;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** Note moyenne (sur 5) et nombre d'avis d'un prestataire. */
@Getter @AllArgsConstructor
public class NoteMoyenne {
    private final Long prestataireId;
    private final Double moyenne;
    private final Long nombre;
}
