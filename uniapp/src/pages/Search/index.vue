<template>
	<view class="MenuSearch">
		<view class="searchChunk">
			<uv-search :showAction="true" actionText="搜索" :animation="true" @search="GetShop" placeholder="请输入名称"
				v-model="searchValue" shape="round" bgColor="#f5f7fa"
				:actionStyle="{ color: '#5b7cfa', fontSize: '14px' }"></uv-search>
		</view>
		<scroll-view class="container" scroll-y>
			<view class="container-list">
				<view class="container-item" v-for="(i, idx) in searchList" :key="idx" @click="GoDetails(i)">
					<view class="item-image">
						<image class="shopImg" :src="DisposeImageUrl(i.photo)" mode="aspectFill"></image>
					</view>
					<view class="item-message">
						<view class="message-top">
							<text class="message-title">{{ i.name }}</text>
							<text class="message-classify" v-if="i.claimplace">{{ i.claimplace }}</text>
						</view>
						<!-- <view class="message-bottom">
							<text class="message-price" v-if="i.price">¥{{ i.price }}</text>
							<uv-button type="primary" shape="circle" size="mini" text="加购" @click.stop="AddCart(i)"
								color="#5b7cfa"></uv-button>
						</view> -->
					</view>
				</view>
			</view>
			<!-- 空状态 -->
			<uv-empty mode="search" text="暂无搜索结果" icon="https://cdn.uviewui.com/uview/empty/search.png"
				:customStyle="{ marginTop: '100px' }" v-if="searchList.length === 0 && hasSearched">
			</uv-empty>
		</scroll-view>
	</view>
	<uv-notify ref="notifyRef"></uv-notify>
</template>

<script setup>
import { DisposeImageUrl } from '@/utils/func';
import request from '@/utils/request'
import { ref } from 'vue';

const notifyRef = ref();
const searchValue = ref('');
const searchList = ref([]);
const hasSearched = ref(false);

// 前往详情
const GoDetails = (tarVal) => {
	uni.navigateTo({
		url: `/pages/Pages/Lostpropertyinformation/index?id=${tarVal.id}`
	});
}

// 添加购物车
const AddCart = async (tarVal) => {
	const { code } = await request.post('/cart/save', {
		goodid: tarVal.id,
		goodname: tarVal.name,
		picture: tarVal.photo,
		buynumber: 1,
		price: tarVal.price,
		discountprice: tarVal.price,
		shangjiazhanghao: tarVal.id,
		fenlei: tarVal.classify
	});
	if (code != '0') return notifyRef.value?.show({ type: 'error', message: '加入购物车失败！' });
	notifyRef.value?.show({ type: 'success', message: '加入购物车成功！' });
}

// 获取商品
const GetShop = async (e) => {
	hasSearched.value = true;
	const { code, data } = await request.post('/found_item/list', {
		name: e || searchValue.value
	});
	if (code != '0') return;
	searchList.value = data;
}
</script>

<style lang="scss" scoped>
$primary: $uni-back-main;
$bg-gray: $uni-bg-color-grey;
$text-primary: #2d3a5c;
$text-secondary: #8b92a8;

.MenuSearch {
	width: 100vw;
	height: 100vh;
	display: flex;
	flex-direction: column;
	background: $bg-gray;

	.searchChunk {
		padding: 12px 16px;
		background: #fff;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
	}

	.container {
		flex: 1;
		height: 0;

		.container-list {
			padding: 16px;

			.container-item {
				display: flex;
				background: #fff;
				border-radius: 12px;
				padding: 12px;
				margin-bottom: 12px;
				box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
				transition: all 0.3s ease;

				&:active {
					transform: scale(0.99);
				}

				.item-image {
					width: 90px;
					height: 90px;
					border-radius: 10px;
					overflow: hidden;
					flex-shrink: 0;
					background: #f5f5f5;

					.shopImg {
						width: 100%;
						height: 100%;
					}
				}

				.item-message {
					flex: 1;
					margin-left: 12px;
					display: flex;
					flex-direction: column;
					justify-content: space-between;

					.message-top {
						.message-title {
							font-size: 15px;
							font-weight: 500;
							color: $text-primary;
							display: -webkit-box;
							-webkit-line-clamp: 1;
							-webkit-box-orient: vertical;
							overflow: hidden;
							margin-bottom: 6px;
						}

						.message-classify {
							display: inline-block;
							font-size: 11px;
							color: $primary;
							background: rgba(91, 124, 250, 0.1);
							padding: 3px 10px;
							border-radius: 10px;
						}
					}

					.message-bottom {
						display: flex;
						align-items: center;
						justify-content: space-between;

						.message-price {
							font-size: 18px;
							font-weight: 700;
							color: $primary;
						}
					}
				}
			}
		}
	}
}
</style>
