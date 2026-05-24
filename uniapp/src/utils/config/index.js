const DEFAULT_HTTP_BASE_URL = 'http://127.0.0.1:7003';
const DEFAULT_WS_BASE_URL = '127.0.0.1:10086';

const HTTP_STORAGE_KEY = 'api_base_url';
const WS_STORAGE_KEY = 'ws_base_url';

const normalizeHttpUrl = (url = '') => String(url || '').trim().replace(/\/+$/, '');
const normalizeWsUrl = (url = '') =>
	String(url || '')
		.trim()
		.replace(/^wss?:\/\//, '')
		.replace(/\/+$/, '');

const safeGetStorageSync = (key) => {
	try {
		return uni.getStorageSync(key);
	} catch (error) {
		return '';
	}
};

export const getBaseUrl = () => {
	const runtimeUrl = normalizeHttpUrl(safeGetStorageSync(HTTP_STORAGE_KEY));
	return runtimeUrl || DEFAULT_HTTP_BASE_URL;
};

export const getWsBaseUrl = () => {
	const runtimeUrl = normalizeWsUrl(safeGetStorageSync(WS_STORAGE_KEY));
	if (runtimeUrl) {
		return runtimeUrl;
	}
	const httpUrl = getBaseUrl();
	const matched = httpUrl.match(/^https?:\/\/([^/:]+)(?::(\d+))?$/i);
	if (matched) {
		return `${matched[1]}:10086`;
	}
	return DEFAULT_WS_BASE_URL;
};

export const setBaseUrl = (url) => {
	const nextUrl = normalizeHttpUrl(url);
	if (!nextUrl) return;
	uni.setStorageSync(HTTP_STORAGE_KEY, nextUrl);
};

export const setWsBaseUrl = (url) => {
	const nextUrl = normalizeWsUrl(url);
	if (!nextUrl) return;
	uni.setStorageSync(WS_STORAGE_KEY, nextUrl);
};

export const resetApiConfig = () => {
	uni.removeStorageSync(HTTP_STORAGE_KEY);
	uni.removeStorageSync(WS_STORAGE_KEY);
};

export const BASE_URL = getBaseUrl();
export const WS_BASE_URL = getWsBaseUrl();
