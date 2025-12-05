package com.sahil.auth.utils;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;

@Component("JpaAuditorUtil")
public class JpaAuditorUtil implements AuditorAware<String> {
    @Override
    public Optional<String> getCurrentAuditor() {
        ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if(servletRequestAttributes != null){
            HttpServletRequest request = servletRequestAttributes.getRequest();

            String userId = request.getHeader("X-User-Id");

            if(userId != null && !userId.isEmpty()){
                return Optional.of(userId);
            }
        }

        return Optional.of("SYSTEM");
    }
}
