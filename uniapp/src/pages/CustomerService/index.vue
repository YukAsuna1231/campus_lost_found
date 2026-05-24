<template>
	<view class="CustomerService">
		<!-- 聊天内容区域 -->
		<scroll-view class="CustomerService-box" :scroll-y="true" :scroll-top="scrollTop">
			<view class="CustomerService-content">
				<template v-for="(i,idx) in messagesObj['user' + tarLiaoTianId]" :key="idx">
					<view class="message-left" v-if="i.fromId == tarLiaoTianId" :class="{ 'message-appear': isNewMessage(idx) }">
						<text class="message-date" v-if="showDate(idx)">{{ FormatMessageDate(new Date(i.updateTime).getTime()) }}</text>
						<view class="message-left-content">
							<uv-avatar :src="DisposeImageUrl(i?.avatarurl)" size="40"></uv-avatar>
						<view class="left-content-message">
							<view class="content-message">{{ i.content }}</view>
						</view>
						</view>
					</view>
					<view class="message-right" v-else :class="{ 'message-appear': isNewMessage(idx) }">
						<text class="message-date" v-if="showDate(idx)">{{ FormatMessageDate(new Date(i.updateTime).getTime()) }}</text>
						<view class="message-right-content">
							<view class="right-content-message">
								<view class="content-message">{{ i.content }}</view>
							</view>
							<uv-avatar :src="DisposeImageUrl(i?.avatarurl)" size="40"></uv-avatar>
						</view>
					</view>
				</template>
				
				<!-- 加载更多提示 -->
				<view class="loading-more" v-if="isLoadingMore">
					<uv-loading-icon mode="circle" size="16" color="#5b7cfa"></uv-loading-icon>
					<text>加载中...</text>
				</view>
			</view>
		</scroll-view>
		
		<!-- 底部发送区域 -->
		<view class="sendChunk">
			<view class="input-container">
				<uv-textarea 
					v-model="textareaVal" 
					placeholder="请输入您要询问的消息"
					class="message-input"
					border="none"
					confirmType="send"
					@confirm="SendMessage(0)"
				/>
				<uv-button 
					type="primary" 
					shape="circle" 
					size="small"
					text="发送" 
					@click="SendMessage(0)"
					color="#5b7cfa"
					class="send-button"
				/>
			</view>
		</view>
		
		<!-- 通知组件 -->
		<uv-notify ref="notifyRef"></uv-notify>
	</view>
</template>

<script setup>
import { ref, reactive, nextTick } from 'vue';
import { onLoad, onUnload } from '@dcloudio/uni-app';
import { DisposeImageUrl } from '@/utils/func';
import WS from '@/utils/socket';
import request from '@/utils/request';
import { useStore } from '@/store';

const useState = useStore();
const notifyRef = ref();
const tarLiaoTianId = ref();
const scrollTop = ref(0);
const messagesObj = reactive({});
const textareaVal = ref('');
const ws = ref(null);
const isLoadingMore = ref(false);

// 返回上一页
const backToPrevious = () => {
	uni.navigateBack();
}

// 发送信息
const SendMessage = async (contentType) => {
	if (contentType == 0 && textareaVal.value.trim().length <= 0) {
		notifyRef.value?.show({
			type: 'error',
			message: '发送信息不能为空！'
		});
		return;
	}
	let { userid, name, avatarurl } = useState.$state;
	SendSocket(userid, tarLiaoTianId.value, avatarurl, name, contentType, textareaVal.value.trim());
	textareaVal.value = '';
}

// 发送socket消息
const SendSocket = (fromId, toId, avatarurl, name, contentType, content) => {
	let date = new Date().toISOString().slice(0, 10);
	let new_message = {
		fromId,
		toId,
		avatarurl,
		name,
		ws_type: 3,
		contentType,
		updateTime: date,
		content,
		isNew: true
	}
	// 更新消息
	messagesObj['user' + tarLiaoTianId.value].push(new_message);
	
	// 滚动到底部
	nextTick(() => {
		ScrollToBottom();
	});
	
	// 通过websocket发送消息
	if (ws.value) {
		ws.value.onSend(new_message);
	}
	
	// 标记为已读
	setTimeout(() => {
		new_message.isNew = false;
	}, 300);
}

// 滚动到底部
const ScrollToBottom = () => {
	scrollTop.value = Number.MAX_SAFE_INTEGER;
}

// 获取历史聊天记录
const GetHistoryMessageList = () => {
	let date = FormatMessageDate(new Date().getTime());
	request.post(`/message/load`, {
		type: 0,
		count: 50,
		toId: tarLiaoTianId.value,
		updateTime: date,
	}).then((res) => {
		if(res.code == 0) {
			const reversedData = res.data;
			messagesObj['user' + tarLiaoTianId.value].unshift(...reversedData);
			return true;
		}
	}).then((res) => {
		if (res && isLoadingMore.value) {
			isLoadingMore.value = false;
		}
	});
}

// 加载更多历史消息
const loadMoreHistory = () => {
	if (scrollTop.value === 0 && !isLoadingMore.value) {
		isLoadingMore.value = true;
		GetHistoryMessageList();
	}
}

// 格式化消息日期
const FormatMessageDate = (timestamp) => {
	let time = new Date(timestamp);
	let y = time.getFullYear();
	let m = time.getMonth() + 1;
	let d = time.getDate();
	let h = time.getHours();
	let mm = time.getMinutes();
	let s = time.getSeconds();
	return y + '-' + addTimes(m) + '-' + addTimes(d) + ' ' + addTimes(h) + ':' + addTimes(mm) + ':' + addTimes(s);
}

// 补零函数
const addTimes = (m) => {
	return m < 10 ? '0' + m : m;
}

