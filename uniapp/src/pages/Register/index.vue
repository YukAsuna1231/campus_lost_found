<template>
	<view class="Register">
		<!-- 页面标题 -->
		<view class="page-header">
			<text class="page-title">创建账号</text>
			<text class="page-desc">请填写以下信息完成注册</text>
		</view>

		<!-- 注册表单卡片 -->
		<scroll-view class="form-card-wrapper" scroll-y>
			<view class="form-card">
				<view class="input-row">
					<view class="input-group half">
						<text class="input-label">账号</text>
						<uv-input v-model="formRegister.username" placeholder="请输入账号" class="custom-input"
							placeholderClass="input-placeholder" border="none"></uv-input>
					</view>

					<view class="input-group half">
						<text class="input-label">昵称</text>
						<uv-input v-model="formRegister.name" placeholder="请输入昵称" class="custom-input"
							placeholderClass="input-placeholder" border="none"></uv-input>
					</view>
				</view>

				<view class="input-divider"></view>

				<view class="input-row">
					<view class="input-group half">
						<text class="input-label">密码</text>
						<uv-input v-model="formRegister.password" type="password" placeholder="请输入密码"
							class="custom-input" placeholderClass="input-placeholder" border="none"></uv-input>
					</view>

					<view class="input-group half">
						<text class="input-label">确认密码</text>
						<uv-input v-model="formRegister.configPassword" type="password" placeholder="请再次输入密码"
							class="custom-input" placeholderClass="input-placeholder" border="none"></uv-input>
					</view>
				</view>

				<view class="input-divider"></view>

				<view class="input-row">
					<view class="input-group half">
						<text class="input-label">邮箱</text>
						<uv-input v-model="formRegister.email" placeholder="请输入邮箱" class="custom-input"
							placeholderClass="input-placeholder" border="none"></uv-input>
					</view>

					<view class="input-group half">
						<text class="input-label">手机号</text>
						<uv-input v-model="formRegister.phone" placeholder="请输入手机号" class="custom-input"
							placeholderClass="input-placeholder" border="none"></uv-input>
					</view>
				</view>
			</view>
		</scroll-view>

		<!-- 注册按钮 -->
		<view class="btn-wrapper">
			<uv-button type="primary" shape="circle" text="注 册" @click="Register" class="register-btn"
				customStyle="background-color: #1e3a8a; color: #ffffff; height: 54px; font-size: 16px; font-weight: 700; letter-spacing: 2px; text-transform: uppercase;"></uv-button>
		</view>

		<!-- 登录链接 -->
		<view class="login-link">
			<text class="link-text">已有账号?</text>
			<text class="link-action" @click="goToLogin">立即登录</text>
		</view>

		<!-- 通知组件 -->
		<uv-notify ref="notifyRef"></uv-notify>
	</view>
</template>

<script setup>
import { useStore } from '@/store';
import { reactive, ref } from 'vue';

const useState = useStore();
const formRegister = reactive({
	username: '',
	password: '',
	configPassword: '',
	name: '',
	email: '',
	phone: ''
});
const formRegisterClear = reactive({
	username: '',
	password: '',
	configPassword: '',
	name: '',
	email: '',
	phone: ''
});
const notifyRef = ref();

// 注册函数
const Register = async () => {
	if (formRegister.username == '') return notifyRef.value?.error('请输入账号！');
	if (formRegister.password == '') return notifyRef.value?.error('请输入密码！');
	if (formRegister.configPassword == '') return notifyRef.value?.error('请输入确认密码！');
	if (formRegister.password != formRegister.configPassword) return notifyRef.value?.error('两次密码不一致，请重新输入！');
	if (formRegister.name == '') return notifyRef.value?.error('请输入昵称！');
	const reg = /^([a-zA-Z0-9_-])+@([a-zA-Z0-9_-])+((.[a-zA-Z0-9_-]{2,3}){1,2})$/;
	if (formRegister.email == '') return notifyRef.value?.error('请输入邮箱！');
	if (reg.test(formRegister.email) === false) return notifyRef.value?.error('请输入正确的邮箱！');
	const phoneReg = /^1[3-9]\d{9}$/;
	if (formRegister.phone == '') return notifyRef.value?.error('请输入联系方式！');
	if (phoneReg.test(formRegister.phone) === false) return notifyRef.value?.error('请输入正确的联系方式！');

	const resultFlag = await useState.Register(Object.assign(formRegister, {
		role: 10
	}));

	if (resultFlag === true) {
		uni.navigateBack();
		Object.assign(formRegister, formRegisterClear);
		notifyRef.value?.success(`注册成功！`);
	} else {
		notifyRef.value?.error(`${resultFlag}！`);
	}
};

