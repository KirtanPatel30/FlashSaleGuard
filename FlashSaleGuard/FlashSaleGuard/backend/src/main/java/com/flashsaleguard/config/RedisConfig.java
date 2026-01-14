package com.flashsaleguard.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

@Configuration
public class RedisConfig {

  /**
   * Lua script:
   * If stock >= qty: decrement and return new stock
   * else: return -1
   */
  @Bean
  public DefaultRedisScript<Long> reserveStockScript() {
    DefaultRedisScript<Long> script = new DefaultRedisScript<>();
    script.setResultType(Long.class);
    script.setScriptText(
        "local current = redis.call('GET', KEYS[1]) " +
        "if not current then return -2 end " +  // key missing
        "current = tonumber(current) " +
        "local qty = tonumber(ARGV[1]) " +
        "if current >= qty then " +
        "  local newv = redis.call('DECRBY', KEYS[1], qty) " +
        "  return newv " +
        "else " +
        "  return -1 " +
        "end"
    );
    return script;
  }
}
