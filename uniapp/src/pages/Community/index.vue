<template>
	<view class="community">
		<view class="container">
			<uv-sticky bgColor="#fff">
				<uv-tabs lineColor="#4c5f49" :list="categoryList" @click="TabsClick"></uv-tabs>
			</uv-sticky>
			<view class="content" v-if="communityList.length">
				<template v-for="(i, idx) in communityList" :key="idx">
					<view class="content-item" @click="GoDetails(i)">
						<view class="item-picture">
							<image :src="DisposeImageUrl(i.picture)" mode="aspectFill"></image>
						</view>
						<view class="item-content">
							<view class="item-content-top">
								<p class="top-name">{{ i.title || i.postTitle }}</p>
							</view>
							<view class="item-content-tags">
								<uv-tags :text="`坐标地点: ${i.postingAddress}`" bgColor="#E9E9E9" color="#999999" borderColor="#E9E9E9"></uv-tags>
								<uv-tags :text="i.categoryName || String(i.categoryId || '')" bgColor="#E9E9E9" color="#999999" borderColor="#E9E9E9"></uv-tags>
							</view>
						</view>
					</view>
				</template>
			</view>
			<view class="noContent" v-else>
				<uv-empty mode="history" text="暂无内容"></uv-empty>
			</view>
		</view>
		<view class="opera">
			<view class="opera-create">
				<uv-button type="primary" shape="square" text="发布" @click="GoIssue"></uv-button>
			</view>
			<view class="opera-mine" @click="GoCommunityMy">
				<uv-icon name="bag" size="20"></uv-icon>
				<p class="opera-mine-name">我的</p>
			</view>
		</view>
	</view>
</template>

<script setup>
import { DisposeImageUrl } from '@/utils/func';
import request from '@/utils/request'
const categoryList = ref([]);
const communityList = ref([]);
const categoryMap = ref({});

const normalizePost = (item) => ({
	...item,
	title: item?.title || item?.postTitle || '',
	content: item?.content || item?.postContent || '',
	postTitle: item?.postTitle || item?.title || '',
	postContent: item?.postContent || item?.content || '',
	categoryName: item?.categoryName || categoryMap.value[String(item?.categoryId)] || ''
});
// 获取话题分类
const GetCategoryList = async () => {
	const { code, data} = await request.post('/postcategories/list');
    if(code != '0') return;
	categoryList.value =  data.map(i => Object.assign(i, { name: i.categoryName}))
	categoryMap.value = Object.fromEntries((data || []).map(i => [String(i.id), i.categoryName]));
	GetCommunityList(categoryList.value[0]);
}
// 获取社区内容
const GetCommunityList = async({id}) => {
	const { code, data } = await request.post('/posts/list', {
		categoryId: id,
		isApproved:'Y',
		isPublished:'Y',
	});
	if(code != '0') return;
	communityList.value = (data || []).map(normalizePost);
}
const TabsClick = async (value) => {
	GetCommunityList(value);
}
// 前往详情
const GoDetails = (tarVal) => {
	uni.navigateTo({
		url: `/pages/CommunityDetails/index?id=${tarVal.id}`
	})
}
// 前往发布
const GoIssue = () => {
	uni.navigateTo({
		url: '/pages/CommunityCreate/index'
	})
}
// 前往我的帖子
const GoCommunityMy = () => {
	uni.navigateTo({
		url: '/pages/CommunityMy/index'
	})
}
onMounted(() => {
	GetCategoryList();
})
</script>

<style lang="scss" scoped>
.community{
	width: 100vw;
	height: calc(100vh - constant(safe-area-inset-bottom));
	height: calc(100vh - env(safe-area-inset-bottom));
	display: flex;
	flex-direction: column;
	background: $uni-bg-color-grey;
	.container{
		flex: 1;
		overflow-y: auto;
		box-sizing: border-box;
		.content{
			padding: 10px 20px;
			&-item{
				box-shadow:  0 8px 16px 0 rgba(0,0,0,0.06);
				margin-bottom: 15px;
				border-radius: 10px;
				.item-picture{
					width: 100%;
					height: 168px;
					>image{
						width: 100%;
						height: 100%;
						border-top-left-radius: 10px;
						border-top-right-radius: 10px;
					}
				}
				.item-content{
					background: #fff;
					padding: 15px;
					border-bottom-left-radius: 10px;
					border-bottom-right-radius: 10px;
					&-top{
						display: flex;
						align-items: center;
						margin-top: 5px;
						.top-name{
							white-space: nowrap;
							overflow: hidden;
							text-overflow: ellipsis;
						}
					}
					&-tags{
						display: flex;
						flex-wrap: wrap;
						:deep(.uv-tags-wrapper){
							margin: 10px 5px;
						}
					}
				}
			}
		}
		.noContent{
			margin-top: 100px;
		}
	}
	.opera{
		width: 100%;
		height: 64px;
		background: #fff;
		display: flex;
		align-items: center;
		box-sizing: border-box;
		border-top: 1px solid #e5e7eb;
		box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.08);
		z-index: 100;
		backdrop-filter: blur(10px);
		&-create{
			flex:1;
			margin-left: 24px;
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
		&-mine{
			display: flex;
			flex-direction: column;
			align-items: center;
			margin: 0 24px;
			&-name{
				font-size: 12px;
			}
		}
	}
}
</style>
