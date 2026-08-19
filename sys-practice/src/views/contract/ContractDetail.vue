<template>
  <el-main>
    <el-page-header @back="goBack" content="合同详情"></el-page-header>

    <!-- 基本信息（来自主表） -->
    <el-descriptions :column="3" border style="margin-top: 10px" v-if="contract.contractNo">
      <el-descriptions-item label="合同号">{{ contract.contractNo }}</el-descriptions-item>
      <el-descriptions-item label="合同类型">{{ contract.contractType || '-' }}</el-descriptions-item>
      <el-descriptions-item label="委托人">{{ contract.clientName || '-' }}</el-descriptions-item>
      <el-descriptions-item label="承办律师">{{ lawyerNameMap[contract.lawyerId] || '-' }}</el-descriptions-item>
      <el-descriptions-item label="合同金额">{{ contract.contractAmount ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="管理费">{{ contract.manageFee ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="开票累计">{{ contract.invoiceAmount ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="收据累计">{{ contract.receiptAmount ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="状态">
        <el-tag v-if="contract.status == 1" type="primary">在用</el-tag>
        <el-tag v-else-if="contract.status == 2" type="warning">已变更</el-tag>
        <el-tag v-else-if="contract.status == 3" type="danger">已解除</el-tag>
        <el-tag v-else type="info">已收回</el-tag>
      </el-descriptions-item>
    </el-descriptions>

    <!-- 操作按钮（已解除的合同不能再收费/变更/解除） -->
    <div style="margin: 15px 0">
      <el-button type="primary" icon="Plus" @click="addFeeBtn" :disabled="contract.status == 3">收费登记</el-button>
      <el-button type="warning" icon="Edit" @click="addChangeBtn" :disabled="contract.status == 3">合同变更</el-button>
      <el-button type="danger" icon="CloseBold" @click="addTerminateBtn" :disabled="contract.status == 3">合同解除</el-button>
      <el-button type="success" icon="Download" @click="addRetrieveBtn" :disabled="contract.status == 4">合同收回</el-button>
    </div>

    <el-tabs v-model="activeTab">
      <!-- 收费明细 -->
      <el-tab-pane label="收费明细" name="fee">
        <el-table :data="feeList" border stripe>
          <el-table-column label="收费类型" align="center" width="90">
            <template #default="scope">{{ scope.row.feeType == 1 ? '开票' : (scope.row.feeType == 2 ? '收据' : '-') }}</template>
          </el-table-column>
          <el-table-column prop="amount" label="金额" align="center" min-width="100"></el-table-column>
          <el-table-column prop="feeTime" label="收费日期" align="center" min-width="110"></el-table-column>
          <el-table-column prop="invoiceNo" label="发票号" align="center" min-width="130"></el-table-column>
          <el-table-column prop="remark" label="备注" align="center" min-width="130" show-overflow-tooltip></el-table-column>
          <el-table-column label="支付状态" align="center" width="90">
            <template #default="scope">
              <el-tag v-if="scope.row.payStatus == '1'" type="success" size="small">已支付</el-tag>
              <el-tag v-else-if="scope.row.payStatus == '2'" type="info" size="small">已退款</el-tag>
              <el-tag v-else type="danger" size="small">未支付</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center" width="280">
            <template #default="scope">
              <el-button v-if="scope.row.payStatus == '0'" type="success" icon="Money" size="small" @click="payFeeBtn(scope.row)">收款</el-button>
              <el-button v-if="scope.row.payStatus == '0'" type="primary" icon="Edit" size="small" @click="editFeeBtn(scope.row)">编辑</el-button>
              <el-button v-if="scope.row.payStatus == '0'" type="danger" icon="Delete" size="small" @click="deleteFeeBtn(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 变更记录（留痕，只读） -->
      <el-tab-pane label="变更记录" name="change">
        <el-table :data="changeList" border stripe>
          <el-table-column label="变更类型" align="center" width="100">
            <template #default="scope">{{ scope.row.changeType == 1 ? '追加律师费' : '退还律师费' }}</template>
          </el-table-column>
          <el-table-column prop="amount" label="变更金额" align="center" min-width="100"></el-table-column>
          <el-table-column prop="oldContractAmount" label="变更前金额" align="center" min-width="100"></el-table-column>
          <el-table-column prop="newContractAmount" label="变更后金额" align="center" min-width="100"></el-table-column>
          <el-table-column prop="oldManageFee" label="变更前管理费" align="center" min-width="110"></el-table-column>
          <el-table-column prop="newManageFee" label="变更后管理费" align="center" min-width="110"></el-table-column>
          <el-table-column prop="changeDate" label="变更日期" align="center" min-width="110"></el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 解除记录（留痕，只读） -->
      <el-tab-pane label="解除记录" name="terminate">
        <el-table :data="terminateList" border stripe>
          <el-table-column prop="terminateDate" label="解除日期" align="center" min-width="120"></el-table-column>
          <el-table-column label="解除材料" align="center" min-width="100">
            <template #default="scope">
              <el-link v-if="scope.row.materialUrl" type="primary" :href="scope.row.materialUrl" target="_blank">查看</el-link>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" align="center" min-width="150" show-overflow-tooltip></el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 收回记录（留痕，只读） -->
      <el-tab-pane label="收回记录" name="retrieve">
        <el-table :data="retrieveList" border stripe>
          <el-table-column prop="retrieveDate" label="收回日期" align="center" min-width="120"></el-table-column>
          <el-table-column label="合同PDF" align="center" min-width="100">
            <template #default="scope">
              <el-link v-if="scope.row.pdfUrl" type="primary" :href="scope.row.pdfUrl" target="_blank">查看</el-link>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" align="center" min-width="150" show-overflow-tooltip></el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- 收费登记/编辑弹窗 -->
    <SysDialog :title="feeDialog.title" :width="feeDialog.width" :height="feeDialog.height" :visible="feeDialog.visible"
               @on-close="feeOnClose" @on-confirm="feeCommit">
      <template v-slot:content>
        <el-form :model="feeModel" ref="feeForm" :rules="feeRules" label-width="110px" size="default">
          <el-form-item prop="feeType" label="收费类型：">
            <el-radio-group v-model="feeModel.feeType" disabled>
              <el-radio :label="1">开票</el-radio>
              <el-radio :label="2">收据</el-radio>
            </el-radio-group>
            <div style="color: #909399; font-size: 12px">
              {{ contract.isInvoice == 1 ? '该合同为开票案件，收费类型固定为开票' : '该合同为不开票案件，收费类型固定为收据' }}
            </div>
          </el-form-item>
          <el-form-item prop="amount" label="金额：">
            <el-input v-model="feeModel.amount" placeholder="本次收费金额"></el-input>
          </el-form-item>
          <el-form-item label="收费日期：">
            <el-date-picker v-model="feeModel.feeTime" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择收费日期" style="width: 100%"/>
          </el-form-item>
          <el-form-item label="发票号：">
            <el-input v-model="feeModel.invoiceNo" placeholder="开票时填写"></el-input>
          </el-form-item>
          <el-form-item label="备注：">
            <el-input type="textarea" :rows="2" v-model="feeModel.remark"></el-input>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>

    <!-- 合同变更弹窗 -->
    <SysDialog :title="changeDialog.title" :width="changeDialog.width" :height="changeDialog.height" :visible="changeDialog.visible"
               @on-close="changeOnClose" @on-confirm="changeCommit">
      <template v-slot:content>
        <el-form :model="changeModel" ref="changeForm" :rules="changeRules" label-width="110px" size="default">
          <el-form-item prop="changeType" label="变更类型：">
            <el-radio-group v-model="changeModel.changeType">
              <el-radio :label="1">追加律师费</el-radio>
              <el-radio :label="2">退还律师费</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item prop="amount" label="变更金额：">
            <el-input v-model="changeModel.amount"></el-input>
          </el-form-item>
          <el-form-item label="变更日期：">
            <el-date-picker v-model="changeModel.changeDate" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择变更日期" style="width: 100%"/>
          </el-form-item>
          <el-form-item label="情况说明：">
            <el-upload :show-file-list="false" :http-request="uploadExplain">
              <el-button type="primary" size="small">上传情况说明</el-button>
            </el-upload>
            <span v-if="changeModel.explainUrl" style="margin-left: 10px">
              <el-link type="primary" :href="changeModel.explainUrl" target="_blank">查看已上传</el-link>
            </span>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>

    <!-- 合同解除弹窗 -->
    <SysDialog :title="terminateDialog.title" :width="terminateDialog.width" :height="terminateDialog.height" :visible="terminateDialog.visible"
               @on-close="terminateOnClose" @on-confirm="terminateCommit">
      <template v-slot:content>
        <el-form :model="terminateModel" ref="terminateForm" :rules="terminateRules" label-width="110px" size="default">
          <el-form-item prop="materialUrl" label="解除材料：">
            <el-upload :show-file-list="false" :http-request="uploadMaterial">
              <el-button type="primary" size="small">上传解除材料</el-button>
            </el-upload>
            <span v-if="terminateModel.materialUrl" style="margin-left: 10px">
              <el-link type="primary" :href="terminateModel.materialUrl" target="_blank">查看已上传</el-link>
            </span>
          </el-form-item>
          <el-form-item label="解除日期：">
            <el-date-picker v-model="terminateModel.terminateDate" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择解除日期" style="width: 100%"/>
          </el-form-item>
          <el-form-item label="备注：">
            <el-input type="textarea" :rows="2" v-model="terminateModel.remark"></el-input>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>

    <!-- 合同收回弹窗 -->
    <SysDialog :title="retrieveDialog.title" :width="retrieveDialog.width" :height="retrieveDialog.height" :visible="retrieveDialog.visible"
               @on-close="retrieveOnClose" @on-confirm="retrieveCommit">
      <template v-slot:content>
        <el-form :model="retrieveModel" ref="retrieveForm" :rules="retrieveRules" label-width="110px" size="default">
          <el-form-item prop="pdfUrl" label="合同PDF：">
            <el-upload :show-file-list="false" :http-request="uploadPdf" accept=".pdf">
              <el-button type="primary" size="small">上传合同PDF</el-button>
            </el-upload>
            <span v-if="retrieveModel.pdfUrl" style="margin-left: 10px">
              <el-link type="primary" :href="retrieveModel.pdfUrl" target="_blank">查看已上传</el-link>
            </span>
          </el-form-item>
          <el-form-item label="收回日期：">
            <el-date-picker v-model="retrieveModel.retrieveDate" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择收回日期" style="width: 100%"/>
          </el-form-item>
          <el-form-item label="备注：">
            <el-input type="textarea" :rows="2" v-model="retrieveModel.remark"></el-input>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>
  </el-main>
</template>

<script setup lang="ts">
import {onMounted, reactive, ref} from "vue";
import {useRoute, useRouter} from "vue-router";
import SysDialog from "@/components/SysDialog.vue";
import {ElMessage, type FormInstance} from "element-plus";
import useInstance from "@/hooks/useInstance";
import {getContractApi} from "@/api/contract/index.ts";
import {addFeeApi, deleteFeeApi, editFeeApi, getFeeListApi} from "@/api/contractFee/index.ts";
import {addChangeApi, getChangeListApi} from "@/api/contractChange/index.ts";
import {addTerminateApi, getTerminateListApi} from "@/api/contractTerminate/index.ts";
import {addRetrieveApi, getRetrieveListApi} from "@/api/contractRetrieve/index.ts";
import {getListApi} from "@/api/lawyer/index.ts";
import {uploadImageApi} from "@/api/upload/index.ts";

const {global} = useInstance();
const route = useRoute();
const router = useRouter();
const contractId = route.params.id as string;

const goBack = () => { router.back(); };
const activeTab = ref('fee');

// 合同主表信息
const contract = reactive<any>({});
const getContract = async () => {
  const res = await getContractApi(contractId);
  if (res && res.code == 200) {
    Object.assign(contract, res.data);
  }
};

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

// ============ 收费明细 ============
const feeList = ref<any[]>([]);
const feeDialog = reactive({title: '', visible: false, width: 560, height: 330});
const feeForm = ref<FormInstance>();
const feeModel = reactive({id: '', contractId: '', lawyerId: '', feeType: 1, amount: '', feeTime: '', invoiceNo: '', remark: ''});
const feeTags = ref('0');
const feeRules = reactive({
  feeType: [{required: true, trigger: ['blur', 'change'], message: '请选择收费类型'}],
  amount: [{required: true, trigger: ['blur', 'change'], message: '请输入金额'}],
});

const getFeeList = async () => {
  const res = await getFeeListApi(contractId);
  if (res && res.code == 200) feeList.value = res.data;
};

const addFeeBtn = () => {
  feeTags.value = '0';
  feeDialog.title = '收费登记';
  Object.assign(feeModel, {id: '', contractId, lawyerId: contract.lawyerId || '', feeType: contract.isInvoice == 1 ? 1 : 2, amount: '', feeTime: '', invoiceNo: '', remark: ''});
  feeDialog.visible = true;
  feeForm.value?.resetFields();
};

const editFeeBtn = (row: any) => {
  feeTags.value = '1';
  feeDialog.title = '编辑收费';
  Object.assign(feeModel, row);
  feeDialog.visible = true;
  feeForm.value?.clearValidate();
};

const feeOnClose = () => { feeDialog.visible = false; };

const feeCommit = () => {
  feeForm.value?.validate(async (valid) => {
    if (!valid) return;
    let res = null;
    if (feeTags.value == '0') {
      res = await addFeeApi(feeModel);
    } else {
      res = await editFeeApi(feeModel);
    }
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      feeDialog.visible = false;
      // 收费变了，后端已重算主表累计金额，两个都刷新
      await getFeeList();
      await getContract();
    }
  });
};

// 收款：新窗口打开支付宝支付页
const payFeeBtn = (row: any) => {
  window.open('http://localhost:8089/alipay/pay?feeId=' + row.id);
};

const deleteFeeBtn = async (id: string | number) => {
  const confirm = await global.$myconfirm('确定删除该收费记录吗?');
  if (confirm) {
    const res = await deleteFeeApi(id);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getFeeList();
      await getContract();
    }
  }
};

// ============ 合同变更 ============
const changeList = ref<any[]>([]);
const changeDialog = reactive({title: '', visible: false, width: 560, height: 320});
const changeForm = ref<FormInstance>();
const changeModel = reactive({contractId: '', changeType: 1, amount: '', explainUrl: '', changeDate: ''});
const changeRules = reactive({
  changeType: [{required: true, trigger: ['blur', 'change'], message: '请选择变更类型'}],
  amount: [{required: true, trigger: ['blur', 'change'], message: '请输入变更金额'}],
});

const getChangeList = async () => {
  const res = await getChangeListApi(contractId);
  if (res && res.code == 200) changeList.value = res.data;
};

const addChangeBtn = () => {
  changeDialog.title = '合同变更';
  Object.assign(changeModel, {contractId, changeType: 1, amount: '', explainUrl: '', changeDate: ''});
  changeDialog.visible = true;
  changeForm.value?.resetFields();
};

const changeOnClose = () => { changeDialog.visible = false; };

const uploadExplain = async (options: any) => {
  const res = await uploadImageApi(options.file);
  if (res && res.code == 200) {
    changeModel.explainUrl = res.data;
    ElMessage.success('情况说明上传成功');
  }
};

const changeCommit = () => {
  changeForm.value?.validate(async (valid) => {
    if (!valid) return;
    const res = await addChangeApi(changeModel);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      changeDialog.visible = false;
      // 变更后主表金额/管理费/状态被后端同步，全部刷新
      await getChangeList();
      await getContract();
    }
  });
};

// ============ 合同解除 ============
const terminateList = ref<any[]>([]);
const terminateDialog = reactive({title: '', visible: false, width: 560, height: 280});
const terminateForm = ref<FormInstance>();
const terminateModel = reactive({contractId: '', terminateDate: '', materialUrl: '', remark: ''});
const terminateRules = reactive({
  materialUrl: [{required: true, trigger: ['blur', 'change'], message: '请上传解除材料'}],
});

const getTerminateList = async () => {
  const res = await getTerminateListApi(contractId);
  if (res && res.code == 200) terminateList.value = res.data;
};

const addTerminateBtn = () => {
  terminateDialog.title = '合同解除';
  Object.assign(terminateModel, {contractId, terminateDate: '', materialUrl: '', remark: ''});
  terminateDialog.visible = true;
  terminateForm.value?.resetFields();
};

const terminateOnClose = () => { terminateDialog.visible = false; };

const uploadMaterial = async (options: any) => {
  const res = await uploadImageApi(options.file);
  if (res && res.code == 200) {
    terminateModel.materialUrl = res.data;
    ElMessage.success('解除材料上传成功');
  }
};

const terminateCommit = () => {
  terminateForm.value?.validate(async (valid) => {
    if (!valid) return;
    const res = await addTerminateApi(terminateModel);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      terminateDialog.visible = false;
      // 解除后主表金额归零、状态改已解除
      await getTerminateList();
      await getContract();
    }
  });
};

// ============ 合同收回 ============
const retrieveList = ref<any[]>([]);
const retrieveDialog = reactive({title: '', visible: false, width: 560, height: 280});
const retrieveForm = ref<FormInstance>();
const retrieveModel = reactive({contractId: '', retrieveDate: '', pdfUrl: '', submitLawyerId: '', remark: ''});
const retrieveRules = reactive({
  pdfUrl: [{required: true, trigger: ['blur', 'change'], message: '请上传合同PDF'}],
});

const getRetrieveList = async () => {
  const res = await getRetrieveListApi(contractId);
  if (res && res.code == 200) retrieveList.value = res.data;
};

const addRetrieveBtn = () => {
  retrieveDialog.title = '合同收回';
  Object.assign(retrieveModel, {contractId, retrieveDate: '', pdfUrl: '', submitLawyerId: contract.lawyerId || '', remark: ''});
  retrieveDialog.visible = true;
  retrieveForm.value?.resetFields();
};

const retrieveOnClose = () => { retrieveDialog.visible = false; };

const uploadPdf = async (options: any) => {
  const res = await uploadImageApi(options.file);
  if (res && res.code == 200) {
    retrieveModel.pdfUrl = res.data;
    ElMessage.success('合同PDF上传成功');
  }
};

const retrieveCommit = () => {
  retrieveForm.value?.validate(async (valid) => {
    if (!valid) return;
    const res = await addRetrieveApi(retrieveModel);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      retrieveDialog.visible = false;
      // 收回后主表存PDF地址、状态改已收回
      await getRetrieveList();
      await getContract();
    }
  });
};

onMounted(() => {
  getContract();
  getLawyers();
  getFeeList();
  getChangeList();
  getTerminateList();
  getRetrieveList();
});
</script>
