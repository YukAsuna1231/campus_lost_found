<template>
    <div class="Google-Login">
        <div class="particles-container">
            <div class="g-particle" v-for="i in 30" :key="i" :style="getParticleStyle(i)"></div>
        </div>

        <div class="login-wrapper">
            <div class="login-card">
                <div class="logo-area">
                    <!-- <span class="g-logo">
                        <span class="g-blue">G</span>
                        <span class="g-red">o</span>
                        <span class="g-yellow">o</span>
                        <span class="g-blue">g</span>
                        <span class="g-green">l</span>
                        <span class="g-red">e</span>
                    </span> -->
                    <h2 class="app-title">{{ title }}</h2>
                    <p class="sub-text">使用您的账号登录</p>
                </div>

                <a-form :model="userInfo" name="basic" autocomplete="off" @finish="OnSubmit" class="material-form">
                    <div class="form-item-group">
                        <a-form-item name="username" :rules="[{ required: true, message: '请输入账号' }]">
                            <div class="material-input-wrapper">
                                <a-input v-model:value="userInfo.username" class="material-input" :bordered="false" />
                                <span class="floating-label" :class="{ active: userInfo.username }">账号 / 邮箱</span>
                                <div class="focus-line"></div>
                            </div>
                        </a-form-item>
                    </div>

                    <div class="form-item-group">
                        <a-form-item name="password" :rules="[{ required: true, message: '请输入密码' }]">
                            <div class="material-input-wrapper">
                                <a-input-password v-model:value="userInfo.password" class="material-input" :bordered="false" />
                                <span class="floating-label" :class="{ active: userInfo.password }">输入密码</span>
                                <div class="focus-line"></div>
                            </div>
                        </a-form-item>
                    </div>

                    <div class="action-row">
                        <!-- <a-button type="link" @click="SendEmail" v-if="!toggleFlag" class="forget-btn"> 忘记密码? </a-button> -->
                    </div>

                    <div class="footer-row">
                        <div class="create-account">
                            <!-- <a-button type="link" class="create-btn">创建账号</a-button> -->
                        </div>
                        <div class="submit-wrapper">
                            <a-button type="primary" html-type="submit" class="next-btn" :loading="loading"> 下一步 </a-button>
                        </div>
                    </div>
                </a-form>
            </div>

            <div class="language-footer">
                <span>简体中文</span>
                <div class="footer-links">
                    <span>帮助</span>
                    <span>隐私权</span>
                    <span>条款</span>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, reactive } from 'vue';
import { POST } from '@/utils/axios';
import { useRouter } from 'vue-router';
import { useStore } from '@/store';
import { message } from 'ant-design-vue';

let useState = useStore();
const router = useRouter();
let title = import.meta.env.VITE_WEB_TITLE || '系统登录';
const loading = ref(false);

const userInfo = reactive({
    username: '',
    password: '',
    captcha: '',
    role: '0',
});

const toggleFlag = ref(false);

const getParticleStyle = () => {
    const colors = ['#4285F4', '#DB4437', '#F4B400', '#0F9D58'];
    const color = colors[Math.floor(Math.random() * colors.length)];
    const size = Math.random() * 20 + 10;
    const duration = Math.random() * 20 + 10;
    const left = Math.random() * 100;

    return {
        width: size + 'px',
        height: size + 'px',
        background: color,
        left: left + '%',
        opacity: 0.1 + Math.random() * 0.1,
        animationDuration: duration + 's',
        animationDelay: Math.random() * 5 + 's',
    };
};

// 发送邮箱
const SendEmail = async () => {
    if (userInfo.username == '') return message.error({ content: `账号不能为空!` });
    const { code, msg } = await POST(`/admin/sendEmail`, {
        username: userInfo.username,
    });
    if (code != 0) return message.error({ content: `${msg}!` });
    message.success({ content: `发送成功，请到邮箱查看!` });
};
// 重置密码
const ResetSubmit = async () => {
    const { code, msg, data } = await POST(`/admin/resetPass`, {
        username: userInfo.username,
        captcha: userInfo.captcha,
    });
    if (code != 0) return message.error(msg);
    message.success(data, 10);
};
const OnSubmit = async () => {
    const resultFlag = await useState.Login(userInfo);
    if (resultFlag === true) {
        message.success({ content: '登录成功!' });
        router.replace('/personalCenter');
    } else {
        message.error({ content: `${resultFlag}!` });
    }
};
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500&display=swap');

.Google-Login {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 100vh;
    background-color: #f0f2f5;
    font-family: 'Roboto', arial, sans-serif;
    position: relative;
    overflow: hidden;
}

.particles-container {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    pointer-events: none;
    z-index: 0;
}

