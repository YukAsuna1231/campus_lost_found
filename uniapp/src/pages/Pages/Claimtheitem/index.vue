<template>
	<view class="list-page">
		<scroll-view class="content" scroll-y>
			<view v-if="claimList.length" class="card-list">
				<view class="claim-card" v-for="item in claimList" :key="item.id" @longpress="handleLongPress(item)">
					<view class="card-header">
						<text class="item-name">{{ getItemTitle(item) }}</text>
						<text class="status-badge" :class="getStatusClass(item)">{{ normalizeStatus(item.status || item.shenhe) }}</text>
					</view>

					<view class="card-content">
						<view class="detail-item">
							<text class="detail-label">认领人</text>
							<text class="detail-value">{{ item.username || '-' }}</text>
						</view>
						<view class="detail-item">
							<text class="detail-label">联系方式</text>
							<text class="detail-value">{{ item.contact_information || item.contactinformation || '-' }}</text>
						</view>
						<view class="detail-item">
							<text class="detail-label">认领原因</text>
							<text class="detail-value reason">{{ item.claim_reason || item.reasonforclaim || '-' }}</text>
						</view>
						<view class="detail-item">
							<text class="detail-label">补充说明</text>
							<text class="detail-value reason">{{ item.qualification_note || '-' }}</text>
						</view>
						<view class="detail-item">
							<text class="detail-label">审核人</text>
							<text class="detail-value">{{ item.reviewer_name || item.addusername || '-' }}</text>
						</view>
						<view class="detail-item">
							<text class="detail-label">审核回复</text>
							<text class="detail-value reason">{{ item.review_reply || item.shenhehuifu || '-' }}</text>
						</view>
					</view>

					<view class="action-buttons" v-if="canCancel(item)">
						<view class="action-btn cancel-btn" @click.stop="cancelRow(item)">取消认领</view>
					</view>
				</view>
			</view>

			<uv-empty v-else mode="message"></uv-empty>
		</scroll-view>
	</view>
</template>

<script setup>
import request from '@/utils/request';
import { useStore } from '@/store';
import { BianMaData } from '@/utils/func';

const useState = useStore();
const claimList = ref([]);

const STATUS_PENDING = 'PENDING_REVIEW';
const STATUS_APPROVED = 'APPROVED';
const STATUS_REJECTED = 'REJECTED';
const STATUS_CANCELLED = 'CANCELLED';
const FOUND_UNCLAIMED = '未认领';
const FOUND_CLAIMED = '已认领';
const FOUND_PENDING = '认领审核中';

const isSuccess = (code) => String(code) === '0';

const normalizeStatus = (status) => {
	switch (String(status || '').trim()) {
		case STATUS_PENDING:
			return '待审核';
		case STATUS_APPROVED:
			return '已通过';
		case STATUS_REJECTED:
			return '已拒绝';
		case STATUS_CANCELLED:
			return '已取消';
		default:
			return String(status || '待审核');
	}
};

const getItemTitle = (item) => item.found_item_title || item.name || '未命名物品';

const getFoundItemId = (item) => item.found_item_id || item.shenheid || item.id;

const canCancel = (item) => String(item.status || item.shenhe || '').trim() === STATUS_PENDING;

const syncFoundItemStatus = async (itemId, statusText) => {
	if (!itemId) return;
	try {
		await request.post(
			'/found_item/update',
			{
				id: itemId,
				state: statusText,
				status: statusText
			},
			false
		);
	} catch (error) {
		console.error('同步招领状态失败:', error);
	}
};

const refreshFoundStatusByClaim = async (item) => {
	const status = String(item.status || item.shenhe || '').trim();
	const foundItemId = getFoundItemId(item);
	if (status === STATUS_APPROVED) {
		await syncFoundItemStatus(foundItemId, FOUND_CLAIMED);
		return;
	}
	if (status === STATUS_REJECTED || status === STATUS_CANCELLED) {
		await syncFoundItemStatus(foundItemId, FOUND_UNCLAIMED);
		return;
	}
	if (status === STATUS_PENDING) {
		await syncFoundItemStatus(foundItemId, FOUND_PENDING);
	}
};

const getData = async () => {
	try {
		const { code, data } = await request.post('/claim_application/list', {
			userid: useState.$state.userid
		});
		if (!isSuccess(code)) {
			return uni.showToast({ title: '获取列表失败', icon: 'none' });
		}
		claimList.value = data || [];
		for (const item of claimList.value) {
			await refreshFoundStatusByClaim(item);
		}
	} catch (error) {
		console.error('获取认领列表失败:', error);
		uni.showToast({ title: '网络异常，请稍后重试', icon: 'none' });
	}
};

