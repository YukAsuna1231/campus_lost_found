<template>
	<view class="detail-page">
		<scroll-view class="content-scroll" scroll-y>
			<view class="swiper-section" v-if="info.backPhotoArr.length">
				<uv-swiper height="320" :list="info.backPhotoArr" :autoplay="true" @change="e => currentId = e.current">
					<template v-slot:indicator>
						<view class="custom-indicator">
							<view
								class="indicator-dot"
								v-for="(item, index) in info.backPhotoArr"
								:key="index"
								:class="{ active: currentId === index }"
							></view>
						</view>
					</template>
				</uv-swiper>
			</view>

			<view class="info-card">
				<view class="status-row">
					<text class="status-tag">{{ formatStatus(info.status) }}</text>
					<text class="time-text">{{ info.lostTime || '时间待补充' }}</text>
				</view>
				<text class="title">{{ info.title || info.itemName || '未命名失物' }}</text>
				<view class="tag-row">
					<text class="tag">{{ info.itemCategory || '失物信息' }}</text>
					<text class="tag">{{ info.lostLocation || '丢失地点待补充' }}</text>
				</view>
			</view>

			<view class="specs-card">
				<text class="card-title">详细信息</text>
				<view class="specs-grid">
					<view class="spec-item">
						<text class="spec-label">物品名称</text>
						<text class="spec-value">{{ info.itemName || '-' }}</text>
					</view>
					<view class="spec-item">
						<text class="spec-label">物品分类</text>
						<text class="spec-value">{{ info.itemCategory || '-' }}</text>
					</view>
					<view class="spec-item">
						<text class="spec-label">丢失地点</text>
						<text class="spec-value">{{ info.lostLocation || '-' }}</text>
					</view>
					<view class="spec-item">
						<text class="spec-label">丢失时间</text>
						<text class="spec-value">{{ info.lostTime || '-' }}</text>
					</view>
					<view class="spec-item">
						<text class="spec-label">联系方式</text>
						<text class="spec-value">{{ info.contactInformation || '-' }}</text>
					</view>
					<view class="spec-item">
						<text class="spec-label">酬谢说明</text>
						<text class="spec-value">{{ info.rewardDescription || '无' }}</text>
					</view>
				</view>
			</view>

			<view class="desc-card">
				<text class="card-title">关键特征</text>
				<text class="desc-text">{{ info.featureDescription || '暂无说明' }}</text>
			</view>

			<view class="desc-card">
				<text class="card-title">补充说明</text>
				<text class="desc-text">{{ info.detailDescription || '暂无说明' }}</text>
			</view>
		</scroll-view>

		<view class="bottom-bar">
			<view class="btn-secondary" @click="goPublishFound">我捡到了，去发布招领</view>
			<view class="btn-primary" :class="{ disabled: !info.contactInformation }" @click="contactOwner">联系失主</view>
		</view>
	</view>
</template>

<script setup>
import { onLoad } from '@dcloudio/uni-app';
import { reactive, ref } from 'vue';
import { DisposeImageUrl } from '@/utils/func';
import request from '@/utils/request';
import { useStore } from '@/store';

const useState = useStore();
const info = reactive({
	backPhotoArr: []
});
const currentId = ref(0);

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
		default:
			return status || '展示中';
	}
};

const getDetails = async (id) => {
	const { code, data } = await request.post('/lostitem/info', { id });
	if (code != '0' || !data) return;
	Object.assign(info, data);
	if (data?.photos) {
		info.backPhotoArr = JSON.parse(data.photos).map((item) => DisposeImageUrl(item));
	} else if (data?.photo) {
		info.backPhotoArr = [DisposeImageUrl(data.photo)];
	} else {
		info.backPhotoArr = [];
	}
};

const ensureLogin = async () => {
	const result = await useState.IsLogin();
	if (!result) {
		uni.redirectTo({ url: '/pages/Login/index' });
		return false;
	}
	return true;
};

