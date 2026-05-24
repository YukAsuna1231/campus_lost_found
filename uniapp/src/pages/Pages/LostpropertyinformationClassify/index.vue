<template>
	<view class="mix-page">
		<view class="bg-orb orb-left"></view>
		<view class="bg-orb orb-right"></view>

		<scroll-view class="page-scroll" scroll-y>
			<view class="hero-top">
				<view>
					<text class="hero-kicker">小区寻物</text>
					<text class="hero-title">小区寻物信息中心</text>
				</view>
				<view class="hero-search-btn" @click="focusSearch">
					<uv-icon name="search" size="18" color="#ffffff"></uv-icon>
				</view>
			</view>

			<view class="search-panel">
				<uv-search
					ref="searchRef"
					v-model="keyword"
					:showAction="false"
					placeholder="搜索名称、拼音、时间、地点"
					bgColor="#f2f6ff"
					@change="handleSearch"
					@search="handleSearch"
				></uv-search>
				<view class="type-tabs">
					<view class="type-tab" :class="{ active: activeTab === 'lost' }" @click="activeTab = 'lost'">失物</view>
					<view class="type-tab" :class="{ active: activeTab === 'found' }" @click="activeTab = 'found'">拾物</view>
				</view>
				<text class="search-tip">支持中文、拼音、首字母，以及时间地点模糊搜索</text>
			</view>

			<view v-if="showLostSection" class="section-card">
				<view class="section-header">
					<view>
						<text class="section-kicker">失物信息</text>
						<text class="section-title">全部失物</text>
					</view>
					<text class="section-count">{{ filteredLostItems.length }} 条</text>
				</view>

				<view v-if="filteredLostItems.length" class="feed-list">
					<view class="feed-card" v-for="item in filteredLostItems" :key="'lost-' + item.id" @click="goLostDetails(item)">
						<image class="feed-image" :src="DisposeImageUrl(item.photo)" mode="aspectFill"></image>
						<view class="feed-body">
							<view class="feed-topline">
								<text class="feed-tag lost-tag">失物</text>
								<text class="feed-state">{{ formatLostStatus(item.status) }}</text>
							</view>
							<text class="feed-title">{{ item.title || item.itemName || '未命名失物' }}</text>
							<text class="feed-desc">{{ item.detailDescription || item.featureDescription || '暂无更多说明' }}</text>
							<view class="feed-meta">
								<text class="feed-meta-item">丢失地点 {{ item.lostLocation || '待补充' }}</text>
								<text class="feed-meta-item">丢失时间 {{ formatValue(item.lostTime) }}</text>
							</view>
						</view>
					</view>
				</view>

				<view class="empty-panel" v-else>
					<text class="empty-title">没有匹配到失物信息</text>
				</view>
			</view>

			<view v-if="showFoundSection" class="section-card">
				<view class="section-header">
					<view>
						<text class="section-kicker">招领信息</text>
						<text class="section-title">全部拾物</text>
					</view>
					<text class="section-count">{{ filteredFoundItems.length }} 条</text>
				</view>

				<view v-if="filteredFoundItems.length" class="feed-list">
					<view class="feed-card" v-for="item in filteredFoundItems" :key="'found-' + item.id" @click="goFoundDetails(item)">
						<image class="feed-image" :src="DisposeImageUrl(item.photo)" mode="aspectFill"></image>
						<view class="feed-body">
							<view class="feed-topline">
								<text class="feed-tag found-tag">拾物</text>
								<text class="feed-state">{{ formatFoundStatus(item.status || item.state) }}</text>
							</view>
							<text class="feed-title">{{ item.title || item.itemName || item.name || '未命名物品' }}</text>
							<text class="feed-desc">{{ item.detailDescription || item.details || item.profile || '点击查看详细招领信息。' }}</text>
							<view class="feed-meta">
								<text class="feed-meta-item">拾取地点 {{ item.pickupLocation || item.pickuplocation || '待补充' }}</text>
								<text class="feed-meta-item">认领地点 {{ item.claimLocation || item.claimplace || '待补充' }}</text>
							</view>
						</view>
					</view>
				</view>

				<view class="empty-panel" v-else>
					<text class="empty-title">没有匹配到拾物信息</text>
				</view>
			</view>
		</scroll-view>
	</view>
