<template>
	<view class="communityMy">
		<view class="container" v-if="communityMyList.length">
			<template v-for="(i, idx) in communityMyList" :key="idx">
				<view class="container-item">
					<view class="item-header">
						<view class="item-header-left">
							<uv-avatar v-if="useState.$state.avatarurl" :src="DisposeImageUrl(useState.$state.avatarurl)"></uv-avatar>
							<uv-avatar v-else src="https://via.placeholder.com/200x200.png/2878ff"></uv-avatar>
							<view class="left-chunk">
								<p>{{ useState.$state.name }}</p>
								<p>{{ i.addtime }}</p>
							</view>
						</view>
						<view class="item-header-right">
							<uv-button 
								v-if="i.isPublished == 'N'"
								type="primary" 
								shape="square" 
								text="发布" 
								@click="Issue(i)"></uv-button>	
							<uv-button
								v-else-if="i.isPublished == 'Y'"
								type="primary" 
								shape="square" 
								text="修改" 
								@click="Edit(i)"></uv-button>	
							<uv-button
								type="primary" 
								shape="square" 
								text="删除" 
								@click="DelCommunity(i)"></uv-button>					
						</view>
					</view>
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
		<view class="noContainer" v-else>
			<uv-empty mode="history" text="暂无内容"></uv-empty>
		</view>
	</view>
	<uv-notify ref="notifyRef"></uv-notify>
</template>
<script setup>
import { DisposeImageUrl } from '@/utils/func';
import request from '@/utils/request'
import { useStore } from '@/store'
import { onShow } from '@dcloudio/uni-app';
const useState = useStore();
const notifyRef = ref();
const communityMyList = ref([]);
const categoryMap = ref({});

const normalizePost = (item) => ({
	...item,
	title: item?.title || item?.postTitle || '',
	content: item?.content || item?.postContent || '',
	postTitle: item?.postTitle || item?.title || '',
	postContent: item?.postContent || item?.content || '',
	categoryName: item?.categoryName || categoryMap.value[String(item?.categoryId)] || ''
});
const GetCategoryMap = async () => {
	const { code, data } = await request.post('/postcategories/list');
	if (code != '0') return;
	categoryMap.value = Object.fromEntries((data || []).map(i => [String(i.id), i.categoryName]));
}
// 发布
const Issue = async (tarVal) => {
	const { code, data } = await request.post('/posts/update', Object.assign({}, tarVal, {
		isPublished: 'Y',
	}));
	if(code != 0) return notifyRef.value?.error('发布失败！');
	notifyRef.value?.success('发布成功！');
	GetCommunityMy();
}
// 编辑
const Edit = async (tarVal) => {
	uni.navigateTo({
		url: `/pages/CommunityCreate/index?editMessage=${JSON.stringify(tarVal)}`
	})
}
// 删除
const DelCommunity = async (tarVal) => {
	const { code, data} = await request.post('/posts/delete', [tarVal.id]);
	if(code != '0') return notifyRef.value?.error('删除失败！');
	notifyRef.value?.success('删除成功！');
	GetCommunityMy();
}
// 获取数据 
const GetCommunityMy = async() => {
	const { code, data } = await request.post('/posts/list', {
		userid: useState.$state.userid
	});
	if(code != '0') return;
	communityMyList.value = (data || []).map(normalizePost);
}
onShow(() => {
	GetCategoryMap()
	GetCommunityMy()
})
</script>

<style lang="scss" scoped>
.communityMy{
	width: 100vw;
	height: calc(100vh - constant(safe-area-inset-bottom));
	height: calc(100vh - env(safe-area-inset-bottom));
	display: flex;
	flex-direction: column;
	background: $uni-bg-color-grey;
	.container{
		flex: 1;
		overflow-y: auto;
		padding: 10px 20px;
		box-sizing: border-box;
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
					:deep(.uv-avatar){
						margin-right: 10px;
					}
					.left-chunk{
						font-size: 12px;
					}
				}
				&-right{
					display: flex;
					:deep(.uv-button-wrapper){
						margin-right: 5px;
					}
					:deep(.uv-button){
						height: 30px;
						color: $uni-color-main;
						background: $uni-back-main;
						border-color: $uni-back-main;
						border-radius: $uni-border-radius-lg;
					}
				}
			}
			.item-picture{
				width: 100%;
				height: 168px;
				>image{
					width: 100%;
					height: 100%;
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
	.noContainer{
		margin-top: 100px;
	}
}
</style>