.g-particle {
    position: absolute;
    border-radius: 50%;
    bottom: -50px;
    animation: floatUp linear infinite;
}

@keyframes floatUp {
    0% {
        transform: translateY(0) scale(0.8);
        opacity: 0;
    }
    20% {
        opacity: 0.2;
    }
    80% {
        opacity: 0.2;
    }
    100% {
        transform: translateY(-110vh) scale(1.2);
        opacity: 0;
    }
}

.login-wrapper {
    position: relative;
    z-index: 10;
    display: flex;
    flex-direction: column;
    align-items: center;
    width: 100%;
    max-width: 450px;
    padding: 16px;
}

.login-card {
    background: #fff;
    border-radius: 8px;
    padding: 48px 40px 36px;
    width: 100%;
    border: 1px solid #dadce0;
    box-shadow: none;
    transition: box-shadow 0.2s;
}

@media (max-width: 600px) {
    .login-card {
        border: none;
        background: transparent;
        padding: 24px;
    }
    .Google-Login {
        background: #fff;
        align-items: flex-start;
    }
}

.logo-area {
    text-align: center;
    margin-bottom: 40px;
}

.g-logo {
    font-size: 24px;
    font-weight: bold;
    letter-spacing: -0.5px;
    display: inline-block;
    margin-bottom: 16px;
}

.g-blue {
    color: #4285f4;
}
.g-red {
    color: #db4437;
}
.g-yellow {
    color: #f4b400;
}
.g-green {
    color: #0f9d58;
}

.app-title {
    color: #202124;
    font-size: 24px;
    font-weight: 400;
    margin: 0 0 8px;
    line-height: 1.3333;
}

.sub-text {
    color: #202124;
    font-size: 16px;
    margin: 0;
    letter-spacing: 0.1px;
}

.material-form {
    width: 100%;
}

.form-item-group {
    margin-bottom: 24px;
}

.material-input-wrapper {
    position: relative;
    background: #fff;
    border: 1px solid #dadce0;
    border-radius: 4px;
    height: 56px;
    display: flex;
    align-items: center;
    padding: 0 13px;
    transition: border-color 0.2s;
}

.material-input-wrapper:focus-within {
    border-color: #1a73e8;
    box-shadow: inset 0 0 0 1px #1a73e8;
}

.material-input {
    width: 100%;
    height: 100%;
    padding: 13px 0 0 !important;
    font-size: 16px;
    color: #202124;
    background: transparent !important;
    z-index: 2;
}

.material-input:focus {
    box-shadow: none;
}

:deep(.ant-input-password) {
    width: 100%;
    height: 100%;
    background: transparent !important;
    padding: 13px 0 0 !important;
}
:deep(.ant-input-password input) {
    font-size: 16px;
    color: #202124;
    background: transparent !important;
}

.floating-label {
    position: absolute;
    left: 13px;
    top: 18px;
    font-size: 16px;
    color: #5f6368;
    pointer-events: none;
    transition: 0.2s ease all;
    background: #fff;
    padding: 0 4px;
    z-index: 1;
}

.material-input-wrapper:focus-within .floating-label,
.floating-label.active {
    top: -10px;
    font-size: 12px;
    color: #1a73e8;
    font-weight: 500;
}

.material-input-wrapper:focus-within .floating-label {
    color: #1a73e8;
}

.action-row {
    margin-bottom: 40px;
}

.forget-btn {
    color: #1a73e8;
    font-weight: 500;
    padding: 0;
    font-size: 14px;
    border-radius: 4px;
}

.forget-btn:hover {
    background: #f6fafe;
    color: #174ea6;
}

.footer-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 20px;
}

.create-btn {
    color: #1a73e8;
    font-weight: 500;
    font-size: 14px;
    padding: 0;
}

.create-btn:hover {
    background: #f6fafe;
    color: #174ea6;
}

.next-btn {
    background-color: #1a73e8;
    border-color: #1a73e8;
    color: #fff;
    height: 36px;
    padding: 0 24px;
    font-weight: 500;
    border-radius: 4px;
    font-size: 14px;
    box-shadow: none;
}

.next-btn:hover {
    background-color: #1b66c9;
    border-color: #1b66c9;
    box-shadow:
        0 1px 2px 0 rgba(60, 64, 67, 0.3),
        0 1px 3px 1px rgba(60, 64, 67, 0.15);
}

.language-footer {
    margin-top: 24px;
    width: 100%;
    display: flex;
    justify-content: space-between;
    font-size: 12px;
    color: #5f6368;
}

.footer-links {
    display: flex;
    gap: 24px;
}

.footer-links span {
    cursor: pointer;
}
</style>
