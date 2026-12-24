package kr.livstudio.framework.autoconfigure

import kr.livstudio.framework.web.advice.ApiExceptionHandler

import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication
import org.springframework.context.annotation.Bean

@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
class LivAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    fun livApiExceptionHandler() = ApiExceptionHandler()
}
