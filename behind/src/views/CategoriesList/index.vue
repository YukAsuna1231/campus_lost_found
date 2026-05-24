<template>
    <div class="PostCategoriesList ListTemplate" ref="contentRef">
        <div class="topChunk" ref="topChunk">
            <a-form class="formSearch" ref="formSearchRef" layout="inline" :model="formSearch" @finish="finishSearch">
                <a-form-item class="formSearch-item" label="分类名称" name="categoryName">
                    <a-input v-model:value="formSearch.categoryName" placeholder="请输入分类名称" />
                </a-form-item>

                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button type="primary" shape="default" html-type="submit">搜索</a-button>
                        <a-button shape="default" @click="resetSearch">重置</a-button>
                    </a-space>
                </a-form-item>

                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button type="primary" shape="default" @click="openModal(true)">新增话题分类</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </div>

        <div class="centerChunk">
            <a-table class="table" rowKey="id" :dataSource="dataSource" :columns="columns" :pagination="pagination" @change="tableChange">
                <template #bodyCell="{ column, record }">
                    <template v-if="column.dataIndex === 'opera'">
                        <a-space>
                            <a-button type="link" @click="openModal(false, record)">修改</a-button>
                            <a-popconfirm title="确定要删除这条分类吗？" ok-text="确定" cancel-text="取消" @confirm="delRow(record)">
                                <a-button type="link" danger>删除</a-button>
                            </a-popconfirm>
                        </a-space>
                    </template>
                </template>
            </a-table>
        </div>

        <a-modal v-model:open="visibleFlag" :title="modalTitle" :width="600" :bodyStyle="{ marginTop: '20px' }" @ok="createAndUpdateClick">
            <a-form :model="formCategory" :label-col="{ style: { width: '108px' } }" labelAlign="right">
                <a-form-item label="分类名称" name="categoryName">
                    <a-input v-model:value="formCategory.categoryName" placeholder="请输入分类名称" />
                </a-form-item>

                <a-form-item label="排序号" name="sortNo">
                    <a-input-number v-model:value="formCategory.sortNo" placeholder="请输入排序号" style="width: 100%" :min="0" />
                </a-form-item>
            </a-form>
        </a-modal>
    </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue';
import { ClearReactiveObj } from '@/utils/func';
import { POST } from '@/utils/axios';
import { columns } from './index';
import { message } from 'ant-design-vue';

const formSearchRef = ref(null);
const formSearch = reactive({
    categoryName: ''
});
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
    total: requireParams.total
}));

const visibleFlag = ref(false);
const modalTitle = ref('');
const formCategory = reactive({
    id: undefined,
    categoryName: '',
    sortNo: 0
});

const finishSearch = () => {
    requireParams.page = 1;
    getPostCategoriesListData();
};

const resetSearch = () => {
    formSearchRef.value?.resetFields();
    formSearch.categoryName = '';
    requireParams.page = 1;
    getPostCategoriesListData();
};

const openModal = (isCreate, rowVal = undefined) => {
    modalTitle.value = isCreate ? '新增话题分类' : '修改话题分类';
    visibleFlag.value = true;
    if (isCreate) {
        ClearReactiveObj(formCategory);
        Object.assign(formCategory, {
            id: undefined,
            categoryName: '',
            sortNo: 0
        });
        return;
    }
    Object.assign(formCategory, {
        id: rowVal?.id,
        categoryName: rowVal?.categoryName || '',
        sortNo: rowVal?.sortNo ?? 0
    });
};

const createAndUpdateClick = async () => {
    if (!formCategory.categoryName) {
        return message.error('请输入分类名称');
    }

    const { code } = await POST(`/postcategories/${formCategory.id ? 'update' : 'save'}`, {
        ...formCategory
    });

    if (code != 0) return message.error(`${modalTitle.value}失败`);
    visibleFlag.value = false;
    message.success(`${modalTitle.value}成功`);
    getPostCategoriesListData();
};

const getPostCategoriesListData = async () => {
    const { code, data } = await POST(`/postcategories/page`, Object.assign({}, requireParams, formSearch));
    if (code != 0) return message.error('获取列表信息失败');
    const { list = [], total = 0 } = data || {};
    dataSource.value = list;
    requireParams.total = Number(total);
};

const tableChange = (paginationVal) => {
    requireParams.page = paginationVal.current;
    requireParams.limit = paginationVal.pageSize;
    getPostCategoriesListData();
};

const delRow = async ({ id }) => {
    const { code } = await POST(`/postcategories/delete`, [id]);
    if (code != 0) return message.error('删除失败');
    message.success('删除成功');
    getPostCategoriesListData();
};

onMounted(() => {
    getPostCategoriesListData();
});
</script>

<style lang="scss" scoped>
.PostCategoriesList {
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

        .formSearch {
            display: flex;
            flex-wrap: wrap;
            align-items: flex-end;
            gap: 16px;

            &-item {
                margin-bottom: 0;

                :deep(.ant-form-item-label) {
                    label {
                        font-weight: 500;
                        color: #262626;
                    }
                }

                :deep(.ant-input),
                :deep(.ant-input-number) {
                    border-radius: 6px;
                    border: 1px solid #d9d9d9;
                    transition: all 0.3s;

                    &:hover {
                        border-color: #40a9ff;
                    }

                    &:focus,
                    &.ant-input-number-focused {
                        border-color: #40a9ff;
                        box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
                    }
                }
            }
        }

        .space {
            gap: 8px;
        }
    }

    .centerChunk {
        overflow: visible;
    }

    .table {
        height: auto;
        background: #ffffff;
        border-radius: 8px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
        min-height: 0;

        :deep(.ant-table) {
            border-radius: 8px;

            .ant-table-thead > tr > th {
                background: #fafafa;
                font-weight: 600;
                color: #262626;
                border-bottom: 1px solid #f0f0f0;
            }

            .ant-table-tbody > tr {
                transition: all 0.3s;

                &:hover > td {
                    background: #f5f7fa;
                }

                > td {
                    border-bottom: 1px solid #f0f0f0;
                }
            }
        }
    }

    :deep(.ant-table-wrapper) {
        height: auto;
    }

    :deep(.ant-pagination) {
        margin: 16px;
    }
}
</style>
