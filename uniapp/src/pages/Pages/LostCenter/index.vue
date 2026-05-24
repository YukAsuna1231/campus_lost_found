<template>
	<view class="center-page">
		<view class="bg-orb orb-left"></view>
		<scroll-view class="page-scroll" scroll-y>
			<view class="hero-top">
				<view>
					<text class="hero-kicker">小区寻物</text>
					<text class="hero-title">小区失物中心</text>
				</view>
				<view class="hero-search" @click="GoMixPage">
					<uv-icon name="search" size="18" color="#ffffff"></uv-icon>
				</view>
			</view>

			<view class="scene-panel">
				<view class="scene-tabs">
					<view class="scene-tab active">全部失物</view>
					<view class="scene-tab" @click="GoFoundCenter">全部拾物</view>
				</view>

				<view class="section-header">
					<view>
						<text class="section-kicker">我的失物</text>
						<text class="section-title">我的失物</text>
					</view>
					<text class="section-link" @click="GoMixPage">去查找</text>
				</view>

				<view class="action-grid top-action-grid">
					<view class="action-card action-card-blue" @click="GoMyLostList">
						<uv-icon name="file-text" size="22" color="#355dff"></uv-icon>
						<text class="action-title action-title-blue">自己丢的东西</text>
						<text class="action-desc">查看我发布的失物求助记录</text>
					</view>
					<view class="action-card action-card-blue" @click="GoPublishLost">
						<uv-icon name="plus-circle" size="22" color="#355dff"></uv-icon>
						<text class="action-title action-title-blue">发布失物</text>
						<text class="action-desc">发布一条新的失物求助信息</text>
					</view>
				</view>

				<view class="hint-card">
					<text class="hint-title">失物线索参考</text>
					<text class="hint-desc">下方仅保留拾物线索，方便失主快速对照查找。</text>
				</view>

				<view class="feed-list" v-if="foundItems.length">
					<view class="feed-card" v-for="item in foundItems" :key="item.id" @click="GoFoundDetails(item)">
						<image class="feed-image" :src="DisposeImageUrl(item.photo)" mode="aspectFill"></image>
						<view class="feed-body">
							<view class="feed-topline">
								<text class="feed-tag">全部</text>
								<text class="feed-state">{{ item.status || item.state || '待认领' }}</text>
							</view>
							<text class="feed-title">{{ item.title || item.itemName || item.name || '未命名物品' }}</text>
							<text class="feed-desc">{{ item.detailDescription || item.details || item.profile || '点击查看详细招领线索。' }}</text>
							<view class="feed-meta">
								<text class="feed-meta-item">拾取地点 {{ item.pickupLocation || item.pickuplocation || '待补充' }}</text>
								<text class="feed-meta-item">认领点 {{ item.claimLocation || item.claimplace || '待补充' }}</text>
							</view>
						</view>
					</view>
				</view>
			</view>
		</scroll-view>
	</view>
</template>

<script setup>
import { onShow } from '@dcloudio/uni-app';
import request from '@/utils/request';
import { DisposeImageUrl } from '@/utils/func';
import { ref } from 'vue';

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

const GetFoundItems = async () => {
	const { code, data } = await request.post('/found_item/list', {});
	if (code == '0') foundItems.value = sortFoundItems(data || []);
};

const GoMyLostList = () => uni.navigateTo({ url: '/pages/Pages/LostItem/list' });
const GoPublishLost = () => uni.navigateTo({ url: '/pages/Pages/LostItem/create' });
const GoFoundCenter = () => uni.navigateTo({ url: '/pages/Pages/FoundCenter/index' });
const GoMixPage = () => uni.switchTab({ url: '/pages/Pages/LostpropertyinformationClassify/index' });
const GoFoundDetails = ({ id }) => uni.navigateTo({ url: `/pages/Pages/Lostpropertyinformation/index?id=${id}` });

onShow(() => {
	GetFoundItems();
});
</script>

