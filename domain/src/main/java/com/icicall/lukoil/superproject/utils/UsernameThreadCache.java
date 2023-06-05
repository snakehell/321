package com.icicall.lukoil.superproject.utils;

import lombok.Data;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * Session-scope кэш имени пользователя.
 */
@Data
@Component
@Scope("thread")
public class UsernameThreadCache {

    private String username;
}
