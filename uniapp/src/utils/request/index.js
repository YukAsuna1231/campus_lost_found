import { BASE_URL } from "../config/index";
import { getStoredUserProfile } from "../userProfile";
import RequestManager from "./requestManager.js";

const manager = new RequestManager();

const baseRequest = async (url, method, data = {}, loading = true) => {
  let requestId = manager.generateId(method, url, data);
  if (!requestId) return false;

  const header = {};
  header.Authorization = uni.getStorageSync("token");
  if (url.lastIndexOf("save") !== -1) {
    const { userid, name, username } = getStoredUserProfile();
    Object.assign(data, {
      userid,
      username: name || username,
    });
  }
  return new Promise((reslove, reject) => {
    loading && uni.showLoading({ title: "loading" });
    uni.request({
      url: BASE_URL + url,
      method: method || "GET",
      header,
      timeout: 10000,
      data: data || {},
      complete: () => {
        uni.hideLoading();
        manager.deleteById(requestId);
      },
      success: (successData) => {
        const setCookies =
          successData?.data?.data?.token || uni.getStorageSync("token");
        uni.setStorageSync("token", setCookies);
        const res = successData.data;
        reslove(res);
      },
      fail: (msg) => {
        reject(msg);
      },
    });
  });
};

const request = {};

["options", "get", "post", "put", "head", "delete", "trace", "connect"].forEach(
  (method) => {
    request[method] = (api, data, loading) =>
      baseRequest(api, method, data, loading);
  }
);

export default request;
