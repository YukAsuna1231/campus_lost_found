<template>
	<view class="comment">
		<uv-empty mode="message" v-if="commentList.length == 0"></uv-empty>
		<CommentTemplate v-else :data="commentList"></CommentTemplate>
		<view class="comment-text">
			<view class="user" @click="OneselfSetReplyTo">
				<uv-avatar v-if="useState.$state.avatarurl" :src="DisposeImageUrl(useState.$state.avatarurl)"></uv-avatar>
				<uv-avatar v-else src="https://via.placeholder.com/200x200.png/2878ff"></uv-avatar>
			</view>
			<view class="value">
				<uv-input  v-model="commentVal"  :placeholder="commentPlaceholder" border="bottom" @confirm="SendComment"></uv-input>
			</view>
		</view>
	</view>
	<uv-notify ref="notifyRef"></uv-notify>
</template>

<script setup>
import { DisposeImageUrl, ClearReactiveObj } from '@/utils/func';
import request from '@/utils/request'
import { useStore } from '@/store'
import { ref } from 'vue';
const useState = useStore();
const notifyRef = ref();
const props = defineProps({
    typeId: {
        type: String,
    }
})
const commentList = ref([]);
const commentVal = ref('');
const commentPlaceholder = ref('发表评论');
const targetReplyVal = reactive({});
provide("replyTo",(val) => SetReplyTo(val))
provide("like",(val) => LikeClick(val))
// 点赞
const LikeClick = async (val) => {
    let resultRes = await request.post('/discuss/like',{id:val.id});
    if(resultRes.code != 0) return notifyRef.value?.error('点赞失败！');
    val.likeActive = true;
    val.likesCount = ++val.likesCount;
	notifyRef.value?.success('点赞成功！');
}
// 自己评论
const OneselfSetReplyTo = () => {
	ClearReactiveObj(targetReplyVal);
	commentPlaceholder.value = `发表评论`
}
// 设置评论
const SetReplyTo = (val) => {
	Object.assign(targetReplyVal, val);
    commentPlaceholder.value = `评论:${val.nickname}`
}
// 发送评论
const SendComment = async () => {
    const { code }  = await request.post('/discuss/save', {
		refid: props.typeId,
		userid: useState.$state.userid,
		content: commentVal.value,
		parentId: targetReplyVal.id ?  targetReplyVal.id : undefined,
		avatarurl: useState.$state.avatarUrl,
	});
    if(code != 0) return notifyRef.value?.error('评论！');
	notifyRef.value?.success('评论成功！');
    GetCommentList();
    commentVal.value = '';
}
// 获取评论列表
const GetCommentList = async () => {
    const { code, data}  = await request.post('/discuss/list', {
		refid: props.typeId,
	});
    if(code != 0) return;
    commentList.value = data;
}
watchEffect(() => {
    if(props.typeId) {
        GetCommentList()
    }
})
</script>

<style lang="scss" scoped>
.comment{
	&-text{
		display: flex;
		align-items: center;
		border-radius: 8px;
		.user{
			margin-right: 10px;
		}
		.value{
			flex: 1;
		}
	}
}
</style>