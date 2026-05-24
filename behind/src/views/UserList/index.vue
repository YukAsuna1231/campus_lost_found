<template>
    <div class="UserList ListTemplate" ref="contentRef">
        <div class="topChunk" ref="topChunk">
            <a-form class="formSearch" ref="formSearchRef" layout="inline" :model="formSearch" @finish="FinishSearch">
                <a-form-item class="formSearch-item" label="姓名" name="name">
                    <a-input v-model:value="formSearch.name" placeholder="请输入姓名" />
                </a-form-item>
                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button type="primary" shape="default" html-type="submit">搜索</a-button>
                        <a-button shape="default" @click="ResetSearch()">重置</a-button>
                    </a-space>
                </a-form-item>
                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button type="primary" shape="default" @click="CreateAndUpdateVisible(1)">新增用户</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </div>
        <div class="centerChunk">
            <a-table class="table" :dataSource="dataSource" :columns="columns" :pagination="pagination" @change="TableChange">
                <template #bodyCell="{ column, record }">
                    <template v-if="column.dataIndex === 'avatarurl'">
                        <a-avatar>
                            <template #icon>
                                <UserOutlined v-if="record.avatarurl == undefined"/>
                                <img v-else :src="SetImgUrl(record.avatarurl)" />
                            </template>
                        </a-avatar>
                    </template>
                    <!-- <template v-if="column.dataIndex === 'status'">
                        <a-switch v-model:checked="record.status" @change="StatusChange(record)" checked-children="开" un-checked-children="关" />
                    </template> -->
                    <template v-if="column.dataIndex === 'opera'">
                        <a-space>
                            <a-button type="link" @click="CreateAndUpdateVisible(0, record)">修改</a-button>
                            <a-button type="link" @click="ResetPassword(record)">重置密码</a-button>
                            <a-popconfirm title="您确定要删除此条信息吗?" ok-text="是的" cancel-text="取消" @confirm="DelRow(record)">
                                <a-button type="link" danger>删除</a-button>
                            </a-popconfirm>
                        </a-space>
                    </template>
                </template>
            </a-table>
        </div>

        <a-modal v-model:open="userVisible" :title="modalTitle" :width="500" :bodyStyle="{
            marginTop: '20px'
        }" :footer="null">
            <a-form ref="formUserRef" :model="formUser" :rules="formUserRules" v-bind="formUserLayout"
                @finish="CreateAndUpdateClick">
                <a-form-item class="formSearch-item" label="用户姓名" name="name">
                    <a-input v-model:value="formUser.name" placeholder="请输入用户姓名" />
                </a-form-item>
                <a-form-item class="formSearch-item" label="账号" name="username">
                    <a-input v-model:value="formUser.username" :disabled="formUserDisabled" placeholder="请输入账号" />
                </a-form-item>
                <a-form-item class="formSearch-item" label="密码" name="password">
                    <a-input v-model:value="formUser.password" :disabled="formUserDisabled" placeholder="请输入密码" />
                </a-form-item>
                <a-form-item class="formSearch-item" label="手机号" name="phone">
                    <a-input v-model:value="formUser.phone" placeholder="请输入手机号" />
                </a-form-item>
                <a-form-item class="formSearch-item" label="邮箱" name="email">
                    <a-input v-model:value="formUser.email" placeholder="请输入邮箱" />
                </a-form-item>
                <a-form-item class="formSearch-item modal-actions">
                    <a-space>
                        <a-button type="primary" html-type="submit">确定</a-button>
                        <a-button @click="userVisible = false">取消</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </a-modal>
    </div>
</template>
<script setup>
import { message } from 'ant-design-vue';
import { columns } from './index';
import { SetImgUrl } from "@/utils/auth/index";
import verify from '@/utils/verify';
import { ClearReactiveObj } from '@/utils/func';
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
let userVisible = ref(false);
let modalTitle = ref('');
let formUserRef = ref(null);
let formUserDisabled = ref(false);
const formUser = reactive({});
const formUserRules = {
    name: [
        {
            required: true,
            message: '请输入用户姓名!',
            trigger: 'blur',
        }
    ],
    username: [
        {
            required: true,
            message: '请输入用户账号!',
            trigger: 'blur',
        }
    ],
    password: [
        {
            required: true,
            message: '请输入密码!',
            trigger: 'blur',
        }
    ],
    phone: [
        {
            required: true,
            trigger: 'blur',
            validator: verify.isPhoneNotNull
        }
    ],
    email: [
        {
            required: true,
            trigger: 'blur',
            validator: verify.isEmailNotNull
        }
    ]

};
const formUserLayout = {
    labelCol: { style: { width: '108px' } },
    labelAlign: 'right'
};
//
const FinishSearch = () => {
    GetUserData();
}
const ResetSearch = () => {
    formSearchRef.value.resetFields();
    GetUserData();
}
const CreateAndUpdateVisible = (type, rowVal = undefined) => {
    modalTitle.value = type ? '创建' : '修改';
    userVisible.value = true;
    formUserDisabled.value = type ? false : true;
    ClearReactiveObj(formUser);
    if (!type) Object.assign(formUser, rowVal);
}
const CreateAndUpdateClick = async () => {
    const { code, data } = await POST(`/user/${formUser.id ? 'update' : 'save'}`, Object.assign({
        role: '10'
    }, formUser, {
        username: formUser.id ? undefined : formUser.username,
        password: formUser.id ? undefined : formUser.password,
    }));
    if (code != 0) return message.error(`${modalTitle.value}失败`);
    userVisible.value = false;
    message.success(`${modalTitle.value}成功`);
    GetUserData();
}

// 获取数据
const GetUserData = async () => {
    const { code, data } = await POST(`/user/page`, Object.assign(requireParams, formSearch));
    if (code != 0) return message.error('获取列表信息失败');
    const { list, total } = data;
    dataSource.value = list.map(i => ({...i, status: i.status == '冻结' ? false : true}));
    requireParams.total = Number(total);
}
const TableChange = (pagination) => {
    let { current, pageSize } = pagination
    requireParams.page = current;
    requireParams.limit = pageSize;
    GetUserData();
}
// 状态修改
const StatusChange = async ({ id, status }) => {
    const { code, data } = await POST(`/user/update`, {
        id,
        status: status ? '正常' : '冻结'
    });
    if (code != 0) return message.error('修改失败');
    message.success(`修改成功`);
    GetUserData();
}
// 重置密码
const ResetPassword = async ({ id, username }) => {
    const { code, data, msg } = await POST(`/user/resetPass`, {
        id,
        username
    });
    if (code != 0) return message.error(msg);
    message.success(data);
    GetUserData();
}
// 删除
const DelRow = async ({ id }) => {
    const { code } = await POST(`/user/delete`, [id]);
    if (code != 0) return message.error('删除失败');
    message.success(`删除成功`);
    GetUserData();
}
onMounted(() => {
    GetUserData();
})
</script>
<style lang="scss" scoped>
.UserList {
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

:deep(.modal-actions .ant-form-item-control-input-content) {
    display: flex;
    justify-content: flex-end;
}
</style>
