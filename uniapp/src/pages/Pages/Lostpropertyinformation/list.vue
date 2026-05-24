<template>
	<view class="List">
		<scroll-view class="content" scroll-y>
			<view class="hero-card">
				<text class="hero-kicker">我的招领</text>
				<text class="hero-title">我的拾物招领</text>
				<text class="hero-desc">管理自己发布的拾物招领信息，支持编辑和删除。</text>
			</view>

			<view v-if="foundItemList.length" class="card-list">
				<view class="item-card" v-for="item in foundItemList" :key="item.id" @longpress="HandleLongPress(item)">
					<view class="item-header">
						<text class="item-title">{{ item.title || item.itemName }}</text>
						<text class="item-status">{{ formatStatus(item.status || item.state) }}</text>
					</view>
					<text class="item-name">{{ item.itemName }}</text>
					<text class="item-desc">{{ item.detailDescription || item.details || '暂无补充说明' }}</text>
					<view class="item-meta">
						<text>拾取地点 {{ item.pickupLocation || '待补充' }}</text>
						<text>认领地点 {{ item.claimLocation || '待补充' }}</text>
					</view>
				</view>
			</view>

			<view class="empty-panel" v-else>
				<uv-icon name="file-text" size="42" color="#7b90d8"></uv-icon>
				<text class="empty-title">还没有发布拾物招领</text>
				<text class="empty-desc">点击下方按钮，先发布第一条拾物信息。</text>
			</view>
		</scroll-view>

		<view class="bottom-action">
			<uv-button type="primary" shape="square" text="发布拾物" @click="GoCreate"></uv-button>
		</view>
	</view>
</template>

<script setup>
import request from '@/utils/request';
import { useStore } from '@/store';
import { BianMaData } from '@/utils/func';

const useState = useStore();
const foundItemList = ref([]);

const formatStatus = (status) => {
	switch (String(status || '').trim()) {
		case 'DISPLAYING':
			return '展示中';
		case 'PENDING_REVIEW':
			return '待审核';
		case 'APPROVED':
			return '已通过';
		case 'REJECTED':
			return '已拒绝';
		case 'CANCELLED':
			return '已取消';
		case '未认领':
			return '未认领';
		case '认领审核中':
		case 'PENDING_CLAIM':
			return '审核中';
		case '已认领':
		case 'CLAIMED':
			return '已认领';
		default:
			return status || '展示中';
	}
};

const GetData = async () => {
	try {
		const { code, data } = await request.post('/found_item/list', {
			userid: useState.$state.userid
		});
		if (code != 0) {
			return uni.showToast({ title: '获取列表失败', icon: 'none' });
		}
		foundItemList.value = data || [];
	} catch (error) {
		uni.showToast({ title: '网络异常，请稍后重试', icon: 'none' });
	}
};

const GoCreate = () => {
	uni.navigateTo({
		url: '/pages/Pages/Lostpropertyinformation/create'
	});
};

const HandleLongPress = (item) => {
	uni.showActionSheet({
		itemList: ['编辑', '删除'],
		success: async (res) => {
			if (res.tapIndex === 0) {
				return uni.navigateTo({
					url: '/pages/Pages/Lostpropertyinformation/create?type=1&editVal=' + BianMaData(item)
				});
			}
			if (res.tapIndex === 1) {
				uni.showModal({
					title: '确认删除',
					content: '确定删除这条拾物招领吗？',
					success: async ({ confirm }) => {
						if (!confirm) return;
						const { code } = await request.post('/found_item/delete', [item.id]);
						if (code != 0) {
							return uni.showToast({ title: '删除失败', icon: 'none' });
						}
						uni.showToast({ title: '删除成功', icon: 'success' });
						GetData();
					}
				});
			}
		}
	});
};

onMounted(() => {
	GetData();
	uni.$on('updateData', GetData);
});

onUnmounted(() => {
	uni.$off('updateData', GetData);
});
</script>

<style lang="scss" scoped>
.List {
	width: 100vw;
	height: calc(100vh - env(safe-area-inset-bottom));
	display: flex;
	flex-direction: column;
	background: linear-gradient(180deg, #edf3ff 0%, #f8fbff 100%);
}

.content {
	flex: 1;
	padding: 24rpx;
	box-sizing: border-box;
}

.hero-card {
	background: linear-gradient(135deg, #2450e6 0%, #1f7c9b 100%);
	border-radius: 28rpx;
	padding: 28rpx;
	color: #fff;
	margin-bottom: 20rpx;
}

.hero-kicker {
	display: block;
	font-size: 20rpx;
	letter-spacing: 3rpx;
	opacity: 0.8;
}

.hero-title {
	display: block;
	margin-top: 14rpx;
	font-size: 38rpx;
	font-weight: 700;
}

.hero-desc {
	display: block;
	margin-top: 12rpx;
	font-size: 24rpx;
	line-height: 1.7;
	opacity: 0.9;
}

.card-list {
	display: flex;
	flex-direction: column;
	gap: 18rpx;
}

.item-card {
	background: #ffffff;
	border-radius: 24rpx;
	padding: 24rpx;
	box-shadow: 0 14rpx 40rpx rgba(30, 58, 138, 0.08);
}

.item-header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	gap: 12rpx;
}

.item-title {
	font-size: 30rpx;
	font-weight: 700;
	color: #183264;
}

.item-status {
	font-size: 20rpx;
	color: #4d6bff;
	background: #eef2ff;
	padding: 6rpx 14rpx;
	border-radius: 999rpx;
}

.item-name {
	display: block;
	margin-top: 14rpx;
	font-size: 26rpx;
	color: #3b4d79;
}

.item-desc {
	display: block;
	margin-top: 12rpx;
	font-size: 23rpx;
	line-height: 1.7;
	color: #7584ab;
}

.item-meta {
	display: flex;
	flex-direction: column;
	gap: 8rpx;
	margin-top: 16rpx;
	font-size: 22rpx;
	color: #4762a4;
}

.empty-panel {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 120rpx 24rpx;
}

.empty-title {
	margin-top: 18rpx;
	font-size: 28rpx;
	font-weight: 600;
	color: #1d346b;
}

.empty-desc {
	margin-top: 10rpx;
	font-size: 23rpx;
	line-height: 1.6;
	color: #7d8cac;
	text-align: center;
}

.bottom-action {
	padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
	background: #ffffff;
	box-shadow: 0 -8rpx 30rpx rgba(0, 0, 0, 0.04);
}

.bottom-action :deep(.uv-button) {
	border-radius: 24rpx !important;
	background: linear-gradient(135deg, #355dff 0%, #4a78ff 100%) !important;
	border: none !important;
}
</style>
