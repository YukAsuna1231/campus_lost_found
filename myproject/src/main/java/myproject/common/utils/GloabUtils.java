package myproject.common.utils;

import cn.dev33.satoken.stp.StpUtil;
import myproject.constants.Constants;

public class GloabUtils {

	public static final int ROLE_ADMIN_LIMIT = 10;
	public static final String ROLE_ADMIN = "ADMIN";

	public static TokenEntity getUserInfo() {
		return (TokenEntity) StpUtil.getSession().get(Constants.CURRENT_USER);
	}

	public static Long getUserId() {
		TokenEntity tokenEntity = (TokenEntity) StpUtil.getSession().get(Constants.CURRENT_USER);
		if (tokenEntity != null) {
			return tokenEntity.getUserid();
		}
		return 1L;
	}

	public static boolean isAdmin() {
		return hasAdminRole(getUserInfo());
	}

	public static boolean isNotAdmin() {
		return !hasAdminRole(getUserInfo());
	}

	private static boolean hasAdminRole(TokenEntity tokenEntity) {
		if (tokenEntity == null || tokenEntity.getRole() == null) {
			return false;
		}
		String role = tokenEntity.getRole().trim();
		if (role.isEmpty()) {
			return false;
		}
		if (ROLE_ADMIN.equalsIgnoreCase(role)) {
			return true;
		}
		try {
			return Integer.parseInt(role) < ROLE_ADMIN_LIMIT;
		} catch (NumberFormatException e) {
			return false;
		}
	}
}
