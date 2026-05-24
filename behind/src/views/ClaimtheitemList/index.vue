<template>
    <div class="ListTemplate" ref="contentRef">
        <div class="topChunk" ref="topChunk">
            <a-form class="formSearch" ref="formSearchRef" :model="formSearch" layout="inline" @finish="finishSearch">
                <a-form-item class="formSearch-item" label="物品名称" name="foundItemTitle">
                    <a-input v-model:value="formSearch.foundItemTitle" placeholder="请输入物品名称" />
                </a-form-item>

                <a-form-item class="formSearch-item" label="审核状态" name="status">
                    <a-select
                        v-model:value="formSearch.status"
                        allow-clear
                        placeholder="请选择审核状态"
                        style="width: 180px"
                        :options="statusOptions"
                    />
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
                    <template v-if="column.dataIndex === 'status'">
                        <a-tag :color="getStatusColor(record.status)" :class="getStatusClass(record.status)">
                            <component :is="getStatusIcon(record.status)" class="status-icon" />
                            {{ getStatusLabel(record.status) }}
                        </a-tag>
                    </template>

                    <template v-else-if="column.dataIndex === 'opera'">
                        <a-space wrap>
                            <a-popconfirm title="您确定要删除此条信息吗?" ok-text="是的" cancel-text="取消" @confirm="delRow(record)">
                                <a-button type="link" danger>删除</a-button>
                            </a-popconfirm>
                            <a-button type="text" @click="messageRow(record)">详情</a-button>
                            <a-button
                                v-if="normalizeStatus(record.status) === 'PENDING_REVIEW'"
                                type="link"
                                @click="openReviewModal(record)"
                            >
                                审核
                            </a-button>
                        </a-space>
                    </template>
                </template>

                <template #expandedRowRender="{ record }">
                    <a-descriptions bordered>
                        <a-descriptions-item label="认领原因" :span="3">
                            <p style="margin: 0">{{ record.claimReason || '-' }}</p>
                        </a-descriptions-item>
                    </a-descriptions>
                </template>
            </a-table>
        </div>

        <a-drawer v-model:open="messageVisible" :width="600" title="详情信息" placement="right">
            <a-form layout="vertical" :model="messageFormState">
                <a-row :gutter="24">
                    <a-col :span="24">
                        <a-form-item label="物品名称">
                            <p>{{ messageFormState.foundItemTitle || '-' }}</p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="24">
                        <a-form-item label="认领人">
                            <p>{{ messageFormState.username || '-' }}</p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="24">
                        <a-form-item label="审核状态">
                            <p>{{ getStatusLabel(messageFormState.status) }}</p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="24">
                        <a-form-item label="认领原因">
                            <p>{{ messageFormState.claimReason || '-' }}</p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="24">
                        <a-form-item label="审核人">
                            <p>{{ messageFormState.reviewerName || '-' }}</p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="24">
                        <a-form-item label="审核回复">
                            <p>{{ messageFormState.reviewReply || '-' }}</p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="24">
                        <a-form-item label="联系方式">
                            <p>{{ messageFormState.contactInformation || '-' }}</p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="24">
                        <a-form-item label="创建时间">
                            <p>{{ messageFormState.addtime || '-' }}</p>
                        </a-form-item>
                    </a-col>
                </a-row>
            </a-form>
        </a-drawer>

        <a-modal v-model:open="claimVisible" title="审核认领申请" @ok="submitReview">
            <a-form :model="claimFormState" :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }" autocomplete="off">
                <a-form-item label="审核结果">
                    <a-select v-model:value="claimFormState.status" placeholder="请选择" allow-clear>
                        <a-select-option value="APPROVED">通过</a-select-option>
                        <a-select-option value="REJECTED">拒绝</a-select-option>
                    </a-select>
                </a-form-item>

                <a-form-item label="审核回复">
                    <a-textarea v-model:value="claimFormState.reviewReply" placeholder="请输入审核回复" allow-clear />
                </a-form-item>
            </a-form>
        </a-modal>
    </div>
</template>

<script setup>
import {
    ClockCircleOutlined,
    CheckCircleOutlined,
    CloseCircleOutlined
} from '@ant-design/icons-vue';
import { message } from 'ant-design-vue';
import dayjs from 'dayjs';
import { computed, reactive, ref, watchEffect } from 'vue';
import { POST } from '@/utils/axios';
import { useStore } from "@/store";
import { columns } from './index';

const useState = useStore();
const formSearchRef = ref(null);
const contentRef = ref(null);
const tableWidth = ref(1200);

const formSearch = reactive({
    foundItemTitle: '',
    status: undefined,
});

const statusOptions = [
    { label: '待审核', value: 'PENDING_REVIEW' },
    { label: '已通过', value: 'APPROVED' },
    { label: '已拒绝', value: 'REJECTED' },
    { label: '已取消', value: 'CANCELLED' },
];

const dataSource = ref([]);
const requireParams = reactive({
    page: 1,
    limit: 10,
    total: 10,
    order: 'addtime'
});

const pagination = computed(() => ({
    current: requireParams.page,
    pageSize: requireParams.limit,
    total: requireParams.total,
}));

const messageVisible = ref(false);
const messageFormState = reactive({});
const claimVisible = ref(false);
const claimFormState = reactive({});

