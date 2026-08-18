<template>
  <el-main>
    <!-- 搜索：对应后端 getReceiveListApi 的 contractNo / clientName -->
    <el-form :model="searchParm" :inline="true" size="default">
      <el-form-item>
        <el-input placeholder="合同号" v-model="searchParm.contractNo"></el-input>
      </el-form-item>
      <el-form-item>
        <el-input placeholder="委托人" v-model="searchParm.clientName"></el-input>
      </el-form-item>
      <el-form-item>
        <el-button icon="Search" @click="searchBtn">搜索</el-button>
        <el-button icon="Close" type="danger" plain @click="resetBtn">重置</el-button>
        <el-button icon="Plus" type="primary" @click="addBtn">领用登记</el-button>
      </el-form-item>
    </el-form>

    <el-table :height="tableHeight" :data="tableList" border stripe>
      <el-table-column prop="contractNo" label="合同号" align="center" min-width="130"></el-table-column>
      <el-table-column prop="receiveDate" label="日期" align="center" min-width="110"></el-table-column>
      <el-table-column prop="receiver" label="领取人" align="center" min-width="90"></el-table-column>
      <el-table-column label="是否交回" align="center" width="90">
        <template #default="scope">
          <el-tag v-if="scope.row.isReturned == 1" type="success">已交回</el-tag>
          <el-tag v-else type="warning">未交回</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="clientName" label="委托人" align="center" min-width="100"></el-table-column>
      <el-table-column prop="contractType" label="合同类型" align="center" min-width="100"></el-table-column>
      <el-table-column prop="cause" label="案由" align="center" min-width="120" show-overflow-tooltip></el-table-column>
      <el-table-column prop="amount" label="合同/收据金额" align="center" min-width="110"></el-table-column>
      <el-table-column prop="manageFee" label="管理费" align="center" min-width="90"></el-table-column>
      <el-table-column prop="caseAmount" label="收案金额" align="center" min-width="90"></el-table-column>
      <el-table-column label="是否开票" align="center" width="80">
        <template #default="scope">
          <el-tag v-if="scope.row.isInvoice == 1" type="primary">开票</el-tag>
          <el-tag v-else type="info">不开票</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="directorFill" label="主任填写栏" align="center" min-width="120" show-overflow-tooltip></el-table-column>
      <el-table-column label="操作" align="center" width="280">
        <template #default="scope">
          <el-button type="success" icon="Document" size="small" @click="toContractBtn(scope.row.id)">转正式合同</el-button>
          <el-button type="primary" icon="Edit" size="small" @click="editBtn(scope.row)">编辑</el-button>
          <el-button type="danger" icon="Delete" size="small" @click="deleteBtn(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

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

    <!-- 领用登记弹窗 -->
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
              <el-form-item label="日期：">
                <el-date-picker v-model="addModel.receiveDate" type="date" value-format="YYYY-MM-DD"
                                placeholder="领用日期" style="width: 100%"/>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item prop="receiver" label="领取人：">
                <el-input v-model="addModel.receiver"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="合同是否交回：">
                <el-radio-group v-model="addModel.isReturned">
                  <el-radio :label="0">否</el-radio>
                  <el-radio :label="1">是</el-radio>
                </el-radio-group>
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
              <el-form-item label="合同类型：">
                <el-select v-model="addModel.contractType" style="width: 100%">
                  <el-option v-for="item in CONTRACT_TYPES" :key="item" :label="item" :value="item"/>
                </el-select>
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
            <el-col :span="12" :offset="0">
              <el-form-item label="合同/收据金额：">
                <el-input v-model="addModel.amount"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="管理费：">
                <el-input v-model="addModel.manageFee" placeholder="开票业务填写0"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item label="收案金额：">
                <el-input v-model="addModel.caseAmount" placeholder="开票业务填写0"></el-input>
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
              <el-form-item label="是否开票业务：">
                <el-radio-group v-model="addModel.isInvoice">
                  <el-radio :label="0">不开票（收据）</el-radio>
                  <el-radio :label="1">开票</el-radio>
                </el-radio-group>
                <div style="color: #909399; font-size: 12px">
                  开票业务：管理费、收案金额填写0；不开票业务：填写实际金额
                </div>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="24" :offset="0">
              <el-form-item label="主任填写栏：">
                <el-input v-model="addModel.directorFill" placeholder="蓝色标注栏，由主任填写"></el-input>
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
import SysDialog from "@/components/SysDialog.vue";
import {ElMessage, type FormInstance} from "element-plus";
import useInstance from "@/hooks/useInstance";
import {addReceiveApi, deleteReceiveApi, editReceiveApi, getReceiveListApi, toContractApi} from "@/api/contractReceive/index.ts";
import {CONTRACT_TYPES} from "@/utils/contractConst.ts";


