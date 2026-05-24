<template>
	<view class="Index">
		<view class="bg-orb orb-left"></view>
		<view class="bg-orb orb-right"></view>

		<scroll-view class="page-scroll" scroll-y>
			<view class="hero">
				<view class="hero-panel glass-card">
					<text class="hero-kicker">小区寻物服务</text>
					<text class="hero-title">让寻找与归还走向两条清晰路径</text>
					<text class="hero-desc">物品丢失时快速查找线索，邻里捡到物品时可独立发布招领，互不干扰，效率更高。</text>
					<view class="hero-stats">
						<view class="stat-item stat-button" @click="GoLostCenter">
							<text class="stat-label">失物</text>
							<text class="stat-value">查看</text>
						</view>
						<view class="stat-item stat-button" @click="GoFoundCenter">
							<text class="stat-label">拾物</text>
							<text class="stat-value">进入</text>
						</view>
					</view>
				</view>
			</view>

			<view class="shortcut-row">
				<view class="shortcut-card" @click="GoAnnouncement">
					<uv-icon name="bell" size="20" color="#4d6bff"></uv-icon>
					<text class="shortcut-title">公告信息</text>
					<text class="shortcut-desc">查看平台通知</text>
				</view>
				<view class="shortcut-card" @click="GoMine">
					<uv-icon name="account" size="20" color="#4d6bff"></uv-icon>
					<text class="shortcut-title">我的中心</text>
					<text class="shortcut-desc">管理个人记录</text>
				</view>
				<view class="shortcut-card" @click="GoAboutus">
					<uv-icon name="info-circle" size="20" color="#4d6bff"></uv-icon>
					<text class="shortcut-title">关于我们</text>
					<text class="shortcut-desc">了解平台说明</text>
				</view>
				<view class="shortcut-card" @click="GoSetting">
					<uv-icon name="setting" size="20" color="#4d6bff"></uv-icon>
					<text class="shortcut-title">系统设置</text>
					<text class="shortcut-desc">调整使用偏好</text>
				</view>
			</view>

			<view class="banner-section">
				<view class="section-header">
					<view>
						<text class="section-kicker">公告</text>
						<text class="section-title">推荐与公告</text>
					</view>
					<text class="section-link" @click="GoAnnouncement">全部公告</text>
				</view>
				<swiper
					class="banner-swiper"
					:indicator-dots="true"
					:autoplay="true"
					:interval="3200"
					:duration="450"
					circular
				>
					<swiper-item>
						<view class="banner-card banner-stats-card">
							<view class="banner-stats-grid">
								<view class="banner-stat-item" @click="GoLostCenter">
									<text class="banner-stat-label">失物求助</text>
									<text class="banner-stat-value">{{ bannerLostCount }}</text>
								</view>
								<view class="banner-stat-item" @click="GoFoundCenter">
									<text class="banner-stat-label">邻里招领</text>
									<text class="banner-stat-value">{{ lostpropertyinformationList.length }}</text>
								</view>
							</view>
						</view>
					</swiper-item>
					<swiper-item v-for="(item, index) in bannerDisplayList" :key="index">
						<view class="banner-card">
							<image v-if="item.type === 'image'" class="banner-image" :src="item.src" mode="aspectFill"></image>
							<view v-else class="banner-fallback">
								<text class="fallback-tag">{{ item.tag }}</text>
								<text class="fallback-title">{{ item.title }}</text>
								<text class="fallback-desc">{{ item.desc }}</text>
							</view>
						</view>
					</swiper-item>
				</swiper>
			</view>

			<view class="feed-section">
				<view class="section-header">
					<view>
						<text class="section-kicker">最新</text>
						<text class="section-title">最新拾物线索</text>
					</view>
					<text class="section-link" @click="GoLostHall">查看更多</text>
				</view>

				<view v-if="topLostList.length" class="feed-list">
					<view
						class="feed-card"
						v-for="(item, index) in topLostList"
						:key="item.id || index"
						@click="GoLostpropertyinformationDetails(item)"
					>
						<image class="feed-image" :src="DisposeImageUrl(item?.photo)" mode="aspectFill"></image>
						<view class="feed-body">
							<view class="feed-topline">
								<text class="feed-tag">{{ item?.itemCategory || item?.classify || '招领信息' }}</text>
								<text class="feed-state">{{ formatFoundStatus(item?.status || item?.state) }}</text>
							</view>
							<text class="feed-title">{{ item?.title || item?.itemName || item?.name || '未命名物品' }}</text>
							<text class="feed-desc">{{ item?.detailDescription || item?.details || item?.profile || '点击查看详细拾物信息与认领方式。' }}</text>
							<view class="feed-meta">
								<text class="feed-meta-item">拾取地点 {{ item?.pickupLocation || item?.pickuplocation || '待补充' }}</text>
								<text class="feed-meta-item">认领点 {{ item?.claimLocation || item?.claimplace || '待补充' }}</text>
							</view>
						</view>
					</view>
				</view>

				<view class="empty-panel" v-else>
					<uv-icon name="file-text" size="42" color="#7b90d8"></uv-icon>
					<text class="empty-title">暂时还没有新的拾物线索</text>
					<text class="empty-desc">可以先去发布拾物信息，或者稍后再来查看。</text>
				</view>
			</view>
		</scroll-view>
	</view>
