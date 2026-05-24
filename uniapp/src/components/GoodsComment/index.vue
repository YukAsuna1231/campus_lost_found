<template>
	<GoodsCommentTemplate  :data="orderCommentList"></GoodsCommentTemplate>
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
    goodsId: {
        type: String,
    }
})
const orderCommentList = ref([]);
provide("like", (val) => LikeClick(val))

// 点赞
const LikeClick = async (val) => {
     const { code } = await request.post('/discuss/like',{id:val.id});
    if (code != 0) return notifyRef.value?.error('点赞失败！');
	GetOrderCommentList()
}

// 获取评论列表
const GetOrderCommentList = async () => {
    const { code, data } = await request.post('/orders/orderDissList', {
        id: props.goodsId,
    });
    if (code != 0) return;
    orderCommentList.value = data;
}
watchEffect(() => {
    if (props.goodsId) {
        GetOrderCommentList()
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