const contactOwner = async () => {
	const ok = await ensureLogin();
	if (!ok) return;
	if (!info.contactInformation) {
		return uni.showToast({ title: '暂无联系方式', icon: 'none' });
	}
	uni.makePhoneCall({
		phoneNumber: String(info.contactInformation)
	});
};

const goPublishFound = async () => {
	const ok = await ensureLogin();
	if (!ok) return;
	uni.navigateTo({
		url: '/pages/Pages/Lostpropertyinformation/create'
	});
};

onLoad(async (e) => {
	const ok = await ensureLogin();
	if (!ok) return;
	await getDetails(e.id);
});
</script>

<style lang="scss" scoped>
.detail-page {
	width: 100vw;
	height: 100vh;
	display: flex;
	flex-direction: column;
	background:
		radial-gradient(circle at top left, rgba(124, 173, 255, 0.22), transparent 30%),
		radial-gradient(circle at top right, rgba(106, 219, 199, 0.18), transparent 28%),
		linear-gradient(180deg, #eef6ff 0%, #f7fbff 100%);
}

.content-scroll {
	flex: 1;
	height: 0;
	padding-bottom: 12px;
}

.swiper-section,
.info-card,
.specs-card,
.desc-card {
	background: rgba(255, 255, 255, 0.94);
	margin: 12px;
	border-radius: 22px;
	padding: 16px;
	box-shadow: 0 14px 36px rgba(80, 110, 174, 0.08);
}

.swiper-section {
	padding: 12px;
}

.swiper-section :deep(.uv-swiper__wrapper) {
	border-radius: 14px;
	overflow: hidden;
}

.custom-indicator {
	position: absolute;
	bottom: 16px;
	left: 50%;
	transform: translateX(-50%);
	display: flex;
	gap: 6px;
	padding: 6px 10px;
	background: rgba(34, 81, 97, 0.14);
	border-radius: 10px;
}

.indicator-dot {
	width: 6px;
	height: 6px;
	background: rgba(255, 255, 255, 0.5);
	border-radius: 3px;
}

.indicator-dot.active {
	width: 16px;
	background: #fff;
}

.status-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.status-tag {
	padding: 6px 12px;
	border-radius: 999px;
	background: #edf2ff;
	color: #5472d3;
	font-size: 12px;
}

.time-text {
	font-size: 12px;
	color: #7b96a0;
}

.title {
	display: block;
	margin-top: 14px;
	font-size: 18px;
	font-weight: 700;
	color: #24485a;
}

.tag-row {
	display: flex;
	flex-wrap: wrap;
	gap: 8px;
	margin-top: 12px;
}

.tag {
	padding: 4px 10px;
	background: #eef3ff;
	border-radius: 999px;
	font-size: 12px;
	color: #5b70a8;
}

.card-title {
	display: block;
	margin-bottom: 12px;
	font-size: 15px;
	font-weight: 700;
	color: #24485a;
}

.specs-grid {
	display: grid;
	grid-template-columns: repeat(2, 1fr);
	gap: 12px;
}

.spec-item {
	display: flex;
	flex-direction: column;
	gap: 4px;
}

.spec-label {
	font-size: 11px;
	color: #8aa0a9;
}

.spec-value {
	font-size: 13px;
	color: #24485a;
	font-weight: 500;
}

.desc-text {
	font-size: 14px;
	line-height: 1.8;
	color: #6e8a97;
}

.bottom-bar {
	padding: 12px;
	padding-bottom: calc(12px + env(safe-area-inset-bottom));
	background: rgba(255, 255, 255, 0.94);
	box-shadow: 0 -8px 24px rgba(99, 154, 174, 0.08);
	display: grid;
	grid-template-columns: 1fr 1fr;
	gap: 10px;
}

.btn-primary,
.btn-secondary {
	height: 44px;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 22px;
	font-size: 14px;
	font-weight: 600;
}

.btn-primary {
	background: linear-gradient(135deg, #70a6ff 0%, #5c87ff 100%);
	color: #fff;
}

.btn-primary.disabled {
	background: #b9c9cf;
}

.btn-secondary {
	background: #eef5ff;
	color: #4569b7;
}
</style>
