<template>
    <div class="visualization-page">
        <section class="hero-panel">
            <div>
                <p class="eyebrow">Operations</p>
                <h2 class="hero-title">后台待处理中心</h2>
                <p class="hero-subtitle">把管理员真正需要盯的待审核、待认领审核、今日新增和近 7 天趋势放到前面，减少靠全量列表反推业务状态。</p>
            </div>
            <a-button class="refresh-btn" :loading="loading" @click="loadDashboard">刷新数据</a-button>
        </section>

        <section class="stats-grid">
            <div class="stat-card stat-card-orange">
                <span class="stat-label">待审核失物求助</span>
                <span class="stat-value">{{ dashboard.pendingLostReview }}</span>
                <span class="stat-desc">需要管理员处理的失物求助审核</span>
            </div>
            <div class="stat-card stat-card-gold">
                <span class="stat-label">待认领审核</span>
                <span class="stat-value">{{ dashboard.pendingClaimReview }}</span>
                <span class="stat-desc">等待审核的认领申请数量</span>
            </div>
            <div class="stat-card stat-card-blue">
                <span class="stat-label">今日新增内容</span>
                <span class="stat-value">{{ dashboard.todayNewTotal }}</span>
                <span class="stat-desc">今日新增的失物、拾物与认领记录总数</span>
            </div>
            <div class="stat-card stat-card-green">
                <span class="stat-label">已置顶拾物</span>
                <span class="stat-value">{{ dashboard.topFoundItems }}</span>
                <span class="stat-desc">当前仍在展示中的置顶拾物信息</span>
            </div>
        </section>

        <section class="quick-grid">
            <a-card class="todo-card" :bordered="false" title="核心待办">
                <div class="todo-item">
                    <span>失物求助待审核</span>
                    <strong>{{ dashboard.pendingLostReview }}</strong>
                </div>
                <div class="todo-item">
                    <span>认领申请待审核</span>
                    <strong>{{ dashboard.pendingClaimReview }}</strong>
                </div>
                <div class="todo-item">
                    <span>拾物待认领处理</span>
                    <strong>{{ dashboard.pendingClaimedFound }}</strong>
                </div>
            </a-card>

            <a-card class="todo-card" :bordered="false" title="业务概览">
                <div class="todo-item">
                    <span>失物求助总量</span>
                    <strong>{{ dashboard.lostTotal }}</strong>
                </div>
                <div class="todo-item">
                    <span>拾物信息总量</span>
                    <strong>{{ dashboard.foundTotal }}</strong>
                </div>
                <div class="todo-item">
                    <span>认领申请总量</span>
                    <strong>{{ dashboard.claimTotal }}</strong>
                </div>
            </a-card>
        </section>

        <section class="chart-grid">
            <a-card class="chart-card" :bordered="false">
                <template #title>近 7 天新增趋势</template>
                <div v-if="trendChartData.length" ref="trendChartRef" class="chart-body"></div>
                <a-empty v-else description="暂无趋势数据" />
            </a-card>

            <a-card class="chart-card" :bordered="false">
                <template #title>当前待办分布</template>
                <div v-if="todoChartData.length" ref="todoChartRef" class="chart-body"></div>
                <a-empty v-else description="暂无待办数据" />
            </a-card>
        </section>
    </div>
</template>

<script setup>
import * as echarts from "echarts";
import dayjs from "dayjs";
import { message } from "ant-design-vue";
import { nextTick, onBeforeUnmount, onMounted, reactive, ref } from "vue";
import { POST } from "@/utils/axios";

const loading = ref(false);
const trendChartRef = ref(null);
const todoChartRef = ref(null);
const trendChartData = ref([]);
const todoChartData = ref([]);

let trendChart = null;
let todoChart = null;

const dashboard = reactive({
    pendingLostReview: 0,
    pendingClaimReview: 0,
    pendingClaimedFound: 0,
    todayNewTotal: 0,
    topFoundItems: 0,
    lostTotal: 0,
    foundTotal: 0,
    claimTotal: 0,
});

const getResultData = (response) => {
    if (Array.isArray(response)) return response;
    if (response && Array.isArray(response.data)) return response.data;
    return [];
};

const normalizeStatus = (status) => String(status || "").trim().toUpperCase();

const isToday = (value) => value && dayjs(value).isSame(dayjs(), "day");

const getLast7Days = () => {
    return Array.from({ length: 7 }).map((_, index) => dayjs().subtract(6 - index, "day"));
};

