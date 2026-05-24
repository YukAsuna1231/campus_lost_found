<template>
    <div class="PostsList ListTemplate" ref="contentRef">
        <div class="topChunk" ref="topChunk">
            <a-form class="formSearch" ref="formSearchRef" layout="inline" :model="formSearch" @finish="finishSearch">
                <a-form-item class="formSearch-item" label="帖子标题" name="postTitle">
                    <a-input v-model:value="formSearch.postTitle" placeholder="请输入帖子标题" />
                </a-form-item>

                <a-form-item class="formSearch-item" label="话题分类" name="categoryId">
                    <a-select
                        v-model:value="formSearch.categoryId"
                        allow-clear
                        placeholder="请选择话题分类"
                        style="width: 200px"
                        :options="categoryOptions"
                    />
                </a-form-item>

                <a-form-item class="formSearch-item" label="发布状态" name="isPublished">
                    <a-select
                        v-model:value="formSearch.isPublished"
                        allow-clear
                        placeholder="请选择发布状态"
                        style="width: 160px"
                        :options="publishOptions"
                    />
                </a-form-item>

                <a-form-item class="formSearch-item" label="审核状态" name="isApproved">
                    <a-select
                        v-model:value="formSearch.isApproved"
                        allow-clear
                        placeholder="请选择审核状态"
                        style="width: 160px"
                        :options="approveOptions"
                    />
                </a-form-item>

                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button type="primary" html-type="submit">搜索</a-button>
                        <a-button @click="resetSearch">重置</a-button>
                    </a-space>
                </a-form-item>

                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button type="primary" @click="addPosts">发布帖子</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </div>

        <div class="centerChunk">
            <a-table
                class="table"
                rowKey="id"
                :scroll="{ x: `calc(${tableWidth}px + 10%)` }"
                :dataSource="dataSource"
                :columns="columns"
                :pagination="pagination"
                @change="tableChange"
            >
                <template #bodyCell="{ column, record }">
                    <template v-if="column.dataIndex === 'picture'">
                        <a-image
                            v-if="record.picture"
                            :width="200"
                            :height="160"
                            :src="SetImgUrl(record.picture)"
                            :fallback="imgError"
                        />
                        <span v-else>-</span>
                    </template>

                    <template v-else-if="column.dataIndex === 'postTitle'">
                        <p>{{ record.postTitle || '-' }}</p>
                    </template>

                    <template v-else-if="column.dataIndex === 'categoryId'">
                        <p>{{ record.categoryName || record.categoryId || '-' }}</p>
                    </template>

                    <template v-else-if="column.dataIndex === 'isPublished'">
                        <a-tag :color="record.isPublishedValue === 'Y' ? 'green' : 'default'">
                            {{ record.isPublished }}
                        </a-tag>
                    </template>

                    <template v-else-if="column.dataIndex === 'isApproved'">
                        <a-tag :color="record.isApprovedValue === 'Y' ? 'blue' : 'orange'">
                            {{ record.isApproved }}
                        </a-tag>
                    </template>

                    <template v-else-if="column.dataIndex === 'postingAddress'">
                        <p>{{ record.postingAddress || '-' }}</p>
                    </template>

                    <template v-else-if="column.dataIndex === 'opera'">
                        <a-space wrap>
                            <a-button type="link" @click="updateRow(record)">编辑</a-button>
                            <a-button type="link" @click="togglePublish(record)">
                                {{ record.isPublishedValue === 'Y' ? '下架' : '发布' }}
                            </a-button>
                            <a-popconfirm title="您确定要删除此条信息吗?" ok-text="是的" cancel-text="取消" @confirm="delRow(record)">
                                <a-button type="link" danger>删除</a-button>
                            </a-popconfirm>
                        </a-space>
                    </template>
                </template>

                <template #expandedRowRender="{ record }">
                    <a-descriptions bordered>
                        <a-descriptions-item label="帖子内容" :span="3">
                            <p style="margin: 0" v-html="record.postContent || ''"></p>
                        </a-descriptions-item>
                    </a-descriptions>
                </template>
            </a-table>
        </div>
    </div>