// 是否显示日期分隔线
const showDate = (index) => {
	const currentMessages = messagesObj['user' + tarLiaoTianId.value];
	if (index === 0) return true;
	
	const currentTime = new Date(currentMessages[index].updateTime).getTime();
	const prevTime = new Date(currentMessages[index - 1].updateTime).getTime();
	
	return (currentTime - prevTime) > 5 * 60 * 1000;
}

// 判断是否是新消息（用于动画）
const isNewMessage = (index) => {
	const currentMessages = messagesObj['user' + tarLiaoTianId.value];
	return currentMessages[index].isNew || false;
}

// 进入聊天页面初始化
onLoad((options) => {
	const { userid } = options;
	if(userid == undefined) {
		tarLiaoTianId.value = 1;
		messagesObj['user' + 1] = [];
	} else {
		tarLiaoTianId.value = userid;
		messagesObj['user' + userid] = [];
	}
	
	// 初始化WebSocket连接
	ws.value = new WS({
		data: { 
			userid: useState.$state.userid
		},
		onConnected: () => {
			notifyRef.value?.show({
				type: 'success',
				message: '已连接到客服'
			});
			GetHistoryMessageList();
		},
		onMessage: (data) => {
			data.isNew = true;
			messagesObj['user' + tarLiaoTianId.value].push(data);
			nextTick(() => {
				ScrollToBottom();
			});
			
			setTimeout(() => {
				data.isNew = false;
			}, 300);
		},
		onError: () => {
			notifyRef.value?.show({
				type: 'error',
				message: '连接客服失败，请稍后重试'
			});
		}
	})
})

// 页面销毁，断开websocket
onUnload(() => {
	if (ws.value) {
		ws.value.close();
	}
})
</script>

<style lang="scss" scoped>
$primary: $uni-back-main;
$bg-gray: $uni-bg-color-grey;
$text-primary: #2d3a5c;
$text-secondary: #8b92a8;

.CustomerService {
	width: 100vw;
	height: 100vh;
	display: flex;
	flex-direction: column;
	background: $bg-gray;
	overflow: hidden;
	
	// 聊天内容容器
	&-box {
		flex: 1;
		overflow-y: auto;
		position: relative;
		
		&::-webkit-scrollbar {
			display: none;
		}
	}
	
	// 聊天内容区域
	&-content {
		display: flex;
		flex-direction: column;
		padding: 16px;
		box-sizing: border-box;
		
		// 加载更多提示
		.loading-more {
			display: flex;
			align-items: center;
			justify-content: center;
			gap: 8px;
			padding: 10px 0;
			color: $text-secondary;
			font-size: 13px;
		}
		
		// 日期显示
		.message-date {
			text-align: center;
			font-size: 12px;
			color: $text-secondary;
			margin: 10px 0;
			background: rgba(0, 0, 0, 0.05);
			border-radius: 10px;
			padding: 4px 12px;
			align-self: center;
		}
		
		// 左侧消息（客服）
		.message-left {
			width: 100%;
			margin: 8px 0;
			animation-duration: 0.3s;
			animation-fill-mode: both;
			
			&-content {
				display: flex;
				justify-content: flex-start;
				align-items: flex-start;
				margin-top: 4px;
				
				.left-content-message {
					margin-left: 10px;
					max-width: 70%;
					
					.content-message {
						display: inline-block;
						padding: 12px 16px;
						border-radius: 18px 18px 18px 6px;
						background: #fff;
						color: $text-primary;
						word-break: break-word;
						white-space: pre-wrap;
						font-size: 15px;
						line-height: 1.5;
						box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
					}
				}
			}
		}
		
		// 右侧消息（用户）
		.message-right {
			width: 100%;
			margin: 8px 0;
			display: flex;
			flex-direction: column;
			align-items: flex-end;
			animation-duration: 0.3s;
			animation-fill-mode: both;
			
			&-content {
				display: flex;
				justify-content: flex-end;
				align-items: flex-start;
				margin-top: 4px;
				
				.right-content-message {
					margin-right: 10px;
					max-width: 70%;
					
					.content-message {
						display: inline-block;
						padding: 12px 16px;
						border-radius: 18px 18px 6px 18px;
						background: $primary;
						color: #fff;
						word-break: break-word;
						white-space: pre-wrap;
						font-size: 15px;
						line-height: 1.5;
						box-shadow: 0 2px 8px rgba(91, 124, 250, 0.3);
					}
				}
			}
		}
		
		// 消息出现动画
		.message-appear {
			animation-name: messageAppear;
		}
	}
	
	// 底部发送区域
	.sendChunk {
		padding: 8px 12px;
		padding-bottom: env(safe-area-inset-bottom);
		padding-bottom: constant(safe-area-inset-bottom);
		background: $uni-bg-color;
		border-top: 1px solid #e5e7eb;
		box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.08);
		z-index: 100;
		backdrop-filter: blur(10px);
		flex-shrink: 0;
		
		.input-container {
			display: flex;
			align-items: flex-end;
			gap: 10px;
			
			.message-input {
				flex: 1;
				border: 1px solid #ccc;
				background: $bg-gray;
				border-radius: 20px;
				
				:deep(.uv-textarea__field) {
					background: $bg-gray;
					border-radius: 20px;
					padding: 10px 16px;
					min-height: 40px;
					max-height: 100px;
				}
				
				:deep(.uv-textarea__count) {
					color: $text-secondary;
					padding-right: 12px;
				}
			}
			
			.send-button {
				:deep(.uv-button) {
					width: 70px;
					height: 40px;
					font-size: 15px;
				}
			}
		}
	}
}

// 消息出现动画
@keyframes messageAppear {
	from {
		opacity: 0;
		transform: translateY(10px);
	}
	to {
		opacity: 1;
		transform: translateY(0);
	}
}
</style>
