<template>
    <a-config-provider :locale="locale">
        <router-view></router-view>
    </a-config-provider>
</template>

<script setup>
import dayjs from 'dayjs';
import 'dayjs/locale/zh-cn';
import zhCN from 'ant-design-vue/es/locale/zh_CN';
const locale = ref(zhCN);
dayjs.locale('zh-cn');
import { GetAppTitle } from '@/utils/auth/index';
let title = GetAppTitle();
let titleDom = document.getElementsByTagName('title')[0];
titleDom.innerHTML = title;
</script>

<style scoped></style>