const {global} = useInstance();
const addForm = ref<FormInstance>();
const dialog = reactive({title: '', visible: false, width: 720, height: 560});
const onClose = () => { dialog.visible = false; };

const searchParm = reactive({
  contractNo: "",
  clientName: "",
  currentPage: 1,
  pageSize: 10,
  total: 0,
});

const addModel = reactive({
  id: "",
  contractNo: "",
  receiveDate: "",
  receiver: "",
  isReturned: 0,
  clientName: "",
  contractType: "",
  cause: "",
  amount: "",
  manageFee: "",
  caseAmount: "",
  isInvoice: 0,
  payTime: "",
  directorFill: "",
  remark: "",
});
const tags = ref('0');

const rules = reactive({
  contractNo: [{required: true, trigger: ['blur', 'change'], message: '请输入合同号'}],
  receiver: [{required: true, trigger: ['blur', 'change'], message: '请输入领取人'}],
  clientName: [{required: true, trigger: ['blur', 'change'], message: '请输入委托人'}],
});

const tableList = ref<any[]>([]);
const getList = async () => {
  const res = await getReceiveListApi(searchParm);
  if (res && res.code == 200) {
    tableList.value = res.data.records;
    searchParm.total = res.data.total;
  }
};

const addBtn = () => {
  tags.value = '0';
  dialog.title = '领用登记';
  Object.assign(addModel, {
    id: "", contractNo: "", receiveDate: "", receiver: "", isReturned: 0,
    clientName: "", contractType: "", cause: "", amount: "", manageFee: "",
    caseAmount: "", isInvoice: 0, payTime: "", directorFill: "", remark: "",
  });
  dialog.visible = true;
  addForm.value?.resetFields();
};

const editBtn = (row: any) => {
  tags.value = '1';
  dialog.title = '编辑领用记录';
  Object.assign(addModel, row);
  dialog.visible = true;
  addForm.value?.clearValidate();
};

const deleteBtn = async (id: string | number) => {
  const confirm = await global.$myconfirm('确定删除该领用记录吗?');
  if (confirm) {
    const res = await deleteReceiveApi(id);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getList();
    }
  }
};

// 领用记录转正式合同
const toContractBtn = async (id: string | number) => {
  const confirm = await global.$myconfirm('确定将该领用记录转为正式合同吗?');
  if (confirm) {
    const res = await toContractApi(id);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getList();
    }
  }
};

const commit = () => {
  addForm.value?.validate(async (valid) => {
    if (!valid) return;
    let res = null;
    if (tags.value == '0') {
      res = await addReceiveApi(addModel);
    } else {
      res = await editReceiveApi(addModel);
    }
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getList();
      onClose();
    }
  });
};

const searchBtn = () => { searchParm.currentPage = 1; getList(); };
const resetBtn = () => {
  searchParm.contractNo = "";
  searchParm.clientName = "";
  searchParm.currentPage = 1;
  getList();
};
const sizeChange = (size: number) => { searchParm.pageSize = size; getList(); };
const currentChange = (page: number) => { searchParm.currentPage = page; getList(); };

const tableHeight = ref(0);
onMounted(() => {
  getList();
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
