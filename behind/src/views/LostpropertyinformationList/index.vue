<template>
    <div class="ListTemplate" ref="contentRef">
        <div class="topChunk" ref="topChunk">
            <a-form class="formSearch" ref="formSearchRef" :model="formSearch" layout="inline" @finish="finishSearch">
                <a-form-item class="formSearch-item" label="名称" name="name">
                    <a-input v-model:value="formSearch.name" placeholder="请输入名称" />
                </a-form-item>

                <a-form-item class="formSearch-item" label="状态" name="status">
                    <a-select
                        v-model:value="formSearch.status"
                        allow-clear
                        placeholder="请选择状态"
                        style="width: 180px"
                        :options="statusOptions"
                    />
                </a-form-item>

                <a-form-item class="formSearch-item" label="置顶状态" name="isTop">
                    <a-select
                        v-model:value="formSearch.isTop"
                        allow-clear
                        placeholder="请选择置顶状态"
                        style="width: 180px"
                        :options="topOptions"
                    />
                </a-form-item>

                <a-form-item class="formSearch-item" label="展示排序" name="sortMode">
                    <a-select v-model:value="formSearch.sortMode" style="width: 200px" :options="sortOptions" />
                </a-form-item>

                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button type="primary" html-type="submit">搜索</a-button>
                        <a-button @click="resetSearch">重置</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </div>

        <div class="centerChunk">
            <a-table
                class="table"
                rowKey="id"
                :scroll="{ x: `calc(${tableWidth}px)` }"
                :dataSource="dataSource"
                :columns="columns"
                :pagination="pagination"
                @change="tableChange"
            >
                <template #bodyCell="{ column, record }">
                    <template v-if="column.dataIndex === 'photo'">
                        <a-image
                            v-if="record.photo"
                            :width="64"
                            :height="64"
                            :src="SetImgUrl(record.photo)"
                            :fallback="imgError"
                            style="border-radius: 8px; object-fit: cover;"
                        />
                        <span v-else>无图片</span>
                    </template>

                    <template v-else-if="column.dataIndex === 'state'">
                        <a-tag :color="getStatusColor(record.state)">
                            {{ formatStatus(record.state) }}
                        </a-tag>
                    </template>

                    <template v-else-if="column.dataIndex === 'isTop'">
                        <a-tag :color="Number(record.isTop || 0) === 1 ? 'gold' : 'default'">
                            {{ Number(record.isTop || 0) === 1 ? '已置顶' : '普通' }}
                        </a-tag>
                    </template>

                    <template v-else-if="column.dataIndex === 'pickupthetime'">
                        {{ formatDateTime(record.pickupthetime) }}
                    </template>

                    <template v-else-if="column.dataIndex === 'opera'">
                        <a-space wrap>
                            <a-button type="link" @click="toggleTop(record)">
                                {{ Number(record.isTop || 0) === 1 ? '取消置顶' : '置顶' }}
                            </a-button>
                            <a-button type="link" @click="updateRow(record)">修改</a-button>
                            <a-popconfirm title="确定要删除这条信息吗？" ok-text="确定" cancel-text="取消" @confirm="delRow(record)">
                                <a-button type="link" danger>删除</a-button>
                            </a-popconfirm>
                            <a-button type="text" @click="messageRow(record)">详情</a-button>
                        </a-space>
                    </template>

                    <template v-else>
                        <span :title="record[column.dataIndex] || '-'">{{ record[column.dataIndex] || '-' }}</span>
                    </template>
                </template>

                <template #expandedRowRender="{ record }">
                    <a-descriptions bordered size="small" :column="3">
                        <a-descriptions-item label="图片" :span="1">
                            <a-image
                                v-if="record.photo"
                                :width="100"
                                :height="100"
                                :src="SetImgUrl(record.photo)"
                                :fallback="imgError"
                            />
                            <span v-else>无图片</span>
                        </a-descriptions-item>

                        <a-descriptions-item label="轮播图" :span="2">
                            <a-space v-if="record.photos && record.photos.length">
                                <a-image
                                    v-for="(item, idx) in record.photos"
                                    :key="idx"
                                    :width="100"
                                    :height="100"
                                    :src="SetImgUrl(item)"
                                    :fallback="imgError"
                                />
                            </a-space>
                            <span v-else>无轮播图</span>
                        </a-descriptions-item>

                        <a-descriptions-item label="详情说明" :span="3">
                            <div class="detail-text">{{ record.details || '暂无详情' }}</div>
                        </a-descriptions-item>
                    </a-descriptions>
                </template>
            </a-table>
        </div>

        <a-drawer v-model:open="messageVisible" :width="600" title="详情信息" placement="right">
            <a-form layout="vertical" :model="messageFormState">
                <a-row :gutter="16">
                    <a-col :span="24">
                        <a-form-item label="名称">
                            <p>{{ messageFormState.name || '-' }}</p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="24">
                        <a-form-item label="简介">
                            <p>{{ messageFormState.profile || '-' }}</p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="12">
                        <a-form-item label="认领地点">
                            <p>{{ messageFormState.claimplace || '-' }}</p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="12">
                        <a-form-item label="联系方式">
                            <p>{{ messageFormState.contactinformation || '-' }}</p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="12">
                        <a-form-item label="状态">
                            <p>{{ formatStatus(messageFormState.state) }}</p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="12">
                        <a-form-item label="置顶状态">
                            <p>{{ Number(messageFormState.isTop || 0) === 1 ? '已置顶' : '普通展示' }}</p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="12">
                        <a-form-item label="用户">
                            <p>{{ messageFormState.username || '-' }}</p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="12">
                        <a-form-item label="捡到时间">
                            <p>{{ formatDateTime(messageFormState.pickupthetime) }}</p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="12">
                        <a-form-item label="捡到地点">
                            <p>{{ messageFormState.pickuplocation || '-' }}</p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="24">
                        <a-form-item label="详情">
                            <div class="detail-text">{{ messageFormState.details || '暂无详情' }}</div>
                        </a-form-item>
                    </a-col>
                </a-row>
            </a-form>
        </a-drawer>
    </div>
