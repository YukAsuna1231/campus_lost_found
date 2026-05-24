<template>
    <div class="ChangePassword CreateTemplate">
        <p class="title">修改密码</p>
        <a-divider />
        <a-form ref="formRef" :model="formData" :rules="formRules" v-bind="layout" @finish="UpdatePassWord">
            <a-form-item label="新密码" name="password">
                <a-input v-model:value="formData.password" allowClear placeholder="请输入密码" />
            </a-form-item>
            <a-form-item label="确认新密码" name="newPassword">
                <a-input v-model:value="formData.newPassword" allowClear placeholder="请再次输入密码" />
            </a-form-item>
            <a-form-item class="form-actions">
                <a-button type="primary" html-type="submit">修改密码</a-button>
            </a-form-item>
        </a-form>
    </div>
</template>

<script setup>
import { useStore } from '@/store';
import { POST } from '@/utils/axios';
import { useradminPath } from '@/utils/const/reqUrlPath';
import { message } from 'ant-design-vue';
const useState = useStore();
const reqUrl = computed(() => useState.GetReqUrl() || useradminPath);
// form
const formRef = ref(null);
const formData = reactive({});
const formRules = {
    password: [
        {
            required: true,
            message: '请输入密码!',
            trigger: 'blur',
        }
    ],
    newPassword: [
        {
            required: true,
            message: '请再次输入密码!',
            trigger: 'blur',
        }
    ],
};
const layout = {
    labelCol: { style: { width: '180px' } },
    wrapperCol: { span: 10 },
    labelAlign: 'right'
};
// 修改密码
const UpdatePassWord = async (value) => {
    if (value.password !== value.newPassword) {
        return message.error('两次密码不一致!');
    }
    let { userid } = useState.$state;
    let resultRes = await POST(`/${reqUrl.value}/update`, {
        id: userid,
        password: value.password
    });
    let { code } = resultRes;
    if (code != 0) return message.error('修改失败');
    formData.password = ''
    formData.newPassword = ''
    message.success('修改成功');
}
</script>

<style lang="scss" scoped>
.ChangePassword {
    max-height: calc(100vh - 170px);
    overflow-y: auto;
    min-height: 100%;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    padding: 24px 0;

    .title {
        font-size: 24px;
        font-weight: 600;
        color: #1f2937;
        margin-bottom: 8px;
        line-height: 1.4;
        padding: 0 24px;
    }
    :deep(.ant-divider) {
        margin: 16px 0 24px 0;
        border-color: #e5e7eb;
    }

    :deep(.ant-form) {
        flex: 1;
        padding: 0 24px;
        box-sizing: border-box;
    }

    :deep(.ant-form-item) {
        align-items: flex-start;
        margin-bottom: 24px;
    }

    :deep(.ant-form-item-label) {
        min-height: 40px;
        display: flex;
        align-items: flex-start;
        justify-content: flex-end;
        padding-top: 6px;
    }

    :deep(.ant-form-item-control) {
        width: 100%;
    }

    :deep(.ant-input),
    :deep(.ant-input-affix-wrapper) {
        width: 100%;
    }

    :deep(.form-actions .ant-form-item-control-input-content) {
        display: flex;
        justify-content: flex-start;
    }
}
</style>
