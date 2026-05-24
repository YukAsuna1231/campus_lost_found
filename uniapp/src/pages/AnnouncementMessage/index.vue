<template>
	<view class="AnnouncementMessage">
		<view class="page-header">
			<view class="nav-bar">
				<view class="back-button" @click="navigateBack">
					<uv-icon name="arrow-left" size="20" color="#5b7cfa"></uv-icon>
				</view>
				<text class="nav-title">公告详情</text>
				<view class="right-space"></view>
			</view>
		</view>

		<scroll-view class="content-container" scroll-y>
			<view v-if="isLoading" class="loading-state">
				<uv-loading-icon size="24" color="#5b7cfa"></uv-loading-icon>
				<text class="loading-text">加载中...</text>
			</view>

			<view v-else class="content-body">
				<view class="title-section">
					<text class="announcement-title">{{ info.title }}</text>
					<view class="publish-info">
						<uv-icon name="clock" size="14" color="#8b92a8"></uv-icon>
						<text class="publish-time">{{ info.addtime }}</text>
					</view>
				</view>

				<uv-divider :hairline="false" style="margin: 16px 0;"></uv-divider>

				<view v-if="info?.picture" class="announcement-image">
					<image :src="DisposeImageUrl(info.picture)" mode="widthFix" class="main-image" @error="handleImageError"></image>
				</view>

				<view v-if="info.introduction" class="introduction-section">
					<text class="introduction-text">{{ safeDecode(info.introduction) }}</text>
				</view>

				<view class="detail-content">
					<rich-text :nodes="decodedContent" class="content-text"></rich-text>
				</view>

				<view class="footer-section">
					<text class="footer-text">- 版权所有 -</text>
				</view>
			</view>

			<view v-if="hasError" class="error-state">
				<uv-icon name="error-circle" size="60" color="#fbbf24"></uv-icon>
				<text class="error-text">公告加载失败</text>
				<uv-button type="primary" shape="circle" text="重新加载" @click="retryLoad" color="#5b7cfa"
					customStyle="margin-top: 16px;"></uv-button>
			</view>
		</scroll-view>
	</view>
</template>

<script setup>
import { computed, reactive, ref } from 'vue';
import { DisposeImageUrl } from '@/utils/func';
import request from '@/utils/request'
import { onLoad } from '@dcloudio/uni-app';

const info = reactive({});
const isLoading = ref(true);
const hasError = ref(false);

const safeDecode = (value) => {
	if (!value || typeof value !== 'string') return '';
	try {
		return decodeURIComponent(value);
	} catch (error) {
		return value;
	}
};

const decodedContent = computed(() => safeDecode(info.content));

const navigateBack = () => {
	uni.navigateBack();
}

const handleImageError = (e) => {
	return e;
}

const GetAnnouncementMessage = async (id) => {
	isLoading.value = true;
	hasError.value = false;
	try {
		const { code, data } = await request.post('/news/info', { id });
		if (code != '0') {
			hasError.value = true;
			return;
		}
		Object.assign(info, data);
	} catch (error) {
		console.error('获取公告详情失败:', error);
		hasError.value = true;
	} finally {
		isLoading.value = false;
	}
}

const retryLoad = () => {
	const pages = getCurrentPages();
	const currentPage = pages[pages.length - 1];
	const { id } = currentPage.options;
	GetAnnouncementMessage(id);
}

onLoad((e) => {
	GetAnnouncementMessage(e.id);
})
</script>

<style lang="scss" scoped>
$primary: #5b7cfa;
$bg-gray: $uni-bg-color-grey;
$text-primary: #2d3a5c;
$text-secondary: #8b92a8;
$text-light: #c5c9d6;

.AnnouncementMessage {
	width: 100vw;
	height: 100vh;
	display: flex;
	flex-direction: column;
	background: $bg-gray;
}

.page-header {
	background: #fff;
	box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
	flex-shrink: 0;
}

.nav-bar {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 12px 16px;
}

.back-button {
	width: 36px;
	height: 36px;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 50%;
	transition: all 0.2s ease;

	&:active {
		background: rgba(91, 124, 250, 0.1);
	}
}

.nav-title {
	font-size: 17px;
	font-weight: 600;
	color: $text-primary;
	flex: 1;
	text-align: center;
}

.right-space {
	width: 36px;
	flex-shrink: 0;
}

.content-container {
	flex: 1;
	overflow-y: auto;
	padding: 16px;
	box-sizing: border-box;
}

.loading-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 80px 20px;
}

.loading-text {
	margin-top: 12px;
	font-size: 14px;
	color: $text-light;
}

.content-body {
	background: #fff;
	border-radius: 16px;
	padding: 20px;
	box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.title-section {
	margin-bottom: 12px;
}

.announcement-title {
	font-size: 19px;
	font-weight: 600;
	color: $text-primary;
	line-height: 1.4;
	margin-bottom: 12px;
	display: block;
}

.publish-info {
	display: flex;
	align-items: center;
	gap: 6px;
}

.publish-time {
	font-size: 13px;
	color: $text-light;
}

.announcement-image {
	margin: 16px 0;
	border-radius: 12px;
	overflow: hidden;
	box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.main-image {
	width: 100%;
	height: auto;
	display: block;
}

.introduction-section {
	margin: 16px 0;
}

.introduction-text {
	font-size: 14px;
	color: $text-secondary;
	line-height: 1.6;
	padding: 16px;
	background: rgba(91, 124, 250, 0.08);
	border-radius: 12px;
	border-left: 3px solid $primary;
	display: block;
}

.detail-content {
	margin: 16px 0;
}

.content-text {
	font-size: 15px;
	color: $text-secondary;
	line-height: 1.8;
	word-wrap: break-word;
}

.footer-section {
	margin-top: 24px;
	padding-top: 16px;
	border-top: 1px solid #f0f0f0;
	text-align: center;
}

.footer-text {
	font-size: 12px;
	color: $text-light;
}

.error-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 80px 20px;
	text-align: center;
}

.error-text {
	margin-top: 16px;
	font-size: 14px;
	color: $text-light;
}
</style>
