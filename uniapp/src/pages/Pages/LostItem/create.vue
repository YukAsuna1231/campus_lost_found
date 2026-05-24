<template>
	<view class="Create">
		<scroll-view class="container" scroll-y>
			<view class="hero-card">
				<text class="hero-kicker">失物求助</text>
				<text class="hero-title">{{ bottomText === '修改' ? '编辑失物求助' : '发布失物求助' }}</text>
				<text class="hero-desc">补充丢失时间、地点、特征和联系方式，方便捡到的人快速联系你。</text>
			</view>

			<view class="form-card">
				<uv-form ref="formRef" :model="formData" :rules="formRules" labelWidth="100" labelPosition="top">
					<uv-form-item label="失物标题" prop="title" borderBottom>
						<uv-input v-model="formData.title" placeholder="例如：寻找黑色钱包" border="none" clearable></uv-input>
					</uv-form-item>
					<uv-form-item label="物品名称" prop="itemName" borderBottom>
						<uv-input v-model="formData.itemName" placeholder="请输入物品名称" border="none" clearable></uv-input>
					</uv-form-item>
					<uv-form-item label="物品分类" prop="itemCategory" borderBottom>
						<uv-input v-model="formData.itemCategory" placeholder="例如：证件、书包、钥匙" border="none" clearable></uv-input>
					</uv-form-item>
					<uv-form-item label="丢失地点" prop="lostLocation" borderBottom>
						<uv-input v-model="formData.lostLocation" placeholder="请输入丢失地点" border="none" clearable></uv-input>
					</uv-form-item>
					<uv-form-item label="丢失时间" prop="lostTime" borderBottom @click="LostTimeClick">
						<uv-input v-model="formData.lostTime" placeholder="请选择丢失时间" border="none"></uv-input>
						<template v-slot:right>
							<uv-icon name="arrow-right"></uv-icon>
						</template>
						<uv-datetime-picker ref="lostTimePicker" mode="datetime" @confirm="LostTimeConfirm"></uv-datetime-picker>
					</uv-form-item>
					<uv-form-item label="联系方式" prop="contactInformation" borderBottom>
						<uv-input v-model="formData.contactInformation" placeholder="请输入手机号或微信号" border="none" clearable></uv-input>
					</uv-form-item>
					<uv-form-item label="关键特征" prop="featureDescription" borderBottom>
						<uv-textarea v-model="formData.featureDescription" placeholder="例如颜色、品牌、内含物等" border="none"></uv-textarea>
					</uv-form-item>
					<uv-form-item label="详细说明" prop="detailDescription" borderBottom>
						<uv-textarea v-model="formData.detailDescription" placeholder="补充更多丢失经过或物品信息" border="none"></uv-textarea>
					</uv-form-item>
					<uv-form-item label="酬谢说明" prop="rewardDescription" borderBottom>
						<uv-input v-model="formData.rewardDescription" placeholder="可选填写" border="none" clearable></uv-input>
					</uv-form-item>
					<uv-form-item label="封面图片" prop="photo" borderBottom>
						<uv-upload :fileList="formData.photo" name="photo" multiple :maxCount="1" @afterRead="PhotoAfterRead" @delete="PhotoDelete"></uv-upload>
					</uv-form-item>
					<uv-form-item label="更多图片" prop="photos" borderBottom>
						<uv-upload :fileList="formData.photos" name="photos" multiple :maxCount="6" @afterRead="PhotosAfterRead" @delete="PhotosDelete"></uv-upload>
					</uv-form-item>
				</uv-form>
			</view>
		</scroll-view>

		<view class="bottom-action">
			<uv-button type="primary" shape="square" :text="bottomText" @click="OnSubmit"></uv-button>
		</view>
		<uv-notify ref="notifyRef"></uv-notify>
	</view>
</template>

<script setup>
import { onLoad } from '@dcloudio/uni-app';
import { JieMaData, TimestampToDateTime, DisposeImageUrl } from '@/utils/func';
import { BASE_URL } from '@/utils/config';
import request from '@/utils/request';
import { useStore } from '@/store';

const useState = useStore();
const bottomText = ref('发布');
const formRef = ref(null);
const lostTimePicker = ref(null);
const notifyRef = ref(null);
const formData = reactive({
	title: '',
	itemName: '',
	itemCategory: '',
	lostLocation: '',
	lostTime: '',
	contactInformation: '',
	featureDescription: '',
	detailDescription: '',
	rewardDescription: '',
	photo: [],
	photos: []
});

const formRules = reactive({
	title: { type: 'string', required: true, message: '请输入失物标题', trigger: ['blur', 'change'] },
	itemName: { type: 'string', required: true, message: '请输入物品名称', trigger: ['blur', 'change'] },
	contactInformation: { type: 'string', required: true, message: '请输入联系方式', trigger: ['blur', 'change'] }
});

const PhotoAfterRead = async (e) => {
	const lists = [].concat(e.file);
	lists.forEach((item) => {
		formData.photo.push({ ...item, status: 'uploading', message: '上传中' });
	});
	try {
		const result = await UploadFilePromise(lists[0].url);
		formData.photo.splice(0, 1, { status: 'success', message: '', thumb: lists[0].url, url: result });
	} catch (error) {
		notifyRef.value?.error('上传失败');
	}
};

const PhotoDelete = (event) => {
	formData.photo.splice(event.index, 1);
};

const PhotosAfterRead = async (e) => {
	const lists = [].concat(e.file);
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
		} catch (error) {
			notifyRef.value?.error('上传失败');
		}
	}
};

const PhotosDelete = (event) => {
	formData.photos.splice(event.index, 1);
};

const LostTimeClick = () => {
	lostTimePicker.value.open();
};

const LostTimeConfirm = (e) => {
	formData.lostTime = TimestampToDateTime(e.value);
};

const OnSubmit = () => {
	formRef.value.validate().then(async () => {
		const payload = {
			...formData,
			userid: useState.$state.userid,
			photo: formData.photo[0]?.url,
			photos: formData.photos.length ? JSON.stringify(formData.photos.map(({ url }) => url)) : undefined,
			status: 'DISPLAYING'
		};
		try {
			const { code } = await request.post(`/lostitem/${payload.id ? 'update' : 'save'}`, payload);
			if (code != 0) return uni.showToast({ title: '提交失败', icon: 'none' });
			uni.showToast({
				title: '提交成功',
				icon: 'success',
				success: () => {
					setTimeout(() => {
						uni.navigateBack({
							success() {
								uni.$emit('updateLostItem');
							}
						});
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
	const { type, editVal } = e;
	if (type === '1' && editVal) {
		bottomText.value = '修改';
		const editObj = JieMaData(editVal);
		Object.assign(formData, editObj, {
			photo: editObj.photo ? [{ status: 'success', message: '', thumb: DisposeImageUrl(editObj.photo), url: DisposeImageUrl(editObj.photo) }] : [],
			photos: editObj.photos ? JSON.parse(editObj.photos).map((i) => ({ status: 'success', message: '', thumb: DisposeImageUrl(i), url: DisposeImageUrl(i) })) : []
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

.bottom-action :deep(.uv-button) {
	border-radius: 24rpx !important;
	background: linear-gradient(135deg, #7ec9f5 0%, #71d8c3 100%) !important;
	border: none !important;
}
</style>