<style lang="scss" scoped>
.center-page {
	min-height: 100vh;
	background: linear-gradient(180deg, #071a47 0%, #10358d 34%, #eef3ff 74%, #f8fbff 100%);
	position: relative;
}
.bg-orb { position: absolute; top: 140rpx; left: -90rpx; width: 260rpx; height: 260rpx; border-radius: 999px; filter: blur(18px); background: rgba(105, 163, 255, 0.35); }
.page-scroll { height: 100vh; box-sizing: border-box; padding: 36rpx 28rpx calc(48rpx + env(safe-area-inset-bottom)); position: relative; z-index: 2; }
.hero-top,.section-header,.feed-topline { display:flex; align-items:center; justify-content:space-between; }
.hero-top { margin-bottom:24rpx; }
.hero-kicker,.section-kicker { display:block; font-size:22rpx; letter-spacing:3rpx; color:rgba(228,236,255,.82); }
.hero-title { display:block; margin-top:12rpx; font-size:46rpx; font-weight:700; color:#fff; }
.hero-search { width:72rpx; height:72rpx; border-radius:24rpx; display:flex; align-items:center; justify-content:center; background:rgba(255,255,255,.14); border:1px solid rgba(255,255,255,.24); }
.scene-panel { background:rgba(255,255,255,.94); border-radius:34rpx; padding:24rpx; box-shadow:0 18rpx 44rpx rgba(26,55,126,.09); }
.scene-tabs,.action-grid { display:grid; grid-template-columns:repeat(2,1fr); gap:16rpx; }
.scene-tabs { margin-bottom:22rpx; }
.scene-tab { height:78rpx; border-radius:22rpx; display:flex; align-items:center; justify-content:center; font-size:27rpx; font-weight:600; color:#5f7199; background:#eef2ff; }
.scene-tab.active { background:linear-gradient(135deg,#355dff 0%,#4a78ff 100%); color:#fff; }
.section-kicker { color:#6d83c5; font-size:20rpx; margin-bottom:8rpx; }
.section-title { display:block; font-size:34rpx; font-weight:700; color:#17306d; }
.section-link { font-size:24rpx; color:#4d6bff; }
.top-action-grid { margin:18rpx 0; }
.action-card { border-radius:24rpx; padding:24rpx 22rpx; min-height:170rpx; background:linear-gradient(180deg,#f3f7ff 0%,#e6eeff 100%); }
.action-title { display:block; margin-top:18rpx; font-size:28rpx; font-weight:700; color:#1d43bf; }
.action-desc { display:block; margin-top:10rpx; font-size:22rpx; line-height:1.6; color:#6f81ab; }
.hint-card { background:#f5f8ff; border-radius:22rpx; padding:20rpx 22rpx; margin-bottom:18rpx; }
.hint-title { display:block; font-size:26rpx; font-weight:700; color:#17306d; }
.hint-desc { display:block; margin-top:8rpx; font-size:22rpx; line-height:1.6; color:#6e7ea7; }
.feed-list { display:flex; flex-direction:column; gap:20rpx; }
.feed-card { display:flex; gap:20rpx; padding:20rpx; background:#fff; border-radius:28rpx; box-shadow:0 12rpx 30rpx rgba(22,51,119,.06); }
.feed-image { width:170rpx; height:170rpx; border-radius:22rpx; background:#dfe8ff; flex-shrink:0; }
.feed-body { flex:1; min-width:0; }
.feed-tag,.feed-state { font-size:20rpx; border-radius:999px; padding:6rpx 14rpx; background:#eef2ff; color:#5570bf; }
.feed-title { display:block; margin-top:14rpx; font-size:30rpx; font-weight:700; color:#182b5b; }
.feed-desc { display:-webkit-box; margin-top:10rpx; font-size:23rpx; line-height:1.7; color:#7584ab; overflow:hidden; -webkit-line-clamp:2; -webkit-box-orient:vertical; }
.feed-meta { display:flex; flex-direction:column; gap:8rpx; margin-top:16rpx; }
.feed-meta-item { font-size:22rpx; color:#4762a4; }
</style>
