import { defineStore } from "pinia";
import { userPath } from "@/utils/const/reqPath.js";
import request from "@/utils/request";

export const useStore = defineStore("user", {
  state: () => ({
    onlineServiceIsShow: false, // 在线客服弹框是否显示
    messagesObj: {},
  }),
  actions: {
    // 设置用户的信息
    SetUserInfo(state) {
      this.$patch(state);
    },
    // 重置用户信息
    ResetUserInfo() {
      uni.clearStorage();
      this.onlineServiceIsShow = false;
    },
    // 获取验证码
    async GetCodeImage() {
      let resultRes = await request.post(`/captchaImage`);
      if (resultRes.code == 0) return resultRes.data;
      else message.error("获取验证码失败");
    },
    // 是否登录
    async IsLogin() {
      const resultRes = await request.post(`/auth/isLogin`, {});
      if (resultRes.code == 500) {
        this.ResetUserInfo();
        return false;
      }
      return true;
    },
    // 登出
    async LoginOut() {
      let resultRes = null;
      try {
        resultRes = await request.post(`/auth/logout`, {});
      } catch (error) {
        this.onlineServiceIsShow = false;
      }
      this.ResetUserInfo();
      return resultRes?.code !== 500;
    },
    // 登录
    async Login(formModel) {
      const resultRes = await request.post(`/${userPath}/login`, formModel);
      if (resultRes.code == 0) {
        this.SetUserInfo(resultRes.data);
        return true;
      } else return resultRes.msg;
    },
    // 注册
    async Register(formModel) {
      let resultRes = await request.post(`/${userPath}/register`, formModel);
      if (resultRes.code == 0) return true;
      else return resultRes.msg;
    },
  },
  unistorage: true, // 开启后对 state 的数据读写都将持久化
});
