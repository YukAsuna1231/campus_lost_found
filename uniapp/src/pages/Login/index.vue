<template>
	<view class="login-container">
		<view class="page-header">
			<text class="page-title">欢迎回来</text>
			<text class="page-desc">输入账号、密码和验证码后即可进入小区寻物平台</text>
		</view>

		<view class="form-card">
			<view class="input-group">
				<text class="input-label">账号</text>
				<uv-input
					v-model="formLogin.username"
					placeholder="请输入账号"
					class="custom-input"
					placeholderClass="input-placeholder"
					border="none"
				></uv-input>
			</view>

			<view class="input-divider"></view>

			<view class="input-group">
				<text class="input-label">密码</text>
				<view class="password-row">
					<uv-input
						v-model="formLogin.password"
						type="password"
						placeholder="请输入密码"
						class="custom-input"
						placeholderClass="input-placeholder"
						border="none"
					></uv-input>
				</view>
			</view>

			<view class="input-divider"></view>

			<view class="input-group">
				<text class="input-label">验证码</text>
				<view class="captcha-row">
					<uv-input
						v-model="formLogin.captcha"
						placeholder="请输入验证码"
						class="custom-input"
						placeholderClass="input-placeholder"
						border="none"
					></uv-input>
					<view class="captcha-image" @click="GetVerificationCode">
						<text class="captcha-text" v-if="codeBase64 == ''">获取验证码</text>
						<image class="captcha-img" :src="codeBase64" v-else mode="aspectFill"></image>
					</view>
				</view>
			</view>
		</view>

		<view class="btn-wrapper">
			<uv-button
				type="primary"
				shape="circle"
				text="登 录"
				@click="Login"
				class="login-btn"
				customStyle="background: linear-gradient(135deg, #7ec9f5 0%, #71d8c3 100%); color: #ffffff; height: 54px; font-size: 16px; font-weight: 700; letter-spacing: 2px; text-transform: uppercase; border: none;"
			></uv-button>
		</view>

		<view class="register-link">
			<text class="link-text">还没有账号?</text>
			<text class="link-action" @click="GoRegister">立即注册</text>
		</view>

		<uv-notify ref="notifyRef"></uv-notify>
	</view>
</template>

<script setup>
import { useStore } from "@/store";
import { reactive, ref } from "vue";

const useState = useStore();
const formLogin = reactive({
	username: "",
	password: "",
	captcha: "",
});
const formLoginClear = reactive({
	username: "",
	password: "",
	captcha: "",
});
const verificationCodeData = reactive({});
const codeBase64 = ref("");
const notifyRef = ref();
const rememberMe = ref(false);

const GetVerificationCode = async () => {
	try {
		const resultObj = await useState.GetCodeImage();
		Object.assign(verificationCodeData, resultObj);
		codeBase64.value = `data:image/jpeg;base64,${resultObj.img}`;
	} catch (error) {
		notifyRef.value?.error("获取验证码失败，请重试！");
	}
};

const Login = async () => {
	if (formLogin.username == "") return notifyRef.value?.error("请输入账号！");
	if (formLogin.password == "") return notifyRef.value?.error("请输入密码！");
	if (formLogin.captcha == "") return notifyRef.value?.error("请输入验证码！");
	if (codeBase64.value == "") return notifyRef.value?.error("请先获取验证码！");

	const obj = Object.assign(formLogin, {
		key: verificationCodeData?.uuid,
		remember: rememberMe.value,
	});

	try {
		const resultFlag = await useState.Login(obj);
		if (resultFlag === true) {
			uni.switchTab({
				url: "/pages/Index/index",
			});
			Object.assign(formLogin, formLoginClear);
			codeBase64.value = "";
			notifyRef.value?.success("登录成功！");
		} else {
			notifyRef.value?.error(`${resultFlag}!`);
		}
	} catch (error) {
		notifyRef.value?.error("登录失败，请重试！");
	}
};

const GoRegister = () => {
	uni.navigateTo({
		url: "/pages/Register/index",
	});
};
</script>

<style lang="scss" scoped>
$fresh-blue: #7ec9f5;
$fresh-mint: #71d8c3;
$fresh-deep: #225161;
$fresh-line: #d7eef3;