</template>

<script setup>
import { onLoad, onShow } from '@dcloudio/uni-app';
import request from '@/utils/request';
import { DisposeImageUrl } from '@/utils/func';
import { useStore } from '@/store';
import { computed, ref } from 'vue';

const useState = useStore();
const bannerList = ref([]);
const lostpropertyinformationList = ref([]);
const lostItemList = ref([]);

const bannerDisplayList = computed(() => {
	if (bannerList.value.length) {
		return bannerList.value.map((src) => ({
			type: 'image',
			src
		}));
	}
	return [
		{
			type: 'fallback',
			tag: '邻里招领',
			title: '发布清晰、完整的拾物信息',
			desc: '建议包含时间、地点、物品特征与联系方式。'
		},
		{
			type: 'fallback',
			tag: '寻物找回',
			title: '优先通过分类浏览最近线索',
			desc: '从寻物大厅快速筛选，减少无效查找。'
		}
	];
});

const sortByDisplayPriority = (list = []) =>
	[...list].sort((a, b) => {
		const topDiff = Number(b?.isTop || 0) - Number(a?.isTop || 0);
		if (topDiff !== 0) return topDiff;
		return getTimeValue(a?.addtime) - getTimeValue(b?.addtime) || Number(a?.id || 0) - Number(b?.id || 0);
	});

const topLostList = computed(() => sortByDisplayPriority(lostpropertyinformationList.value).slice(0, 3));
const bannerLostCount = computed(() => lostItemList.value.length);

const getTimeValue = (value) => {
	if (!value) return Number.MAX_SAFE_INTEGER;
	const normalized = String(value).replace(' ', 'T');
	const time = new Date(normalized).getTime();
	return Number.isNaN(time) ? Number.MAX_SAFE_INTEGER : time;
};

const formatFoundStatus = (value) => {
	const status = String(value || '').trim();
	if (!status || status === 'DISPLAYING') return '展示中';
	if (status === 'PENDING_REVIEW') return '待审核';
	if (status === 'APPROVED') return '已通过';
	if (status === 'REJECTED') return '已拒绝';
	if (status === 'CANCELLED') return '已取消';
	if (status === 'PENDING_CLAIM' || status === '认领审核中') return '认领审核中';
	if (status === 'CLAIMED' || status === '已认领') return '已认领';
	return status;
};

const GetSwiperList = async () => {
	try {
		const { code, data } = await request.post('/config/list');
		if (code != '0') return;
		bannerList.value = (data || []).map((i) => DisposeImageUrl(i.value));
	} catch (error) {
		console.error('获取轮播图失败:', error);
	}
};

const GetLostpropertyinformation = async () => {
	try {
		const { code, data } = await request.post('/found_item/list', {});
		if (code !== '0') return;
		lostpropertyinformationList.value = sortByDisplayPriority(data || []);
	} catch (error) {
		console.error('获取失物信息失败:', error);
	}
};

const GetLostItems = async () => {
	try {
		const { code, data } = await request.post('/lostitem/list', {});
		if (code !== '0') return;
		lostItemList.value = data || [];
	} catch (error) {
		console.error('获取失物求助失败:', error);
	}
};

const GoLostpropertyinformationDetails = ({ id }) => {
	uni.navigateTo({
		url: `/pages/Pages/Lostpropertyinformation/index?id=${id}`
	});
};

const GoLostHall = () => {
	uni.switchTab({
		url: '/pages/Pages/LostpropertyinformationClassify/index'
	});
};

const GoLostCenter = () => {
	uni.navigateTo({
		url: '/pages/Pages/LostCenter/index'
	});
};

const GoFoundCenter = () => {
	uni.navigateTo({
		url: '/pages/Pages/FoundCenter/index'
	});
};

const GoSetting = () => {
	uni.navigateTo({
		url: '/pages/Setting/index'
	});
};

