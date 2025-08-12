package com.androidmaster.cardmaker

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("api/hello")
class HelloWorldController {
    @GetMapping("springboot")
    fun helloNajish() : String = "Hello this is Najish Farooqui"
}