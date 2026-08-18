<template>
  <el-main :style="{ height: mainHeight + 'px' }">
    <!-- 关键数字 -->
    <el-row :gutter="20" type="flex" justify="center" style="margin-bottom: 30px">
      <el-col :span="6">
        <div class="show-header" style="background: rgb(30, 79, 143)">
          <div class="show-num">{{ stat.lawyerCount ?? 0 }}</div>
          <div class="bottom-text">在职律师</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="show-header" style="background: rgb(44, 95, 158)">
          <div class="show-num">{{ stat.contractCount ?? 0 }}</div>
          <div class="bottom-text">在办合同</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="show-header" style="background: rgb(59, 112, 173)">
          <div class="show-num">{{ stat.pendingCount ?? 0 }}</div>
          <div class="bottom-text">待办审批</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="show-header" style="background: rgb(74, 128, 189)">
          <div class="show-num">{{ stat.monthInvoiceAmount ?? 0 }}</div>
          <div class="bottom-text">本月开票金额</div>
        </div>
      </el-col>
    </el-row>

    <!-- 业务分布图表 -->
    <div style="display: flex;">
      <el-card style="flex: 1;">
        <template #header>
          <span style="font-weight: 600">案件类型分布</span>
        </template>
        <div ref="caseChartRef" style="width: 100%; height: 300px"></div>
      </el-card>
      <el-card style="margin-left: 20px; flex: 1;">
        <template #header>
          <span style="font-weight: 600">开票 / 收据金额占比</span>
        </template>
        <div ref="feeChartRef" style="width: 100%; height: 300px"></div>
      </el-card>
      <el-card style="margin-left: 20px; flex: 1;">
        <template #header>
          <span style="font-weight: 600">律师收费 TOP5</span>
        </template>
        <div ref="topChartRef" style="width: 100%; height: 300px"></div>
      </el-card>
    </div>

    <!-- 待办事项 -->
    <el-card style="margin-top: 20px">
      <template #header>
        <span style="font-weight: 600">待办事项</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="todo-item" @click="router.push('/transferAudit')">
            <span>待审核转所申请</span>
            <el-tag type="warning">{{ todos.pendingTransfer ?? 0 }} 条</el-tag>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="todo-item" @click="router.push('/joinAudit')">
            <span>待确认入所申请</span>
            <el-tag type="warning">{{ todos.pendingJoin ?? 0 }} 条</el-tag>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="todo-item" @click="router.push('/invoiceList')">
            <span>未归档发票</span>
            <el-tag type="danger">{{ todos.unarchivedInvoice ?? 0 }} 张</el-tag>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="todo-item" @click="router.push('/contractList')">
            <span>在用合同</span>
            <el-tag type="primary">{{ todos.activeContract ?? 0 }} 份</el-tag>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </el-main>
</template>

<script setup lang="ts">
import {nextTick, onMounted, reactive, ref} from "vue";
import {useRouter} from "vue-router";
import useInstance from "@/hooks/useInstance";
import {getDashboardStatApi} from "@/api/dashboard/index.ts";
import {getListApi} from "@/api/lawyer/index.ts";

const {global} = useInstance();
const router = useRouter();
const mainHeight = ref(0);

// 聚合数据
const stat = reactive<any>({});
const todos = reactive<any>({});

// 图表容器
const caseChartRef = ref<HTMLElement>();
const feeChartRef = ref<HTMLElement>();
const topChartRef = ref<HTMLElement>();
let caseChart: any = null;
let feeChart: any = null;
let topChart: any = null;

// 律师姓名映射（TOP5 用）
const lawyerNameMap = ref<Record<string, string>>({});

const loadData = async () => {
  // 律师姓名映射
  const lawyerRes = await getListApi({name: '', currentPage: 1, pageSize: 100});
  if (lawyerRes && lawyerRes.code == 200) {
    const map: Record<string, string> = {};
    lawyerRes.data.records.forEach((item: any) => { map[item.id] = item.name; });
    lawyerNameMap.value = map;
  }

  const res = await getDashboardStatApi();
  if (res && res.code == 200) {
    Object.assign(stat, res.data);
    Object.assign(todos, res.data.todos || {});
    renderCharts(res.data);
  }
};

const renderCharts = (data: any) => {
  nextTick(() => {
    // 案件类型分布（柱状图）
    const caseData = data.caseSummary || [];
    if (!caseChart) {
      caseChart = global.$echarts.init(caseChartRef.value);
    }
    caseChart.setOption({
      tooltip: {},
      xAxis: {type: 'category', data: caseData.map((i: any) => i.contract_type || '未填')},
      yAxis: {type: 'value'},
      series: [{type: 'bar', data: caseData.map((i: any) => i.cnt), barWidth: 40}],
    });

    // 开票/收据占比（饼图）
    const feeData = data.feeTypeSummary || [];
    const feeMap: Record<string, number> = {};
    feeData.forEach((i: any) => {
      const name = i.fee_type == 1 ? '开票' : (i.fee_type == 2 ? '收据' : '其他');
      feeMap[name] = (feeMap[name] || 0) + Number(i.total);
    });
    if (!feeChart) {
      feeChart = global.$echarts.init(feeChartRef.value);
    }
    feeChart.setOption({
      tooltip: {trigger: 'item'},
      legend: {orient: 'vertical', left: 'left'},
      series: [{
        type: 'pie',
        radius: '55%',
        data: Object.keys(feeMap).map((name) => ({name, value: feeMap[name]})),
      }],
    });

    // 律师收费 TOP5（横向柱状图）
    const topData = data.lawyerTop || [];
    if (!topChart) {
      topChart = global.$echarts.init(topChartRef.value);
    }
    topChart.setOption({
      tooltip: {},
      xAxis: {type: 'value'},
      yAxis: {
        type: 'category',
        data: topData.map((i: any) => lawyerNameMap.value[i.lawyer_id] || '未分配'),
      },
      series: [{type: 'bar', data: topData.map((i: any) => i.total), barWidth: 20}],
    });
  });
};

onMounted(() => {
  loadData();
  nextTick(() => {
    mainHeight.value = window.innerHeight - 100;
  });
});
</script>

<style scoped lang="scss">
.bottom-text {
  bottom: 0;
  width: 100%;
  background: rgba(0, 0, 0, 0.1);
  height: 25px;
  line-height: 25px;
  text-align: center;
  position: absolute;
  font-weight: 600;
}

.show-header {
  background: #00c0ef;
  color: #fff;
  height: 80px;
  border-radius: 5px;
  position: relative;
}

.show-num {
  font-size: 30px;
  font-weight: 600;
  padding: 10px;
}

.todo-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border: 1px solid #e8eaec;
  border-radius: 5px;
  padding: 15px;
  cursor: pointer;
  transition: all 0.2s;
}

.todo-item:hover {
  border-color: #009688;
  color: #009688;
}
</style>
