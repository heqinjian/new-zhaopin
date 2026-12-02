package cn.campusjob.controller;

import cn.campusjob.common.Dto.*;
import cn.campusjob.common.Result;
import cn.campusjob.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AccountService accounts;

    public AuthController(AccountService accounts) {
        this.accounts = accounts;
    }

    @Operation(summary = "注册求职者或招聘者")
    @PostMapping(value = "/register", consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    Result<Account> register(@Valid @RequestBody Registration input) {
        return Result.ok(accounts.register(input));
    }

    @Operation(summary = "登录并获取令牌")
    @PostMapping(value = "/login", consumes = "application/json")
    Result<Session> login(@Valid @RequestBody Login input) {
        return Result.ok(accounts.login(input));
    }
}
