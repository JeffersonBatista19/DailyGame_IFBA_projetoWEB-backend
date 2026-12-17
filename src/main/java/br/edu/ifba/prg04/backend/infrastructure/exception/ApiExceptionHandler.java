package br.edu.ifba.prg04.backend.infrastructure.exception;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author Jefferson Batista
 * Desde v1.0.1
 * Tratamento global de exceções: retorna respostas JSON de erro para a
 * requisição HTTP quando uma exceção é disparada.
 *
 * @RestControllerAdvice → funciona como uma "barreira": intercepta as exceções
 *   lançadas pelos controllers antes de chegarem ao usuário final, e monta
 *   a resposta de erro padronizada (ErrorResponse).
 *   (é o mesmo que @ControllerAdvice + @ResponseBody)
 *
 * extends ResponseEntityExceptionHandler → já trata os erros "padrão" do Spring
 *   (ex.: JSON mal formado), e aqui personalizamos alguns deles.
 *
 * Aula 20: na Aula 19 eu tinha um GlobalExceptionHandler simples.
 *   Renomeei para ApiExceptionHandler e deixei no formato do slide:
 *   @ExceptionHandler + @ResponseStatus + método construirMensagemDeErro.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    /**
     * Valor que determina se a 'stackTrace' deve ser mostrada no cliente.
     * Vem do application.properties (server.error.include-exception).
     * Deixamos false: o usuário não deve ver detalhes internos do servidor.
     */
    @Value(value = "${server.error.include-exception:false}")
    private boolean printStackTrace;

    /**
     * Regra de negócio violada (campo vazio, e-mail repetido...) → 400 BAD REQUEST.
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Object> handleBusinessException(
            final BusinessException businessException,
            final WebRequest request) {

        final String mensagemErro = businessException.getMessage();

        logger.error(mensagemErro, businessException);

        return construirMensagemDeErro(
                businessException,
                mensagemErro,
                HttpStatus.BAD_REQUEST,
                request);
    }

    /**
     * Registro não encontrado → 404 NOT FOUND.
     * Como ResourceNotFoundException é filha de BusinessException, o Spring
     * escolhe este método (o mais específico) em vez do de cima.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<Object> handleResourceNotFoundException(
            final ResourceNotFoundException resourceNotFoundException,
            final WebRequest request) {

        final String mensagemErro = resourceNotFoundException.getMessage();

        logger.error(mensagemErro, resourceNotFoundException);

        return construirMensagemDeErro(
                resourceNotFoundException,
                mensagemErro,
                HttpStatus.NOT_FOUND,
                request);
    }

    // Aula 22: se pedirem para ordenar por um campo que não existe (?sort=abc),
    // devolvo 400 em vez de cair no erro 500.
    @ExceptionHandler(PropertyReferenceException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Object> handlePropertyReferenceException(
            final PropertyReferenceException exception,
            final WebRequest request) {

        return construirMensagemDeErro(
                exception,
                "Não é possível ordenar pelo campo '" + exception.getPropertyName() + "'.",
                HttpStatus.BAD_REQUEST,
                request);
    }

    // Projeto: login ausente ou errado → 401.
    @ExceptionHandler(UnauthorizedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ResponseEntity<Object> handleUnauthorizedException(
            final UnauthorizedException exception,
            final WebRequest request) {

        return construirMensagemDeErro(exception, exception.getMessage(), HttpStatus.UNAUTHORIZED, request);
    }

    // Projeto: logado, mas sem permissão (ex.: usuário comum na área do admin) → 403.
    @ExceptionHandler(ForbiddenException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ResponseEntity<Object> handleForbiddenException(
            final ForbiddenException exception,
            final WebRequest request) {

        return construirMensagemDeErro(exception, exception.getMessage(), HttpStatus.FORBIDDEN, request);
    }

    /**
     * Qualquer outro erro inesperado → 500 INTERNAL SERVER ERROR,
     * com uma mensagem genérica (sem expor detalhes do servidor).
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<Object> handleUncaughtException(
            final Exception exception,
            final WebRequest request) {

        final String mensagemErro = "Ocorreu um erro interno inesperado. Tente novamente mais tarde.";

        logger.error(exception.getMessage(), exception);

        return construirMensagemDeErro(
                exception,
                mensagemErro,
                HttpStatus.INTERNAL_SERVER_ERROR,
                request);
    }

    /**
     * JSON mal formado no corpo da requisição → 400 BAD REQUEST.
     * Este erro já é tratado pelo ResponseEntityExceptionHandler; aqui só
     * sobrescrevemos para devolver no mesmo formato (ErrorResponse) dos outros.
     */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            final HttpMessageNotReadableException exception,
            final HttpHeaders headers,
            final HttpStatusCode status,
            final WebRequest request) {

        return construirMensagemDeErro(
                exception,
                "JSON inválido no corpo da requisição.",
                HttpStatus.BAD_REQUEST,
                request);
    }

    /**
     * Erro de validação dos campos (@Valid nos DTOs) → 400 BAD REQUEST.
     *
     * Quando alguma constraint (@NotBlank, @Email, @Size...) falha, o Spring lança
     * MethodArgumentNotValidException. Sem isso, a resposta vinha enorme e confusa.
     */
    // Aula 21: sobrescrevi o método do Spring que trata a MethodArgumentNotValidException.
    // Como a classe já estende ResponseEntityExceptionHandler, uso @Override em vez de
    // @ExceptionHandler (se colocasse os dois, o Spring acusa conflito ao subir).
    // Pego os erros de cada campo e devolvo no ValidationExceptionDetails, igual ao slide.
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            final MethodArgumentNotValidException methodArgumentNotValidException,
            final HttpHeaders headers,
            final HttpStatusCode status,
            final WebRequest request) {

        // Ordeno pelo nome do campo para a resposta sair sempre na mesma ordem
        List<FieldError> fieldErrors = methodArgumentNotValidException.getBindingResult()
                .getFieldErrors().stream()
                .sorted(Comparator.comparing(FieldError::getField))
                .toList();

        String fields = fieldErrors.stream()
                .map(FieldError::getField)
                .distinct()
                .collect(Collectors.joining(", "));

        String fieldsMessage = fieldErrors.stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));

        // "campo": "mensagem" → se um campo tiver mais de um erro, junta com "; "
        Map<String, String> errors = new LinkedHashMap<>();
        fieldErrors.forEach(fieldError -> errors.merge(
                fieldError.getField(),
                fieldError.getDefaultMessage(),
                (msg1, msg2) -> msg1 + "; " + msg2));

        return new ResponseEntity<>(
                ValidationExceptionDetails.builder()
                        .timestamp(LocalDateTime.now())
                        .status(HttpStatus.BAD_REQUEST.value())
                        .title("Bad Request Exception, Campos Fields")
                        .details("Cheque o(s) campo(s) com erro(s)")
                        .developerMessage(methodArgumentNotValidException.getClass().getName())
                        .fields(fields)
                        .fieldsMessage(fieldsMessage)
                        .errors(errors)
                        .build(), HttpStatus.BAD_REQUEST);
    }

    /**
     * Constrói uma mensagem de erro.
     * Método reutilizado por todos os handlers desta classe, para que
     * todo erro da API tenha o mesmo formato.
     */
    private ResponseEntity<Object> construirMensagemDeErro(
            final Exception exception,
            final String message,
            final HttpStatus httpStatus,
            final WebRequest request) {

        ErrorResponse errorResponse = new ErrorResponse(
                httpStatus.value(), httpStatus.getReasonPhrase(), message);

        if (this.printStackTrace) {
            errorResponse.setStacktrace(getStackTrace(exception));
        }

        return ResponseEntity.status(httpStatus).body(errorResponse);
    }

    /** Converte a stack trace da exceção em texto. */
    private String getStackTrace(final Exception exception) {
        StringWriter stringWriter = new StringWriter();
        exception.printStackTrace(new PrintWriter(stringWriter));
        return stringWriter.toString();
    }
}