</template>

<script setup>
import { message } from 'ant-design-vue';
import { computed, reactive, ref, watchEffect } from 'vue';
import { useRouter } from 'vue-router';
import { SetImgUrl } from "@/utils/auth/index";
import { POST } from '@/utils/axios';
import { useStore } from "@/store";
import { columns } from './index';

const router = useRouter();
const useState = useStore();
const imgError = ref(import.meta.env.VITE_IMG_ERROR);
const formSearchRef = ref(null);
const contentRef = ref(null);
const tableWidth = ref(1200);
const messageVisible = ref(false);

const formSearch = reactive({
    name: '',
    status: undefined,
    isTop: undefined,
    sortMode: 'oldFirst'
});

const statusOptions = [
    { label: '展示中', value: 'DISPLAYING' },
    { label: '待审核', value: 'PENDING_REVIEW' },
    { label: '已通过', value: 'APPROVED' },
    { label: '已拒绝', value: 'REJECTED' },
    { label: '认领审核中', value: 'PENDING_CLAIM' },
    { label: '已认领', value: 'CLAIMED' },
];

const topOptions = [
    { label: '已置顶', value: 1 },
    { label: '未置顶', value: 0 },
];

const sortOptions = [
    { label: '按发布时间升序', value: 'oldFirst' },
    { label: '按发布时间降序', value: 'newFirst' }
];

const messageFormState = reactive({});
const dataSource = ref([]);
const requireParams = reactive({
    page: 1,
    limit: 10,
    total: 10,
    order: 'addtime',
    asc: true
});

const pagination = computed(() => ({
    current: requireParams.page,
    pageSize: requireParams.limit,
    total: requireParams.total
}));

const parsePhotos = (photos) => {
    if (Array.isArray(photos)) return photos;
    try {
        return JSON.parse(photos || '[]');
    } catch (error) {
        return [];
    }
};

const normalizeLostItem = (item = {}) => ({
    ...item,
    name: item.name || item.title || item.itemName || '-',
    profile: item.profile || item.detailDescription || item.details || '-',
    claimplace: item.claimplace || item.claimLocation || '-',
    contactinformation: item.contactinformation || item.contactInformation || '-',
    pickuplocation: item.pickuplocation || item.pickupLocation || '-',
    pickupthetime: item.pickupthetime || item.pickupTime || '',
    details: item.details || item.detailDescription || item.profile || '',
    photo: item.photo || '',
    photos: parsePhotos(item.photos),
    username: item.username || '-',
    state: item.state || item.status || 'DISPLAYING',
    isTop: item.isTop ?? 0,
});

const formatStatus = (status) => {
    const value = String(status || '').trim();
    if (!value || value === 'DISPLAYING') return '展示中';
    if (value === 'PENDING_REVIEW') return '待审核';
    if (value === 'APPROVED') return '已通过';
    if (value === 'REJECTED') return '已拒绝';
    if (value === 'CANCELLED') return '已取消';
    if (value === 'PENDING_CLAIM') return '认领审核中';
    if (value === 'CLAIMED') return '已认领';
    return value;
};

