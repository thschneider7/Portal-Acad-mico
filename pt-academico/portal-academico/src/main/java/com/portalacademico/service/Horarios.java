package com.portalacademico.service;

import java.util.List;

public final class Horarios {

    public static final int QUANTIDADE_DE_AULAS = 6;

    private static final List<String> HORARIOS = List.of(
            "07:00 – 07:50",
            "07:50 – 08:40",
            "08:40 – 09:30",
            "09:50 – 10:40",
            "10:40 – 11:30",
            "11:30 – 12:20"
    );

    private Horarios() {
    }

    public static String daAula(int numero) {
        return HORARIOS.get(numero - 1);
    }
}
