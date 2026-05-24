<template>
   <div class="heart" :class="{
        'heartActive': attentionFlag
    }"  @click="AttentionClick" v-if="type == '2'"></div>
    <div class="collect" v-else-if="type == '3'">
		<uv-icon v-if="!collectFlag"  name="star" size="20" @click="CollectClick"></uv-icon>
		<uv-icon v-else color="#FDD300"  name="star-fill" size="20" @click="CollectClick"></uv-icon>
    </div>
    <div class="praise-chunk" v-else-if="type == '4'">
		<uv-icon v-if="!leftActive"  name="thumb-up" size="20" @click="LeftLike"></uv-icon>
		<uv-icon v-else color="#8B0000"  name="thumb-up-fill" size="20" @click="LeftLike"></uv-icon>
    </div>
    <div class="heart" :class="{
        'heartActive': likeFlag
    }"   v-if="type == '5'">
		<uv-icon v-if="!likeFlag"  name="heart" size="20" @click="LikeClick"></uv-icon>
		<uv-icon v-else color="#8B0000"  name="heart-fill" size="20" @click="LikeClick"></uv-icon>
	</div>
</template>
<script setup>
import request from '@/utils/request'
import { reactive } from 'vue';
let props = defineProps({
    type: {
        type: String,
    },
    id: {
        type: String,
    },
    name: {
        type: String,
    },
    picture: {
        type: String,
    },
	tablename: {
		type: String,
	}
})
let attentionFlag = ref(false)
let likeFlag = ref(false);
let collectFlag = ref(false);
let leftActive = ref(false);
let rightActive = ref(false);
let tarVal = reactive({});
let disTarVal = reactive({});
// 关注
const AttentionClick = async () => {
    let data = [tarVal.id]
    let resultRes = await request.post(`/storeup/${attentionFlag.value ? 'delete' : 'save'}`,attentionFlag.value ? data :{
        refid: props.id,
        type: props.type,
        name: props.name,
        picture: props.picture,
		tablename: props.tablename
    });
    if(resultRes.code == 500) return;
    attentionFlag.value = !attentionFlag.value;
    GetType();
}
// 喜欢
const LikeClick = async () => {
    let data = [tarVal.id]
    let resultRes = await request.post(`/storeup/${likeFlag.value ? 'delete' : 'save'}`,likeFlag.value ? data :{
        refid: props.id,
        type: props.type,
        name: props.name,
        picture: props.picture,
		tablename: props.tablename
    });
    if(resultRes.code == 500) return;
    likeFlag.value = !likeFlag.value;
    GetType();
}
// 左边点赞
const LeftLike = async () => {
    let data = [tarVal.id]
    let resultRes = await request.post(`/storeup/${leftActive.value ? 'delete' : 'save'}`,leftActive.value ? data :{
        refid: props.id,
        type: props.type,
        name: props.name,
        picture: props.picture,
		tablename: props.tablename
    });
    if(resultRes.code == 500) return;
    leftActive.value = !leftActive.value;
    GetType();
}
// 右边踩
const RightLike = async () => {
    let data = [disTarVal.id]
    let resultRes = await request.post(`/storeup/${rightActive.value ? 'delete' : 'save'}`,rightActive.value ? data :{
        refid: props.id,
        type: '-1',
        name: props.name,
        picture: props.picture,
		tablename: props.tablename
    });
    if(resultRes.code == 500) return;
    if(leftActive.value) {
        let data = [tarVal.id]
        let resultRes = await request.post(`/storeup/delete`, data);
        if(resultRes.code == 500) return;
        leftActive.value = !leftActive.value;
        GetType();
    }
    rightActive.value = !rightActive.value;
    GetType('-1');
}
// 收藏
const CollectClick = async () => {
    let data = [tarVal.id]
    let resultRes = await request.post(`/storeup/${collectFlag.value ? 'delete' : 'save'}`, collectFlag.value ? data : {
        refid: props.id,
        type: props.type,
        name: props.name,
        picture: props.picture,
		tablename: props.tablename
    });
    if(resultRes.code == 500) return;
    collectFlag.value = !collectFlag.value;
    GetType();
}
const GetType = async (type = undefined) => {
    let resultRes = await request.post('/storeup/list',{
        refid: props.id,
        type: type == undefined ? props.type : type
    });
    if(resultRes.code == 500) return;
    switch(props.type) {
        case '3':    
            collectFlag.value = props.id == resultRes?.data[0]?.refid;
            tarVal = Object.assign(tarVal, resultRes?.data[0]);
            break;
        case '4':    
            if(type == '-1') {
                rightActive.value = props.id == resultRes?.data[0]?.refid;
                disTarVal = Object.assign(tarVal, resultRes?.data[0]);
            } else {
                leftActive.value = props.id == resultRes?.data[0]?.refid;
                tarVal = Object.assign(tarVal, resultRes?.data[0]);
            }
            break;
        case '5':
            likeFlag.value = props.id == resultRes?.data[0]?.refid;
            tarVal = Object.assign(tarVal, resultRes?.data[0]);
            break;
    }
}
watchEffect(() => {
    if(props.type) {
        GetType();
        if(props.type == 4) return GetType('-1');
    } 
    
})
</script>
<style lang="scss" scoped>
// .heart {
//   cursor: pointer;
//   height: 30px;
//   width: 30px;
//   background-image:url(@/assets/img/web_heart_animation.png);
//   background-position:left;
//   background-repeat: no-repeat;
//   background-size: 3000%;
// }
.heart:hover {
  background-position:right;
}
.heartActive {
  background-position:right;
  animation: heart-burst .8s steps(28) 1;
}
@keyframes heart-burst {
  from {background-position:left;}
  to { background-position:right;}
}
.collect{
    display: flex;
    align-items: center;
    justify-content: center;
}
.collect-icon{
    width: 16px;
    height: 16px;
    display: flex;
    align-items: center;
    justify-content: center;
}
.collectSelect-icon{
    width: 16px;
    height: 16px;
    display: flex;
    align-items: center;
    justify-content: center;
}
.praise-chunk{
    display: flex;
    .left{
        margin-right: 5px;
        &:hover{
            color: red;
        }
    }
    .leftActive{
        color: red;
    }
    .right{
        margin-left: 5px;
        &:hover{
            color: red;
        }
    }
    .rightActive{
        color: red;
    }
}
</style>