<template>
	<view class="Create">
		<scroll-view class="container" scroll-y>
			<view class="hero-card">
				<text class="hero-kicker">失物招领</text>
				<text class="hero-title">{{ bottomText === '修改' ? '编辑失物招领' : '发布失物招领' }}</text>
				<text class="hero-desc">填写招领内容、地点、联系方式和图片，第一时间让寻物者联系你。</text>
			</view>

			<view class="form-card">
				<uv-form ref="formRef" :model="formData" :rules="formRules" labelWidth="100" labelPosition="top">
					<uv-form-item label="名称" prop="name" borderBottom>
						<uv-input v-model="formData.name" placeholder="请输入名称" :disabled="isEdit" type="text" border="none" clearable />
					</uv-form-item>

					<uv-form-item label="简介" prop="profile" borderBottom>
						<uv-input v-model="formData.profile" placeholder="请输入简介" :disabled="isEdit" type="text" border="none" clearable />
					</uv-form-item>

					<uv-form-item label="详情" prop="details" borderBottom>
						<uv-textarea v-model="formData.details" placeholder="请输入详情" :disabled="isEdit" border="none" />
					</uv-form-item>

					<uv-form-item label="图片" prop="photo" borderBottom>
						<uv-upload :disabled="isEdit" :deletable="!isEdit" :fileList="formData.photo" name="photo" multiple :maxCount="1" @afterRead="PhotoAfterRead" @delete="PhotoDelete" />
					</uv-form-item>

					<uv-form-item label="轮播图" prop="photos" borderBottom>
						<uv-upload :fileList="formData.photos" name="photos" multiple :maxCount="10" @afterRead="PhotosAfterRead" @delete="PhotosDelete" />
					</uv-form-item>

					<uv-form-item label="认领地点" prop="claimplace" borderBottom>
						<uv-input v-model="formData.claimplace" placeholder="请输入认领地点" :disabled="isEdit" type="text" border="none" clearable />
					</uv-form-item>

					<uv-form-item label="联系方式" prop="contactinformation" borderBottom>
						<uv-input v-model="formData.contactinformation" placeholder="请输入联系方式" :disabled="isEdit" type="text" border="none" clearable />
					</uv-form-item>

					<uv-form-item label="状态" prop="state" borderBottom>
						<uv-radio-group v-model="formData.state" :disabled="isEdit" placement="row">
							<uv-radio name="已认领" label="已认领" :customStyle="{ marginRight: '10px', marginBottom: '10px' }" />
							<uv-radio name="未认领" label="未认领" :customStyle="{ marginRight: '10px', marginBottom: '10px' }" />
						</uv-radio-group>
					</uv-form-item>

					<uv-form-item label="捡到时间" prop="pickupthetime" borderBottom @click="PickupthetimeClick">
						<uv-input v-model="formData.pickupthetime" placeholder="请输入捡到时间" :disabled="isEdit" border="none" />
						<template #right>
							<uv-icon name="arrow-right" />
						</template>
						<uv-datetime-picker ref="pickupthetimePicker" mode="datetime" @confirm="PickupthetimeConfirm" />
					</uv-form-item>

					<uv-form-item label="捡到地点" prop="pickuplocation" borderBottom>
						<uv-input v-model="formData.pickuplocation" placeholder="请输入捡到地点" :disabled="isEdit" type="text" border="none" clearable />
					</uv-form-item>
				</uv-form>
			</view>
		</scroll-view>

		<view class="bottom-action">
			<uv-button type="primary" shape="square" :text="bottomText" @click="OnSubmit" />
		</view>

		<uv-notify ref="notifyRef" />
	</view>
</template>

<script setup>
import { onLoad } from '@dcloudio/uni-app';
import { reactive, ref } from 'vue';
import { JieMaData, TimestampToDateTime, DisposeImageUrl } from '@/utils/func';
import { BASE_URL } from '@/utils/config';
import request from '@/utils/request';
import { useStore } from '@/store';
import { getStoredUserProfile } from '@/utils/userProfile';

const useState = useStore();
const bottomText = ref('创建');
const isEdit = ref(false);
const formRef = ref(null);
const pickupthetimePicker = ref(null);
const notifyRef = ref(null);

const currentUser = reactive({
	userid: '',
	username: ''
});

const formData = reactive({
	name: '',
	profile: '',
	details: '',
	photo: [],
	photos: [],
	claimplace: '',
	contactinformation: '',
	state: '已认领',
	pickupthetime: '',
	pickuplocation: ''
});

const formRules = reactive({
	name: { type: 'string', required: true, message: '请输入名称', trigger: ['blur', 'change'] },
	contactinformation: { type: 'string', required: true, message: '请输入联系方式', trigger: ['blur', 'change'] },
	pickupthetime: { type: 'string', required: true, message: '请选择捡到时间', trigger: ['blur', 'change'] }
});

const hydrateCurrentUser = () => {
	const storedUser = getStoredUserProfile();
	currentUser.userid = useState.$state.userid || storedUser.userid || '';
	currentUser.username = useState.$state.name || useState.$state.username || storedUser.name || storedUser.username || '';
};

