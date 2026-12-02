package org.twiglau.lease.web.app.controller.login;


import io.swagger.v3.oas.annotations.Parameter;
import org.twiglau.lease.result.Result;
import org.twiglau.lease.web.app.service.ILoginService;
import org.twiglau.lease.web.app.vo.user.LoginVo;
import org.twiglau.lease.web.app.vo.user.UserInfoVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 登录管理
 * </p>
 *
 * @author zjw
 * @since 2024-06-05
 */
@Tag(name = "登录管理")
@RestController
@RequestMapping("/app/")
@RequiredArgsConstructor
public class LoginController {

    private final ILoginService loginService;

    @GetMapping("login/getCode")
    @Operation(summary = "获取短信验证码")
    public Result<String> getCode(@RequestParam String phone) {
        String code = loginService.getSMSCode(phone);
        return Result.ok(code);
    }

    @PostMapping("login")
    @Operation(summary = "登录")
    public Result<String> login(@RequestBody LoginVo loginVo) {
        String token = loginService.login(loginVo);
        return Result.ok(token);
    }

    @GetMapping("info")
    @Operation(summary = "获取登录用户信息")
    public Result<UserInfoVo> info(
            @Parameter(description = "头部token", required = true)
            @RequestHeader("access-token")  String token
    ) {
        UserInfoVo userInfoVo = loginService.info();
        return Result.ok(userInfoVo);
    }
}

