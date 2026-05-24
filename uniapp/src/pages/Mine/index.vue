<template>
	<view class="Mine">
		<view class="bg-orb orb-left"></view>
		<view class="bg-orb orb-right"></view>

		<scroll-view class="page-scroll" scroll-y>
			<view class="profile-card glass-card">
				<view class="profile-top">
					<view class="profile-main">
						<uv-avatar
							v-if="avatarUrl"
							class="profile-avatar"
							:src="avatarUrl"
							:size="72"
							bg-color="#dcefff"
							color="#24586b"
						></uv-avatar>
						<uv-avatar
							v-else
							class="profile-avatar"
							:text="avatarFallback"
							:size="72"
							bg-color="#dcefff"
							color="#24586b"
						></uv-avatar>

						<view class="profile-meta">
							<text class="profile-kicker">PERSONAL CENTER</text>
							<text class="profile-name">{{ displayName }}</text>
							<text class="profile-desc">{{ profileDesc }}</text>
						</view>
					</view>

					<view class="profile-edit" @click="goPage('profile')">
						<uv-icon name="edit-pen" size="18" color="#ffffff"></uv-icon>
					</view>
				</view>

				<view class="profile-stats">
					<view class="stat-box" @click="goPage('found')">
						<text class="stat-label">我的招领</text>
						<text class="stat-value">管理</text>
					</view>
					<view class="stat-box" @click="goPage('claim')">
						<text class="stat-label">认领记录</text>
						<text class="stat-value">查看</text>
					</view>
				</view>
			</view>

			<view class="section-card">
				<view class="section-header">
					<view>
						<text class="section-kicker">WORKSPACE</text>
						<text class="section-title">业务管理</text>
					</view>
				</view>

				<view class="feature-grid">
					<view class="feature-card feature-blue" @click="goPage('found')">
						<uv-icon name="file-text" size="22" color="#355dff"></uv-icon>
						<text class="feature-title">我的招物</text>
						<text class="feature-desc">查看全部已发布的拾物招领信息</text>
					</view>
					<view class="feature-card feature-green" @click="goPage('claim')">
						<uv-icon name="checkmark-circle" size="22" color="#0c8b7c"></uv-icon>
						<text class="feature-title">认领记录</text>
						<text class="feature-desc">跟踪失主认领与审核状态</text>
					</view>
					<view class="feature-card feature-white" @click="goPage('community')">
						<uv-icon name="moments" size="22" color="#355dff"></uv-icon>
						<text class="feature-title">邻里交流</text>
						<text class="feature-desc">进入论坛查看相关讨论</text>
					</view>
					<view class="feature-card feature-white" @click="goPage('service')">
						<uv-icon name="kefu-ermai" size="22" color="#355dff"></uv-icon>
						<text class="feature-title">联系客服</text>
						<text class="feature-desc">遇到问题时快速联系平台</text>
					</view>
				</view>
			</view>

			<view class="section-card">
				<view class="section-header">
					<view>
						<text class="section-kicker">MORE</text>
						<text class="section-title">更多服务</text>
					</view>
				</view>

				<view class="menu-list">
					<view class="menu-item" @click="goPage('announcement')">
						<view class="menu-icon">
							<uv-icon name="bell" size="18" color="#4d6bff"></uv-icon>
						</view>
						<view class="menu-texts">
							<text class="menu-title">公告信息</text>
							<text class="menu-desc">查看平台通知与更新说明</text>
						</view>
						<uv-icon name="arrow-right" size="16" color="#a7b4d1"></uv-icon>
					</view>

					<view class="menu-item" @click="goPage('about')">
						<view class="menu-icon">
							<uv-icon name="info-circle" size="18" color="#4d6bff"></uv-icon>
						</view>
						<view class="menu-texts">
							<text class="menu-title">关于我们</text>
							<text class="menu-desc">了解平台定位与使用说明</text>
						</view>
						<uv-icon name="arrow-right" size="16" color="#a7b4d1"></uv-icon>
					</view>

					<view class="menu-item" @click="goPage('setting')">
						<view class="menu-icon">
							<uv-icon name="setting" size="18" color="#4d6bff"></uv-icon>
						</view>
						<view class="menu-texts">
							<text class="menu-title">系统设置</text>
							<text class="menu-desc">调整账号与页面使用偏好</text>
						</view>
						<uv-icon name="arrow-right" size="16" color="#a7b4d1"></uv-icon>
					</view>
				</view>
			</view>
		</scroll-view>
	</view>
