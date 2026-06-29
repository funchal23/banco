package com.lucasfunchal.contacorrente.dominio.modelo;

import java.time.Instant;

public record ChaveIdempotencia(String chave, String resposta, Instant criadoEm) {}
