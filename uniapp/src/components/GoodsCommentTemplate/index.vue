<template>
	<view class="commentContent">
		<!-- 空状态 -->
		<view v-if="!data || data.length === 0" class="comment-empty">
			<uv-empty
				text="暂无评价，快来评价吧~"
				:customStyle="{
					marginTop: '60px',
					color: '#999'
				}"
			></uv-empty>
		</view>

		<!-- 评论列表 -->
		<template v-else v-for="(i, idx) in data" :key="idx">
			<!-- 评论项 -->
			<view class="commentContent-item">
				<!-- 头像 -->
				<view class="commentContent-item-avatar">
					<uv-avatar :src="DisposeImageUrl(i.avatarurl)"></uv-avatar>
				</view>

				<!-- 评论内容 -->
				<view class="commentContent-item-message">
					<!-- 用户名和评分 -->
					<view class="message-header">
						<view class="message-name">{{ i.nickname }}</view>
						<uv-rate
							v-if="JSON.parse(i.display) !== false"
							:count="5"
							:value="parseInt(i.star)"
							:readonly="true"
							:allowHalf="false"
							:inactiveColor="'#e0e0e0'"
							:activeColor="'#ff9800'"
							:size="14"
							:gutter="2"
						></uv-rate>
					</view>

					<!-- 评论内容或隐藏提示 -->
					<view v-if="JSON.parse(i.display) !== false" class="message-content">{{ i.content }}</view>
					<view v-else class="message-hidden">
						<uv-icon name="eye-off" size="14" color="#999"></uv-icon>
						<text>该评论已被隐藏</text>
					</view>

					<!-- 评论图片 -->
					<view v-if="JSON.parse(i.display) !== false" class="message-images" v-show="i.picture && ParsePicture(i.picture).length > 0">
						<image
							v-for="(img, imgIdx) in ParsePicture(i.picture)"
							:key="imgIdx"
							class="message-image"
							:src="DisposeImageUrl(img)"
							mode="aspectFill"
							@click="PreviewImage(ParsePicture(i.picture), imgIdx)"
						></image>
					</view>

					<!-- 评论视频 -->
					<view v-if="JSON.parse(i.display) !== false" class="message-videos" v-show="i.video && ParsePicture(i.video).length > 0">
						<view
							v-for="(video, videoIdx) in ParsePicture(i.video)"
							:key="'video-' + videoIdx"
							class="message-video"
							@click="PlayVideo(video)"
						>
							<video
								class="video-player"
								:id="'video-' + idx + '-' + videoIdx"
								:src="DisposeImageUrl(video)"
								:poster="GetPosterUrl(video)"
								:show-center-play-btn="false"
								:show-play-btn="true"
								:controls="true"
								:enable-progress-gesture="true"
								:enable-play-gesture="true"
								:muted="false"
								:autoplay="false"
								object-fit="contain"
							></video>
						</view>
					</view>

					<!-- 操作区 -->
					<view v-if="JSON.parse(i.display) !== false" class="message-opera">
						<view class="comment-time">{{ i.createTime }}</view>
						<view class="message-opera-like" @click="LikeClick(i)" :class="{ active: i.isLike }">
							<uv-icon
								:name="i.isLike ? 'thumb-up-fill' : 'thumb-up'"
								:color="i.isLike ? '#ff4d4f' : '#999'"
								size="14"
							></uv-icon>
							<text>{{ i.likesCount }}</text>
						</view>
					</view>
				</view>
			</view>

			<!-- 子评论 -->
			<view class="commentContent-itemChildren" v-if="i.children && i.children.length > 0">
				<GoodsCommentTemplate :data="i.children"></GoodsCommentTemplate>
			</view>
		</template>
	</view>
</template>

<script setup>
import { inject } from 'vue';
import { DisposeImageUrl } from '@/utils/func';
import GoodsCommentTemplate from '../GoodsCommentTemplate/index.vue';

// 注入父组件的方法
const LikeClick = inject("like");

const prop = defineProps({
	data: {
		type: Array,
		default: () => []
	}
});

// 解析图片字符串（处理 JSON 格式的图片数据）
const ParsePicture = (picture) => {
	if (!picture) return [];
	try {
		// 如果是 JSON 字符串，先解析
		if (typeof picture === 'string') {
			// 尝试解析 JSON 数组
			if (picture.startsWith('[') && picture.endsWith(']')) {
				const parsed = JSON.parse(picture);
				return Array.isArray(parsed) ? parsed : [picture];
			}
			// 如果是逗号分隔的字符串
			if (picture.includes(',')) {
				return picture.split(',').filter(p => p.trim());
			}
			// 单张图片
			return [picture];
		}
		// 如果是数组
		if (Array.isArray(picture)) {
			return picture;
		}
		return [];
	} catch (error) {
		console.error('解析图片数据失败:', error);
		return [];
	}
};

