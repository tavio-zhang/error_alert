package com.alert.error.test.controller;


import com.alert.error.annotation.ApiAuthor;
import com.alert.error.common.ApiException;
import com.alert.error.common.ApiResp;
import com.alert.error.mail.dto.EmailInfo;
import com.alert.error.test.dto.Demo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/demo")
@ApiAuthor(email = "another@example.com")
public class DemoController {

    /**
     * 正常接口示例
     */
    @GetMapping("/hello")
    @ApiAuthor(email = "another@example.com")
    public ApiResp<String> hello() {
        return ApiResp.success("Hello, World");
    }

    /**
     * 模拟业务异常
     */
    @GetMapping("/business-error")
    @ApiAuthor(email = "another@example.com")
    public ApiResp<Void> businessError() {
        throw new ApiException(100, "this is a business error");
    }

    /**
     * 模拟系统异常（NullPointerException）
     */
    @PostMapping("/system-error")
    @ApiAuthor(email = "another@example.com")
    public ApiResp<Void> systemError(Integer param1, String param2) {
        log.info("param1: {}, param2: {}", param1, param2);
        String str = null;
        str.length();
        return ApiResp.success();
    }

    /**
     * 模拟运行时异常
     */
    @GetMapping("/runtime-error")
    @ApiAuthor(email = "another@example.com")
    public ApiResp<Void> runtimeError(@RequestBody Demo demo) {
        log.info("demo: {}", demo);
        throw new RuntimeException("这是一个运行时异常测试");
    }

    /**
     * 模拟除零异常
     */
    @GetMapping("/divide-error/{param1}/{param2}")
    public ApiResp<Integer> divideError(@PathVariable Integer param1, @PathVariable Integer param2) {
        // 使用类级别的@ApiAuthor注解
        return ApiResp.success(param1 / param2);
    }
}
