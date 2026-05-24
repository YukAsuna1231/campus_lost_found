<template>
    <div class="AdminShell">
        <aside class="shell-sidebar" :class="{ collapsed: siderCollapsed }">
            <div class="sidebar-top">
                <button class="brand-toggle" type="button" @click="ToggleCollapsed">
                    <MenuUnfoldOutlined v-if="siderCollapsed" />
                    <MenuFoldOutlined v-else />
                </button>
                <div v-if="!siderCollapsed" class="brand-block">
                    <p class="brand-eyebrow">uni-app 管理端</p>
                    <h1 class="brand-title">{{ title }}</h1>
                </div>
            </div>

            <div v-if="!siderCollapsed" class="sidebar-profile">
                <a-avatar :size="52" :src="SetImgUrl(useState.$state.avatarurl)" class="profile-avatar">
                    <template #icon><UserOutlined v-if="!useState.$state.avatarurl" /></template>
                </a-avatar>
                <div class="profile-meta">
                    <p class="profile-name">{{ useState.$state.name || '管理员' }}</p>
                    <p class="profile-role">后台管理账号</p>
                </div>
            </div>

            <nav class="sidebar-nav">
                <template v-for="group in navGroups" :key="group.key">
                    <section class="nav-group">
                        <div v-if="!siderCollapsed" class="nav-group-title">
                            <span>{{ group.title }}</span>
                        </div>

                        <template v-for="item in group.items" :key="item.path || item.title">
                            <button
                                v-if="!item.children?.length"
                                type="button"
                                class="nav-entry"
                                :class="{ active: selectedKeys.includes(item.path), collapsed: siderCollapsed }"
                                @click="MenuItemClick(item)"
                            >
                                <span class="nav-icon">
                                    <component :is="item.meta.icon" />
                                </span>
                                <span v-if="!siderCollapsed" class="nav-text">{{ item.meta.title }}</span>
                            </button>

                            <div v-else class="nav-cluster" :class="{ open: openKeysArr.includes(item.title) }">
                                <button
                                    type="button"
                                    class="nav-entry nav-parent"
                                    :class="{ collapsed: siderCollapsed }"
                                    @click="ToggleGroup(item.title)"
                                >
                                    <span class="nav-icon">
                                        <component :is="item.icon" />
                                    </span>
                                    <span v-if="!siderCollapsed" class="nav-text">{{ item.title }}</span>
                                    <DownOutlined v-if="!siderCollapsed" class="nav-arrow" />
                                </button>

                                <div v-if="!siderCollapsed" class="nav-children">
                                    <button
                                        v-for="child in item.children"
                                        :key="child.path"
                                        type="button"
                                        class="nav-subentry"
                                        :class="{ active: selectedKeys.includes(child.path) }"
                                        @click="MenuItemClick(child)"
                                    >
                                        <span class="subentry-dot"></span>
                                        <span class="subentry-text">{{ child.meta.title }}</span>
                                    </button>
                                </div>
                            </div>
                        </template>
                    </section>
                </template>
            </nav>
        </aside>

        <div class="shell-main">
            <header class="shell-header">
                <div class="header-copy">
                    <p class="header-kicker">小区寻物</p>
                    <h2 class="header-title">{{ currentPageTitle }}</h2>
                </div>

                <div class="header-actions">
                    <div class="header-chip">
                        <NotificationOutlined />
                        <span>后台工作台</span>
                    </div>

                    <div class="user-profile-trigger" @mouseenter="showUserCard = true" @mouseleave="hideUserCard">
                        <a-avatar :size="38" :src="SetImgUrl(useState.$state.avatarurl)" class="header-avatar">
                            <template #icon><UserOutlined v-if="!useState.$state.avatarurl" /></template>
                        </a-avatar>
                        <div class="user-hover-card" :class="{ visible: showUserCard }" @mouseenter="keepUserCardVisible" @mouseleave="hideUserCard">
                            <div class="user-details">
                                <p class="name">{{ useState.$state.name || '管理员' }}</p>
                                <p class="email">管理后台已登录</p>
                            </div>
                            <a-button block class="sign-out-btn" @click="LoginOut">退出账号</a-button>
                        </div>
                    </div>
                </div>
            </header>

            <main class="shell-content">
                <div class="content-toolbar">
                    <a-breadcrumb class="shell-breadcrumb">
                        <template v-for="(i, idx) in breadcrumbList" :key="idx">
                            <a-breadcrumb-item>{{ i.meta.title }}</a-breadcrumb-item>
                        </template>
                    </a-breadcrumb>
                </div>

                <div class="content-stage">
                    <router-view v-slot="{ Component }">
                        <transition name="fade-fast" mode="out-in">
                            <component :is="Component" />
                        </transition>
                    </router-view>
                </div>
            </main>
        </div>
    </div>