const normalizeStatus = (status) => {
    const statusMap = {
        PENDING_REVIEW: 'PENDING_REVIEW',
        待审核: 'PENDING_REVIEW',
        APPROVED: 'APPROVED',
        通过: 'APPROVED',
        REJECTED: 'REJECTED',
        拒绝: 'REJECTED',
        CANCELLED: 'CANCELLED',
        已取消: 'CANCELLED'
    };
    return statusMap[status] || status || 'PENDING_REVIEW';
};

const getStatusLabel = (status) => {
    const labelMap = {
        PENDING_REVIEW: '待审核',
        APPROVED: '通过',
        REJECTED: '拒绝',
        CANCELLED: '已取消'
    };
    return labelMap[normalizeStatus(status)] || status || '-';
};

const getStatusColor = (status) => {
    const colorMap = {
        PENDING_REVIEW: 'orange',
        APPROVED: 'green',
        REJECTED: 'red',
        CANCELLED: 'default'
    };
    return colorMap[normalizeStatus(status)] || 'default';
};

const getStatusIcon = (status) => {
    const iconMap = {
        PENDING_REVIEW: ClockCircleOutlined,
        APPROVED: CheckCircleOutlined,
        REJECTED: CloseCircleOutlined,
        CANCELLED: CloseCircleOutlined
    };
    return iconMap[normalizeStatus(status)] || ClockCircleOutlined;
};

const getStatusClass = (status) => {
    const classMap = {
        PENDING_REVIEW: 'status-pending',
        APPROVED: 'status-approved',
        REJECTED: 'status-rejected',
        CANCELLED: 'status-rejected'
    };
    return classMap[normalizeStatus(status)] || 'status-pending';
};

const getData = async () => {
    const { code, data } = await POST('/claimtheitem/page', Object.assign({}, requireParams, formSearch, {
        adduserid: useState.$state.userid == '1' ? undefined : useState.$state.userid
    }));
    const { list = [], total = 0 } = data || {};
    if (code != 0) return message.error('获取列表信息失败');
    dataSource.value = list.map((item) => ({
        ...item,
        status: normalizeStatus(item.status),
    }));
    requireParams.total = Number(total);
};

const finishSearch = () => {
    requireParams.page = 1;
    requireParams.limit = 10;
    getData();
};

const resetSearch = () => {
    formSearchRef.value?.resetFields();
    formSearch.foundItemTitle = '';
    formSearch.status = undefined;
    requireParams.page = 1;
    getData();
};

const tableChange = ({ current, pageSize }) => {
    requireParams.page = current;
    requireParams.limit = pageSize;
    getData();
};

const delRow = async ({ id }) => {
    const { code } = await POST('/claimtheitem/delete', [id]);
    if (code != 0) return message.error('删除失败');
    message.success('删除成功');
    getData();
};

const messageRow = async ({ id }) => {
    const { code, data } = await POST('/claimtheitem/info', { id });
    if (code != 0) return;
    messageVisible.value = true;
    Object.assign(messageFormState, data || {}, {
        status: normalizeStatus(data?.status),
    });
};

const openReviewModal = (row) => {
    claimVisible.value = true;
    Object.assign(claimFormState, row, {
        status: undefined,
        reviewReply: '',
    });
};

const submitReview = async () => {
    const { id, foundItemId, status, reviewReply } = claimFormState;
    if (!status) return message.error('请选择审核结果');

    const { code } = await POST('/claimtheitem/update', {
        id,
        status,
        reviewReply,
        reviewerId: useState.$state.userid,
        reviewerName: useState.$state.name,
    });
    if (code != 0) return message.error('审核失败');

    if (normalizeStatus(status) === 'APPROVED' && foundItemId) {
        const updateLostItemRes = await POST('/lostpropertyinformation/update', {
            id: foundItemId,
            status: 'CLAIMED',
            claimedByUserid: claimFormState.userid,
            claimedByUsername: claimFormState.username,
            claimedTime: dayjs().format('YYYY-MM-DD HH:mm:ss')
        });
        if (updateLostItemRes.code != 0) return message.error('认领状态更新失败');
    }

    claimVisible.value = false;
    message.success('审核成功');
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
    }

    .table {
        height: auto;
        background: #ffffff;
        border-radius: 8px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    }

    :deep(.ant-table-wrapper) {
        height: auto;
    }

    :deep(.ant-pagination) {
        margin: 16px;
    }
}

:deep(.ant-tag) {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 4px 12px;
    border-radius: 12px;
    font-weight: 500;
    font-size: 13px;
    border: none;

    .status-icon {
        font-size: 14px;
    }

    &.status-pending {
        background: linear-gradient(135deg, #fff7e6 0%, #fff2d8 100%);
        color: #fa8c16;
        border: 1px solid #ffd591;
    }

    &.status-approved {
        background: linear-gradient(135deg, #f6ffed 0%, #eafff0 100%);
        color: #52c41a;
        border: 1px solid #b7eb8f;
    }

    &.status-rejected {
        background: linear-gradient(135deg, #fff2f0 0%, #ffebe6 100%);
        color: #ff4d4f;
        border: 1px solid #ffb3b3;
    }
}
</style>
