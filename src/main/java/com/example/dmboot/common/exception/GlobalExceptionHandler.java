package com.example.dmboot.common.exception;

import com.example.dmboot.common.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Controller 层统一异常：把登录失败等异常转成前端能直接用的 Result JSON，
 * 而不是 Spring 默认的 500 HTML。注意：过滤器链里的 401/403 不走这里，
 * 由 RestAuthenticationEntryPoint / RestAccessDeniedHandler 处理。
 *
 * <p>HTTP 状态码与 Result.code 保持一致：前端 httpRequest 既看 HTTP 状态，
 * 也看业务 code，两边一致才不会出现“HTTP 200 但其实是登录失败”的歧义。</p>
 *
 * <p>每个处理器都会写日志：500 必须带完整堆栈，可预期的客户端错误记 WARN，
 * 400 也带方法 + 路径 + 完整堆栈（只记类名和消息往往无法定位问题）。
 * 只记异常类名 + 固定文案的是登录失败（message 里可能带用户名），绝不记密码、
 * Token 或请求体；IAE 的消息在本项目里是固定文案，请求体解析失败只记类名、
 * 不记消息正文（Jackson 的消息可能回显畸形的请求片段）。</p>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 方法安全（@PreAuthorize）拒绝：必须显式处理，绝不能落到下面的 handleException(Exception)。
     * 原因：@PreAuthorize 的拒绝发生在 DispatcherServlet 内调用 Controller 方法时，
     * @ControllerAdvice 会先于安全过滤器链的 ExceptionTranslationFilter 拿到这个异常；
     * 若被 handleException 按 Exception 接住，就会变成 HTTP 500“服务器内部错误”，
     * 同时 RestAccessDeniedHandler 永远收不到它（前端看到 500 而不是 403，
     * 日志里则留下一条 AccessDeniedException 堆栈）。
     * 这里直接返回与 RestAccessDeniedHandler 完全一致的 JSON 403（code/message 相同），
     * 不触发 /error 转发，也就不会再出现“response already committed”的错误页渲染失败。
     * 过滤器链层面的拒绝（未登录 / URL 层）仍由 RestAuthenticationEntryPoint /
     * RestAccessDeniedHandler 处理，两边返回体一致，前端按同一种方式展示。
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Result<Void>> handleAccessDenied(AccessDeniedException e) {
        log.warn("无权访问: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Result.fail(403, "没有权限访问该资源"));
    }

    @ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class})
    public ResponseEntity<Result<Void>> handleBadCredentials(Exception e) {
        // 只记类名：BadCredentialsException / UsernameNotFoundException 的 message
        // 可能带上尝试登录的用户名，登录失败本身审计表里已有记录
        log.warn("登录失败: {}", e.getClass().getSimpleName());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Result.fail(401, "用户名或密码错误"));
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<Result<Void>> handleDisabled(DisabledException e) {
        log.warn("登录失败: {} - {}", e.getClass().getSimpleName(), e.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Result.fail(403, "该账号已被禁用，请联系管理员"));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Result<Void>> handleIllegalArgument(IllegalArgumentException e,
                                                              HttpServletRequest request) {
        // 400 必须留足定位信息：方法 + 路径 + 完整堆栈
        log.warn("请求参数非法: {} {} - {} - {}", request.getMethod(), request.getRequestURI(),
                e.getClass().getSimpleName(), e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.fail(400, e.getMessage()));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Result<Void>> handleNotFound(ResourceNotFoundException e) {
        log.warn("资源不存在: {} - {}", e.getClass().getSimpleName(), e.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Result.fail(404, e.getMessage()));
    }

    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    public ResponseEntity<Result<Void>> handleNotReadable(
            org.springframework.http.converter.HttpMessageNotReadableException e,
            HttpServletRequest request) {
        // 方法 + 路径 + 堆栈；不记消息正文（Jackson 的消息可能回显畸形的请求片段）
        log.warn("请求体格式错误: {} {} - {}", request.getMethod(), request.getRequestURI(),
                e.getClass().getSimpleName(), e);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.fail(400, "请求体格式错误"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleException(Exception e) {
        // 未捕获异常：ERROR + 完整堆栈，500 必须在控制台留痕
        log.error("服务器内部错误: {}", e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.fail(500, "服务器内部错误"));
    }
}
