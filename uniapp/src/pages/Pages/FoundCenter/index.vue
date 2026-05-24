<template>
	<view class="center-page">
		<view class="bg-orb orb-right"></view>
		<scroll-view class="page-scroll" scroll-y>
			<view class="hero-top">
				<view>
					<text class="hero-kicker">小区寻物</text>
					<text class="hero-title">小区拾物中心</text>
				</view>
				<view class="hero-search" @click="GoMixPage">
					<uv-icon name="search" size="18" color="#ffffff"></uv-icon>
				</view>
			</view>

			<view class="scene-panel">
				<view class="scene-tabs">
					<view class="scene-tab" @click="GoLostCenter">全部失物</view>
					<view class="scene-tab active">全部拾物</view>
				</view>

				<view class="section-header">
					<view>
						<text class="section-kicker">我的拾物</text>
						<text class="section-title">我的拾物</text>
					</view>
				</view>

				<view class="action-grid">
					<view class="action-card" @click="GoMyFoundList">
						<uv-icon name="file-text" size="22" color="#0f8b7f"></uv-icon>
						<text class="action-title">自己捡到的东西</text>
						<text class="action-desc">查看自己已发布的全部拾物</text>
					</view>
					<view class="action-card" @click="GoPublishFound">
						<uv-icon name="plus-circle" size="22" color="#0f8b7f"></uv-icon>
						<text class="action-title">发布一个捡到的东西</text>
						<text class="action-desc">立即发布新的拾物招领信息</text>
					</view>
					<view class="action-card" @click="GoClaimList">
						<uv-icon name="checkmark-circle" size="22" color="#0f8b7f"></uv-icon>
						<text class="action-title">认领记录</text>
						<text class="action-desc">查看全部认领申请状态</text>
					</view>
					<view class="action-card" @click="GoMixPage">
						<uv-icon name="search" size="22" color="#0f8b7f"></uv-icon>
						<text class="action-title">全局搜索</text>
						<text class="action-desc">搜索物品与线索信息</text>
					</view>
				</view>
			</view>
		</scroll-view>
	</view>
</template>

<script setup>
const GoMyFoundList = () => uni.navigateTo({ url: '/pages/Pages/Lostpropertyinformation/list' });
const GoPublishFound = () => uni.navigateTo({ url: '/pages/Pages/Lostpropertyinformation/create' });
const GoClaimList = () => uni.navigateTo({ url: '/pages/Pages/Claimtheitem/index' });
const GoMixPage = () => uni.switchTab({ url: '/pages/Pages/LostpropertyinformationClassify/index' });
const GoLostCenter = () => uni.navigateTo({ url: '/pages/Pages/LostCenter/index' });
</script>

<style lang="scss" scoped>
.center-page { min-height: 100vh; background: linear-gradient(180deg, #071a47 0%, #10358d 34%, #eef3ff 74%, #f8fbff 100%); position: relative; }
.bg-orb { position: absolute; top: 520rpx; right: -100rpx; width: 320rpx; height: 320rpx; border-radius: 999px; filter: blur(18px); background: rgba(43, 232, 204, 0.2); }
.page-scroll { height: 100vh; box-sizing: border-box; padding: 36rpx 28rpx calc(48rpx + env(safe-area-inset-bottom)); position: relative; z-index: 2; }
.hero-top,.section-header { display:flex; align-items:center; justify-content:space-between; }
.hero-top { margin-bottom:24rpx; }
.hero-kicker,.section-kicker { display:block; font-size:22rpx; letter-spacing:3rpx; color:rgba(228,236,255,.82); }
.hero-title { display:block; margin-top:12rpx; font-size:46rpx; font-weight:700; color:#fff; }
.hero-search { width:72rpx; height:72rpx; border-radius:24rpx; display:flex; align-items:center; justify-content:center; background:rgba(255,255,255,.14); border:1px solid rgba(255,255,255,.24); }
.scene-panel { background:rgba(255,255,255,.94); border-radius:34rpx; padding:24rpx; box-shadow:0 18rpx 44rpx rgba(26,55,126,.09); }
.scene-tabs,.action-grid { display:grid; grid-template-columns:repeat(2,1fr); gap:16rpx; }
.scene-tabs { margin-bottom:22rpx; }
.scene-tab { height:78rpx; border-radius:22rpx; display:flex; align-items:center; justify-content:center; font-size:27rpx; font-weight:600; color:#5f7199; background:#eef2ff; }
.scene-tab.active { background:linear-gradient(135deg,#355dff 0%,#4a78ff 100%); color:#fff; }
.section-kicker { color:#6d83c5; font-size:20rpx; margin-bottom:8rpx; }
.section-title { display:block; font-size:34rpx; font-weight:700; color:#17306d; }
.action-card { background:linear-gradient(180deg,#f7fffd 0%,#edf9f7 100%); border-radius:24rpx; padding:24rpx 22rpx; min-height:170rpx; box-sizing:border-box; }
.action-title { display:block; margin-top:18rpx; font-size:28rpx; font-weight:700; color:#0f534c; }
.action-desc { display:block; margin-top:10rpx; font-size:22rpx; line-height:1.6; color:#5d7e79; }
</style>
