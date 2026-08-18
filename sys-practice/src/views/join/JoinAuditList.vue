<template>
  <el-main>
    <el-form :inline="true" size="default">
      <el-form-item>
        <el-button icon="Refresh" @click="getList">刷新</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="tableList" border stripe>
      <el-table-column prop="name" label="姓名" align="center" min-width="90"></el-table-column>
      <el-table-column label="性别" align="center" width="70">
        <template #default="scope">{{ scope.row.gender == 1 ? '男' : (scope.row.gender == 0 ? '女' : '-') }}</template>
      </el-table-column>
      <el-table-column prop="age" label="年龄" align="center" width="70"></el-table-column>
      <el-table-column prop="education" label="学历" align="center" width="80"></el-table-column>
      <el-table-column prop="applyType" label="入所类别" align="center" width="90"></el-table-column>
      <el-table-column prop="graduateSchool" label="毕业院校" align="center" min-width="140" show-overflow-tooltip></el-table-column>
      <el-table-column prop="createTime" label="提交时间" align="center" min-width="160"></el-table-column>
      <el-table-column label="材料" align="center" width="90">
        <template #default="scope">
          <el-button type="success" icon="FolderOpened" size="small" @click="materialBtn(scope.row.id)">查看</el-button>
        </template>
      </el-table-column>
      <el-table-column v-if="global.$hasPerm(['sys:join:audit'])" label="操作" align="center" width="180">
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
        <el-form :model="rejectModel" ref="rejectForm" :rules="rejectRules" label-width="100px">
          <el-form-item prop="rejectReason" label="驳回原因：">
            <el-input type="textarea" :rows="4" v-model="rejectModel.rejectReason" placeholder="请填写驳回原因"></el-input>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>

    <!-- 材料弹窗（复用公共组件） -->
    <JoinMaterialDialog :visible="materialDialog.visible" :apply-id="currentApplyId" :readonly="true" @close="materialDialog.visible = false"/>
  </el-main>
</template>

<script setup lang="ts">
import {onMounted, reactive, ref} from "vue";
import SysDialog from "@/components/SysDialog.vue";
import JoinMaterialDialog from "@/views/join/JoinMaterialDialog.vue";
import {ElMessage, type FormInstance} from "element-plus";
import useInstance from "@/hooks/useInstance";
import {auditJoinApi, getJoinListApi} from "@/api/joinApply/index.ts";

const {global} = useInstance();
const tableList = ref<any[]>([]);

// 只查待确认（status=1）的申请
const getList = async () => {
  const res = await getJoinListApi({currentPage: 1, pageSize: 100, status: 1});
  if (res && res.code == 200) {
    tableList.value = res.data.records;
  }
};

// 通过
const passBtn = async (row: any) => {
  const confirm = await global.$myconfirm('确定通过该入所申请吗?');
  if (confirm) {
    const res = await auditJoinApi({id: row.id, status: 2});
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getList();
    }
  }
};

// 驳回
const dialog = reactive({visible: false, width: 520, height: 220});
const rejectForm = ref<FormInstance>();
const rejectModel = reactive({id: '', rejectReason: ''});
const rejectRules = reactive({
  rejectReason: [{required: true, trigger: ['blur', 'change'], message: '请填写驳回原因'}],
});
const onClose = () => { dialog.visible = false; };

const rejectBtn = (row: any) => {
  rejectModel.id = row.id;
  rejectModel.rejectReason = '';
  dialog.visible = true;
  rejectForm.value?.resetFields();
};

const rejectCommit = () => {
  rejectForm.value?.validate(async (valid) => {
    if (!valid) return;
    const res = await auditJoinApi({id: rejectModel.id, status: 3, rejectReason: rejectModel.rejectReason});
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      dialog.visible = false;
      await getList();
    }
  });
};

// 查看材料
const materialDialog = reactive({visible: false});
const currentApplyId = ref('');
const materialBtn = (id: string | number) => {
  currentApplyId.value = String(id);
  materialDialog.visible = true;
};

onMounted(() => {
  getList();
});
</script>
