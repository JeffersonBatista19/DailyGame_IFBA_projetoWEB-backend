package br.edu.ifba.prg04.backend.infrastructure.exception;

import java.io.Serial;

/** Está logado, mas não tem permissão. O ApiExceptionHandler devolve 403. */
public class ForbiddenException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public ForbiddenException(final String message) {
        super(message);
    }
}