const cancelRow = (item) => {
	uni.showModal({
		title: '确认取消',
		content: '确定取消这条认领申请吗？',
		success: async ({ confirm }) => {
			if (!confirm) return;
			try {
				const payload = {
					id: item.id,
					status: STATUS_CANCELLED
				};
				const { code } = await request.post('/claim_application/update', payload);
				if (!isSuccess(code)) {
					return uni.showToast({ title: '取消失败', icon: 'none' });
				}
				await syncFoundItemStatus(getFoundItemId(item), FOUND_UNCLAIMED);
				uni.showToast({ title: '已取消', icon: 'success' });
				await getData();
			} catch (error) {
				console.error('取消认领失败:', error);
				uni.showToast({ title: '网络异常，请稍后重试', icon: 'none' });
			}
		}
	});
};

const handleLongPress = (item) => {
	const rawStatus = String(item.status || item.shenhe || '').trim();
	const actions = rawStatus === STATUS_PENDING ? ['编辑申请', '删除记录'] : ['删除记录'];

	uni.showActionSheet({
		itemList: actions,
		success: ({ tapIndex }) => {
			if (rawStatus === STATUS_PENDING && tapIndex === 0) {
				return uni.navigateTo({
					url: '/pages/Pages/Claimtheitem/create?type=1&editVal=' + BianMaData(item)
				});
			}

			const deleteIndex = rawStatus === STATUS_PENDING ? 1 : 0;
			if (tapIndex !== deleteIndex) return;

			uni.showModal({
				title: '确认删除',
				content: '确定删除这条认领记录吗？',
				success: async ({ confirm }) => {
					if (!confirm) return;
					try {
						const { code } = await request.post('/claim_application/delete', [item.id]);
						if (!isSuccess(code)) {
							return uni.showToast({ title: '删除失败', icon: 'none' });
						}
						if (rawStatus === STATUS_PENDING) {
							await syncFoundItemStatus(getFoundItemId(item), FOUND_UNCLAIMED);
						}
						uni.showToast({ title: '删除成功', icon: 'success' });
						await getData();
					} catch (error) {
						console.error('删除认领记录失败:', error);
						uni.showToast({ title: '网络异常，请稍后重试', icon: 'none' });
					}
				}
			});
		}
	});
};

const getStatusClass = (item) => {
	switch (String(item.status || item.shenhe || '').trim()) {
		case STATUS_APPROVED:
			return 'status-approved';
		case STATUS_PENDING:
			return 'status-pending';
		case STATUS_REJECTED:
			return 'status-rejected';
		case STATUS_CANCELLED:
			return 'status-cancelled';
		default:
			return '';
	}
};

onMounted(() => {
	getData();
	uni.$on('updateData', getData);
});

onUnmounted(() => {
	uni.$off('updateData', getData);
});
</script>

<style lang="scss" scoped>
.list-page {
	width: 100vw;
	height: calc(100vh - env(safe-area-inset-bottom));
	display: flex;
	flex-direction: column;
	background:
		radial-gradient(circle at top left, rgba(124, 173, 255, 0.24), transparent 32%),
		radial-gradient(circle at top right, rgba(106, 219, 199, 0.18), transparent 28%),
		linear-gradient(180deg, #ebf8ff 0%, #f3fcff 30%, #f8fffd 100%);
}

.content {
	flex: 1;
	padding: 24rpx;
	box-sizing: border-box;
}

.card-list {
	display: flex;
	flex-direction: column;
	gap: 18rpx;
}

.claim-card {
	background: rgba(255, 255, 255, 0.94);
	border-radius: 24rpx;
	padding: 24rpx;
	box-shadow: 0 14rpx 40rpx rgba(99, 154, 174, 0.1);
	border: 1px solid rgba(255, 255, 255, 0.88);
}

.card-header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	gap: 12rpx;
	padding-bottom: 16rpx;
	border-bottom: 1px solid #edf4f6;
}

.item-name {
	font-size: 30rpx;
	font-weight: 700;
	color: #24485a;
}

.status-badge {
	padding: 6rpx 16rpx;
	border-radius: 999rpx;
	font-size: 20rpx;
	color: #fff;
}

.status-approved {
	background: #51b687;
}

.status-pending {
	background: #f3b94b;
}

.status-rejected {
	background: #e46a6a;
}

.status-cancelled {
	background: #9aa8b0;
}

.card-content {
	display: flex;
	flex-direction: column;
	gap: 14rpx;
	margin-top: 18rpx;
}

.detail-item {
	display: flex;
	justify-content: space-between;
	align-items: flex-start;
	gap: 16rpx;
}

.detail-label {
	font-size: 24rpx;
	color: #7a96a3;
	flex-shrink: 0;
}

.detail-value {
	font-size: 24rpx;
	color: #24485a;
	text-align: right;
	line-height: 1.6;
}

.reason {
	max-width: 420rpx;
	word-break: break-all;
}

.action-buttons {
	margin-top: 18rpx;
	padding-top: 18rpx;
	border-top: 1px solid #edf4f6;
}

.action-btn {
	width: 100%;
	border-radius: 20rpx;
	font-size: 26rpx;
	padding: 16rpx 0;
	color: #fff;
	text-align: center;
}

.cancel-btn {
	background: linear-gradient(135deg, #f29f72 0%, #ea6f6f 100%);
}
</style>
