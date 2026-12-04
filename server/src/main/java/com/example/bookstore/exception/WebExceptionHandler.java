package com.example.bookstore.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

/**
 * /web/** 的统一异常处理，返回错误页，不暴露堆栈。
 */
@ControllerAdvice(basePackages = "com.example.bookstore.web")
public class WebExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(WebExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ModelAndView handleBusiness(BusinessException ex) {
        log.warn("Web business error: code={}, message={}", ex.getCode(), ex.getMessage());
        ModelAndView view = new ModelAndView("error");
        view.setStatus(HttpStatus.BAD_REQUEST);
        view.addObject("message", ex.getMessage());
        return view;
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleUnexpected(Exception ex) {
        log.error("Unhandled web exception", ex);
        ModelAndView view = new ModelAndView("error");
        view.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        view.addObject("message", "页面暂时无法访问，请稍后重试。");
        return view;
    }
}
