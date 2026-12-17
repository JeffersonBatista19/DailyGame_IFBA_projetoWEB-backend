package br.edu.ifba.prg04.backend.infrastructure.exception;

import java.io.Serial;

/** Não está logado ou o login está errado. O ApiExceptionHandler devolve 401. */
public class UnauthorizedException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public UnauthorizedException(final String message) {
        super(message);
    }
}
