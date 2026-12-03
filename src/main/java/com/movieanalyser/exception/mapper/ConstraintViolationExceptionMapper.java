package com.movieanalyser.exception.mapper;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * İstek DTO'larındaki Bean Validation hatalarını 400'e çevirir. Mesaj "alan: hata" çiftlerinden oluşur,
 * çıktı her seferinde aynı olsun diye sıralanır. Bir metodun dönüş değerindeki ihlal istemcinin değil
 * sunucunun hatasıdır; o durumda ayrıntı log'lanır ve 500 döner.
 */
@Provider
public class ConstraintViolationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    /** Gövde parametresinin (ör. {@code @NotNull CreateMovieRequest}) istemciye gösterilen adı. */
    static final String BODY_NAME = "gövde";

    private static final Logger LOGGER = Logger.getLogger(ConstraintViolationExceptionMapper.class.getName());

    private final UriInfo uriInfo;

    // toResponse yalnızca exception'ı aldığı için UriInfo constructor'da @Context ile alınır.
    public ConstraintViolationExceptionMapper(@Context UriInfo uriInfo) {
        this.uriInfo = uriInfo;
    }

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        Set<ConstraintViolation<?>> violations = exception.getConstraintViolations();
        if (violations != null && violations.stream().anyMatch(v -> isReturnValue(v.getPropertyPath()))) {
            LOGGER.log(Level.SEVERE, "Return value validation failed", exception);
            return ErrorResponses.build(Response.Status.INTERNAL_SERVER_ERROR,
                    UncaughtExceptionMapper.INTERNAL_ERROR_MESSAGE, uriInfo);
        }
        String message = violations == null ? "" : violations.stream()
                .map(violation -> fieldName(violation.getPropertyPath()) + ": " + violation.getMessage())
                .sorted()
                .collect(Collectors.joining("; "));
        return ErrorResponses.build(Response.Status.BAD_REQUEST, message, uriInfo);
    }

    // "create.arg0.title" gibi bir yolun yalnızca son düğümü (alan adı) istemci için anlamlıdır.
    // Son düğüm metot parametresiyse (eksik gövde) derleyicinin verdiği "arg0" yerine "gövde" yazılır.
    private static String fieldName(Path path) {
        Path.Node last = null;
        for (Path.Node node : path) {
            last = node;
        }
        if (last == null || last.getName() == null) {
            return path.toString();
        }
        return last.getKind() == ElementKind.PARAMETER ? BODY_NAME : last.getName();
    }

    private static boolean isReturnValue(Path path) {
        for (Path.Node node : path) {
            if (node.getKind() == ElementKind.RETURN_VALUE) {
                return true;
            }
        }
        return false;
    }
}