const getStatusColor = (status) => {
    const value = String(status || '').trim();
    if (!value || value === 'DISPLAYING') return 'blue';
    if (value === 'APPROVED' || value === 'CLAIMED') return 'green';
    if (value === 'PENDING_REVIEW' || value === 'PENDING_CLAIM') return 'gold';
    if (value === 'REJECTED' || value === 'CANCELLED') return 'red';
    return 'default';
};

const formatDateTime = (value) => {
    if (!value) return '-';
    return String(value).replace('T', ' ').slice(0, 19);
};

const getData = async () => {
    requireParams.order = 'addtime';
    requireParams.asc = formSearch.sortMode === 'oldFirst';
    const { code, data } = await POST('/lostpropertyinformation/page', Object.assign({}, requireParams, {
        title: formSearch.name || undefined,
        status: formSearch.status,
        isTop: formSearch.isTop,
        adduserid: useState.$state.userid == '1' ? undefined : useState.$state.userid
    }));
    const { list = [], total = 0 } = data || {};
    if (code != 0) return message.error('获取列表信息失败');
    dataSource.value = list.map(normalizeLostItem);
    requireParams.total = Number(total);
};

const finishSearch = () => {
    requireParams.page = 1;
    requireParams.limit = 10;
    getData();
};

const resetSearch = () => {
    formSearchRef.value?.resetFields();
    formSearch.name = '';
    formSearch.status = undefined;
    formSearch.isTop = undefined;
    formSearch.sortMode = 'oldFirst';
    requireParams.page = 1;
    getData();
};

const tableChange = (paginationVal) => {
    requireParams.page = paginationVal.current;
    requireParams.limit = paginationVal.pageSize;
    getData();
};

const updateRow = (editObj) => {
    router.push({
        name: 'LostpropertyinformationCreate',
        state: {
            type: 1,
            editVal: JSON.stringify(editObj)
        }
    });
};

const delRow = async ({ id }) => {
    const { code } = await POST('/lostpropertyinformation/delete', [id]);
    if (code != 0) return message.error('删除失败');
    message.success('删除成功');
    getData();
};

const messageRow = async ({ id }) => {
    const { code, data } = await POST('/lostpropertyinformation/info', { id });
    if (code != 0) return;
    messageVisible.value = true;
    Object.assign(messageFormState, normalizeLostItem(data || {}));
};

const toggleTop = async (record) => {
    const nextTop = Number(record.isTop || 0) === 1 ? 0 : 1;
    const { code } = await POST('/lostpropertyinformation/top', {
        id: record.id,
        isTop: nextTop
    });
    if (code != 0) return message.error(nextTop === 1 ? '置顶失败' : '取消置顶失败');
    message.success(nextTop === 1 ? '置顶成功' : '已取消置顶');
    getData();
};

watchEffect(() => {
    if (contentRef.value) {
        tableWidth.value = Math.max(contentRef.value.offsetWidth - 20, 1200);
    }
});

onMounted(() => {
    getData();
});
</script>

<style lang="scss" scoped>
.ListTemplate {
    width: 100%;
    min-height: 100%;
    box-sizing: border-box;

    .topChunk {
        width: 100%;
        background: #ffffff;
        border-radius: 8px;
        padding: 20px 24px;
        margin-bottom: 20px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
        border: 1px solid #f0f0f0;
        flex-shrink: 0;
    }

    .formSearch {
        display: flex;
        flex-wrap: wrap;
        align-items: flex-end;
        gap: 16px;
    }

    .space {
        gap: 8px;
    }

    .centerChunk {
        overflow: visible;
        background: #ffffff;
        border-radius: 12px;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
        padding: 16px 16px 8px;
        border: 1px solid #f0f0f0;
    }

    :deep(.ant-table-wrapper) {
        height: auto;
    }

    :deep(.ant-table) {
        border-radius: 10px;
    }

    :deep(.ant-table-thead > tr > th) {
        background: #f8fbff;
        color: #1f2d3d;
        font-weight: 600;
        white-space: nowrap;
    }

    :deep(.ant-table-tbody > tr > td) {
        vertical-align: middle;
    }
}

.detail-text {
    white-space: pre-wrap;
    word-break: break-word;
    line-height: 1.8;
    color: #444;
}
</style>
