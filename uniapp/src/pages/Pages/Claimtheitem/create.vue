<template>
	<view class="claim-page">
		<scroll-view class="content-scroll" scroll-y>
			<view class="hero-card">
				<text class="hero-kicker">认领申请</text>
				<text class="hero-title">{{ isEdit ? '编辑认领申请' : '提交认领申请' }}</text>
				<text class="hero-desc">认领对象已锁定，请补充认领原因、身份证号和联系方式，便于发布者审核。</text>
			</view>

			<view class="form-card">
				<uv-form ref="formRef" :model="formData" :rules="formRules" labelPosition="top" labelWidth="100">
					<uv-form-item label="认领物品" prop="found_item_title" borderBottom>
						<uv-input v-model="formData.found_item_title" disabled border="none"></uv-input>
					</uv-form-item>

					<uv-form-item label="认领人" prop="username" borderBottom>
						<uv-input v-model="formData.username" disabled border="none"></uv-input>
					</uv-form-item>

					<uv-form-item label="身份证号" prop="identity_card" borderBottom>
						<uv-input
							v-model="formData.identity_card"
							placeholder="请输入15或18位身份证号"
							border="none"
							clearable
							type="idcard"
						></uv-input>
					</uv-form-item>

					<uv-form-item label="联系方式" prop="contact_information" borderBottom>
						<uv-input
							v-model="formData.contact_information"
							placeholder="请输入手机号或微信号"
							border="none"
							clearable
						></uv-input>
					</uv-form-item>

					<uv-form-item label="认领原因" prop="claim_reason" borderBottom>
						<uv-textarea
							v-model="formData.claim_reason"
							placeholder="请描述你能证明物品归属的信息，例如时间、地点、物品特征等"
							border="none"
						></uv-textarea>
					</uv-form-item>

					<uv-form-item label="补充说明" prop="qualification_note" borderBottom>
						<uv-textarea
							v-model="formData.qualification_note"
							placeholder="可选填写更多证明材料说明"
							border="none"
						></uv-textarea>
					</uv-form-item>
				</uv-form>
			</view>
		</scroll-view>

		<view class="bottom-action">
			<uv-button type="primary" shape="square" :text="isEdit ? '保存修改' : '提交认领'" @click="onSubmit"></uv-button>
		</view>

		<uv-notify ref="notifyRef"></uv-notify>
	</view>
</template>

<script setup>
import { onLoad } from '@dcloudio/uni-app';
import { reactive, ref } from 'vue';
import { JieMaData } from '@/utils/func';
import request from '@/utils/request';
import { useStore } from '@/store';

const useState = useStore();
const formRef = ref(null);
const notifyRef = ref(null);
const isEdit = ref(false);

const STATUS_PENDING = 'PENDING_REVIEW';
const FOUND_PENDING = '认领审核中';
const isSuccess = (code) => String(code) === '0';

const identityCardValidator = (rule, value, callback) => {
	if (!value) {
		callback(new Error('请填写身份证号'));
		return;
	}
	const normalized = String(value).trim().toUpperCase();
	const reg = /^(^\d{15}$)|(^\d{17}(\d|X)$)$/;
	if (!reg.test(normalized)) {
		callback(new Error('请输入正确的身份证号'));
		return;
	}
	callback();
};

const formData = reactive({
	id: undefined,
	found_item_id: '',
	found_item_title: '',
	userid: '',
	username: '',
	identity_card: '',
	contact_information: '',
	claim_reason: '',
	qualification_note: '',
	status: STATUS_PENDING
});

const formRules = reactive({
	found_item_title: {
		type: 'string',
		required: true,
		message: '认领对象不能为空',
		trigger: ['blur', 'change']
	},
	identity_card: [
		{
			required: true,
			message: '请填写身份证号',
			trigger: ['blur', 'change']
		},
		{
			validator: identityCardValidator,
			trigger: ['blur', 'change']
		}
	],
	contact_information: {
		type: 'string',
		required: true,
		message: '请填写联系方式',
		trigger: ['blur', 'change']
	},
	claim_reason: {
		type: 'string',
		required: true,
		message: '请填写认领原因',
		trigger: ['blur', 'change']
	}
});

const syncFoundItemStatus = async (statusText) => {
	if (!formData.found_item_id) return;
	try {
		await request.post(
			'/found_item/update',
			{
				id: formData.found_item_id,
				state: statusText,
				status: statusText
			},
			false
		);
	} catch (error) {
		console.error('同步招领状态失败', error);
	}
};

