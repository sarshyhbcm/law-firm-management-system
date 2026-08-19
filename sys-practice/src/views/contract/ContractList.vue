<template>
  <el-main>
    <!-- 搜索栏：对应后端 getList 的三个查询条件 -->
    <el-form :model="searchParm" :inline="true" size="default">
      <el-form-item>
        <el-input placeholder="合同号" v-model="searchParm.contractNo"></el-input>
      </el-form-item>
      <el-form-item>
        <el-select placeholder="合同类型" v-model="searchParm.contractType" clearable style="width: 160px">
          <el-option v-for="item in CONTRACT_TYPES" :key="item" :label="item" :value="item"/>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-input placeholder="委托人" v-model="searchParm.clientName"></el-input>
      </el-form-item>
      <el-form-item>
        <el-button icon="Search" @click="searchBtn">搜索</el-button>
        <el-button icon="Close" type="danger" plain @click="resetBtn">重置</el-button>
        <el-button icon="Plus" type="primary" @click="addBtn">新增合同</el-button>
      </el-form-item>
    </el-form>

    <!-- 合同表格 -->
    <el-table :height="tableHeight" :data="tableList" border stripe>
      <el-table-column prop="contractNo" label="合同号" align="center" min-width="130"></el-table-column>
      <el-table-column prop="contractType" label="合同类型" align="center" min-width="100"></el-table-column>
      <el-table-column prop="clientName" label="委托人" align="center" min-width="100"></el-table-column>
      <el-table-column label="承办律师" align="center" min-width="90">
        <template #default="scope">{{ lawyerNameMap[scope.row.lawyerId] || '-' }}</template>
      </el-table-column>
      <el-table-column label="合同金额" align="center" min-width="100">
        <template #default="scope">{{ formatMoney(scope.row.contractAmount) }}</template>
      </el-table-column>
      <el-table-column label="管理费" align="center" min-width="90">
        <template #default="scope">{{ formatMoney(scope.row.manageFee) }}</template>
      </el-table-column>
      <el-table-column label="开票累计" align="center" min-width="90">
        <template #default="scope">{{ formatMoney(scope.row.invoiceAmount) }}</template>
      </el-table-column>
      <el-table-column label="收据累计" align="center" min-width="90">
        <template #default="scope">{{ formatMoney(scope.row.receiptAmount) }}</template>
      </el-table-column>
      <el-table-column label="应收金额" align="center" min-width="100">
        <template #default="scope">
          {{ formatMoney((Number(scope.row.contractAmount || 0) + Number(scope.row.manageFee || 0))) }}
        </template>
      </el-table-column>
      <el-table-column label="已收金额" align="center" min-width="90">
        <template #default="scope">{{ formatMoney(scope.row.paidAmount) }}</template>
      </el-table-column>
      <el-table-column label="待收金额" align="center" min-width="100">
        <template #default="scope">
          {{ formatMoney((Number(scope.row.contractAmount || 0) + Number(scope.row.manageFee || 0)) - Number(scope.row.paidAmount || 0)) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" width="90">
        <template #default="scope">
          <el-tag v-if="scope.row.status == 1" type="primary">在用</el-tag>
          <el-tag v-else-if="scope.row.status == 2" type="warning">已变更</el-tag>
          <el-tag v-else-if="scope.row.status == 3" type="danger">已解除</el-tag>
          <el-tag v-else type="info">已收回</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="340">
        <template #default="scope">
          <el-button type="warning" icon="Tickets" size="small" @click="toReceiveBtn(scope.row.id)">补领用</el-button>
          <el-button type="primary" icon="View" size="small" @click="detailBtn(scope.row.id)">详情</el-button>
          <el-button type="success" icon="Edit" size="small" @click="editBtn(scope.row)">编辑</el-button>
          <el-button type="danger" icon="Delete" size="small" @click="deleteBtn(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
        @size-change="sizeChange"
        @current-change="currentChange"
        :current-page.sync="searchParm.currentPage"
        :page-sizes="[10, 20, 40, 80, 100]"
        :page-size="searchParm.pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="searchParm.total"
        background
    ></el-pagination>

    <!-- 新增/编辑弹窗 -->
    <SysDialog :title="dialog.title" :width="dialog.width" :height="dialog.height" :visible="dialog.visible"
               @on-close="onClose" @on-confirm="commit">
      <template v-slot:content>
        <el-form :model="addModel" ref="addForm" :rules="rules" label-width="120px" size="default" class="dialog-form">
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item prop="contractNo" label="合同号：">
                <el-input v-model="addModel.contractNo"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item prop="contractType" label="合同类型：">
                <el-select v-model="addModel.contractType" style="width: 100%">
                  <el-option v-for="item in CONTRACT_TYPES" :key="item" :label="item" :value="item"/>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item prop="clientName" label="委托人：">
                <el-input v-model="addModel.clientName"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="承办律师：">
                <el-select v-model="addModel.lawyerId" style="width: 100%" clearable>
                  <el-option v-for="item in lawyerOptions" :key="item.id" :label="item.name" :value="item.id"/>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item label="领用日期：">
                <el-date-picker v-model="addModel.receiveDate" type="date" value-format="YYYY-MM-DD"
                                placeholder="请选择领用日期" style="width: 100%"/>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="签订日期：">
                <el-date-picker v-model="addModel.signDate" type="date" value-format="YYYY-MM-DD"
                                placeholder="请选择签订日期" style="width: 100%"/>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item label="合同金额：">
                <el-input v-model="addModel.contractAmount" placeholder="收案金额"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="管理费：">
                <el-input v-model="addModel.manageFee"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item label="是否开票业务：">
                <el-radio-group v-model="addModel.isInvoice">
                  <el-radio :label="0">否</el-radio>
                  <el-radio :label="1">是</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="缴费时间：">
                <el-date-picker v-model="addModel.payTime" type="date" value-format="YYYY-MM-DD"
                                placeholder="可滞后填写" style="width: 100%"/>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="24" :offset="0">
              <el-form-item label="案由：">
                <el-input v-model="addModel.cause"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="24" :offset="0">
              <el-form-item label="备注：">
                <el-input type="textarea" :rows="2" v-model="addModel.remark"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </template>
    </SysDialog>
  </el-main>
</template>

<script setup lang="ts">
import {nextTick, onMounted, reactive, ref} from "vue";
import {useRouter} from "vue-router";
import SysDialog from "@/components/SysDialog.vue";
import {ElMessage, type FormInstance} from "element-plus";
import useInstance from "@/hooks/useInstance";
import {addContractApi, deleteContractApi, editContractApi, getContractListApi} from "@/api/contract/index.ts";
import {type Contract} from "@/api/contract/Contract.ts";
import {getListApi} from "@/api/lawyer/index.ts";
import {CONTRACT_TYPES} from "@/utils/contractConst.ts";
import {toReceiveApi} from "@/api/contractReceive/index.ts";

const {global} = useInstance();
const router = useRouter();

// 金额统一显示两位小数
const formatMoney = (value: any): string => {
  return Number(value || 0).toFixed(2);
};

const addForm = ref<FormInstance>();
const dialog = reactive({title: '', visible: false, width: 720, height: 560});
const onClose = () => { dialog.visible = false; };

// 搜索条件：和后端 getList 的参数一一对应
const searchParm = reactive({
  contractNo: "",
  contractType: "",
  clientName: "",
  currentPage: 1,
  pageSize: 10,
  total: 0,
});

// 新增/编辑表单
const addModel = reactive({
  id: "",
  contractNo: "",
  contractType: "",
  cause: "",
  clientName: "",
  lawyerId: "",
  receiveDate: "",
  signDate: "",
  contractAmount: "",
  manageFee: "",
  isInvoice: 0,
  payTime: "",
  remark: "",
});
const tags = ref('0');

const rules = reactive({
  contractNo: [{required: true, trigger: ['blur', 'change'], message: '请输入合同号'}],
  contractType: [{required: true, trigger: ['blur', 'change'], message: '请选择合同类型'}],
  clientName: [{required: true, trigger: ['blur', 'change'], message: '请输入委托人'}],
});

// 律师下拉数据（承办律师）
const lawyerOptions = ref<any[]>([]);
const lawyerNameMap = ref<Record<string, string>>({});
const getLawyers = async () => {
  const res = await getListApi({name: '', currentPage: 1, pageSize: 100});
  if (res && res.code == 200) {
    lawyerOptions.value = res.data.records;
    const map: Record<string, string> = {};
    res.data.records.forEach((item: any) => { map[item.id] = item.name; });
    lawyerNameMap.value = map;
  }
};

// 表格数据
const tableList = ref<Contract[]>([]);
const getList = async () => {
  const res = await getContractListApi(searchParm);
  if (res && res.code == 200) {
    tableList.value = res.data.records;
    searchParm.total = res.data.total;
  }
};

// 新增
const addBtn = () => {
  tags.value = '0';
  dialog.title = '新增合同';
  Object.assign(addModel, {
    id: "", contractNo: "", contractType: "", cause: "", clientName: "",
    lawyerId: "", receiveDate: "", signDate: "", contractAmount: "",
    manageFee: "", isInvoice: 0, payTime: "", remark: "",
  });
  dialog.visible = true;
  addForm.value?.resetFields();
};

// 编辑
const editBtn = (row: Contract) => {
  tags.value = '1';
  dialog.title = '编辑合同';
  Object.assign(addModel, row);
  dialog.visible = true;
  addForm.value?.clearValidate();
};

// 删除（逻辑删除）
const deleteBtn = async (id: string | number) => {
  const confirm = await global.$myconfirm('确定删除该合同吗?');
  if (confirm) {
    const res = await deleteContractApi(id);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getList();
    }
  }
};

// 合同补领用登记
const toReceiveBtn = async (id: string | number) => {
  const confirm = await global.$myconfirm('确定为该合同生成补领登记吗?');
  if (confirm) {
    const res = await toReceiveApi(id);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
    }
  }
};

// 详情跳转
const detailBtn = (id: string | number) => {
  router.push(`/contractDetail/${id}`);
};

// 提交
const commit = () => {
  addForm.value?.validate(async (valid) => {
    if (!valid) return;
    let res = null;
    if (tags.value == '0') {
      res = await addContractApi(addModel);
    } else {
      res = await editContractApi(addModel);
    }
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getList();
      onClose();
    }
  });
};

// 搜索/重置/分页
const searchBtn = () => { searchParm.currentPage = 1; getList(); };
const resetBtn = () => {
  searchParm.contractNo = "";
  searchParm.contractType = "";
  searchParm.clientName = "";
  searchParm.currentPage = 1;
  getList();
};
const sizeChange = (size: number) => { searchParm.pageSize = size; getList(); };
const currentChange = (page: number) => { searchParm.currentPage = page; getList(); };

const tableHeight = ref(0);
onMounted(() => {
  getList();
  getLawyers();
  nextTick(() => {
    tableHeight.value = window.innerHeight - 240;
  });
});
</script>

<style scoped>
.dialog-form {
  height: 100%;
  overflow-y: auto;
  padding-right: 8px;
}
</style>