const buildTrendData = (lostList, foundList, claimList) => {
    const days = getLast7Days();

    return days.map((date) => {
        const label = date.format("MM-DD");
        const countByDay = (list) => list.filter((item) => item.addtime && dayjs(item.addtime).isSame(date, "day")).length;

        return {
            label,
            lost: countByDay(lostList),
            found: countByDay(foundList),
            claim: countByDay(claimList),
        };
    });
};

const buildLineOption = (data) => ({
    tooltip: { trigger: "axis" },
    legend: {
        bottom: 0,
        textStyle: { color: "#475569" },
    },
    grid: {
        left: 24,
        right: 24,
        top: 24,
        bottom: 52,
        containLabel: true,
    },
    xAxis: {
        type: "category",
        data: data.map((item) => item.label),
        axisLine: { lineStyle: { color: "#cbd5e1" } },
        axisLabel: { color: "#64748b" },
    },
    yAxis: {
        type: "value",
        axisLine: { show: false },
        splitLine: { lineStyle: { color: "#e2e8f0" } },
        axisLabel: { color: "#64748b" },
    },
    series: [
        {
            name: "失物求助",
            type: "line",
            smooth: true,
            data: data.map((item) => item.lost),
            color: "#2563eb",
        },
        {
            name: "拾物信息",
            type: "line",
            smooth: true,
            data: data.map((item) => item.found),
            color: "#f97316",
        },
        {
            name: "认领申请",
            type: "line",
            smooth: true,
            data: data.map((item) => item.claim),
            color: "#16a34a",
        },
    ],
});

const buildTodoOption = (data) => ({
    color: ["#f59e0b", "#2563eb", "#16a34a"],
    tooltip: {
        trigger: "item",
        formatter: "{b}<br/>{c} 条 ({d}%)",
    },
    legend: {
        bottom: 0,
        icon: "circle",
        textStyle: { color: "#475569" },
    },
    series: [
        {
            type: "pie",
            radius: ["42%", "72%"],
            center: ["50%", "46%"],
            itemStyle: {
                borderRadius: 10,
                borderColor: "#fff",
                borderWidth: 3,
            },
            label: {
                color: "#334155",
                formatter: "{b}\n{c}",
            },
            data,
        },
    ],
});

const renderCharts = async () => {
    await nextTick();

    if (trendChartRef.value && trendChartData.value.length) {
        if (!trendChart) trendChart = echarts.init(trendChartRef.value);
        trendChart.setOption(buildLineOption(trendChartData.value));
    }

    if (todoChartRef.value && todoChartData.value.length) {
        if (!todoChart) todoChart = echarts.init(todoChartRef.value);
        todoChart.setOption(buildTodoOption(todoChartData.value));
    }
};

const resizeCharts = () => {
    if (trendChart) trendChart.resize();
    if (todoChart) todoChart.resize();
};

const loadDashboard = async () => {
    loading.value = true;
    try {
        const [lostRes, foundRes, claimRes] = await Promise.all([
            POST("/lostitem/list", {}),
            POST("/lostpropertyinformation/list", {}),
            POST("/claimtheitem/list", {}),
        ]);

        const lostList = getResultData(lostRes);
        const foundList = getResultData(foundRes);
        const claimList = getResultData(claimRes);

        dashboard.lostTotal = lostList.length;
        dashboard.foundTotal = foundList.length;
        dashboard.claimTotal = claimList.length;

        dashboard.pendingLostReview = lostList.filter((item) => normalizeStatus(item.status) === "PENDING_REVIEW").length;
        dashboard.pendingClaimReview = claimList.filter((item) => normalizeStatus(item.status) === "PENDING_REVIEW").length;
        dashboard.pendingClaimedFound = foundList.filter((item) => {
            const status = normalizeStatus(item.status);
            return status === "PENDING_CLAIM" || status === "APPROVED";
        }).length;
        dashboard.topFoundItems = foundList.filter((item) => Number(item.isTop || 0) === 1).length;
        dashboard.todayNewTotal =
            lostList.filter((item) => isToday(item.addtime)).length +
            foundList.filter((item) => isToday(item.addtime)).length +
            claimList.filter((item) => isToday(item.addtime)).length;

        trendChartData.value = buildTrendData(lostList, foundList, claimList);
        todoChartData.value = [
            { name: "失物待审核", value: dashboard.pendingLostReview },
            { name: "认领待审核", value: dashboard.pendingClaimReview },
            { name: "待认领处理", value: dashboard.pendingClaimedFound },
        ].filter((item) => item.value > 0);

        await renderCharts();
    } catch (error) {
        message.error("看板数据加载失败");
    } finally {
        loading.value = false;
    }
};