const loadCurrentUser = async () => {
	const userid = useState.$state.userid;
	if (!userid) return;
	formData.userid = userid;
	try {
		const { code, data } = await request.post('/user/info', { id: userid }, false);
		if (!isSuccess(code)) return;
		formData.username = data?.name || data?.username || '';
		if (!formData.contact_information) {
			formData.contact_information = data?.phone || data?.email || '';
		}
	} catch (error) {
		console.error('获取当前用户信息失败:', error);
	}
};

const applyClaimTarget = (target) => {
	formData.found_item_id = target?.id || target?.found_item_id || '';
	formData.found_item_title = target?.title || target?.itemName || target?.name || target?.found_item_title || '';
	if (!formData.contact_information) {
		formData.contact_information = target?.contact_information || target?.contactinformation || target?.contactInformation || '';
	}
};

const onSubmit = () => {
	formRef.value
		.validate()
		.then(async () => {
			const payload = {
				id: formData.id,
				foundItemId: formData.found_item_id,
				foundItemTitle: formData.found_item_title,
				userid: formData.userid,
				username: formData.username,
				identityCard: String(formData.identity_card || '').trim().toUpperCase(),
				contactInformation: formData.contact_information,
				claimReason: formData.claim_reason,
				qualificationNote: formData.qualification_note,
				status: STATUS_PENDING
			};

			try {
				const { code } = await request.post(`/claim_application/${formData.id ? 'update' : 'save'}`, payload);
				if (!isSuccess(code)) {
					return uni.showToast({ title: isEdit.value ? '保存失败' : '提交失败', icon: 'none' });
				}

				await syncFoundItemStatus(FOUND_PENDING);

				uni.showToast({
					title: isEdit.value ? '保存成功' : '提交成功',
					icon: 'success',
					success: () => {
						setTimeout(() => {
							uni.navigateBack({
								success() {
									uni.$emit('updateData');
								}
							});
						}, 1200);
					}
				});
			} catch (error) {
				console.error('认领提交失败:', error);
				uni.showToast({ title: '网络异常，请稍后重试', icon: 'none' });
			}
		})
		.catch(() => {
			uni.showToast({ title: '请完善认领信息', icon: 'none' });
		});
};

onLoad(async (e) => {
	await loadCurrentUser();

	const { type, editVal } = e;
	const editObj = editVal ? JieMaData(editVal) : {};

	if (type === '1') {
		isEdit.value = true;
		Object.assign(formData, {
			id: editObj.id,
			found_item_id: editObj.found_item_id || editObj.shenheid || '',
			found_item_title: editObj.found_item_title || editObj.name || '',
			userid: editObj.userid || formData.userid,
			username: editObj.username || formData.username,
			identity_card: editObj.identity_card || editObj.identityCard || '',
			contact_information: editObj.contact_information || editObj.contactinformation || formData.contact_information,
			claim_reason: editObj.claim_reason || editObj.reasonforclaim || '',
			qualification_note: editObj.qualification_note || '',
			status: editObj.status || STATUS_PENDING
		});
		return;
	}

	if (type === '6') {
		applyClaimTarget(editObj);
	}
});
</script>

<style lang="scss" scoped>
.claim-page {
	width: 100vw;
	height: calc(100vh - env(safe-area-inset-bottom));
	display: flex;
	flex-direction: column;
	background:
		radial-gradient(circle at top left, rgba(124, 173, 255, 0.24), transparent 32%),
		radial-gradient(circle at top right, rgba(106, 219, 199, 0.18), transparent 28%),
		linear-gradient(180deg, #ebf8ff 0%, #f3fcff 30%, #f8fffd 100%);
}

.content-scroll {
	flex: 1;
	padding: 24rpx;
	box-sizing: border-box;
}

.hero-card {
	background: linear-gradient(135deg, #8ed1f3 0%, #7cdec7 100%);
	border-radius: 28rpx;
	padding: 28rpx;
	color: #fff;
	margin-bottom: 20rpx;
	box-shadow: 0 16rpx 36rpx rgba(99, 154, 174, 0.12);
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
	opacity: 0.92;
}

.form-card {
	background: rgba(255, 255, 255, 0.94);
	border-radius: 24rpx;
	padding: 24rpx;
	box-shadow: 0 14rpx 40rpx rgba(99, 154, 174, 0.1);
	border: 1px solid rgba(255, 255, 255, 0.88);
}

.form-card :deep(.uv-input),
.form-card :deep(.uv-textarea) {
	background: #f4fbfc !important;
	border-radius: 18rpx !important;
}

.bottom-action {
	padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
	background: rgba(255, 255, 255, 0.94);
	box-shadow: 0 -8rpx 30rpx rgba(99, 154, 174, 0.08);
}

.bottom-action :deep(.uv-button) {
	border-radius: 24rpx !important;
	background: linear-gradient(135deg, #7ec9f5 0%, #71d8c3 100%) !important;
	border: none !important;
}
</style>
