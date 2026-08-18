<template>
  <el-main>
    <el-form :inline="true" size="default">
      <el-form-item>
        <el-button icon="Refresh" @click="getList">刷新</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="tableList" border stripe>
      <el-table-column prop="lawyerName" label="律师姓名" align="center" min-width="100"></el-table-column>
      <el-table-column label="转所类型" align="center" width="90">
        <template #default="scope">{{ scope.row.transferType == 1 ? '转入' : (scope.row.transferType == 2 ? '转出' : '-') }}</template>
      </el-table-column>
      <el-table-column prop="oldOrg" label="原执业机构" align="center" min-width="150" show-overflow-tooltip></el-table-column>
      <el-table-column prop="newOrg" label="拟执业机构" align="center" min-width="150" show-overflow-tooltip></el-table-column>
      <el-table-column prop="transferDate" label="转所日期" align="center" min-width="110"></el-table-column>
      <el-table-column label="审批表" align="center" min-width="100">
        <template #default="scope">
          <el-link v-if="scope.row.approvalFileUrl" type="primary" :href="scope.row.approvalFileUrl" target="_blank">查看</el-link>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" align="center" min-width="150" show-overflow-tooltip></el-table-column>
      <el-table-column v-if="global.$hasPerm(['sys:transfer:audit'])" label="操作" align="center" width="190">
        <template #default="scope">
          <el-button type="success" icon="Check" size="small" @click="passBtn(scope.row)">通过</el-button>
          <el-button type="danger" icon="Close" size="small" @click="rejectBtn(scope.row)">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 驳回弹窗 -->
    <SysDialog title="驳回申请" :width="dialog.width" :height="dialog.height" :visible="dialog.visible"
               @on-close="onClose" @on-confirm="rejectCommit">
      <template v-slot:content>
        <el-form :model="rejectModel" ref="rejectForm" :rules="rejectRules" label-width="110px">
          <el-form-item prop="rejectReason" label="驳回原因：">
            <el-input type="textarea" :rows="4" v-model="rejectModel.rejectReason" placeholder="请填写驳回原因"></el-input>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>
  </el-main>
</template>

<script setup lang="ts">
import {onMounted, reactive, ref} from "vue";
import SysDialog from "@/components/SysDialog.vue";
import {ElMessage, type FormInstance} from "element-plus";
import useInstance from "@/hooks/useInstance";
import {auditTransferApi, getAuditListApi} from "@/api/lawyerTransfer/index.ts";
import {getListApi} from "@/api/lawyer/index.ts";

const {global} = useInstance();
const tableList = ref<any[]>([]);

const dialog = reactive({visible: false, width: 560, height: 220});
const rejectForm = ref<FormInstance>();
const rejectModel = reactive({id: '', rejectReason: ''});
const rejectRules = reactive({
  rejectReason: [{required: true, trigger: ['blur', 'change'], message: '请填写驳回原因'}],
});

// 查询待审核列表，并把 lawyerId 翻译成律师姓名
const getList = async () => {
  const [auditRes, lawyerRes] = await Promise.all([
    getAuditListApi(),
    getListApi({name: '', currentPage: 1, pageSize: 100}),
  ]);
  if (auditRes && auditRes.code == 200 && lawyerRes && lawyerRes.code == 200) {
    const nameMap: Record<string, string> = {};
    lawyerRes.data.records.forEach((item: any) => {
      nameMap[item.id] = item.name;
    });
    tableList.value = (auditRes.data as any[]).map((item: any) => ({
      ...item,
      lawyerName: nameMap[item.lawyerId] || '-',
    }));
  }
};

// 通过
const passBtn = async (row: any) => {
  const confirm = await global.$myconfirm('确定通过该转所申请吗?');
  if (confirm) {
    const res = await auditTransferApi({id: row.id, status: 2});
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getList();
    }
  }
};

// 打开驳回弹窗
const rejectBtn = (row: any) => {
  rejectModel.id = row.id;
  rejectModel.rejectReason = '';
  dialog.visible = true;
  rejectForm.value?.resetFields();
};

// 提交驳回
const rejectCommit = () => {
  rejectForm.value?.validate(async (valid) => {
    if (!valid) return;
    const res = await auditTransferApi({id: rejectModel.id, status: 3, rejectReason: rejectModel.rejectReason});
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      dialog.visible = false;
      await getList();
    }
  });
};

const onClose = () => {
  dialog.visible = false;
};

onMounted(() => {
  getList();
});
</script>