</template>

<script setup>
import { message } from 'ant-design-vue';
import { columns } from './index';
import { SetImgUrl } from '@/utils/auth/index';
import { POST } from '@/utils/axios';

const router = useRouter();
const imgError = ref(import.meta.env.VITE_IMG_ERROR);
const formSearchRef = ref(null);
const contentRef = ref(null);
const tableWidth = ref(1200);

const formSearch = reactive({
    postTitle: '',
    categoryId: undefined,
    isPublished: undefined,
    isApproved: undefined,
});

const publishOptions = [
    { label: '已发布', value: 'Y' },
    { label: '未发布', value: 'N' },
];

const approveOptions = [
    { label: '已审核', value: 'Y' },
    { label: '待审核', value: 'N' },
];

const categoryOptions = ref([]);
const dataSource = ref([]);

const requireParams = reactive({
    page: 1,
    limit: 10,
    total: 10,
    order: 'addtime',
});

const pagination = computed(() => ({
    current: requireParams.page,
    pageSize: requireParams.limit,
    total: requireParams.total,
}));

const normalizePost = (item) => {
    const isPublishedValue = item.isPublished || 'N';
    const isApprovedValue = item.isApproved || 'N';

    return {
        ...item,
        categoryName: item.categoryName || item.category_id_dictText || item.categoryId,
        isPublishedValue,
        isApprovedValue,
        isPublished: isPublishedValue === 'Y' ? '已发布' : '未发布',
        isApproved: isApprovedValue === 'Y' ? '已审核' : '待审核',
        postContent: decodeURIComponent(item.postContent || item.content || ''),
    };
};

const getCategoryList = async () => {
    const { code, data } = await POST('/postcategories/list');
    if (code != 0) return;
    categoryOptions.value = (data || []).map((item) => ({
        value: item.id,
        label: item.categoryName,
    }));
};

const getPostsListData = async () => {
    const { code, data } = await POST('/posts/page', Object.assign({}, requireParams, formSearch, {
        title: formSearch.postTitle || undefined,
        postTitle: formSearch.postTitle || undefined,
    }));
    if (code != 0) return;
    const { list = [], total = 0 } = data || {};
    dataSource.value = list.map(normalizePost);
    requireParams.total = Number(total);
};

const finishSearch = () => {
    requireParams.page = 1;
    getPostsListData();
};

const resetSearch = () => {
    formSearchRef.value?.resetFields();
    formSearch.postTitle = '';
    formSearch.categoryId = undefined;
    formSearch.isPublished = undefined;
    formSearch.isApproved = undefined;
    requireParams.page = 1;
    getPostsListData();
};

const addPosts = () => {
    router.push({ name: 'PostsCreate' });
};

const updateRow = (editObj) => {
    router.push({
        name: 'PostsCreate',
        state: {
            type: 1,
            editVal: JSON.stringify(editObj),
        },
    });
};

const togglePublish = async (record) => {
    const nextPublished = record.isPublishedValue === 'Y' ? 'N' : 'Y';
    const { code } = await POST('/posts/update', {
        id: record.id,
        isPublished: nextPublished,
    });
    if (code != 0) return message.error(nextPublished === 'Y' ? '发布失败' : '下架失败');
    message.success(nextPublished === 'Y' ? '发布成功' : '下架成功');
    getPostsListData();
};

const delRow = async ({ id }) => {
    const { code } = await POST('/posts/delete', [id]);
    if (code != 0) return message.error('删除失败');
    message.success('删除成功');
    getPostsListData();
};

const tableChange = ({ current, pageSize }) => {
    requireParams.page = current;
    requireParams.limit = pageSize;
    getPostsListData();
};

watchEffect(() => {
    if (contentRef.value) {
        tableWidth.value = Math.max(contentRef.value.offsetWidth - 20, 1200);
    }
});

onMounted(() => {
    getCategoryList();
    getPostsListData();
});
</script>

<style lang="scss" scoped>
.PostsList {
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

    :deep(.ant-image-img) {
        object-fit: cover;
    }

    :deep(.ant-pagination) {
        margin: 16px;
    }
}
</style>
