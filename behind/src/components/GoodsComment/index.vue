<template>
    <GoodsCommentTemplate :data="goodsCommentList"></GoodsCommentTemplate>
    <a-comment v-if="targetReplyVal.id">
        <template #avatar>
            <a-avatar :src="SetImgUrl(useState.$state.avatarurl)" @click="SetOneSelf" />
        </template>
        <template #content>
            <a-form-item>
                <a-textarea :auto-size="{ minRows: 2, maxRows: 5 }" v-model:value="commentVal"
                    :placeholder="commentPlaceholder" />
            </a-form-item>
            <a-form-item>
                <a-button class="send-comment mainOpera" html-type="submit" :loading="replyLoading" type="primary"
                    @click="SendComment">
                    回复评论
                </a-button>
            </a-form-item>
        </template>
    </a-comment>
</template>
<script setup>
import { message } from 'ant-design-vue';
import { SetImgUrl } from '@/utils/auth/index';
import { ClearReactiveObj } from '@/utils/func/index';
import { POST } from '@/utils/axios';
import { useStore } from '@/store';
const useState = useStore();
const props = defineProps({
    goodsId: {
        type: String,
    }
})
const commentVal = ref('');
const commentPlaceholder = ref('发表评论');
const targetReplyVal = reactive({});
const replyLoading = ref(false);
provide("replyTo", (val) => SetReplyTo(val))
provide("hide", (val) => SetHide(val))
const goodsCommentList = ref([]);
// 获取评论列表
const GetGoodsCommentList = async () => {
    const { code, data } = await POST('/orders/orderDissList', {
        id: props.goodsId,
    });
    if (code != 0) return;
    goodsCommentList.value = data;
}
// 设置评论
const SetReplyTo = (val) => {
    Object.assign(targetReplyVal, val);
    commentPlaceholder.value = `回复: ${val.nickname}`;
}
// 发送评论
const SendComment = async () => {
    const { id, refid, refuserid } = targetReplyVal;
    replyLoading.value = true;
    const { code } = await POST('/discuss/save', {
        refid,
        userid: useState.$state.userid,
        refuserid: refuserid,
        content: commentVal.value,
        parentId: id
    });
    if (code != 0) return message.error('评论失败');
    message.success('评论成功');
    ClearReactiveObj(targetReplyVal);
    GetGoodsCommentList();
    commentVal.value = '';
    replyLoading.value = false;
}
// 设置显示隐藏
const SetHide = async (val) => {
    const { id, display } = val;
    const { code } = await POST('/discuss/update', {
        id,
        display: display == 'true' ? false : true
    });
    if (code != 0) return message.error('设置隐藏失败');
    message.success('设置成功');
    GetGoodsCommentList();
}
watchEffect(() => {
    if (props.goodsId) {
        GetGoodsCommentList()
    }
})
</script>

<style lang="scss" scoped></style>