package cn.campusjob.exception;

import cn.campusjob.common.Result;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestValueException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class ApiAdvice {
    private static final Logger log = LoggerFactory.getLogger(ApiAdvice.class);

    @ExceptionHandler(ApiException.class)
    ResponseEntity<Result<Void>> business(ApiException ex) {
        return error(ex.status(), ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Result<Void>> invalidBody(MethodArgumentNotValidException ex) {
        var field = ex.getBindingResult().getFieldError();
        return error(HttpStatus.BAD_REQUEST, field == null ? "请求参数有误" : "请检查字段：" + field.getField());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MissingRequestValueException.class,
        MethodArgumentTypeMismatchException.class, ConstraintViolationException.class, HandlerMethodValidationException.class,
        MissingServletRequestPartException.class, MultipartException.class})
    ResponseEntity<Result<Void>> invalidRequest() {
        return error(HttpStatus.BAD_REQUEST, "请求参数有误");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<Result<Void>> uploadSize() {
        return error(HttpStatus.PAYLOAD_TOO_LARGE, "上传文件超过大小限制");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    ResponseEntity<Result<Void>> unsupportedType() {
        return error(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "不支持的请求或图片格式");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<Result<Void>> notFound() {
        return error(HttpStatus.NOT_FOUND, "资源不存在");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ResponseEntity<Result<Void>> wrongMethod() {
        return error(HttpStatus.METHOD_NOT_ALLOWED, "请求方法不受支持");
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Result<Void>> unexpected(Exception ex) {
        var frames = ex.getStackTrace();
        log.error("请求失败，异常类型={}，位置={}", ex.getClass().getSimpleName(),
            frames.length == 0 ? "未知" : frames[0]);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "服务暂时不可用");
    }

    private ResponseEntity<Result<Void>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Result.error(status.value(), message));
    }
}
