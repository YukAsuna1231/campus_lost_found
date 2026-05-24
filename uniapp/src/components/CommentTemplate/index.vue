<template>
	<view class="commentContent">
		<template v-for="(i,idx) in data" :key="idx">
			<view class="commentContent-item">
				<view class="commentContent-item-avatar">
					<uv-avatar :src="DisposeImageUrl(i.avatarurl)"></uv-avatar>
				</view>
				<view class="commentContent-item-message">
					<view class="message-name">{{ i.nickname }}</view>
					<view class="message-content">{{ i.content }}</view>
					<view class="message-opera">
						<p class="message-opera-replyTo" @click="SetReplyTo(i)">回复</p>
						<view class="message-opera-like" @click="LikeClick(i)">
							<uv-icon v-if="i.likeActive" name="thumb-up" color="red" ></uv-icon>
							<uv-icon v-else name="thumb-up"></uv-icon>
						</view>
						<view class="likesCount">{{ i.likesCount }}</view>
						<view class="comment-time">{{ i.createTime }}</view>
					</view>
				</view>
			</view>
			<view class="commentContent-itemChildren">
				<CommentTemplate
					v-if="i.children != undefined"   
					:data="i.children"></CommentTemplate>
			</view>
		</template>
	</view>
</template>

<script setup>
import { DisposeImageUrl } from '@/utils/func';
import CommentTemplate from '../CommentTemplate/index.vue'
const SetReplyTo  = inject("replyTo");
const LikeClick  = inject("like");
const prop = defineProps({
    data: {
        type: Array,
        default: []
    }
})
</script>

<style lang="scss" scoped>
.commentContent{
	&-item{
		display: flex;
		margin-bottom: 15px;
		&-avatar{
			margin-top: 10px;
		}
		&-message{
			margin-left: 15px;
			font-size: 12px;
			.message-name{
				color: #ccc;
			}
			.message-content{
				margin-top: 5px;
			}
			.message-opera{
				display: flex;
				align-items: center;
				margin-top: 10px;
				&-replyTo{
					margin-right: 5px;
				}
				.likesCount{
					margin-left: 5px;
				}
				.comment-time{
					margin-left: 5px;
				}
			}
		}
	}
	&-itemChildren{
		display: flex;
		margin-left: 15px;
		
		&-avatar{
			margin-top: 10px;
		}
		&-message{
			margin-left: 15px;
			font-size: 12px;
			.message-name{
				color: #ccc ;
			}
			.message-content{
				margin-top: 5px;
			}
			.message-opera{
				margin-top: 10px;
				&-replyTo{
					margin-right: 5px;
				}
			}
		}
	}
}
</style>