</template>

<script setup>
import { computed, ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { pinyin } from 'pinyin-pro';
import request from '@/utils/request';
import { DisposeImageUrl } from '@/utils/func';

const searchRef = ref(null);
const keyword = ref('');
const activeTab = ref('lost');
const lostItems = ref([]);
const foundItems = ref([]);

const getTimeValue = (value) => {
	if (!value) return Number.MAX_SAFE_INTEGER;
	const normalized = String(value).replace(' ', 'T');
	const time = new Date(normalized).getTime();
	return Number.isNaN(time) ? Number.MAX_SAFE_INTEGER : time;
};

const sortFoundItems = (list = []) =>
	[...list].sort((a, b) => {
		const topDiff = Number(b?.isTop || 0) - Number(a?.isTop || 0);
		if (topDiff !== 0) return topDiff;
		return getTimeValue(a?.addtime) - getTimeValue(b?.addtime) || Number(a?.id || 0) - Number(b?.id || 0);
	});

const normalizeText = (value) => String(value || '').trim().toLowerCase();

const buildSearchText = (item, fields) => {
	const raw = fields.map((field) => item?.[field] || '').join(' ');
	const plain = normalizeText(raw);
	const fullPinyin = pinyin(plain, { toneType: 'none', type: 'array' }).join(' ');
	const initials = pinyin(plain, { pattern: 'first', toneType: 'none' }).replace(/\s+/g, '');
	return `${plain} ${fullPinyin.toLowerCase()} ${initials.toLowerCase()}`;
};

const fuzzyFilter = (list, fields) => {
	const query = normalizeText(keyword.value);
	if (!query) return list;
	return list.filter((item) => buildSearchText(item, fields).includes(query));
};

const filteredLostItems = computed(() =>
	fuzzyFilter(lostItems.value, ['title', 'itemName', 'itemCategory', 'lostLocation', 'lostTime', 'featureDescription', 'detailDescription', 'rewardDescription'])
);

const filteredFoundItems = computed(() =>
	fuzzyFilter(foundItems.value, ['title', 'itemName', 'itemCategory', 'pickupLocation', 'pickupTime', 'claimLocation', 'detailDescription', 'claimRequirement', 'details', 'name', 'classify', 'pickuplocation', 'pickupthetime', 'claimplace', 'profile'])
);

const showLostSection = computed(() => activeTab.value === 'lost');
const showFoundSection = computed(() => activeTab.value === 'found');

const formatLostStatus = (value) => {
	const status = String(value || '').trim();
	if (!status || status === 'DISPLAYING') return '展示中';
	if (status === 'PENDING_REVIEW') return '待审核';
	if (status === 'APPROVED') return '已通过';
	if (status === 'REJECTED') return '已拒绝';
	if (status === 'CANCELLED') return '已取消';
	return status;
};

const formatFoundStatus = (value) => {
	const status = String(value || '').trim();
	if (!status || status === 'DISPLAYING') return '展示中';
	if (status === 'PENDING_REVIEW') return '待审核';
	if (status === 'APPROVED') return '已通过';
	if (status === 'REJECTED') return '已拒绝';
	if (status === 'CANCELLED') return '已取消';
	if (status === 'PENDING_CLAIM' || status === '认领审核中') return '审核中';
	if (status === 'CLAIMED' || status === '已认领') return '已认领';
	return status;
};

const getLostItems = async () => {
	const { code, data } = await request.post('/lostitem/list', {});
	if (code == '0') lostItems.value = data || [];
};

const getFoundItems = async () => {
	const { code, data } = await request.post('/found_item/list', {});
	if (code == '0') foundItems.value = sortFoundItems(data || []);
};

const focusSearch = () => {
	searchRef.value?.focus?.();
};

const handleSearch = () => {};

const goFoundDetails = ({ id }) => {
	uni.navigateTo({
		url: `/pages/Pages/Lostpropertyinformation/index?id=${id}`
	});
};

const goLostDetails = ({ id }) => {
	uni.navigateTo({
		url: `/pages/Pages/LostItem/index?id=${id}`
	});
};

const formatValue = (value) => value || '待补充';

onShow(async () => {
	await Promise.all([getLostItems(), getFoundItems()]);
});
</script>

<style lang="scss" scoped>
.mix-page {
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
	top: 140rpx;
	left: -90rpx;
	width: 260rpx;
	height: 260rpx;
	background: rgba(119, 191, 255, 0.34);
}

.orb-right {
	top: 520rpx;
	right: -100rpx;
	width: 320rpx;
	height: 320rpx;
	background: rgba(111, 226, 200, 0.24);
}

.page-scroll {
	position: relative;
	z-index: 2;
	height: 100vh;
	box-sizing: border-box;
	padding: 36rpx 28rpx calc(48rpx + env(safe-area-inset-bottom));
}

.hero-top {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 24rpx;
}

.hero-kicker {
	display: block;
	font-size: 22rpx;
	letter-spacing: 3rpx;
	color: #6a8ea3;
}

.hero-title {
	display: block;
	margin-top: 12rpx;
	font-size: 46rpx;
	font-weight: 700;
	color: #1f5564;
}

.hero-search-btn {
	width: 72rpx;
	height: 72rpx;
	border-radius: 24rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	background: linear-gradient(135deg, #7ec9f5 0%, #71d8c3 100%);
	border: 1px solid rgba(255, 255, 255, 0.72);
	box-shadow: 0 12rpx 28rpx rgba(87, 174, 197, 0.22);
}

.search-panel,
.section-card {
	background: rgba(255, 255, 255, 0.96);
	border-radius: 32rpx;
	padding: 24rpx;
	box-shadow: 0 18rpx 44rpx rgba(99, 154, 174, 0.1);
}

.type-tabs {
	display: grid;
	grid-template-columns: repeat(2, 1fr);
	gap: 14rpx;
	margin-top: 18rpx;
}

.type-tab {
	height: 72rpx;
	border-radius: 20rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 25rpx;
	font-weight: 600;
	color: #61808f;
	background: #eef8f7;
}

.type-tab.active {
	background: linear-gradient(135deg, #7fcaf3 0%, #74dcc6 100%);
	color: #fff;
}

.search-tip {
	display: block;
	margin-top: 16rpx;
	font-size: 22rpx;
	color: #7b9aa6;
}

.section-card {
	margin-bottom: 22rpx;
	margin-top: 24rpx;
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

.section-count {
	font-size: 24rpx;
	color: #62a4b6;
}

.feed-list {
	display: flex;
	flex-direction: column;
	gap: 20rpx;
}

.feed-card {
	display: flex;
	gap: 20rpx;
	padding: 20rpx;
	background: #fff;
	border-radius: 28rpx;
	box-shadow: 0 12rpx 30rpx rgba(22, 51, 119, 0.06);
}

.feed-image {
	width: 170rpx;
	height: 170rpx;
	border-radius: 22rpx;
	background: #dfe8ff;
	flex-shrink: 0;
}

.feed-body {
	flex: 1;
	min-width: 0;
}

.feed-topline {
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.feed-tag,
.feed-state {
	font-size: 20rpx;
	border-radius: 999px;
	padding: 6rpx 14rpx;
	background: #eef2ff;
	color: #5570bf;
}

.found-tag {
	background: #edf8f7;
	color: #3b9c93;
}

.found-tag {
	background: #edf8f7;
	color: #3b9c93;
}

.feed-title {
	display: block;
	margin-top: 14rpx;
	font-size: 30rpx;
	font-weight: 700;
	color: #182b5b;
}

.feed-desc {
	display: -webkit-box;
	margin-top: 10rpx;
	font-size: 23rpx;
	line-height: 1.7;
	color: #7584ab;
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
	color: #4762a4;
}

.empty-panel {
	padding: 50rpx 0 20rpx;
	text-align: center;
}

.empty-title {
	font-size: 24rpx;
	color: #89a0ab;
}
</style>