</template>

<script setup>
import {
    UserOutlined,
    MenuFoldOutlined,
    MenuUnfoldOutlined,
    DownOutlined,
    NotificationOutlined,
} from '@ant-design/icons-vue';
import { SetImgUrl } from '@/utils/auth/index';
import { useStore } from '@/store';

const useState = useStore();
const router = useRouter();
const route = useRoute();
const title = import.meta.env.VITE_WEB_TITLE;

const siderCollapsed = ref(false);
const selectedKeys = ref([]);
const openKeysArr = ref([]);
const menuList = ref({});
const breadcrumbList = ref([]);
const showUserCard = ref(false);
const hideTimer = ref(null);

const navGroups = computed(() => {
    return Object.entries(menuList.value).map(([groupTitle, value]) => {
        if (Array.isArray(value)) {
            return {
                key: groupTitle,
                title: groupTitle,
                items: [
                    {
                        title: groupTitle,
                        icon: value[0]?.icon,
                        children: value,
                    },
                ],
            };
        }

        return {
            key: groupTitle,
            title: '快捷入口',
            items: [value],
        };
    });
});

const currentPageTitle = computed(() => {
    const matched = route.matched?.[route.matched.length - 1];
    return matched?.meta?.title || title || '管理后台';
});

const ToggleCollapsed = () => {
    siderCollapsed.value = !siderCollapsed.value;
};

const ToggleGroup = (groupTitle) => {
    if (openKeysArr.value.includes(groupTitle)) {
        openKeysArr.value = openKeysArr.value.filter((item) => item !== groupTitle);
        return;
    }
    openKeysArr.value = [...openKeysArr.value, groupTitle];
};

const hideUserCard = () => {
    if (hideTimer.value) clearTimeout(hideTimer.value);
    hideTimer.value = setTimeout(() => {
        showUserCard.value = false;
    }, 100);
};

const keepUserCardVisible = () => {
    if (hideTimer.value) clearTimeout(hideTimer.value);
    showUserCard.value = true;
};

const MenuItemClick = (tarVal) => {
    router.push({ name: tarVal.name });
};

const LoginOut = async () => {
    const flag = await useState.LoginOut();
    if (flag) router.push({ name: 'Login' });
};

onMounted(() => {
    if (router.options && router.options.routes) {
        const homeRoute = router.options.routes.find((i) => i.name === 'Home');
        if (homeRoute && homeRoute.children) {
            const childrenArr = homeRoute.children;
            const newMenuList = childrenArr.concat(useState.routes || []).reduce((res, item) => {
                if (!item.meta?.parentTitle) {
                    res[item.meta?.title || '未命名'] = item;
                } else {
                    res[item.meta.parentTitle]
                        ? res[item.meta.parentTitle].push(item)
                        : (res[item.meta.parentTitle] = [item]);
                }
                return res;
            }, {});
            menuList.value = newMenuList;
        }
    }
});

watchEffect(() => {
    selectedKeys.value = [route.path];
    if (route.meta?.parentTitle && !openKeysArr.value.includes(route.meta.parentTitle)) {
        openKeysArr.value = [...openKeysArr.value, route.meta.parentTitle];
    }
    breadcrumbList.value = route.matched;
});
</script>

