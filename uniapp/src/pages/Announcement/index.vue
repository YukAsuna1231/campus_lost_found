<template>
	<view class="Announcement">


		<scroll-view class="content-scroll" scroll-y>
			<!-- 公告列表 -->
			<view class="announcement-list" v-if="announcementList.length">
				<view class="announcement-item" v-for="(item, index) in announcementList" :key="item.id || index"
					@click="GoMessage(item)">
					<view class="item-header">
						<view class="item-icon">
							<uv-icon name="bell" size="16" color="#fff"></uv-icon>
						</view>
						<text class="item-time">{{ item.addtime }}</text>
					</view>
					<text class="item-title">{{ item.title }}</text>
					<view class="item-arrow">
						<text>查看详情</text>
						<uv-icon name="arrow-right" size="14" color="#5b7cfa"></uv-icon>
					</view>
				</view>
			</view>

			<!-- 空状态 -->
			<view class="empty-state" v-else>
				<uv-icon name="file-text" size="80" color="#ddd"></uv-icon>
				<text class="empty-text">暂无公告信息</text>
			</view>

			<!-- 底部间距 -->
			<view style="height: 20px;"></view>
		</scroll-view>
	</view>
</template>

<script setup>
import request from '@/utils/request'
import { ref } from 'vue';

const announcementList = ref([]);

const goBack = () => {
	uni.navigateBack();
};

const GoMessage = (tarVal) => {
	uni.navigateTo({
		url: `/pages/AnnouncementMessage/index?id=${tarVal.id}`
	})
}

const GetAnnouncementList = async () => {
	const { code, data } = await request.post('/news/list');
	if (code != '0') return;
	announcementList.value = data;
}

onMounted(() => {
	GetAnnouncementList();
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

.Announcement {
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

		.announcement-list {
			display: flex;
			flex-direction: column;
			gap: 12px;

			.announcement-item {
				background: $bg-white;
				border-radius: 16px;
				padding: 16px;
				box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);

				.item-header {
					display: flex;
					align-items: center;
					justify-content: space-between;
					margin-bottom: 12px;

					.item-icon {
						width: 32px;
						height: 32px;
						background: linear-gradient(135deg, $primary 0%, #4a6af0 100%);
						border-radius: 8px;
						display: flex;
						align-items: center;
						justify-content: center;
					}

					.item-time {
						font-size: 12px;
						color: $text-light;
					}
				}

				.item-title {
					display: block;
					font-size: 15px;
					font-weight: 600;
					color: $text-primary;
					line-height: 1.5;
					margin-bottom: 12px;
				}

				.item-arrow {
					display: flex;
					align-items: center;
					justify-content: flex-end;
					gap: 4px;

					text {
						font-size: 13px;
						color: $primary;
					}
				}
			}
		}

		.empty-state {
			display: flex;
			flex-direction: column;
			align-items: center;
			justify-content: center;
			padding: 100px 0;

			.empty-text {
				margin-top: 16px;
				font-size: 14px;
				color: $text-secondary;
			}
		}
	}
}
</style>