onMounted(() => {
    loadDashboard();
    window.addEventListener("resize", resizeCharts);
});

onBeforeUnmount(() => {
    window.removeEventListener("resize", resizeCharts);
    if (trendChart) trendChart.dispose();
    if (todoChart) todoChart.dispose();
});
</script>

<style lang="scss" scoped>
.visualization-page {
    height: calc(100vh - 140px);
    overflow-y: auto;
    padding: 4px 8px 24px 4px;
    box-sizing: border-box;
}

.hero-panel {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 16px;
    padding: 28px 32px;
    margin-bottom: 18px;
    border-radius: 24px;
    background:
        radial-gradient(circle at top left, rgba(59, 130, 246, 0.18), transparent 32%),
        radial-gradient(circle at bottom right, rgba(249, 115, 22, 0.16), transparent 28%),
        linear-gradient(135deg, #f8fbff 0%, #eef5ff 48%, #fff7ed 100%);
    border: 1px solid rgba(148, 163, 184, 0.22);
}

.eyebrow {
    margin: 0 0 8px;
    font-size: 12px;
    letter-spacing: 0.12em;
    text-transform: uppercase;
    color: #2563eb;
    font-weight: 700;
}

.hero-title {
    margin: 0;
    font-size: 30px;
    line-height: 1.2;
    color: #0f172a;
}

.hero-subtitle {
    margin: 10px 0 0;
    max-width: 680px;
    color: #475569;
    font-size: 14px;
    line-height: 1.8;
}

.refresh-btn {
    height: 42px;
    padding: 0 18px;
    border-radius: 999px;
    color: #fff;
    border: none;
    background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
    box-shadow: 0 10px 24px rgba(37, 99, 235, 0.24);
}

.stats-grid {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 16px;
    margin-bottom: 18px;
}

.stat-card {
    display: flex;
    flex-direction: column;
    min-height: 140px;
    padding: 22px;
    border-radius: 22px;
    color: #0f172a;
    box-shadow: 0 14px 34px rgba(15, 23, 42, 0.06);
}

.stat-card-blue { background: linear-gradient(135deg, #dbeafe 0%, #eff6ff 100%); }
.stat-card-orange { background: linear-gradient(135deg, #ffedd5 0%, #fff7ed 100%); }
.stat-card-gold { background: linear-gradient(135deg, #fef3c7 0%, #fff8db 100%); }
.stat-card-green { background: linear-gradient(135deg, #dcfce7 0%, #f0fdf4 100%); }

.stat-label {
    font-size: 14px;
    color: #475569;
}

.stat-value {
    margin: 14px 0 10px;
    font-size: 34px;
    font-weight: 700;
    line-height: 1;
}

.stat-desc {
    font-size: 12px;
    color: #64748b;
    line-height: 1.6;
}

.quick-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 18px;
    margin-bottom: 18px;
}

.todo-card {
    border-radius: 24px;
    box-shadow: 0 14px 34px rgba(15, 23, 42, 0.06);

    :deep(.ant-card-head-title) {
        font-weight: 700;
    }
}

.todo-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 14px 0;
    border-bottom: 1px solid #eef2f7;

    &:last-child {
        border-bottom: none;
        padding-bottom: 0;
    }

    strong {
        font-size: 22px;
        color: #0f172a;
    }
}

.chart-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 18px;
    padding-bottom: 12px;
}

.chart-card {
    border-radius: 24px;
    box-shadow: 0 14px 34px rgba(15, 23, 42, 0.06);
    overflow: hidden;

    :deep(.ant-card-head) {
        min-height: 62px;
        border-bottom: 1px solid #eef2f7;
    }

    :deep(.ant-card-head-title) {
        font-weight: 700;
        color: #0f172a;
    }

    :deep(.ant-card-body) {
        min-height: 420px;
        display: flex;
        align-items: center;
        justify-content: center;
        background:
            radial-gradient(circle at top, rgba(59, 130, 246, 0.08), transparent 25%),
            #ffffff;
    }
}

.chart-body {
    width: 100%;
    height: 420px;
}

@media (max-width: 1200px) {
    .stats-grid {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .quick-grid,
    .chart-grid {
        grid-template-columns: 1fr;
    }
}

@media (max-width: 768px) {
    .visualization-page {
        height: calc(100vh - 120px);
    }

    .hero-panel {
        flex-direction: column;
        align-items: flex-start;
        padding: 22px;
    }

    .hero-title {
        font-size: 24px;
    }

    .stats-grid {
        grid-template-columns: 1fr;
    }
}
</style>
