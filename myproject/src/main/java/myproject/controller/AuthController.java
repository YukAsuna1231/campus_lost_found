package myproject.controller;

import cn.dev33.satoken.stp.StpUtil;
import lombok.AllArgsConstructor;
import myproject.common.utils.GloabUtils;
import myproject.common.utils.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("auth")
@RestController
@AllArgsConstructor
public class AuthController {
	@RequestMapping("/isLogin")
	public Result<String> isLogin() {
		return Result.ok("当前会话是否登录：" + StpUtil.isLogin());
	}

	@RequestMapping("/isAdminLogin")
	public Result<String> isAdminLogin() {
		if (StpUtil.isLogin()) {
			if (!GloabUtils.isAdmin()) {
				StpUtil.logout();
			}
		}
		return Result.ok("当前会话是否登录：" + StpUtil.isLogin());
	}

	/**
	 * 退出
	 */
	@PostMapping(value = "logout")
	public Result logout() {
		if (StpUtil.isLogin()) {
			StpUtil.logout();
		}
		return Result.ok("退出成功");
	}
}
