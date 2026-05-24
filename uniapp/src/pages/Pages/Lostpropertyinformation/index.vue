<template>
	<view class="detail-page">
		<scroll-view class="content-scroll" scroll-y>
			<view class="swiper-section">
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
					<text class="status-tag">{{ info.state || info.status || '未认领' }}</text>
					<text class="time-text">{{ info.pickupTime || info.pickupthetime || '时间待补充' }}</text>
				</view>
				<text class="title">{{ info.title || info.itemName || info.name || '未命名物品' }}</text>
				<view class="tag-row">
					<text class="tag">{{ info.itemCategory || info.classify || '招领信息' }}</text>
					<text class="tag">{{ info.claimLocation || info.claimplace || '认领点待补充' }}</text>
				</view>
			</view>

			<view class="specs-card">
				<text class="card-title">详细信息</text>
				<view class="specs-grid">
					<view class="spec-item">
						<text class="spec-label">物品名称</text>
						<text class="spec-value">{{ info.itemName || info.name || '-' }}</text>
					</view>
					<view class="spec-item">
						<text class="spec-label">物品分类</text>
						<text class="spec-value">{{ info.itemCategory || info.classify || '-' }}</text>
					</view>
					<view class="spec-item">
						<text class="spec-label">拾取地点</text>
						<text class="spec-value">{{ info.pickupLocation || info.pickuplocation || '-' }}</text>
					</view>
					<view class="spec-item">
						<text class="spec-label">认领地点</text>
						<text class="spec-value">{{ info.claimLocation || info.claimplace || '-' }}</text>
					</view>
					<view class="spec-item">
						<text class="spec-label">联系方式</text>
						<text class="spec-value">{{ info.contactInformation || info.contactinformation || '-' }}</text>
					</view>
					<view class="spec-item">
						<text class="spec-label">认领要求</text>
						<text class="spec-value">{{ info.claimRequirement || '-' }}</text>
					</view>
				</view>
			</view>

			<view class="desc-card">
				<text class="card-title">招领说明</text>
				<text class="desc-text">{{ info.detailDescription || info.details || info.profile || '暂无说明' }}</text>
			</view>
		</scroll-view>

		<view class="bottom-bar">
			<view class="btn-buy" :class="{ disabled: claimDisabled }" @click="GoClaimtheitem">{{ claimButtonText }}</view>
		</view>
	</view>
</template>

<script setup>
import { onLoad } from '@dcloudio/uni-app';
import { computed, reactive, ref } from 'vue';
import { DisposeImageUrl, BianMaData } from '@/utils/func';
import request from '@/utils/request';
import { useStore } from '@/store';

const useState = useStore();
const info = reactive({
	backPhotoArr: []
});
const currentId = ref(0);
const FOUND_CLAIMED = '已认领';
const FOUND_PENDING = '认领审核中';
const CLAIM_STATUS_PENDING = 'PENDING_REVIEW';
const CLAIM_STATUS_APPROVED = 'APPROVED';

const normalizeClaimState = (value) => String(value || '').trim();

const claimDisabled = computed(() => {
	const state = normalizeClaimState(info.state || info.status);
	return [FOUND_CLAIMED, FOUND_PENDING, '已关闭', CLAIM_STATUS_APPROVED, CLAIM_STATUS_PENDING, 'CLAIMED', 'PENDING_CLAIM'].includes(state);
});

const claimButtonText = computed(() => {
	const state = normalizeClaimState(info.state || info.status);
	if ([FOUND_CLAIMED, CLAIM_STATUS_APPROVED, 'CLAIMED'].includes(state)) return '已认领';
	if ([FOUND_PENDING, CLAIM_STATUS_PENDING, 'PENDING_CLAIM'].includes(state)) return '审核中';
	return '认领';
});

const GoClaimtheitem = () => {
	if (claimDisabled.value) return;
	uni.navigateTo({
		url: '/pages/Pages/Claimtheitem/create?type=6&editVal=' + BianMaData(info)
	});
};

const GetDetails = async (id) => {
	const { code, data } = await request.post('/found_item/info', { id });
	if (code != '0') return;
	Object.assign(info, data);
	if (data?.photos) {
		info.backPhotoArr = JSON.parse(data.photos).map((i) => DisposeImageUrl(i));
	} else if (data?.photo) {
		info.backPhotoArr = [DisposeImageUrl(data.photo)];
	} else {
		info.backPhotoArr = [];
	}
};

const DisLogin = async () => {
	const resultRes = await useState.IsLogin();
	if (!resultRes) {
		return uni.redirectTo({ url: '/pages/Login/index' });
	}
};

onLoad(async (e) => {
	await DisLogin();
	await GetDetails(e.id);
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
		linear-gradient(180deg, #ebf8ff 0%, #f3fcff 30%, #f8fffd 100%);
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
	box-shadow: 0 14px 36px rgba(99, 154, 174, 0.1);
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
	background: #edf7f8;
	color: #4e97aa;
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
	background: #eef8f7;
	border-radius: 999px;
	font-size: 12px;
	color: #5b8594;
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
}

.btn-buy {
	height: 44px;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 22px;
	background: linear-gradient(135deg, #7ec9f5 0%, #71d8c3 100%);
	color: #fff;
	font-size: 15px;
	font-weight: 600;
}

.btn-buy.disabled {
	background: #b9c9cf;
}
</style>
