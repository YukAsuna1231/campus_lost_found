<template>
    <div class="AnnouncementList ListTemplate" ref="contentRef">
        <div class="topChunk" ref="topChunk">
            <a-form class="formSearch" ref="formSearchRef" layout="inline" :model="formSearch" @finish="FinishSearch">
                <a-form-item class="formSearch-item" label="标题" name="title">
                    <a-input v-model:value="formSearch.title" placeholder="请输入标题" />
                </a-form-item>
                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button type="primary" shape="default" html-type="submit">搜索</a-button>
                        <a-button shape="default" @click="ResetSearch()">重置</a-button>
                    </a-space>
                </a-form-item>
                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button type="primary" shape="default" @click="AddAnnouncement">发布公告</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </div>
        <div class="centerChunk">
            <a-table class="table" rowKey="id" :dataSource="dataSource" :columns="columns" :pagination="pagination"
                :expand-column-title="200" @change="TableChange">
                <template #bodyCell="{ column, record }">
                    <template v-if="column.dataIndex === 'picture'">
                        <a-image
                            v-if="record.picture == undefined"
                            :width="100"
                            :height="100"
                            src="https://www.antdv.com/#error"
                            :fallback="imgError"
                        />
                        <a-image
                            v-else
                            :width="100"
                            :height="100"
                            :src="SetImgUrl(record.picture)"
                            :fallback="imgError"/>
                    </template>
                    <template v-if="column.dataIndex === 'opera'">
                        <a-space>
                            <a-button type="link" @click="UpdateRow(record)">修改</a-button>
                            <a-popconfirm title="您确定要删除此条信息吗?" ok-text="是的" cancel-text="取消" @confirm="DelRow(record)">
                                <a-button type="link" danger>删除</a-button>
                            </a-popconfirm>
                        </a-space>
                    </template>
                </template>
                <template #expandedRowRender="{ record }">
                    <a-descriptions bordered>
                        <a-descriptions-item label="公告简介" :span="3">
                            <p v-if="record.introduction" style="margin: 0" v-html="record.introduction"></p>
                        </a-descriptions-item>
                        <a-descriptions-item label="公告内容" :span="3">
                            <p v-if="record.content" style="margin: 0" v-html="decodeURIComponent(record.content)"></p>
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
import { SetImgUrl } from "@/utils/auth/index";
import { POST } from '@/utils/axios'
import { useStore } from '@/store';
const useState = useStore();
const router = useRouter();
const route = useRoute();
const imgError = ref(import.meta.env.VITE_IMG_ERROR);
// 
const formSearchRef = ref(null);
const formSearch = reactive({});
const dataSource = ref([]); // 表格数据
const requireParams = reactive({ // 获取远程数据需要传的参数 
    page: 1,
    limit: 10,
    total: 10,
    order: 'addtime'
})
const pagination = computed(() => ({
    current: requireParams.page,
    pageSize: requireParams.limit, // 每页显示的数据条数
    total: requireParams.total,
}));
//
const FinishSearch = () => {
    GetAnnouncementListData();
}
const ResetSearch = () => {
    formSearchRef.value.resetFields();
    GetAnnouncementListData();
}
const AddAnnouncement = () => {
    router.push({
        name: 'AnnouncementCreate',
    })
}
// 获取数据
const GetAnnouncementListData = async () => {
    const { code, data } = await POST(`/news/page`, Object.assign(requireParams, formSearch));
    if (code != 0) return message.error('获取列表信息失败');
    const { list, total } = data;
    dataSource.value = list;
    requireParams.total = Number(total);
}
const TableChange = (pagination) => {
    let { current, pageSize } = pagination
    requireParams.page = current;
    requireParams.limit = pageSize;
    GetAnnouncementListData();
}
const UpdateRow = (rowVal = undefined) => {
    router.push({
        name: 'AnnouncementCreate',
        state: {
            type: 1,
            editVal: JSON.stringify(rowVal)
        }
    })
}
// 删除
const DelRow = async ({id}) => {
    const { code } = await POST(`/news/delete`, [id]);
    if (code != 0) return message.error('删除失败');
    message.success('删除成功');
    GetAnnouncementListData();
}

onMounted(() => {
    GetAnnouncementListData();
})
</script>
<style lang="scss" scoped>
.AnnouncementList {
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

                :deep(.ant-input) {
                    border-radius: 6px;
                    border: 1px solid #d9d9d9;
                    transition: all 0.3s;

                    &:hover {
                        border-color: #40a9ff;
                    }

                    &:focus {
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
    .centerChunk{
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

:deep(.operaList) {
    display: flex;
    justify-content: flex-end;
}
</style>