</template>

<script setup>
import request from '@/utils/request';
import { useStore } from '@/store';
import { computed, ref } from 'vue';
import { onHide, onShow } from '@dcloudio/uni-app';
import { normalizeAvatarUrl, syncUserProfile } from '@/utils/userProfile';

const useState = useStore();
const userInfo = ref({});

const pageMap = {
	profile: '/pages/MyProfile/index',
	community: '/pages/Community/index',
	service: '/pages/CustomerService/index',
	found: '/pages/Pages/Lostpropertyinformation/list',
	claim: '/pages/Pages/Claimtheitem/index',
	announcement: '/pages/Announcement/index',
	about: '/pages/AboutUs/index',
	setting: '/pages/Setting/index'
};

const displayName = computed(() => {
	return userInfo.value?.name || userInfo.value?.username || useState.$state?.name || useState.$state?.username || '未登录用户';
});

const avatarFallback = computed(() => {
	const name = displayName.value.trim();
	return name ? name.slice(0, 1) : '我';
});

const avatarUrl = computed(() => {
	return normalizeAvatarUrl(userInfo.value?.avatarurl || useState.$state?.avatarurl);
});

const profileDesc = computed(() => {
	const phone = userInfo.value?.phone || useState.$state?.phone || '';
	const email = userInfo.value?.email || useState.$state?.email || '';
	if (phone) return `手机号 ${phone}`;
	if (email) return email;
	return '查看个人资料、管理拾物发布与认领进度。';
});

const goPage = (key) => {
	const url = pageMap[key];
	if (!url) return;
	uni.navigateTo({ url });
};

const GetMyProfile = async () => {
	const userid = useState.$state.userid;
	if (!userid) return;
	const { code, data } = await request.post('/user/info', { id: userid });
	if (String(code) !== '0') return;
	userInfo.value = syncUserProfile(useState, data || {});
};

let updateDataListener = null;

onShow(async () => {
	await DisLogin();
	await GetMyProfile();
	userInfo.value = {
		...useState.$state,
		...userInfo.value
	};
	if (!updateDataListener) {
		updateDataListener = async (payload = {}) => {
			userInfo.value = syncUserProfile(useState, {
				...userInfo.value,
				...payload
			});
		};
		uni.$on('updateData', updateDataListener);
	}
});

onHide(() => {
	if (updateDataListener) {
		uni.$off('updateData', updateDataListener);
		updateDataListener = null;
	}
});

const DisLogin = async () => {
	const resultRes = await useState.IsLogin();
	if (!resultRes) {
		return uni.redirectTo({
			url: '/pages/Login/index'
		});
	}
};
</script>

