
import { defineStore } from "pinia";
import { POST } from "@/utils/axios";
import { useradminPath } from "@/utils/const/reqUrlPath";            
import roleNameRoutes from "@/utils/const/routerConst";
import router from "@/router";
import { socket } from "@/utils/socket";
import { SmileOutlined } from "@ant-design/icons-vue";
import { notification } from "ant-design-vue";
import { h } from "vue";
import dayjs from "dayjs";
const rootModules = import.meta.glob("../../views/**/index.vue");
export const useStore = defineStore('router', {
    state: () => ({
        userUrl: {
            0:useradminPath
        },
        userName: {
            0: "管理员"
        },
        messagesObj: {}
    }),
    getters: {
        gettersRouter() {
            return roleNameRoutes;
        }
    },
    actions: {
        // 获取ReqUrl
        GetReqUrl() {
            return this.userUrl[this.$state.role];
        },
        // 配置路由
        async ConfigRouter(infoData = undefined) {
            const role = infoData?.role ?? this.$state.role;
            const reqUrl = this.$state.userUrl[role];
            if (role == undefined || !reqUrl || !this.gettersRouter[reqUrl]) return false;
            const resultArr = this.gettersRouter[reqUrl].map((i) => {
                return {
                    path: i.path,
                    name: i.name,
                    meta: i.meta,
                    icon: i.icon,
                    component: rootModules[`../../views/${i.name}/index.vue`],
                };
            });
            this.routes = [].concat(resultArr);
            return this.DisRoutesData(resultArr);
        },
        async DisRoutesData(arr) {
            const promiseArr = [];
            arr.forEach((i) => {
                let newPro = new Promise((resolve) => {
                    if (!router.hasRoute(i.name)) {
                        router.addRoute("Home", i);
                    }
                    resolve(true);
                    setTimeout(() => {
                        resolve(router.hasRoute(i.name));
                    }, 0);
                });
                promiseArr.push(newPro);
            });
            const result = await Promise.all(promiseArr);
            const flag = result.some((i) => i == false);
            return !flag;
        },
        // 设置用户的信息
        SetUserInfo(state) {
            this.$patch(state);
            sessionStorage.token = state != undefined ? state.token : sessionStorage.token;
        },
        // 重置用户信息
        ResetUserInfo() {
            sessionStorage.clear();
        },
        // 登录
        async Login(userInfo) {
            const { role } = userInfo;
            const { code, msg, data } = await POST(`/${this.$state.userUrl[role]}/login`, userInfo);
            if(code != 0) return msg;
            const mergedUserInfo = {
                ...data,
                role,
            };
            this.SetUserInfo(mergedUserInfo);
            await this.ConfigRouter(mergedUserInfo);
            return true;
        },
        // 注册
        async Register(userInfo) {
            const { role, username, password } = userInfo;
            if (!username || !password) return "用户名或密码不能为空";
            const { code, msg, data } = await POST(`/${this.$state.userUrl[role]}/register`, userInfo);
            if(code != 0) return msg;
            this.SetUserInfo(data);
            return true;
        },
        // 是否登录
        async IsLogin() {
            const { code, msg, data} = await POST('/auth/isAdminLogin');
            if (code == 500) {
                return false;
            }
            if (data == "当前会话是否登录：false") {
                return false;
            }
            const reqUrl = this.$state.userUrl[0];
            const sessionRes = await POST(`/${reqUrl}/session`);
            if (sessionRes?.code != 0 || !sessionRes?.data) {
                return false;
            }
            const mergedUserInfo = {
                ...sessionRes.data,
                role: sessionRes.data.role ?? this.$state.role ?? 0,
            };
            this.SetUserInfo(mergedUserInfo);
            await this.ConfigRouter(mergedUserInfo);
            return true;
        },
        // 登出
        async LoginOut() {
            sessionStorage.removeItem('behind');
            const { code } = await POST('/auth/logout');
            if (code != 0) return false;
            this.ResetUserInfo();
            return true;
        },
        // 获取历史聊天记录
        GetHistoryMessageList(type, count, toId, ref = undefined) {
            this.scrollRef = ref;
            const date = new Date();
            POST('/message/load', {
                type,
                count,
                toId,
                updateTime: dayjs(date).format('YYYY-MM-DD HH:mm:ss'),
            })
            .then((res) => {
                if (res.code == 0) {
                    this.messagesObj["user" + toId] = res.data;
                    return true;
                }
            })
            .then((res) => {
                if (res) ref.value.scrollTop = ref.value.scrollHeight;
            });
        },
        // 设置在线
        OnlineSocket(userid) {
            socket.online(userid);
        },
        // 发送
        // SendSocket(fromId, toId, avatarurl, name, contentType, content) {
        //     const date = new Date();
        //     const new_message = {
        //         fromId,
        //         toId,
        //         avatarurl,
        //         name,
        //         ws_type: 3,
        //         contentType,
        //         updateTime: date.toLocaleString().split("/").join("-"),
        //         content,
        //     };
        //     // 更新消息
        //     this.messagesObj["user" + toId].push(new_message);
        //     socket.send(new_message, () => { });
        // },
        SendSocket(fromId, toId, avatarurl, name, contentType, content, wsType = 3, url = undefined, size = undefined) {
            let date = new Date();
            let new_message = {
                fromId,
                toId,
                avatarurl,
                name,
                ws_type: wsType,
                contentType,
                updateTime: dayjs(date).format('YYYY-MM-DD HH:mm:ss'),
                content,
                url: url,
                size,
            };
            // 更新消息
            this.messagesObj['user' + toId].push(new_message);
            socket.send(new_message, () => {});
        },
        // 通知用户
        NotifyUserSocket(notifyUserObj = undefined){
            const { id, type,  content } = notifyUserObj;
            if(type == 'all') {
                const notifyMessage = {
                fromId: "1", 
                content: content, 
                ws_type: 4,
                }
                socket.send(notifyMessage, () => { });
            } else {
                const notifyMessage = {
                toId: id,
                fromId: "1", 
                content: content, 
                ws_type: 4,
                }
                socket.send(notifyMessage, () => { });
            }
        },
        // 处理接收聊天
        DisService(message) {
            const { data } = message;
            const dataObj = JSON.parse(data);
            if (dataObj.fromId === this.$state.userid) return;
            new Promise((resolve) => {
                this.messagesObj["user" + dataObj.fromId].push(dataObj);
                notification.open({
                    message: () => `你有一条来自用户${ dataObj.name } 的消息`,
                    description: () => `${ dataObj.content } `,
                    icon: () => h(SmileOutlined, { style: "color: #108ee9" }),
                });
                resolve(true);
            }).then((res) => {
                if (res) this.scrollRef.scrollTop = this.scrollRef.scrollHeight;
            });
        },
    },
    persist: {
        enabled: true,
        key: "behind",
        storage: sessionStorage,
    },
});


        