const GoAnnouncement = () => {
	uni.navigateTo({
		url: '/pages/Announcement/index'
	});
};

const GoAboutus = () => {
	uni.navigateTo({
		url: '/pages/AboutUs/index'
	});
};

const GoMine = () => {
	uni.switchTab({
		url: '/pages/Mine/index'
	});
};

const GoSearch = () => {
	uni.navigateTo({
		url: '/pages/Search/index'
	});
};

const DisLogin = async () => {
	try {
		const resultRes = await useState.IsLogin();
		if (!resultRes) {
			return uni.redirectTo({
				url: '/pages/Login/index'
			});
		}
	} catch (error) {
		console.error('登录检查失败:', error);
		uni.redirectTo({
			url: '/pages/Login/index'
		});
	}
};

onShow(async () => {
	await DisLogin();
	await GetSwiperList();
	await GetLostItems();
	await GetLostpropertyinformation();
});

onLoad(() => {});
</script>

<style lang="scss" scoped>
.Index {
	min-height: 100vh;
	background:
		radial-gradient(circle at top left, rgba(124, 173, 255, 0.34), transparent 34%),
		radial-gradient(circle at top right, rgba(106, 219, 199, 0.24), transparent 28%),
		linear-gradient(180deg, #dff1ff 0%, #edf8ff 24%, #f7fffd 54%, #f9fcff 100%);
	position: relative;
	overflow: hidden;
}

.bg-orb {
	position: absolute;
	border-radius: 999px;
	filter: blur(20px);
	opacity: 0.72;
}

.orb-left {
	top: 180rpx;
	left: -80rpx;
	width: 280rpx;
	height: 280rpx;
	background: rgba(119, 191, 255, 0.34);
}

.orb-right {
	top: 420rpx;
	right: -90rpx;
	width: 320rpx;
	height: 320rpx;
	background: rgba(111, 226, 200, 0.24);
}

.page-scroll {
	position: relative;
	z-index: 2;
	height: 100vh;
	box-sizing: border-box;
	padding: 40rpx 28rpx calc(48rpx + env(safe-area-inset-bottom));
}

.glass-card {
	background: rgba(255, 255, 255, 0.72);
	border: 1px solid rgba(255, 255, 255, 0.88);
	box-shadow: 0 20rpx 60rpx rgba(94, 154, 178, 0.16);
	backdrop-filter: blur(18px);
	-webkit-backdrop-filter: blur(18px);
}

.hero {
	padding-top: 4rpx;
}

.hero-panel {
	border-radius: 34rpx;
	padding: 34rpx 30rpx;
}

.hero-kicker {
	display: block;
	font-size: 22rpx;
	letter-spacing: 4rpx;
	color: #6a8ea3;
	margin-bottom: 16rpx;
}

.hero-title {
	display: block;
	font-size: 48rpx;
	line-height: 1.32;
	font-weight: 700;
	color: #1f5564;
}

.hero-desc {
	display: block;
	margin-top: 18rpx;
	font-size: 26rpx;
	line-height: 1.7;
	color: #63818e;
}

.hero-stats {
	display: grid;
	grid-template-columns: repeat(2, 1fr);
	gap: 18rpx;
	margin-top: 30rpx;
}

.stat-item {
	padding: 22rpx 24rpx;
	border-radius: 24rpx;
	background: rgba(243, 251, 255, 0.96);
	border: 1px solid rgba(189, 231, 239, 0.8);
}

.stat-button {
	transition: transform 0.2s ease, background 0.2s ease;
}

.stat-button:active {
	transform: scale(0.98);
	background: #e8f8fa;
}

.stat-label {
	display: block;
	font-size: 22rpx;
	color: #7394a0;
}

.stat-value {
	display: block;
	margin-top: 12rpx;
	font-size: 44rpx;
	font-weight: 700;
	color: #225161;
}

.shortcut-row {
	display: grid;
	grid-template-columns: repeat(2, 1fr);
	gap: 20rpx;
	margin-top: 30rpx;
}

.shortcut-card {
	background: rgba(255, 255, 255, 0.92);
	border-radius: 28rpx;
	padding: 24rpx;
	box-shadow: 0 16rpx 40rpx rgba(99, 154, 174, 0.08);
}

.shortcut-title {
	display: block;
	margin-top: 18rpx;
	font-size: 28rpx;
	font-weight: 600;
	color: #24485a;
}

.shortcut-desc {
	display: block;
	margin-top: 10rpx;
	font-size: 22rpx;
	color: #708d99;
	line-height: 1.6;
}

.banner-section,
.feed-section {
	margin-top: 32rpx;
}

.section-header {
	display: flex;
	align-items: flex-end;
	justify-content: space-between;
	margin-bottom: 20rpx;
}

.section-kicker {
	display: block;
	font-size: 20rpx;
	letter-spacing: 3rpx;
	color: #79a3b0;
	margin-bottom: 8rpx;
}

.section-title {
	display: block;
	font-size: 34rpx;
	font-weight: 700;
	color: #225161;
}

.section-link {
	font-size: 24rpx;
	color: #54a8bd;
}

.banner-swiper {
	height: 280rpx;
}

.banner-card {
	height: 100%;
	overflow: hidden;
	border-radius: 30rpx;
	background: #ffffff;
	box-shadow: 0 18rpx 44rpx rgba(99, 154, 174, 0.1);
}

.banner-stats-card {
	padding: 28rpx;
	box-sizing: border-box;
	background: linear-gradient(135deg, #8ed1f3 0%, #7cdec7 100%);
}

.banner-stats-grid {
	height: 100%;
	display: grid;
	grid-template-columns: repeat(2, 1fr);
	gap: 18rpx;
}

.banner-stat-item {
	border-radius: 24rpx;
	padding: 24rpx;
	background: rgba(255, 255, 255, 0.46);
	border: 1px solid rgba(255, 255, 255, 0.7);
	display: flex;
	flex-direction: column;
	justify-content: center;
}

.banner-stat-label {
	display: block;
	font-size: 24rpx;
	color: #efffff;
}

.banner-stat-value {
	display: block;
	margin-top: 14rpx;
	font-size: 46rpx;
	font-weight: 700;
	color: #ffffff;
}

.banner-image {
	width: 100%;
	height: 100%;
}

.banner-fallback {
	height: 100%;
	padding: 34rpx 30rpx;
	box-sizing: border-box;
	background:
		radial-gradient(circle at top right, rgba(255, 255, 255, 0.3), transparent 30%),
		linear-gradient(135deg, #8fd0f1 0%, #86c5ef 48%, #73dbc3 100%);
	display: flex;
	flex-direction: column;
	justify-content: flex-end;
}

.fallback-tag {
	font-size: 20rpx;
	letter-spacing: 2rpx;
	color: rgba(230, 238, 255, 0.82);
}

.fallback-title {
	margin-top: 14rpx;
	font-size: 38rpx;
	font-weight: 700;
	line-height: 1.4;
	color: #ffffff;
}

.fallback-desc {
	margin-top: 12rpx;
	font-size: 24rpx;
	line-height: 1.7;
	color: rgba(237, 244, 255, 0.88);
}

.feed-list {
	display: flex;
	flex-direction: column;
	gap: 20rpx;
}

.feed-card {
	display: flex;
	align-items: stretch;
	gap: 20rpx;
	padding: 20rpx;
	background: rgba(255, 255, 255, 0.96);
	border-radius: 28rpx;
	box-shadow: 0 16rpx 40rpx rgba(99, 154, 174, 0.08);
}

.feed-image {
	width: 180rpx;
	height: 180rpx;
	border-radius: 22rpx;
	flex-shrink: 0;
	background: #dff1f3;
}

.feed-body {
	flex: 1;
	min-width: 0;
}

.feed-topline {
	display: flex;
	align-items: center;
	justify-content: space-between;
	gap: 12rpx;
}

.feed-tag,
.feed-state {
	font-size: 20rpx;
	color: #5f8792;
	background: #edf7f8;
	border-radius: 999px;
	padding: 6rpx 14rpx;
}

.feed-title {
	display: block;
	margin-top: 14rpx;
	font-size: 30rpx;
	font-weight: 700;
	color: #24485a;
	line-height: 1.45;
}

.feed-desc {
	display: -webkit-box;
	margin-top: 10rpx;
	font-size: 23rpx;
	line-height: 1.7;
	color: #6e8a97;
	overflow: hidden;
	-webkit-line-clamp: 2;
	-webkit-box-orient: vertical;
}

.feed-meta {
	display: flex;
	flex-direction: column;
	gap: 8rpx;
	margin-top: 16rpx;
}

.feed-meta-item {
	font-size: 22rpx;
	color: #5b8594;
}

.empty-panel {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 56rpx 24rpx;
	background: rgba(255, 255, 255, 0.82);
	border-radius: 28rpx;
}

.empty-title {
	margin-top: 18rpx;
	font-size: 28rpx;
	font-weight: 600;
	color: #24485a;
}

.empty-desc {
	margin-top: 10rpx;
	font-size: 23rpx;
	line-height: 1.6;
	color: #6d90a0;
	text-align: center;
}
</style>
