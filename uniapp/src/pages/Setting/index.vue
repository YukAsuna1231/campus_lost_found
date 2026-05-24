<template>
	<view class="setting-page">
			<view class="content-area">
			<!-- 设置列表 -->
			<view class="setting-card">
				<view class="setting-item" @click="GoEditPassword">
					<view class="item-left">
						<view class="item-icon" style="background: rgba(91, 124, 250, 0.1);">
							<uv-icon name="lock" size="18" color="#5b7cfa"></uv-icon>
						</view>
						<text class="item-name">修改密码</text>
					</view>
					<uv-icon name="arrow-right" size="16" color="#ccc"></uv-icon>
				</view>
			</view>
		</view>

		<!-- 底部操作按钮 -->
		<view class="bottom-action">
			<view class="btn-switch" @click="LoginOut">切换账号</view>
			<view class="btn-logout" @click="LoginOut">退出登录</view>
		</view>
	</view>
</template>

<script setup>
import { useStore } from '@/store';

const useState = useStore();

// 返回上一页
const goBack = () => {
	uni.navigateBack();
};

// 修改密码
const GoEditPassword = async () => {
	const resultRes = await useState.IsLogin();
	if (!resultRes) return uni.redirectTo({
		url: '/pages/Login/index'
	});
	uni.navigateTo({
		url: '/pages/EditPassword/index'
	});
};

// 关于我们
const goAboutUs = () => {
	uni.navigateTo({
		url: '/pages/AboutUs/index'
	});
};

// 登出
const LoginOut = async () => {
	const resultRes = await useState.LoginOut();
	if (resultRes) {
		uni.clearStorageSync();
		uni.reLaunch({
			url: '/pages/Login/index'
		});
	}
};
</script>

<style lang="scss" scoped>
$primary: $uni-back-main;
$bg-gray: $uni-bg-color-grey;
$primary-light: #eef1f8;
$bg-white: #ffffff;
$text-primary: #2d3a5c;
$text-secondary: #8b92a8;

.setting-page {
	width: 100vw;
	height: 100vh;
	display: flex;
	flex-direction: column;
	background: $bg-gray;


	// 内容区
	.content-area {
		flex: 1;
		padding: 16px;
		box-sizing: border-box;

		.setting-card {
			background: $bg-white;
			border-radius: 12px;
			margin-bottom: 12px;
			overflow: hidden;
			box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);

			.setting-item {
				display: flex;
				align-items: center;
				justify-content: space-between;
				padding: 16px;

				.item-left {
					display: flex;
					align-items: center;
					gap: 12px;

					.item-icon {
						width: 36px;
						height: 36px;
						border-radius: 10px;
						display: flex;
						align-items: center;
						justify-content: center;
					}

					.item-name {
						font-size: 15px;
						color: $text-primary;
						font-weight: 500;
					}
				}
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

		.btn-switch,
		.btn-logout {
			flex: 1;
			height: 44px;
			display: flex;
			align-items: center;
			justify-content: center;
			border-radius: 22px;
			font-size: 15px;
			font-weight: 500;
		}

		.btn-switch {
			background: $bg-gray;
			color: $text-primary;
		}

		.btn-logout {
			background: linear-gradient(135deg, $primary 0%, #4a6af0 100%);
			color: #fff;
		}
	}
}
</style>
