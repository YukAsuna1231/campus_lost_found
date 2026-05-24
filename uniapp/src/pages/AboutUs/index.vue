<template>
	<view class="AboutUs">

		<scroll-view class="content-scroll" scroll-y>
			<!-- 品牌区域 -->
			<view class="brand-section">
				<text class="brand-name">{{ info?.title || '口红商城' }}</text>
				<text class="brand-slogan">用心服务每一位用户</text>
			</view>

			<!-- 内容区域 -->
			<view class="content-card">
				<view class="content-title">关于我们</view>
				<view class="content-body" v-html="decodeURIComponent(info?.content || '')"></view>
			</view>

			<!-- 联系方式 -->
			<view class="contact-card">
				<view class="contact-title">联系我们</view>
				<view class="contact-list">
					<view class="contact-item" @click="handleContact">
						<view class="contact-icon">
							<uv-icon name="phone" size="18" color="#5b7cfa"></uv-icon>
						</view>
						<view class="contact-info">
							<text class="contact-label">客服电话</text>
							<text class="contact-value">400-888-8888</text>
						</view>
					</view>
					<view class="contact-item" @click="handleFollow">
						<view class="contact-icon">
							<uv-icon name="star" size="18" color="#5b7cfa"></uv-icon>
						</view>
						<view class="contact-info">
							<text class="contact-label">关注我们</text>
							<text class="contact-value">获取最新优惠</text>
						</view>
					</view>
					<view class="contact-item" @click="handleFeedback">
						<view class="contact-icon">
							<uv-icon name="chat" size="18" color="#5b7cfa"></uv-icon>
						</view>
						<view class="contact-info">
							<text class="contact-label">意见反馈</text>
							<text class="contact-value">帮助我们改进</text>
						</view>
					</view>
				</view>
			</view>

			<!-- 版权信息 -->
			<view class="footer">
				<text class="copyright">© 版权所有</text>
			</view>

			<!-- 底部间距 -->
			<view style="height: 30px;"></view>
		</scroll-view>
	</view>
</template>

<script setup>
import request from '@/utils/request';
import { onLoad } from '@dcloudio/uni-app';
import { reactive } from 'vue';

const info = reactive({});

const goBack = () => {
	uni.navigateBack();
};

const GetAboutUs = async () => {
	const { code, data } = await request.post('/aboutus/list');
	if (code != '0') return;
	Object.assign(info, data[0]);
}

const handleContact = () => {
	uni.makePhoneCall({
		phoneNumber: '400-888-8888'
	});
}

const handleFollow = () => {
	uni.showToast({
		title: '感谢您的关注',
		icon: 'none'
	});
}

const handleFeedback = () => {
	uni.showToast({
		title: '感谢您的反馈',
		icon: 'none'
	});
}

onLoad(() => {
	GetAboutUs();
})
</script>

<style lang="scss" scoped>
$primary: $uni-back-main;
$bg-gray: $uni-bg-color-grey;
$primary-light: #eef1f8;
$bg-white: #ffffff;
$text-primary: #2d3a5c;
$text-secondary: #8b92a8;
$text-light: #c5c9d6;

.AboutUs {
	width: 100vw;
	height: 100vh;
	display: flex;
	flex-direction: column;
	background: $bg-gray;


	// 内容滚动区
	.content-scroll {
		flex: 1;
		padding: 16px;
		box-sizing: border-box;

		// 品牌区域
		.brand-section {
			display: flex;
			flex-direction: column;
			align-items: center;
			padding: 30px 0;

			.brand-logo {
				width: 80px;
				height: 80px;
				background: linear-gradient(135deg, $primary-light 0%, #dbeafe 100%);
				border-radius: 20px;
				display: flex;
				align-items: center;
				justify-content: center;
				margin-bottom: 16px;
			}

			.brand-name {
				font-size: 22px;
				font-weight: 700;
				color: $text-primary;
				margin-bottom: 6px;
			}

			.brand-slogan {
				font-size: 13px;
				color: $text-secondary;
			}
		}

		// 内容卡片
		.content-card {
			background: $bg-white;
			border-radius: 16px;
			padding: 20px;
			margin-bottom: 16px;
			box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);

			.content-title {
				font-size: 16px;
				font-weight: 600;
				color: $text-primary;
				margin-bottom: 16px;
			}

			.content-body {
				font-size: 14px;
				color: $text-secondary;
				line-height: 1.8;

				img {
					max-width: 100%;
					border-radius: 8px;
					margin: 12px 0;
				}

				p {
					margin-bottom: 12px;
				}
			}
		}

		// 联系卡片
		.contact-card {
			background: $bg-white;
			border-radius: 16px;
			padding: 20px;
			margin-bottom: 16px;
			box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);

			.contact-title {
				font-size: 16px;
				font-weight: 600;
				color: $text-primary;
				margin-bottom: 16px;
			}

			.contact-list {
				display: flex;
				flex-direction: column;
				gap: 12px;

				.contact-item {
					display: flex;
					align-items: center;
					padding: 12px;
					background: $bg-gray;
					border-radius: 12px;

					.contact-icon {
						width: 40px;
						height: 40px;
						background: $bg-white;
						border-radius: 10px;
						display: flex;
						align-items: center;
						justify-content: center;
						margin-right: 12px;
					}

					.contact-info {
						display: flex;
						flex-direction: column;
						gap: 2px;

						.contact-label {
							font-size: 14px;
							font-weight: 500;
							color: $text-primary;
						}

						.contact-value {
							font-size: 12px;
							color: $text-secondary;
						}
					}
				}
			}
		}

		// 底部版权
		.footer {
			text-align: center;
			padding: 20px 0;

			.copyright {
				font-size: 12px;
				color: $text-light;
			}
		}
	}
}
</style>
