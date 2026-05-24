<template>
	<view class="my-profile-page">
		<scroll-view class="content-scroll" scroll-y>
			<view class="avatar-section">
				<view class="avatar-wrapper">
					<uv-avatar v-if="avatarPreview" :src="avatarPreview" shape="circle" :size="90"></uv-avatar>
					<uv-avatar v-else :text="avatarFallback" shape="circle" :size="90" bg-color="#e0e0e0"></uv-avatar>
					<view class="camera-btn" v-if="isEditing" @click="chooseAvatar">
						<uv-icon name="camera-fill" size="16" color="#fff"></uv-icon>
					</view>
				</view>
				<text class="avatar-tip">{{ isEditing ? '点击更换头像' : '个人资料' }}</text>
				<view class="edit-btn" @click="isEditing ? cancelEdit() : startEdit()">
					<text>{{ isEditing ? '取消' : '编辑资料' }}</text>
				</view>
			</view>

			<view class="form-card">
				<view class="form-item" :class="{ disabled: !isEditing }">
					<text class="item-label">账号</text>
					<text class="item-value">{{ model.username }}</text>
				</view>

				<view class="form-divider"></view>

				<view class="form-item" :class="{ disabled: !isEditing }">
					<text class="item-label">姓名</text>
					<input v-model="model.name" :disabled="!isEditing" placeholder="请输入姓名" class="item-input" />
				</view>

				<view class="form-divider"></view>

				<view class="form-item" :class="{ disabled: !isEditing }">
					<text class="item-label">手机号</text>
					<input v-model="model.phone" :disabled="!isEditing" placeholder="请输入手机号" class="item-input" type="number" />
				</view>

				<view class="form-divider"></view>

				<view class="form-item" :class="{ disabled: !isEditing }">
					<text class="item-label">邮箱</text>
					<input v-model="model.email" :disabled="!isEditing" placeholder="请输入邮箱，可不填" class="item-input" />
				</view>
			</view>
		</scroll-view>

		<view class="bottom-action" v-if="isEditing">
			<uv-button
				type="primary"
				shape="circle"
				text="保存修改"
				@click="editMyProfile"
				color="#5b7cfa"
				size="large"
				customStyle="width: 100%;"
			></uv-button>
		</view>

		<uv-notify ref="notifyRef"></uv-notify>
	</view>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue';
import { BASE_URL } from '@/utils/config';
import request from '@/utils/request';
import { useStore } from '@/store';
import { emitUserProfileUpdated, normalizeAvatarUrl, syncUserProfile } from '@/utils/userProfile';

const useState = useStore();
const notifyRef = ref();
const isEditing = ref(false);
const originalProfile = ref({});

const model = ref({
	id: '',
	username: '',
	name: '',
	phone: '',
	email: '',
	avatarurl: ''
});

const avatarPreview = computed(() => normalizeAvatarUrl(model.value.avatarurl));

const avatarFallback = computed(() => {
	const name = model.value.name || model.value.username || '我';
	return name.slice(0, 1);
});

const chooseAvatar = () => {
	uni.chooseImage({
		count: 1,
		success: (res) => {
			const tempFilePath = res.tempFilePaths[0];
			uploadAvatar(tempFilePath);
		}
	});
};

const uploadAvatar = async (filePath) => {
	uni.uploadFile({
		url: `${BASE_URL}/file/upload`,
		filePath,
		name: 'file',
		success: (res) => {
			const parsed = JSON.parse(res.data || '{}');
			const uploadUrl = parsed?.data?.url || '';
			if (!uploadUrl) {
				notifyRef.value?.error('头像上传失败');
				return;
			}
			model.value.avatarurl = uploadUrl;
			notifyRef.value?.success('头像已更新，记得保存');
		},
		fail: () => {
			notifyRef.value?.error('头像上传失败');
		}
	});
};

const startEdit = () => {
	isEditing.value = true;
};

const cancelEdit = () => {
	isEditing.value = false;
	model.value = { ...originalProfile.value };
};