const PhotoAfterRead = async (e) => {
	const lists = [].concat(e.file || []);
	lists.forEach((item) => {
		formData.photo.push({ ...item, status: 'uploading', message: '上传中' });
	});
	try {
		const result = await UploadFilePromise(lists[0].url);
		formData.photo.splice(0, 1, { status: 'success', message: '', thumb: lists[0].url, url: result });
		notifyRef.value?.success('上传成功');
	} catch (error) {
		notifyRef.value?.error('上传失败');
	}
};

const PhotoDelete = (event) => {
	formData.photo.splice(event.index, 1);
};

const PhotosAfterRead = async (e) => {
	const lists = [].concat(e.file || []);
	lists.forEach((item) => {
		formData.photos.push({ ...item, status: 'uploading', message: '上传中' });
	});
	for (const item of lists) {
		try {
			const result = await UploadFilePromise(item.url);
			const index = formData.photos.findIndex((photo) => photo.url === item.url || photo.thumb === item.url);
			if (index !== -1) {
				formData.photos.splice(index, 1, { status: 'success', message: '', thumb: item.url, url: result });
			}
			notifyRef.value?.success('上传成功');
		} catch (error) {
			notifyRef.value?.error('上传失败');
		}
	}
};

const PhotosDelete = (event) => {
	formData.photos.splice(event.index, 1);
};

const PickupthetimeClick = () => {
	pickupthetimePicker.value?.open();
};

const PickupthetimeConfirm = (e) => {
	formData.pickupthetime = TimestampToDateTime(e.value);
};

const OnSubmit = () => {
	formRef.value.validate().then(async () => {
		hydrateCurrentUser();
		if (!currentUser.userid || !currentUser.username) {
			return uni.showToast({ title: '请先登录后再提交', icon: 'none' });
		}

		const payload = {
			...formData,
			userid: currentUser.userid,
			username: currentUser.username,
			photo: formData.photo[0]?.url,
			photos: formData.photos.length ? JSON.stringify(formData.photos.map(({ url }) => url)) : undefined,
			status: formData.state,
			pickupthetime: formData.pickupthetime || undefined
		};

		try {
			const { code } = await request.post(`/found_item/${isEdit.value ? 'update' : 'save'}`, payload);
			if (code != 0) return uni.showToast({ title: '提交失败', icon: 'none' });
			uni.showToast({
				title: '提交成功',
				icon: 'success',
				success: () => {
					setTimeout(() => {
						uni.navigateBack({ success() { uni.$emit('updateData'); } });
					}, 1200);
				}
			});
		} catch (error) {
			uni.showToast({ title: '网络异常，请稍后重试', icon: 'none' });
		}
	}).catch(() => {
		uni.showToast({ icon: 'error', title: '校验失败' });
	});
};

onLoad((e) => {
	hydrateCurrentUser();

	const { type, editVal } = e;
	if (type === '1' && editVal) {
		isEdit.value = true;
		bottomText.value = '修改';
		const editObj = JieMaData(editVal);
		Object.assign(formData, editObj, {
			photo: editObj.photo ? [{ status: 'success', message: '', thumb: DisposeImageUrl(editObj.photo), url: DisposeImageUrl(editObj.photo) }] : [],
			photos: editObj.photos ? JSON.parse(editObj.photos).map((i) => ({ status: 'success', message: '', thumb: DisposeImageUrl(i), url: DisposeImageUrl(i) })) : [],
			state: editObj.state || editObj.status || formData.state
		});
	}
});

const UploadFilePromise = (url) => new Promise((resolve, reject) => {
	uni.uploadFile({
		url: `${BASE_URL}/file/upload`,
		filePath: url,
		name: 'file',
		formData: {},
		success: (res) => {
			const { data } = JSON.parse(res.data);
			resolve(data.url);
		},
		fail: reject
	});
});
</script>

<style lang="scss" scoped>
.Create {
	width: 100vw;
	height: calc(100vh - env(safe-area-inset-bottom));
	display: flex;
	flex-direction: column;
	background:
		radial-gradient(circle at top left, rgba(124, 173, 255, 0.24), transparent 32%),
		radial-gradient(circle at top right, rgba(106, 219, 199, 0.18), transparent 28%),
		linear-gradient(180deg, #ebf8ff 0%, #f3fcff 30%, #f8fffd 100%);
}

.container {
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

.hero-kicker,
.hero-title,
.hero-desc {
	display: block;
}

.hero-kicker {
	font-size: 20rpx;
	letter-spacing: 3rpx;
	opacity: 0.8;
}

.hero-title {
	margin-top: 14rpx;
	font-size: 38rpx;
	font-weight: 700;
}

.hero-desc {
	margin-top: 12rpx;
	font-size: 24rpx;
	line-height: 1.7;
	opacity: 0.9;
}

.form-card {
	background: rgba(255, 255, 255, 0.94);
	border-radius: 24rpx;
	padding: 24rpx;
	box-shadow: 0 14rpx 40rpx rgba(99, 154, 174, 0.1);
	border: 1px solid rgba(255, 255, 255, 0.88);
}

.bottom-action {
	padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
	background: rgba(255, 255, 255, 0.94);
	box-shadow: 0 -8rpx 30rpx rgba(99, 154, 174, 0.08);
}
</style>
