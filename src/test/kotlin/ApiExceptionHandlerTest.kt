package kr.livstudio.framework

import kr.livstudio.framework.exception.builtin.InternalServerException
import kr.livstudio.framework.exception.builtin.InvalidRequestException
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import
import org.springframework.mock.web.MockServletContext
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.bind.annotation.*
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext
import org.springframework.web.servlet.config.annotation.EnableWebMvc
import tools.jackson.databind.json.JsonMapper
import java.time.Instant

class ApiExceptionHandlerTest {
    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @EnableWebMvc
    @Import(TestController::class)
    class TestApp

    @RestController
    class TestController {
        @GetMapping("/items")
        fun items(@RequestParam("page") page: Int) = page

        @PostMapping("/items")
        fun create(@RequestBody input: Map<String, String>) = input

        @GetMapping("/failure")
        fun failure(): String = throw InternalServerException("internal-only-detail")

        @GetMapping("/invalid")
        fun invalid(): String = throw InvalidRequestException("PASSWORD_TOO_SHORT")
    }

    @Test
    fun handlesRequestErrorsThroughAutoConfiguration() = AnnotationConfigWebApplicationContext().use { context ->
        context.servletContext = MockServletContext()
        context.register(TestApp::class.java)
        context.refresh()
        val mvc = MockMvcBuilders.webAppContextSetup(context).build()
        val mapper = JsonMapper.builder().build()
        val cases = listOf(
            Triple(get("/items"), 400, "Bad Request"),
            Triple(get("/items").param("page", "abc"), 400, "Bad Request"),
            Triple(post("/items").contentType("application/json").content("{"), 400, "Bad Request"),
            Triple(get("/invalid"), 400, "PASSWORD_TOO_SHORT"),
            Triple(get("/failure"), 500, "Internal Server Error"),
        )
        for ((request, code, message) in cases) {
            val response = mvc.perform(request).andReturn().response
            assertEquals(code, response.status)
            val json = mapper.readTree(response.contentAsByteArray)
            assertEquals(setOf("code", "message", "timestamp", "content"), json.propertyNames().toSet())
            assertEquals(code, json.get("code").asInt())
            assertEquals(message, json.get("message").asString())
            Instant.parse(json.get("timestamp").asString())
            assertTrue(json.get("content").isNull)
        }
    }
}
