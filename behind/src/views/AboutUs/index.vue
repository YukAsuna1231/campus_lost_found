<template>
    <div class="AboutUs CreateTemplate">
        <p class="title">关于我们</p>
        <a-divider />
        <a-form ref="formRef" :model="formData" v-bind="layout" @finish="UpdateAboutUs">
            <a-form-item label="标题" name="title">
                <a-input v-model:value="formData.title" allowClear placeholder="请输入标题" />
            </a-form-item>
            <a-form-item label="内容">
                <div class="toolbarAndeditor" style="border: 1px solid #ccc">
                    <Toolbar  style="border-bottom: 1px solid #ccc" :editor="editorRef" :defaultConfig="toolbarConfig"
                        :mode="mode" />
                    <Editor style="height: 450px; overflow-y: hidden;" v-model="formData.content"
                        :defaultConfig="editorConfig" :mode="mode" @onCreated="HandleCreated" />
                </div>
            </a-form-item>
            <a-form-item class="form-actions">
                <a-button type="primary" html-type="submit">保存</a-button>
            </a-form-item>
        </a-form>
    </div>
</template>
<script setup>
import { message } from "ant-design-vue";
import { GetAppApiUrl, SetImgUrl } from "@/utils/auth/index";;
const apiUrl = GetAppApiUrl();
import { useStore } from "@/store";
const useState = useStore();
import { POST } from "@/utils/axios";
import { Editor, Toolbar } from "@wangeditor/editor-for-vue";
import "@wangeditor/editor/dist/css/style.css";
const layout = {
    labelCol: { style: { width: '180px' } },
    wrapperCol: { span: 14 },
    labelAlign: 'right'
};
const formData = reactive({});
const editorRef = shallowRef();// 编辑器实例，必须用 shallowRef
const mode = 'default';
const toolbarConfig = {};
const editorConfig = {
    placeholder: '请输入内容...',
    MENU_CONF: {
        uploadImage: {
            server: `${apiUrl}/api/file/upload`,
            fieldName: 'file',
            methods: 'post',
            // 单个文件上传成功之后
            onSuccess(file, res) { },
            // 自定义插入图片
            customInsert(res, insertFn) {
                const { code, data } = res;
                if (code != 0) return;
                const { url, alt, href } = data;
                insertFn(SetImgUrl(url), alt, href);
            },
        },
    },
};
const UpdateAboutUs = async values => {
    const { code, data } = await POST(`/aboutus/update`, Object.assign({}, formData, {
        content: encodeURIComponent(formData.content)
    }));
    if (code != 0) return message.error('保存失败');
    message.success('保存成功');
    GetAboutUsData();
};
const HandleCreated = (editor) => {
    editorRef.value = editor // 记录 editor 实例，重要！
}
const GetAboutUsData = async () => {
    const { code, data } = await POST(`/aboutus/list`);
    if (code != 0) return;
    nextTick(() => {
        formData.id = data[data.length - 1].id;
        formData.title = data[data.length - 1].title;
        formData.content = decodeURIComponent(data[data.length - 1].content);
    })
}
onMounted(() => {
    GetAboutUsData();
})
// 组件销毁时，也及时销毁编辑器
onBeforeUnmount(() => {
    const editor = editorRef.value
    if (editor == null) return
    editor.destroy()
})
</script>
<style lang="scss" scoped>
.AboutUs {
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
    :deep(.ant-image) {
        width: 100%;
        height: 100px;

        .ant-image-img {
            height: 100%;
        }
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

    :deep(.ant-input) {
        width: 100%;
    }

    :deep(.ant-row) {
        margin-left: 0 !important;
        margin-right: 0 !important;
    }
    .toolbarAndeditor {
        width: 100%;
        border-radius: 8px;
        :deep(.w-e-toolbar) {
            border-top-left-radius: 8px;
            border-top-right-radius: 8px;
        }
    }

    :deep(.form-actions .ant-form-item-control-input-content) {
        display: flex;
        justify-content: flex-start;
    }
}
</style>
