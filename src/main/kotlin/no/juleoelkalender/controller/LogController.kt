package no.juleoelkalender.controller

import jakarta.validation.Valid
import no.juleoelkalender.model.CreateDeviceRequest
import no.juleoelkalender.service.DeviceService
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/log")
class LogController(private val deviceService: DeviceService) {
    @PostMapping("/{logLevel}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun log(@RequestBody logLine: String, @PathVariable logLevel: String): ResponseEntity<Void> {
        when (logLevel) {
            "trace" -> {
                log.trace(logLine)
            }

            "debug" -> {
                log.debug(logLine)
            }

            "info" -> {
                log.info(logLine)
            }

            "warn" -> {
                log.warn(logLine)
            }

            "error" -> {
                log.error(logLine)
            }
        }
        return ResponseEntity.noContent().build()
    }

    @PostMapping("logDevice")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun logDevice(@Valid @RequestBody request: CreateDeviceRequest): ResponseEntity<Void> {
        val newDevice = deviceService.create(request.toDevice())
        log.info("Login: {}", newDevice.toString())
        return ResponseEntity.noContent().build()
    }

    companion object {
        private val log: Logger = LoggerFactory.getLogger(LogController::class.java)
    }
}
