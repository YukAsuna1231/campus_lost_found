<template>
	<view class="communityMessage">
		<view class="container">
			<view class="container-item">
				<view class="item-picture">
					<image :src="DisposeImageUrl(info.picture)" mode="widthFix"></image>
				</view>
				<view class="item-content">
					<view class="item-content-top">
						<p class="top-name">{{ info.title || info.postTitle }}</p>
					</view>
					<view class="item-content-tags">
						<uv-tags :text="`坐标地点: ${info.postingAddress}`" bgColor="#E9E9E9" color="#999999" borderColor="#E9E9E9"></uv-tags>
						<uv-tags :text="info.categoryName || String(info.categoryId || '')" bgColor="#E9E9E9" color="#999999" borderColor="#E9E9E9"></uv-tags>
					</view>
					<p class="item-content-bottom" v-html="decodeURIComponent(info.content || info.postContent || '')"></p>
					
				</view>
			</view>
			<Comment :typeId="info?.id"></Comment>
		</view>
	</view>
</template>

<script setup>
import { DisposeImageUrl } from '@/utils/func';
import request from '@/utils/request'
import { onLoad } from "@dcloudio/uni-app";
const info = reactive({});
const categoryMap = ref({});
const GetCategoryMap = async () => {
	const { code, data } = await request.post('/postcategories/list');
	if (code != '0') return;
	categoryMap.value = Object.fromEntries((data || []).map(i => [String(i.id), i.categoryName]));
}
// 获取数据
const GetCommunityMessage = async(id) => {
    const { code, data} = await request.post('/posts/info',{id});
    if(code != '0') return;
    Object.assign(info, data, {
		title: data?.title || data?.postTitle || '',
		content: data?.content || data?.postContent || '',
		postTitle: data?.postTitle || data?.title || '',
		postContent: data?.postContent || data?.content || '',
		categoryName: data?.categoryName || categoryMap.value[String(data?.categoryId)] || ''
	});
}
onLoad((e) => {
	GetCategoryMap();
	GetCommunityMessage(e?.id);
})
</script>

<style lang="scss" scoped>
.communityMessage{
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
		padding: 10px 20px;
		&-item{
			margin-bottom: 15px;
			border-radius: 10px;
			.item-header{
				display: flex;
				align-items: center;
				justify-content: space-between;
				background: transparent;
				&-left{
					display: flex;
					align-items: center;
					padding: 10px 0;
					.left-image{
						width: 35px;
						height: 35px;
						border-radius: 50%;
						margin-right: 5px;
					}
					.left-chunk{
						font-size: 12px;
					}
				}
			}
			.item-picture{
				width: 100%;
				height: auto;
				>image{
					width: 100%;
					border-top-left-radius: 10px;
					border-top-right-radius: 10px;
				}
				box-shadow:  0 8px 16px 0 rgba(0,0,0,0.06);
			}
			.item-content{
				background: #fff;
				padding: 10px 15px;
				border-bottom-left-radius: 10px;
				border-bottom-right-radius: 10px;
				box-shadow:  0 8px 16px 0 rgba(0,0,0,0.06);
				&-top{
					display: flex;
					align-items: center;
					margin-top: 5px;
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
}
</style>
