package com.busymango.WarmGuardBack.core.aop;

import java.util.UUID;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import com.busymango.WarmGuardBack.core.model.dto.interfaceAccess.InterfaceAccessDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 请求响应日志 AOP
 *
 * @author caoyanghalo@qq.com
 **/
@Aspect
@Component
@Slf4j
@Order(2)
public class LogInterceptor {

    @Around("execution(* com.busymango.WarmGuardBack..*.controller.*.*(..))")
    public Object doInterceptor(ProceedingJoinPoint point) throws Throwable {
        StopWatch sw = new StopWatch();
        sw.start();

        RequestAttributes ra = RequestContextHolder.currentRequestAttributes();
        HttpServletRequest req = ((ServletRequestAttributes) ra).getRequest();
        String requestId = UUID.randomUUID().toString();
        String uri = req.getRequestURI();
        String ip = req.getRemoteHost();
        String param = "[" + StringUtils.join(point.getArgs(), ", ") + "]";

        log.info("request start, id: {}, path: {}, ip: {}", requestId, uri, ip);

        Object result = point.proceed();

        sw.stop();
        long cost = sw.getTotalTimeMillis();
        log.info("request end, id: {}, cost: {}ms", requestId, cost);

        return result;
    }
}