// 预览图片
const PreviewImage = (images, current) => {
	uni.previewImage({
		urls: images,
		current: current
	});
};

// 播放视频
const PlayVideo = (videoUrl) => {
	// 跳转到视频播放页面
	uni.navigateTo({
		url: `/pages/VideoPlayer/index?url=${encodeURIComponent(videoUrl)}`
	});
};

// 获取视频封面（从视频文件名推断图片）
const GetPosterUrl = (videoUrl) => {
	// 如果视频 URL 和图片 URL 命名规则一致，可以生成对应的图片 URL
	// 例如：video_xxx.mp4 -> image_xxx.webp
	try {
		const fileName = videoUrl.split('/').pop();
		if (fileName && fileName.includes('.')) {
			const baseName = fileName.substring(0, fileName.lastIndexOf('.'));
			const path = videoUrl.substring(0, videoUrl.lastIndexOf('/'));
			return `${path}/${baseName.replace(/_\d+$/, '')}.webp`;
		}
	} catch (error) {
		console.error('生成封面 URL 失败:', error);
	}
	return '';
};
</script>

<style lang="scss" scoped>
.commentContent {
	width: 100%;
	min-height: 200px;

	&-empty {
		width: 100%;
		padding: 40px 0;
		text-align: center;
		background: transparent;
	}

	&-item {
		display: flex;
		margin-bottom: 20px;
		padding: 0 15px;
		
		&-avatar {
			margin-top: 5px;
			flex-shrink: 0;
		}
		
		&-message {
			flex: 1;
			margin-left: 12px;
			font-size: 14px;
			
			.message-header {
				display: flex;
				align-items: center;
				gap: 10px;
				margin-bottom: 6px;
				
				.message-name {
					color: #333;
					font-weight: 500;
					font-size: 15px;
				}
			}
			
			.message-content {
				color: #666;
				line-height: 1.6;
				margin-bottom: 10px;
				word-wrap: break-word;
			}

			.message-hidden {
				display: flex;
				align-items: center;
				gap: 6px;
				color: #999;
				font-size: 14px;
				line-height: 1.6;
				margin-bottom: 10px;
				padding: 8px 12px;
				background: #f5f5f5;
				border-radius: 6px;

				text {
					flex: 1;
				}
			}

			.message-images {
				display: flex;
				flex-wrap: wrap;
				gap: 8px;
				margin-bottom: 10px;

				.message-image {
					width: 80px;
					height: 80px;
					border-radius: 8px;
					background: #f5f5f5;
					object-fit: cover;
					cursor: pointer;
					transition: all 0.3s ease;

					&:active {
						transform: scale(0.95);
					}
				}
			}

			.message-videos {
				display: flex;
				flex-wrap: wrap;
				gap: 8px;
				margin-bottom: 10px;

				.message-video {
					width: 200px;
					height: 150px;
					border-radius: 8px;
					overflow: hidden;
					background: #000;
					transition: all 0.3s ease;

					.video-player {
						width: 100%;
						height: 100%;
						display: block;
						border-radius: 8px;
					}

					&:active {
						transform: scale(0.98);
					}
				}
			}

			.message-opera {
				display: flex;
				align-items: center;
				gap: 20px;
				margin-top: 5px;
				
				.comment-time {
					font-size: 12px;
					color: #999;
				}
				
				&-reply,
				&-like {
					display: flex;
					align-items: center;
					gap: 4px;
					font-size: 12px;
					color: #999;
					cursor: pointer;
					transition: all 0.3s ease;
					
					&:active {
						opacity: 0.7;
					}
					
					&.active {
						color: #ff4d4f;
					}
				}
			}
		}
	}
	
	&-itemChildren {
		margin-top: 10px;
		margin-left: 15px;
		padding-left: 15px;
		border-left: 2px solid #f0f0f0;
		
		.commentContent-item {
			padding: 0;
			margin-bottom: 15px;
			
			&:last-child {
				margin-bottom: 0;
			}
		}
	}
}

// 响应式设计
@media screen and (max-width: 768px) {
	.commentContent-item-message {
		.message-images {
			.message-image {
				width: 60px;
				height: 60px;
			}
		}

		.message-videos {
			.message-video {
				width: 150px;
				height: 110px;
			}
		}
	}
}
</style>