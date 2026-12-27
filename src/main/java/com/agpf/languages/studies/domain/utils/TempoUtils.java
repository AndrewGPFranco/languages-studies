package com.agpf.languages.studies.domain.utils;

import java.time.Duration;

public class TempoUtils {

    public static String formatTimer(Duration duracao) {
        long minutos = duracao.toMinutes();

        long horas = minutos / 60;
        long minutosRestantes = minutos % 60;

        if (horas > 0) return String.format("%d horas e %d minutos", horas, minutosRestantes);
        if (minutos > 0) return String.format("%d minutos", minutos);

        return String.format("%d segundos", duracao.toSeconds());
    }

}
