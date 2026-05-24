<template>
	<view class="communityCreate">
		<view class="container">
			<uv-form :model="model" labelPosition="top" labelWidth="auto">
				<view class="form-card">
					<uv-form-item label="帖子标题" prop="title" required>
						<uv-input
							v-model="model.title"
							placeholder="请输入标题"
							border="none"
							:customStyle="{ backgroundColor: '#f5f7fa', padding: '12px 16px' }"
						></uv-input>
					</uv-form-item>

					<uv-form-item label="话题类型" prop="categoryId" required>
						<view class="select-input" @click="TopicClick">
							<text class="select-text">{{ model.categoryName || '请选择话题' }}</text>
							<uv-icon name="arrow-right" size="16" color="#999"></uv-icon>
						</view>
					</uv-form-item>

					<uv-form-item label="是否发布">
						<view class="switch-wrapper">
							<uv-switch
								v-model="model.isPublished"
								activeColor="#3b82f6"
								inactiveColor="#e5e7eb"
							></uv-switch>
							<text class="switch-label">{{ model.isPublished ? '立即发布' : '保存草稿' }}</text>
						</view>
					</uv-form-item>

					<uv-form-item label="发帖地址" prop="postingAddress">
						<view class="select-input" @click="PostsAddressClick">
							<text class="select-text">{{ model.postingAddress || '请选择地址' }}</text>
							<uv-icon name="arrow-right" size="16" color="#999"></uv-icon>
						</view>
					</uv-form-item>

					<uv-form-item label="帖子封面">
						<view class="upload-wrapper">
							<uv-upload                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                           		
								:fileList="model.picture"
								:maxCount="1"
								multiple
								:previewFullImage="true"
								@afterRead="PictureUpload"
								@delete="DelPictureUpload"
								:maxSize="10 * 1024 * 1024"
							></uv-upload>
						</view>
					</uv-form-item>

					<uv-form-item label="帖子内容" prop="content" required>
						<uv-textarea
							v-model="model.content"
							placeholder="分享你的精彩瞬间..."
							:maxlength="500"
							:count="true"
							:autoHeight="true"
							:customStyle="{ backgroundColor: '#f5f7fa', padding: '12px 16px' }"
						></uv-textarea>
					</uv-form-item>
				</view>
			</uv-form>
		</view>

		<view class="opera">
	
			<uv-button
				type="primary"
				shape="circle"
				text="发布"
				@click="Issue"
				:customStyle="{
					width: '100%',
					height: '48px',
					fontSize: '16px',
					fontWeight: '600',
					background: 'linear-gradient(135deg, #3b82f6, #3b82f6)'
				}"
			></uv-button>
		</view>

		<!-- 话题选择弹窗 -->
		<uv-picker
			ref="topicPickerRef"
			:columns="[categoryList]"
			keyName="categoryName"
			title="选择话题"
			@confirm="TopicConfirm"
		></uv-picker>

		<!-- 地址选择弹窗 -->
		<uv-picker
			ref="addressPickerRef"
			:columns="[provinces, citys, areas]"
			keyName="text"
			title="选择地址"
			@change="AddressChange"
			@confirm="AddressConfirm"
		></uv-picker>

		<uv-notify ref="notifyRef"></uv-notify>
	</view>
</template>

<script setup>
import { DisposeImageUrl } from '@/utils/func';
import { addressData } from "@/static/addressJson/index.js";
import { BASE_URL } from '@/utils/config';
import request from '@/utils/request';
import { onLoad } from "@dcloudio/uni-app";

const notifyRef = ref();
const topicPickerRef = ref();
const addressPickerRef = ref();
const model = reactive({
	picture: []
});
const categoryList = ref([]);
// 省市区三级数据
const provinces = ref([]);
const citys = ref([]);
const areas = ref([]);

// 话题选择
const TopicClick = () => {
	topicPickerRef.value?.open();
}

// 话题确定
const TopicConfirm = (e) => {
	model.categoryId = e.value?.[0]?.id || '';
	model.categoryName = e.value?.[0]?.categoryName || '';
}

// 地址选择
const PostsAddressClick = () => {
	// 打开前初始化默认值
	if (provinces.value.length > 0) {
		addressPickerRef.value?.open();
	}
}

// 地址 change 事件 - 处理三级联动
const AddressChange = (e) => {
	const { columnIndex, index } = e;

	// 改变了省
	if (columnIndex === 0) {
		citys.value = provinces.value[index]?.children || [];
		areas.value = citys.value[0]?.children || [];
		addressPickerRef.value?.setIndexs([index, 0, 0], true);
	}
	// 改变了市
	else if (columnIndex === 1) {
		areas.value = citys.value[index]?.children || [];
		addressPickerRef.value?.setIndexs(e.indexs, true);
	}
}

// 地址确定 - 处理三级联动结果
const AddressConfirm = (e) => {
	const province = e.value?.[0]?.text || '';
	const city = e.value?.[1]?.text || '';
	const district = e.value?.[2]?.text || '';

	// 拼接完整地址
	if (province && city && district) {
		model.postingAddress = `${province}-${city}-${district}`;
	} else if (province && city) {
		model.postingAddress = `${province}-${city}`;
	} else if (province) {
		model.postingAddress = province;
	}
}

// 封面上传
const PictureUpload = async (event) => {
	const lists = [].concat(event.file);
	lists.map((item) => {
		model.picture.push({
			...item,
			status: 'uploading',
			message: '上传中'
		})
	});
	const result = await UploadFilePromise(lists[0].url);
	model.picture.splice(0, 1, {
		status: 'success',
		message: '',
		thumb: lists[0].url,
		url: result
	});
}

