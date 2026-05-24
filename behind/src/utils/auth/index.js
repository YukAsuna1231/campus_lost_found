const { MODE, VITE_WEB_TITLE, VITE_APP_BASE_URL, VITE_STOCKET_BASE_URL } = import.meta.env;

const normalizeBaseUrl = (url = '') => url.replace(/\/+$/, '');

const getConfiguredBaseUrl = () => {
    const envUrl = MODE === 'development' ? VITE_APP_BASE_URL : window.Glob.VITE_APP_BASE_URL;
    return envUrl && envUrl.trim() ? normalizeBaseUrl(envUrl) : '/api';
}

const getConfiguredWebsocketUrl = () => {
    const envUrl = MODE === 'development' ? VITE_STOCKET_BASE_URL : window.Glob.VITE_STOCKET_BASE_URL;
    if (envUrl && envUrl.trim()) {
        return envUrl;
    }
    if (typeof window === 'undefined') {
        return '';
    }
    const { protocol, hostname } = window.location;
    const wsProtocol = protocol === 'https:' ? 'wss:' : 'ws:';
    return `${wsProtocol}//${hostname}:10086`;
}

/**
 * 获取系统标题
 * @returns {string}
 */
export const GetAppTitle = () =>{
    if (MODE === 'development') {
        return VITE_WEB_TITLE;
    }else {
        return window.Glob.VITE_WEB_TITLE;
    }
}
/**
 * 获取服务端接口连接地址
 * @returns {string}
 */
export const GetAppApiUrl = () =>{
    return getConfiguredBaseUrl();
}
/**
 * 获取websocket连接地址
 * @returns {string}
 */
export const GetAppWebsocketUrl = () =>{
    return getConfiguredWebsocketUrl();
}
/**
 * 设置图片访问地址
 * @param {string} 地址
 * @returns {string}
 */
export const SetImgUrl = (img) =>{
    if(img === undefined || img === null) return '';
    if (img.startsWith('http://') || img.startsWith('https://')) {
        return img;
    }
    return `${getConfiguredBaseUrl()}/${String(img).replace(/^\/+/, '')}`.replace(/([^:]\/)\/+/g, '$1');
}
