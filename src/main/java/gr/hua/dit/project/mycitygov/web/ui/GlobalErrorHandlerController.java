package gr.hua.dit.project.mycitygov.web.ui;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Provides global error handling and custom error templates.
 */
@ControllerAdvice
public class GlobalErrorHandlerController {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalErrorHandlerController.class);

    @ExceptionHandler(Exception.class)
    public String handleAnyError(final Exception exception,
                                 final HttpServletRequest httpServletRequest,
                                 final HttpServletResponse httpServletResponse,
                                 final Model model) {

        // Log the exception details
        LOGGER.error("Handling error {} at path {}", exception.getClass().getSimpleName(), httpServletRequest.getRequestURI(), exception);

        model.addAttribute("message", exception.getMessage());
        model.addAttribute("path", httpServletRequest.getRequestURI());

        if (exception instanceof NoResourceFoundException ||
                (exception instanceof ResponseStatusException rse && rse.getStatusCode().value() == 404)) {

            httpServletResponse.setStatus(HttpStatus.NOT_FOUND.value());
            return "error/404";
        }

        httpServletResponse.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        return "error/error";
    }
}