// 上传文件
const UploadFilePromise = (url) => {
	return new Promise((resolve, reject) => {
		uni.uploadFile({
			url: `${BASE_URL}/file/upload`,
			filePath: url,
			name: 'file',
			formData: {
				user: 'test'
			},
			success: (res) => {
				let { data } = JSON.parse(res.data);
				setTimeout(() => {
					resolve(data.url)
				}, 1000)
			},
			fail: (err) => {
				notifyRef.value?.error('上传失败，请重试');
				reject(err);
			}
		});
	})
}

// 删除图片
const DelPictureUpload = (event) => {
	model.picture.splice(event.index, 1)
}

// 获取话题分类
const GetCategoryList = async () => {
	const { code, data } = await request.post('/postcategories/list');
	if(code != '0') return;
	categoryList.value = data;
}

// 发布
const Issue = async () => {
	// 表单验证
	if (!model.title) {
		notifyRef.value?.error('请输入帖子标题');
		return;
	}
	if (!model.categoryId) {
		notifyRef.value?.error('请选择话题类型');
		return;
	}
	if (!model.content) {
		notifyRef.value?.error('请输入帖子内容');
		return;
	}

	const { code, data } = await request.post(`/posts/${model?.id ? 'update' : 'save'}`, Object.assign({}, model, {
		title: model.title,
		postTitle: model.title,
		content: model.content,
		postContent: model.content,
		isPublished: model.isPublished ? 'Y' : 'N',
		isApproved: model?.id ? (model.isApproved || 'Y') : 'Y',
		picture: model.picture[0]?.url
	}));
	if(code != 0) return notifyRef.value?.error('发布失败！');
	notifyRef.value?.success('发布成功！');
	setTimeout(() => {
		uni.navigateBack({
			success() {
				uni.$emit('updateData');
			}
		});
	}, 1500);
}

onLoad((e) => {
	// 初始化省市区三级联动数据
	provinces.value = addressData;
	// 初始化第一个省的市和区
	if (provinces.value.length > 0) {
		citys.value = provinces.value[0]?.children || [];
		if (citys.value.length > 0) {
			areas.value = citys.value[0]?.children || [];
		}
	}

	if(e?.editMessage != undefined) {
		const obj = JSON.parse(e.editMessage);
		Object.assign(model, obj, {
			categoryName: obj.categoryName || '',
			title: obj.title || obj.postTitle || '',
			content: obj.content || obj.postContent || '',
			isPublished: obj.isPublished == 'Y' ? true : false,
			picture: [{
				url: DisposeImageUrl(obj.picture),
				status: 'success',
				type: 'image'
			}]
		})
	}
	GetCategoryList();
})
</script>

<style lang="scss" scoped>
.communityCreate {
	width: 100vw;
	height: calc(100vh - constant(safe-area-inset-bottom));
	height: calc(100vh - env(safe-area-inset-bottom));
	display: flex;
	flex-direction: column;
	background: #f5f7fa;

	.container {
		flex: 1;
		overflow-y: auto;
		padding: 16px;

		.form-card {
			background: #fff;
			border-radius: 16px;
			padding: 20px;
			box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

			:deep(.uv-form-item) {
				margin-bottom: 20px;

				&:last-child {
					margin-bottom: 0;
				}
			}

			:deep(.uv-form-item__label) {
				font-size: 15px;
				font-weight: 600;
				color: #333;
				margin-bottom: 8px;
			}

			:deep(.uv-input) {
				background: #f5f7fa !important;
				border-radius: 12px !important;
				font-size: 15px;
				transition: all 0.3s ease;
			}

			:deep(.uv-textarea) {
				background: #f5f7fa !important;
				border-radius: 12px !important;
				font-size: 15px;
				min-height: 120px;
			}

			.select-input {
				display: flex;
				align-items: center;
				justify-content: space-between;
				background: #f5f7fa;
				border-radius: 12px;
				padding: 14px 16px;
				transition: all 0.3s ease;

				&:active {
					background: #e8ecf1;
				}

				.select-text {
					flex: 1;
					font-size: 15px;
					color: #333;
				}
			}

			.switch-wrapper {
				display: flex;
				align-items: center;
				gap: 12px;

				.switch-label {
					font-size: 14px;
					color: #666;
				}
			}

			.upload-wrapper {
				:deep(.uv-upload) {
					.uv-upload__wrap {
						.uv-upload__list {
							.uv-upload__list__item {
								border-radius: 12px;
								overflow: hidden;

								&__preview {
									border-radius: 12px;
								}
							}
						}
					}
				}
			}
		}
	}

	.opera {
		width: 100%;
		height: 64px;
		background: #fff;
		display: flex;
		align-items: center;
		padding: 0 24px;
		box-sizing: border-box;
		border-top: 1px solid #e5e7eb;
		box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.08);
		z-index: 100;
		backdrop-filter: blur(10px);

		:deep(.uv-button) {
			width: 100%;
			height: 48px;
			font-size: 16px;
			font-weight: 600;
			background: $uni-back-main !important;
			color: #fff !important;
			border: none !important;
			border-radius: $uni-border-radius-lg;
			transition: all 0.3s ease;

			&:active {
				transform: scale(0.98);
			}
		}

		:deep(.uv-button-wrapper) {
			width: 100%;

			&:last-child {
				margin-right: 0;
			}
		}
	}
}

:deep(.uv-picker) {
	.uv-picker__toolbar {
		padding: 16px 20px;
		border-bottom: 1px solid #e5e7eb;

		.uv-picker__toolbar__title {
			font-size: 18px;
			font-weight: 600;
			color: #333;
		}
	}

	.uv-picker__view__column {
		.uv-picker__view__column__item {
			font-size: 16px;
		}

		.uv-picker__view__column__item--selected {
			font-size: 18px;
			font-weight: 600;
			color: #3b82f6;
		}
	}
}
</style>
