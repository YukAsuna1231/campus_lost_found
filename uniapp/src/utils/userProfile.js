import { DisposeImageUrl } from "@/utils/func";

export const getStoredUserProfile = () => {
	const rawUser = uni.getStorageSync("user");
	if (!rawUser) return {};
	if (typeof rawUser === "string") {
		try {
			return JSON.parse(rawUser);
		} catch (error) {
			console.warn("failed to parse stored user profile", error);
			return {};
		}
	}
	if (typeof rawUser === "object") {
		return rawUser;
	}
	return {};
};

export const normalizeAvatarUrl = (avatar) => {
	if (!avatar) return "";
	if (Array.isArray(avatar)) {
		const first = avatar[0] || {};
		return DisposeImageUrl(first.thumb || first.url || "");
	}
	if (typeof avatar === "object") {
		return DisposeImageUrl(avatar.thumb || avatar.url || "");
	}
	return DisposeImageUrl(String(avatar));
};

export const syncUserProfile = (store, profile = {}) => {
	const nextProfile = {
		...getStoredUserProfile(),
		...store.$state,
		...profile,
	};
	store.SetUserInfo(nextProfile);
	uni.setStorageSync("user", JSON.stringify(nextProfile));
	return nextProfile;
};

export const emitUserProfileUpdated = (profile = {}) => {
	uni.$emit("updateData", { ...profile });
};