// 跳转到登录页
const goToLogin = () => {
	uni.navigateTo({
		url: '/pages/Login/index'
	});
};
</script>

<style lang="scss" scoped>
// 学院风格配色
$academy-blue: #1e3a8a;
$academy-gold: #d4af37;
$academy-navy: #1e40af;
$academy-cream: #faf8f0;
$academy-brown: #8b4513;

.Register {
	min-height: 100vh;
	background: linear-gradient(180deg, $academy-cream 0%, #f5f1e8 100%);
	display: flex;
	flex-direction: column;
	position: relative;

	// 学院风装饰条纹
	&::before {
		content: '';
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		height: 8px;
		background: repeating-linear-gradient(90deg,
				$academy-blue,
				$academy-blue 20px,
				$academy-gold 20px,
				$academy-gold 40px);
	}

	// 页面标题
	.page-header {
		margin-top: 80px;
		margin-bottom: 30px;
		text-align: center;
		position: relative;

		&::after {
			content: '';
			position: absolute;
			bottom: -16px;
			left: 50%;
			transform: translateX(-50%);
			width: 60px;
			height: 3px;
			background: $academy-gold;
		}

		.page-title {
			display: block;
			font-size: 34px;
			font-weight: 700;
			color: $academy-blue;
			margin-bottom: 12px;
			font-family: 'Georgia', serif;
			letter-spacing: 3px;
		}

		.page-desc {
			display: block;
			font-size: 14px;
			color: #6b7280;
			font-style: italic;
		}
	}

	// 表单卡片滚动区域
	.form-card-wrapper {
		box-sizing: border-box;
		flex: 1;
		max-height: calc(100vh - 350px);
		margin-bottom: 20px;
		padding: 0 24px;
	}

	// 表单卡片
	.form-card {
		box-sizing: border-box;
		background-color: #ffffff;
		border-radius: 4px;
		padding: 32px 28px;
		box-shadow: 0 4px 20px rgba(30, 58, 138, 0.12);
		border: 2px solid $academy-blue;
		position: relative;

		// 左上角装饰
		&::before {
			content: '';
			position: absolute;
			top: -2px;
			left: -2px;
			width: 40px;
			height: 40px;
			border-top: 4px solid $academy-gold;
			border-left: 4px solid $academy-gold;
		}

		// 右下角装饰
		&::after {
			content: '';
			position: absolute;
			bottom: -2px;
			right: -2px;
			width: 40px;
			height: 40px;
			border-bottom: 4px solid $academy-gold;
			border-right: 4px solid $academy-gold;
		}

		.input-row {
			display: flex;
			gap: 16px;
			padding: 8px 0;

			.input-group {
				flex: 1;

				&.half {
					width: calc(50% - 8px);
				}

				.input-label {
					display: block;
					font-size: 12px;
					color: $academy-blue;
					margin-bottom: 8px;
					font-weight: 700;
					text-transform: uppercase;
					letter-spacing: 1.5px;
				}

				:deep(.uv-input) {
					background: $academy-cream !important;
					padding: 12px 16px !important;
					height: 46px;
					border-radius: 0 !important;
					border: 1px solid #d1d5db !important;
					transition: all 0.3s ease;

					&:focus-within {
						background: #ffffff !important;
						border-color: $academy-blue !important;
						box-shadow: 0 0 0 3px rgba(30, 58, 138, 0.1);
					}
				}

				:deep(.uv-input__content) {
					font-size: 14px;
					color: #374151;
					font-family: 'Georgia', serif;
				}

				:deep(.input-placeholder) {
					color: #9ca3af;
					font-size: 13px;
					font-style: italic;
				}
			}
		}

		.input-divider {
			height: 1px;
			background: linear-gradient(90deg, transparent, #d1d5db, transparent);
			margin: 8px 0;
		}
	}

	// 按钮区域
	.btn-wrapper {
		padding: 0 24px;
		margin-bottom: 30px;

		.register-btn {
			box-shadow: 0 4px 16px rgba(30, 58, 138, 0.3);
			border: 2px solid $academy-gold !important;
			transition: all 0.3s ease;

			&:active {
				transform: translateY(2px);
				box-shadow: 0 2px 8px rgba(30, 58, 138, 0.3);
			}
		}
	}

	// 登录链接
	.login-link {
		text-align: center;
		padding: 20px;
		border-top: 2px solid #e5e7eb;

		.link-text {
			display: block;
			font-size: 13px;
			color: #6b7280;
			margin-bottom: 8px;
			font-style: italic;
		}

		.link-action {
			font-size: 15px;
			color: $academy-blue;
			font-weight: 700;
			letter-spacing: 1px;
			text-transform: uppercase;
		}
	}
}
</style>