<style lang="scss" scoped>
.Mine {
	min-height: 100vh;
	background:
		radial-gradient(circle at top left, rgba(124, 173, 255, 0.34), transparent 34%),
		radial-gradient(circle at top right, rgba(106, 219, 199, 0.24), transparent 28%),
		linear-gradient(180deg, #dff1ff 0%, #edf8ff 24%, #f7fffd 54%, #f9fcff 100%);
	position: relative;
	overflow: hidden;
}

.bg-orb {
	position: absolute;
	border-radius: 999px;
	filter: blur(20px);
	opacity: 0.72;
}

.orb-left {
	top: 100rpx;
	left: -90rpx;
	width: 260rpx;
	height: 260rpx;
	background: rgba(119, 191, 255, 0.34);
}

.orb-right {
	top: 380rpx;
	right: -100rpx;
	width: 320rpx;
	height: 320rpx;
	background: rgba(111, 226, 200, 0.24);
}

.page-scroll {
	position: relative;
	z-index: 2;
	height: 100vh;
	box-sizing: border-box;
	padding: 36rpx 28rpx calc(48rpx + env(safe-area-inset-bottom));
}

.glass-card {
	background: rgba(255, 255, 255, 0.72);
	border: 1px solid rgba(255, 255, 255, 0.88);
	box-shadow: 0 20rpx 60rpx rgba(94, 154, 178, 0.16);
	backdrop-filter: blur(18px);
	-webkit-backdrop-filter: blur(18px);
}

.profile-card {
	border-radius: 34rpx;
	padding: 30rpx;
}

.profile-top {
	display: flex;
	align-items: flex-start;
	justify-content: space-between;
	gap: 24rpx;
}

.profile-main {
	display: flex;
	align-items: center;
	gap: 20rpx;
	flex: 1;
	min-width: 0;
}

.profile-avatar {
	flex-shrink: 0;
	box-shadow: 0 12rpx 28rpx rgba(87, 174, 197, 0.16);
}

.profile-meta {
	min-width: 0;
	flex: 1;
}

.profile-kicker {
	display: block;
	font-size: 22rpx;
	letter-spacing: 3rpx;
	color: #6a8ea3;
}

.profile-name {
	display: block;
	margin-top: 12rpx;
	font-size: 44rpx;
	font-weight: 700;
	color: #1f5564;
	word-break: break-all;
}

.profile-desc {
	display: block;
	margin-top: 12rpx;
	font-size: 24rpx;
	line-height: 1.7;
	color: #688592;
	word-break: break-all;
}

.profile-edit {
	width: 72rpx;
	height: 72rpx;
	border-radius: 24rpx;
	flex-shrink: 0;
	display: flex;
	align-items: center;
	justify-content: center;
	background: linear-gradient(135deg, #7ec9f5 0%, #71d8c3 100%);
	border: 1px solid rgba(255, 255, 255, 0.72);
	box-shadow: 0 12rpx 28rpx rgba(87, 174, 197, 0.22);
}

.profile-stats {
	display: grid;
	grid-template-columns: repeat(2, 1fr);
	gap: 18rpx;
	margin-top: 28rpx;
}

.stat-box {
	padding: 22rpx 24rpx;
	border-radius: 24rpx;
	background: rgba(243, 251, 255, 0.96);
	border: 1px solid rgba(189, 231, 239, 0.8);
}

.stat-label {
	display: block;
	font-size: 22rpx;
	color: #7394a0;
}

.stat-value {
	display: block;
	margin-top: 12rpx;
	font-size: 34rpx;
	font-weight: 700;
	color: #225161;
}

.section-card {
	margin-top: 28rpx;
	background: rgba(255, 255, 255, 0.94);
	border-radius: 34rpx;
	padding: 24rpx;
	box-shadow: 0 18rpx 44rpx rgba(99, 154, 174, 0.1);
}

.section-header {
	margin-bottom: 20rpx;
}

.section-kicker {
	display: block;
	font-size: 20rpx;
	letter-spacing: 3rpx;
	color: #79a3b0;
	margin-bottom: 8rpx;
}

.section-title {
	display: block;
	font-size: 34rpx;
	font-weight: 700;
	color: #225161;
}

.feature-grid {
	display: grid;
	grid-template-columns: repeat(2, 1fr);
	gap: 18rpx;
}

.feature-card {
	border-radius: 24rpx;
	padding: 24rpx 22rpx;
	min-height: 176rpx;
	box-sizing: border-box;
}

.feature-blue {
	background: linear-gradient(180deg, #f3f7ff 0%, #e6eeff 100%);
}

.feature-green {
	background: linear-gradient(180deg, #f7fffd 0%, #edf9f7 100%);
}

.feature-white {
	background: #ffffff;
	box-shadow: inset 0 0 0 2rpx #edf1ff;
}

.feature-title {
	display: block;
	margin-top: 18rpx;
	font-size: 28rpx;
	font-weight: 700;
	color: #24485a;
}

.feature-desc {
	display: block;
	margin-top: 10rpx;
	font-size: 22rpx;
	line-height: 1.6;
	color: #6e8a97;
}

.menu-list {
	display: flex;
	flex-direction: column;
	gap: 18rpx;
}

.menu-item {
	display: flex;
	align-items: center;
	gap: 18rpx;
	padding: 22rpx 20rpx;
	background: #ffffff;
	border-radius: 24rpx;
	box-shadow: inset 0 0 0 2rpx #edf1ff;
}

.menu-icon {
	width: 68rpx;
	height: 68rpx;
	border-radius: 20rpx;
	background: #eef3ff;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.menu-texts {
	flex: 1;
	min-width: 0;
}

.menu-title {
	display: block;
	font-size: 28rpx;
	font-weight: 700;
	color: #183264;
}

.menu-desc {
	display: block;
	margin-top: 8rpx;
	font-size: 22rpx;
	line-height: 1.6;
	color: #7081a6;
}
</style>