const isEmailValid = (email) => {
	if (!email) return true;
	return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
};

const editMyProfile = () => {
	if (!model.value.name) {
		notifyRef.value?.error('请输入姓名');
		return;
	}
	if (!model.value.phone) {
		notifyRef.value?.error('请输入手机号');
		return;
	}
	if (!/^1\d{10}$/.test(model.value.phone)) {
		notifyRef.value?.error('手机号格式不正确');
		return;
	}
	if (!isEmailValid(model.value.email)) {
		notifyRef.value?.error('邮箱格式不正确');
		return;
	}

	const reqObj = {
		...model.value,
		email: model.value.email || ''
	};

	request.post('/user/update', reqObj).then(({ code, data }) => {
		if (String(code) !== '0') {
			notifyRef.value?.error('修改失败');
			return;
		}

		const nextProfile = {
			...reqObj,
			...(data || {})
		};

		model.value = { ...nextProfile };
		originalProfile.value = { ...nextProfile };
		syncUserProfile(useState, nextProfile);

		notifyRef.value?.success('修改成功');
		isEditing.value = false;

		emitUserProfileUpdated(nextProfile);
	});
};

const getMyProfile = async () => {
	const { code, data } = await request.post('/user/info', {
		id: useState.$state.userid
	});
	if (String(code) !== '0') return;
	model.value = {
		id: data?.id || '',
		username: data?.username || '',
		name: data?.name || '',
		phone: data?.phone || '',
		email: data?.email || '',
		avatarurl: data?.avatarurl || ''
	};
	syncUserProfile(useState, data || {});
	originalProfile.value = { ...model.value };
};

onMounted(async () => {
	const resultRes = await useState.IsLogin();
	if (!resultRes) {
		return uni.redirectTo({
			url: '/pages/Login/index'
		});
	}
	await getMyProfile();
});
</script>

<style lang="scss" scoped>
$primary: $uni-back-main;
$bg-gray: $uni-bg-color-grey;
$bg-white: #ffffff;
$text-primary: #2d3a5c;
$text-secondary: #8b92a8;
$text-light: #c5c9d6;

.my-profile-page {
	width: 100vw;
	height: 100vh;
	display: flex;
	flex-direction: column;
	background: $bg-gray;

	.content-scroll {
		flex: 1;
		height: 0;
		padding: 16px;
		box-sizing: border-box;
	}

	.avatar-section {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding: 40px 0 20px;
	}

	.avatar-wrapper {
		position: relative;
	}

	.camera-btn {
		position: absolute;
		bottom: 0;
		right: 0;
		width: 32px;
		height: 32px;
		background: $primary;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		border: 3px solid $bg-gray;
	}

	.avatar-tip {
		margin-top: 12px;
		font-size: 16px;
		font-weight: 600;
		color: $text-primary;
	}

	.edit-btn {
		margin-top: 12px;
		padding: 6px 20px;
		background: $primary;
		border-radius: 16px;

		text {
			font-size: 13px;
			color: #fff;
			font-weight: 500;
		}
	}

	.form-card {
		margin: 0 16px;
		background: $bg-white;
		border-radius: 16px;
		padding: 8px 20px;
		box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
	}

	.form-item {
		display: flex;
		align-items: center;
		padding: 16px 0;

		&.disabled {
			.item-input {
				color: $text-secondary;
			}
		}
	}

	.item-label {
		width: 70px;
		font-size: 15px;
		color: $text-primary;
		font-weight: 500;
	}

	.item-value {
		flex: 1;
		font-size: 15px;
		color: $text-secondary;
	}

	.item-input {
		flex: 1;
		font-size: 15px;
		color: $text-primary;
	}

	.form-divider {
		height: 1px;
		background: #eef1f6;
	}

	.bottom-action {
		padding: 16px;
		padding-bottom: calc(16px + env(safe-area-inset-bottom));
		background: rgba(255, 255, 255, 0.92);
		box-shadow: 0 -6px 18px rgba(0, 0, 0, 0.04);
	}
}
</style>