<style lang="scss" scoped>
.AdminShell {
    display: flex;
    height: 100vh;
    background:
        radial-gradient(circle at top left, rgba(35, 123, 255, 0.1), transparent 30%),
        linear-gradient(180deg, #f4f8ff 0%, #eef3fb 100%);
    color: #15233b;
    overflow: hidden;
}

.shell-sidebar {
    width: 286px;
    min-height: 100vh;
    height: 100vh;
    padding: 18px 16px;
    background: rgba(255, 255, 255, 0.88);
    border-right: 1px solid rgba(30, 64, 175, 0.08);
    backdrop-filter: blur(18px);
    display: flex;
    flex-direction: column;
    gap: 18px;
    transition: width 0.24s ease, padding 0.24s ease;
    overflow: hidden;

    &.collapsed {
        width: 92px;
        padding-inline: 12px;
    }
}

.sidebar-top {
    display: flex;
    align-items: center;
    gap: 14px;
}

.brand-toggle {
    width: 44px;
    height: 44px;
    border: none;
    border-radius: 14px;
    background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 18px;
    cursor: pointer;
    box-shadow: 0 12px 26px rgba(37, 99, 235, 0.22);
}

.brand-block {
    min-width: 0;
}

.brand-eyebrow {
    margin: 0 0 4px;
    font-size: 12px;
    letter-spacing: 0.08em;
    color: #6b7a90;
}

.brand-title {
    margin: 0;
    font-size: 18px;
    line-height: 1.3;
    font-weight: 700;
    color: #16325c;
}

.sidebar-profile {
    display: flex;
    align-items: center;
    gap: 14px;
    padding: 16px;
    border-radius: 22px;
    background: linear-gradient(135deg, rgba(37, 99, 235, 0.12), rgba(59, 130, 246, 0.05));
    border: 1px solid rgba(37, 99, 235, 0.12);
}

.profile-avatar {
    box-shadow: 0 10px 20px rgba(37, 99, 235, 0.18);
}

.profile-meta {
    min-width: 0;
}

.profile-name {
    margin: 0 0 4px;
    font-size: 15px;
    font-weight: 700;
    color: #16325c;
}

.profile-role {
    margin: 0;
    font-size: 12px;
    color: #6f8098;
}

.sidebar-nav {
    flex: 1;
    min-height: 0;
    display: flex;
    flex-direction: column;
    gap: 14px;
    overflow-y: auto;
    padding-right: 6px;

    &::-webkit-scrollbar {
        width: 6px;
    }

    &::-webkit-scrollbar-thumb {
        background: rgba(37, 99, 235, 0.18);
        border-radius: 999px;
    }
}

.nav-group {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.nav-group-title {
    padding: 0 10px;
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 0.08em;
    color: #7c8aa3;
}

.nav-entry,
.nav-subentry {
    border: none;
    background: transparent;
    width: 100%;
    text-align: left;
    cursor: pointer;
}

.nav-entry {
    min-height: 50px;
    padding: 0 14px;
    border-radius: 16px;
    display: flex;
    align-items: center;
    gap: 12px;
    color: #36475f;
    transition: all 0.22s ease;

    &:hover {
        background: rgba(37, 99, 235, 0.08);
        color: #1d4ed8;
    }

    &.active {
        background: linear-gradient(135deg, #e8f0ff 0%, #dbeafe 100%);
        color: #1d4ed8;
        box-shadow: inset 0 0 0 1px rgba(37, 99, 235, 0.08);
    }

    &.collapsed {
        justify-content: center;
        padding-inline: 0;
    }
}

.nav-parent {
    justify-content: space-between;
}

.nav-icon {
    width: 20px;
    min-width: 20px;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    font-size: 18px;
}

.nav-text {
    flex: 1;
    font-size: 15px;
    font-weight: 600;
}

.nav-arrow {
    font-size: 12px;
    transition: transform 0.2s ease;
}

.nav-cluster.open .nav-arrow {
    transform: rotate(180deg);
}

.nav-children {
    margin-top: 6px;
    margin-left: 14px;
    padding-left: 14px;
    border-left: 1px solid rgba(37, 99, 235, 0.12);
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.nav-subentry {
    min-height: 42px;
    padding: 0 12px;
    border-radius: 14px;
    display: flex;
    align-items: center;
    gap: 10px;
    color: #4c5c73;
    transition: all 0.22s ease;

    &:hover {
        background: rgba(37, 99, 235, 0.06);
        color: #1d4ed8;
    }

    &.active {
        background: #ffffff;
        color: #1d4ed8;
        box-shadow:
            0 8px 20px rgba(15, 23, 42, 0.06),
            inset 0 0 0 1px rgba(37, 99, 235, 0.08);
    }
}

.subentry-dot {
    width: 8px;
    height: 8px;
    border-radius: 999px;
    background: currentColor;
    opacity: 0.65;
}

.subentry-text {
    font-size: 14px;
    font-weight: 600;
}

.shell-main {
    flex: 1;
    min-width: 0;
    min-height: 0;
    height: 100vh;
    display: flex;
    flex-direction: column;
    overflow: hidden;
}

.shell-header {
    min-height: 86px;
    padding: 18px 28px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 18px;
    border-bottom: 1px solid rgba(148, 163, 184, 0.16);
    background: rgba(255, 255, 255, 0.62);
    backdrop-filter: blur(14px);
}

.header-kicker {
    margin: 0 0 4px;
    font-size: 12px;
    font-weight: 700;
    color: #6f8098;
    letter-spacing: 0.08em;
}

.header-title {
    margin: 0;
    font-size: 24px;
    font-weight: 700;
    color: #16325c;
}

.header-actions {
    display: flex;
    align-items: center;
    gap: 12px;
}

.header-chip {
    min-height: 40px;
    padding: 0 14px;
    border-radius: 999px;
    background: rgba(37, 99, 235, 0.08);
    color: #1d4ed8;
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 13px;
    font-weight: 700;
}

.user-profile-trigger {
    position: relative;
}

.header-avatar {
    box-shadow: 0 8px 18px rgba(15, 23, 42, 0.14);
}

.user-hover-card {
    position: absolute;
    top: 52px;
    right: 0;
    width: 240px;
    padding: 18px;
    border-radius: 18px;
    background: #fff;
    box-shadow: 0 20px 40px rgba(15, 23, 42, 0.14);
    border: 1px solid rgba(148, 163, 184, 0.14);
    opacity: 0;
    visibility: hidden;
    transform: translateY(-8px);
    transition: all 0.2s ease;
    z-index: 20;

    &.visible {
        opacity: 1;
        visibility: visible;
        transform: translateY(0);
    }
}

.user-details .name {
    margin: 0 0 4px;
    font-size: 15px;
    font-weight: 700;
    color: #16325c;
}

.user-details .email {
    margin: 0 0 16px;
    font-size: 13px;
    color: #72839b;
}

.sign-out-btn {
    border-radius: 12px;
}

.shell-content {
    flex: 1;
    min-height: 0;
    padding: 18px 22px 22px;
    display: flex;
    flex-direction: column;
    gap: 14px;
    overflow: hidden;
}

.content-toolbar {
    min-height: 48px;
    padding: 0 18px;
    border-radius: 18px;
    background: rgba(255, 255, 255, 0.7);
    display: flex;
    align-items: center;
    box-shadow: inset 0 0 0 1px rgba(148, 163, 184, 0.12);
}

:deep(.shell-breadcrumb) {
    .ant-breadcrumb-link {
        color: #71839d;
    }

    span:last-child .ant-breadcrumb-link {
        color: #16325c;
        font-weight: 700;
    }
}

.content-stage {
    flex: 1;
    min-height: 0;
    border-radius: 24px;
    overflow-x: hidden;
    overflow-y: auto;
    scrollbar-gutter: stable;

    &::-webkit-scrollbar {
        width: 10px;
    }

    &::-webkit-scrollbar-track {
        background: rgba(148, 163, 184, 0.12);
        border-radius: 999px;
    }

    &::-webkit-scrollbar-thumb {
        background: rgba(37, 99, 235, 0.38);
        border-radius: 999px;
        border: 2px solid transparent;
        background-clip: padding-box;
    }

    &::-webkit-scrollbar-thumb:hover {
        background: rgba(37, 99, 235, 0.55);
        background-clip: padding-box;
    }
}

.fade-fast-enter-active,
.fade-fast-leave-active {
    transition: opacity 0.15s ease;
}

.fade-fast-enter-from,
.fade-fast-leave-to {
    opacity: 0;
}

@media (max-width: 960px) {
    .shell-sidebar {
        position: fixed;
        inset: 0 auto 0 0;
        z-index: 30;
        height: 100vh;
    }

    .shell-main {
        margin-left: 92px;
    }

    .shell-sidebar:not(.collapsed) + .shell-main {
        margin-left: 286px;
    }
}
</style>
