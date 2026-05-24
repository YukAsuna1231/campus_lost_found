import { WS_BASE_URL } from "../config/index.js";

const interval = 5000;
const maxReconnectMaxTime = 5;

export default class WS {
    constructor(options) {
        this.options = options;
        this.socketTask = null;
        this.normalCloseFlag = false;
        this.reconnectTime = 1;
        this.reconnectTimer = null;
        this.heartTimer = null;

        this.initWS();

        this.close = () => {
            this.normalCloseFlag = true;
            this.socketTask.close();
            clearInterval(this.heartTimer);
            clearTimeout(this.reconnectTimer);
        };
    }

    initWS() {
        const url = /^wss?:\/\//i.test(WS_BASE_URL) ? WS_BASE_URL : "ws://" + WS_BASE_URL;
        this.socketTask = uni.connectSocket({
            url,
            success() {},
        });
        this.watchWS();
    }

    watchWS() {
        this.socketTask.onOpen(() => {
            this.options.onConnected();
            this.reconnectTime = 1;
            this.onHeartBeat();
            this.onMessage();
            uni.hideLoading();
        });

        this.socketTask.onError(() => {
            this.socketTask.close();
        });

        this.socketTask.onClose((res) => {
            if (!this.normalCloseFlag) {
                this.onDisconnected(res);
            }
        });
    }

    onSend(data) {
        this.socketTask.send({
            data: JSON.stringify(data),
            success() {},
        });
    }

    onMessage() {
        this.socketTask.onMessage((res) => {
            if (res.data) {
                this.options.onMessage(JSON.parse(res.data));
            }
        });
    }

    onDisconnected(res) {
        clearInterval(this.heartTimer);
        uni.showLoading({
            title: "消息重连中...",
        });
        this.onReconnect();
    }

    onReconnect() {
        clearTimeout(this.reconnectTimer);
        if (this.reconnectTime < maxReconnectMaxTime) {
            this.reconnectTimer = setTimeout(() => {
                this.initWS();
                this.reconnectTime++;
            }, interval);
        } else {
            uni.showModal({
                title: "温馨提示",
                content: "服务器暂时不可用，请返回聊天列表后重试。",
                showCancel: false,
                confirmText: "我知道了",
                success: () => {
                    uni.navigateBack();
                },
            });
        }
    }

    onHeartBeat() {
        this.heartTimer = setInterval(() => {
            this.socketTask.send({
                data: JSON.stringify({
                    id: this.options.data.userid,
                    ws_type: 1,
                }),
                success() {},
            });
        }, interval);
    }
}
