<template>
  <el-main>
    <el-tabs v-model="activeTab">
      <!-- 案件汇总 -->
      <el-tab-pane label="案件汇总" name="case">
        <div style="margin-bottom: 10px">
          <el-radio-group v-model="caseFilter" @change="loadCase">
            <el-radio :label="''">全量案件</el-radio>
            <el-radio :label="0">仅不开票案件</el-radio>
            <el-radio :label="1">仅开票案件</el-radio>
          </el-radio-group>
        </div>
        <div ref="caseChartRef" style="width: 100%; height: 300px"></div>
        <el-table :data="caseList" border stripe style="margin-top: 15px">
          <el-table-column prop="contract_type" label="案件类型" align="center"></el-table-column>
          <el-table-column prop="cnt" label="案件数量" align="center"></el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 发票个人明细 -->
      <el-tab-pane label="发票个人明细" name="invoice">
        <div style="margin-bottom: 10px">
          <el-date-picker v-model="invoiceYear" type="year" value-format="YYYY" placeholder="选择年份(不选查全部)"
                          clearable style="width: 200px"></el-date-picker>
          <el-button icon="Search" @click="loadInvoice">查询</el-button>
        </div>
        <div ref="invoiceChartRef" style="width: 100%; height: 300px"></div>
        <el-table :data="invoiceList" border stripe style="margin-top: 15px">
          <el-table-column label="律师" align="center">
            <template #default="scope">{{ lawyerNameMap[scope.row.lawyer_id] || '-' }}</template>
          </el-table-column>
          <el-table-column prop="month" label="月份" align="center"></el-table-column>
          <el-table-column prop="total" label="开票金额" align="center"></el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 管理费统计 -->
      <el-tab-pane label="管理费统计" name="fee">
        <div ref="feeChartRef" style="width: 100%; height: 300px"></div>
        <el-table :data="feeList" border stripe style="margin-top: 15px">
          <el-table-column prop="contract_type" label="案件类型" align="center"></el-table-column>
          <el-table-column prop="total" label="管理费合计" align="center"></el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </el-main>
</template>

<script setup lang="ts">
import {onMounted, reactive, ref, watch} from "vue";
import useInstance from "@/hooks/useInstance";
import {getCaseSummaryApi, getInvoiceDetailApi, getManageFeeApi} from "@/api/contractStats/index.ts";
import {getListApi} from "@/api/lawyer/index.ts";

const {global} = useInstance();
const activeTab = ref('case');

// 律师姓名映射
const lawyerNameMap = ref<Record<string, string>>({});
const getLawyers = async () => {
  const res = await getListApi({name: '', currentPage: 1, pageSize: 100});
  if (res && res.code == 200) {
    const map: Record<string, string> = {};
    res.data.records.forEach((item: any) => { map[item.id] = item.name; });
    lawyerNameMap.value = map;
  }
};

// ============ 案件汇总 ============
const caseFilter = ref<any>('');
const caseList = ref<any[]>([]);
const caseChartRef = ref<HTMLElement>();
let caseChart: any = null;

const loadCase = async () => {
  const res = await getCaseSummaryApi(caseFilter.value === '' ? undefined : caseFilter.value);
  if (res && res.code == 200) {
    caseList.value = res.data;
    renderCaseChart(res.data);
  }
};

const renderCaseChart = (data: any[]) => {
  if (!caseChart) {
    caseChart = global.$echarts.init(caseChartRef.value);
  }
  caseChart.setOption({
    title: {text: '案件数量按类型统计'},
    tooltip: {},
    xAxis: {type: 'category', data: data.map((i: any) => i.contract_type || '未填')},
    yAxis: {type: 'value'},
    series: [{type: 'bar', data: data.map((i: any) => i.cnt), barWidth: 40}],
  });
};

// ============ 发票个人明细 ============
const invoiceYear = ref('');
const invoiceList = ref<any[]>([]);
const invoiceChartRef = ref<HTMLElement>();
let invoiceChart: any = null;

const loadInvoice = async () => {
  const res = await getInvoiceDetailApi(invoiceYear.value ? Number(invoiceYear.value) : undefined);
  if (res && res.code == 200) {
    invoiceList.value = res.data;
    renderInvoiceChart(res.data);
  }
};

const renderInvoiceChart = (data: any[]) => {
  // 按律师汇总开票总额，画柱状图
  const lawyerTotal: Record<string, number> = {};
  data.forEach((i: any) => {
    lawyerTotal[i.lawyer_id] = (lawyerTotal[i.lawyer_id] || 0) + Number(i.total);
  });
  if (!invoiceChart) {
    invoiceChart = global.$echarts.init(invoiceChartRef.value);
  }
  invoiceChart.setOption({
    title: {text: '律师开票总额'},
    tooltip: {},
    xAxis: {type: 'category', data: Object.keys(lawyerTotal).map((id: string) => lawyerNameMap.value[id] || id)},
    yAxis: {type: 'value'},
    series: [{type: 'bar', data: Object.values(lawyerTotal), barWidth: 40}],
  });
};

// ============ 管理费统计 ============
const feeList = ref<any[]>([]);
const feeChartRef = ref<HTMLElement>();
let feeChart: any = null;

const loadFee = async () => {
  const res = await getManageFeeApi();
  if (res && res.code == 200) {
    feeList.value = res.data;
    if (!feeChart) {
      feeChart = global.$echarts.init(feeChartRef.value);
    }
    feeChart.setOption({
      title: {text: '管理费按类型统计'},
      tooltip: {},
      xAxis: {type: 'category', data: res.data.map((i: any) => i.contract_type || '未填')},
      yAxis: {type: 'value'},
      series: [{type: 'bar', data: res.data.map((i: any) => i.total), barWidth: 40}],
    });
  }
};

// 切 Tab 时再初始化对应图表（保证容器可见，宽度不为0）
watch(activeTab, (val) => {
  if (val == 'case' && caseList.value.length == 0) loadCase();
  if (val == 'invoice') loadInvoice();
  if (val == 'fee' && feeList.value.length == 0) loadFee();
});

onMounted(() => {
  getLawyers();
  loadCase();
});
</script>
