<template>
	<view class="EditPassword">

		<scroll-view class="content-scroll" scroll-y>
			<!-- 提示文字 -->
			<view class="tips-section">
				<uv-icon name="lock" size="40" color="#5b7cfa"></uv-icon>
				<text class="tips-title">设置新密码</text>
				<text class="tips-desc">请输入新密码并确认，密码长度至少6位</text>
			</view>

			<!-- 表单区域 -->
			<view class="form-card">
				<view class="form-item">
					<text class="item-label">新密码</text>
					<input v-model="model.password" type="password" placeholder="请输入新密码" class="item-input" />
				</view>

				<view class="form-divider"></view>

				<view class="form-item">
					<text class="item-label">确认密码</text>
					<input v-model="model.newPassword" type="password" placeholder="请再次输入新密码" class="item-input" />
				</view>
			</view>

			</scroll-view>

		<!-- 底部保存按钮 -->
		<view class="bottom-action">
			<uv-button type="primary" shape="circle" text="保存修改" @click="EditPassword" color="#5b7cfa" size="large"
				customStyle="width: 100%;"></uv-button>
		</view>
		<uv-notify ref="notifyRef"></uv-notify>
	</view>
</template>

<script setup>
import request from '@/utils/request';
import { useStore } from '@/store';
import { ref } from 'vue';

const useState = useStore();
const notifyRef = ref();

const model = ref({
	password: '',
	newPassword: ''
});

// 返回上一页
const goBack = () => {
	uni.navigateBack();
};

// 修改密码
const EditPassword = () => {
	if (!model.value.password) {
		notifyRef.value?.error('请输入新密码');
		return;
	}
	if (model.value.password.length < 6) {
		notifyRef.value?.error('密码长度至少6位');
		return;
	}
	if (!model.value.newPassword) {
		notifyRef.value?.error('请再次输入新密码');
		return;
	}
	if (model.value.password !== model.value.newPassword) {
		notifyRef.value?.error('两次密码不一致');
		return;
	}

	request.post('/user/update', Object.assign(model.value, {
		id: useState.$state.userid
	})).then(({ code, msg }) => {
		if (code != '0') {
			notifyRef.value?.error(msg || '修改失败');
			return;
		}
		notifyRef.value?.success('修改成功!');
		setTimeout(() => {
			uni.navigateBack();
		}, 1000);
	});
};
</script>

<style lang="scss" scoped>
$primary: $uni-back-main;
$bg-gray: $uni-bg-color-grey;
$primary-light: #eef1f8;
$bg-white: #ffffff;
$text-primary: #2d3a5c;
$text-secondary: #8b92a8;
$text-light: #c5c9d6;

.EditPassword {
	width: 100vw;
	height: 100vh;
	display: flex;
	flex-direction: column;
	background: $bg-gray;


	// 内容滚动区
	.content-scroll {
		flex: 1;
		height: 0;

		// 提示区域
		.tips-section {
			display: flex;
			flex-direction: column;
			align-items: center;
			padding: 40px 0;

			.tips-title {
				margin-top: 16px;
				font-size: 18px;
				font-weight: 600;
				color: $text-primary;
			}

			.tips-desc {
				margin-top: 8px;
				font-size: 13px;
				color: $text-secondary;
			}
		}

		// 表单卡片
		.form-card {
			margin: 0 16px;
			background: $bg-white;
			border-radius: 16px;
			padding: 8px 20px;
			box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);

			.form-item {
				display: flex;
				align-items: center;
				padding: 16px 0;

				.item-label {
					width: 80px;
					font-size: 15px;
					color: $text-primary;
					font-weight: 500;
				}

				.item-input {
					flex: 1;
					font-size: 15px;
					color: $text-primary;
					border: none;
					background: transparent;
					padding: 0;
					height: auto;

					&::placeholder {
						color: $text-light;
					}
				}
			}

			.form-divider {
				height: 1px;
				background: #f0f0f0;
				margin-left: 80px;
			}
		}
	}

	// 底部操作栏
	.bottom-action {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 8px 12px;
		padding-bottom: env(safe-area-inset-bottom);
		padding-bottom: constant(safe-area-inset-bottom);
		background: $uni-bg-color;
		border-top: 1px solid #e5e7eb;
		box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.08);
		z-index: 100;
		backdrop-filter: blur(10px);
		flex-shrink: 0;
	}
}
</style>
