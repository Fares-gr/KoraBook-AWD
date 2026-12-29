package tn.esprit.korabook.reservation.service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.stereotype.Component;

/**
 * Grille tarifaire par défaut (TND / heure), utilisée tant que ms-reservation
 * n'appelle pas ms-complexe :
 * semaine avant 18h = 60, semaine à partir de 18h = 80, week-end = 90.
 */
@Component
public class TarifParDefaut implements TarifProvider {

    @Override
    public TarifInfo getTarif(Long terrainId, LocalDate date, LocalTime heure) {
        boolean weekend = date.getDayOfWeek() == DayOfWeek.SATURDAY
                || date.getDayOfWeek() == DayOfWeek.SUNDAY;
        BigDecimal prix = weekend ? new BigDecimal("90.000")
                : heure.isBefore(LocalTime.of(18, 0)) ? new BigDecimal("60.000") : new BigDecimal("80.000");
        return new TarifInfo("Terrain " + terrainId, prix, 60, true);
    }
}
