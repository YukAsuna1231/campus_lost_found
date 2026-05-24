import { useStore } from "@/store";

const socket = {
    ws: null,
    ws_url: null,

    init: () => {
        socket.close();
        const url =
            import.meta.env.VITE_STOCKET_BASE_URL !== undefined
                ? import.meta.env.VITE_STOCKET_BASE_URL
                : "127.0.0.1:10086";
        socket.ws_url = `ws://${url}`;
        if (!window.WebSocket) {
            window.WebSocket = window.MozWebSocket;
        }
        socket.ws = new WebSocket(socket.ws_url);
        socket.ws.onmessage = (message) => {
            socket.receive(message);
        };
        socket.ws.onclose = () => {};
        socket.ws.onopen = () => {};
        socket.ws.onerror = () => {};
    },

    /**
     * 发送消息
     */
    send: (data, callback = null) => {
        if (socket.ws.readyState === socket.ws.OPEN) {
            socket.ws.send(JSON.stringify(data));
            if (callback) {
                callback();
            }
        } else if (socket.ws.readyState === socket.ws.CONNECTING) {
            setTimeout(() => {
                socket.send(data, callback);
            }, 1000);
        } else {
            socket.init();
            setTimeout(() => {
                socket.send(data, callback);
            }, 1000);
        }
    },

    receive: (message) => {
        const useState = useStore();
        useState.DisService(message);
    },

    /**
     * 关闭连接
     */
    close: () => {
        if (socket.ws) {
            socket.ws.close();
        }
    },

    /**
     * 重新连接
     */
    reconnect: () => {
        if (socket.ws) {
            socket.close();
        }
        socket.init();
    },

    /**
     * 用户上线
     * @param {*} id
     */
    online: (id) => {
        socket.init();
        socket.send({
            id,
            ws_type: 1,
        });
    },
};

export { socket };