.login-container {
	min-height: 100vh;
	background:
		radial-gradient(circle at top left, rgba(124, 173, 255, 0.28), transparent 34%),
		radial-gradient(circle at top right, rgba(106, 219, 199, 0.22), transparent 28%),
		linear-gradient(180deg, #e6f5ff 0%, #f0fbff 28%, #f7fffd 100%);
	padding: 80px 24px 40px;
	box-sizing: border-box;
	display: flex;
	flex-direction: column;
	position: relative;
}

.page-header {
	margin-bottom: 50px;
	text-align: center;
	position: relative;
}

.page-header::after {
	content: '';
	position: absolute;
	bottom: -20px;
	left: 50%;
	transform: translateX(-50%);
	width: 60px;
	height: 3px;
	background: linear-gradient(90deg, $fresh-blue 0%, $fresh-mint 100%);
	border-radius: 999px;
}

.page-title {
	display: block;
	font-size: 36px;
	font-weight: 700;
	color: $fresh-deep;
	margin-bottom: 12px;
	letter-spacing: 3px;
}

.page-desc {
	display: block;
	font-size: 14px;
	color: #6f8f9c;
}

.form-card {
	background-color: rgba(255, 255, 255, 0.94);
	border-radius: 28px;
	padding: 36px 28px;
	box-shadow: 0 18px 44px rgba(99, 154, 174, 0.12);
	margin-bottom: 32px;
	border: 1px solid rgba(255, 255, 255, 0.88);
	backdrop-filter: blur(14px);
}

.input-group {
	padding: 14px 0;
}

.input-label {
	display: block;
	font-size: 13px;
	color: $fresh-deep;
	margin-bottom: 10px;
	font-weight: 700;
	text-transform: uppercase;
	letter-spacing: 1.5px;
}

.password-row,
.captcha-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.password-row :deep(.uv-input),
.captcha-row :deep(.uv-input),
:deep(.uv-input) {
	background: #f4fbfc !important;
	padding: 14px 18px !important;
	height: 50px;
	border-radius: 18px !important;
	border: 1px solid $fresh-line !important;
	transition: all 0.3s ease;
}

.password-row :deep(.uv-input),
.captcha-row :deep(.uv-input) {
	flex: 1;
}

.password-row :deep(.uv-input):focus-within,
.captcha-row :deep(.uv-input):focus-within,
:deep(.uv-input):focus-within {
	background: #ffffff !important;
	border-color: $fresh-blue !important;
	box-shadow: 0 0 0 3px rgba(126, 201, 245, 0.16);
}

.captcha-image {
	width: 110px;
	height: 50px;
	background: linear-gradient(135deg, $fresh-blue 0%, $fresh-mint 100%);
	border: 1px solid rgba(255, 255, 255, 0.82);
	border-radius: 18px;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-left: 12px;
	flex-shrink: 0;
	cursor: pointer;
	transition: all 0.3s ease;
}

.captcha-image:active {
	transform: scale(0.95);
}

.captcha-text {
	font-size: 11px;
	color: #ffffff;
	font-weight: 700;
	letter-spacing: 1px;
	text-transform: uppercase;
}

.captcha-img {
	width: 100%;
	height: 100%;
	border-radius: 18px;
}

:deep(.uv-input__content) {
	font-size: 15px;
	color: #374151;
}

:deep(.input-placeholder) {
	color: #9ca3af;
	font-size: 14px;
}

.input-divider {
	height: 1px;
	background: linear-gradient(90deg, transparent, #d7eef3, transparent);
	margin: 12px 0;
}

.btn-wrapper {
	padding: 0 16px;
	margin-bottom: 40px;
}

.login-btn {
	box-shadow: 0 12px 28px rgba(87, 174, 197, 0.24);
	transition: all 0.3s ease;
}

.login-btn:active {
	transform: translateY(2px);
	box-shadow: 0 6px 16px rgba(87, 174, 197, 0.2);
}

.register-link {
	text-align: center;
	margin-top: auto;
	padding: 20px;
	border-top: 1px solid #dff0f3;
}

.link-text {
	display: block;
	font-size: 13px;
	color: #6f8f9c;
	margin-bottom: 8px;
}

.link-action {
	font-size: 15px;
	color: $fresh-deep;
	font-weight: 700;
	letter-spacing: 1px;
	text-transform: uppercase;
}
</style>
