<template>
  <el-main>
    <el-button icon="Plus" type="primary" @click="addBtn">新增配置</el-button>
    <el-table :data="tableList" border stripe style="margin-top: 10px">
      <el-table-column prop="year" label="年度" align="center" width="120"></el-table-column>
      <el-table-column prop="configJson" label="列映射配置" align="center" show-overflow-tooltip></el-table-column>
      <el-table-column label="操作" align="center" width="190">
        <template #default="scope">
          <el-button type="primary" icon="Edit" size="small" @click="editBtn(scope.row)">编辑</el-button>
          <el-button type="danger" icon="Delete" size="small" @click="deleteBtn(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑配置弹窗 -->
    <SysDialog :title="dialog.title" :width="dialog.width" :height="dialog.height" :visible="dialog.visible"
               @on-close="onClose" @on-confirm="commit">
      <template v-slot:content>
        <el-form :model="addModel" ref="addForm" :rules="rules" label-width="150px" size="default" class="dialog-form">
          <el-form-item prop="year" label="年度：">
            <el-input-number v-model="addModel.year" :min="2000" :max="2100" controls-position="right"
                             placeholder="如2025"></el-input-number>
          </el-form-item>
          <el-divider content-position="left">填写 Excel 中对应的列名（可留空）</el-divider>
          <el-form-item v-for="f in FIELDS" :key="f.key" :label="f.label + '：'">
            <el-input v-model="addModel.mapping[f.key]" :placeholder="'Excel中的列名，如' + f.label"></el-input>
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
import {addConfigApi, deleteConfigApi, editConfigApi, getConfigListApi} from "@/api/invoiceImportConfig/index.ts";

const {global} = useInstance();
const addForm = ref<FormInstance>();
const dialog = reactive({title: '', visible: false, width: 560, height: 560});
const onClose = () => { dialog.visible = false; };

// 系统字段清单（和导入后端的 switch 字段名一致）
const FIELDS = [
  {key: 'invoiceNo', label: '发票号码'},
  {key: 'invoiceCode', label: '发票代码'},
  {key: 'invoiceDate', label: '开票日期'},
  {key: 'buyerName', label: '购买方名称'},
  {key: 'sellerName', label: '销售方名称'},
  {key: 'amount', label: '金额'},
  {key: 'taxAmount', label: '税额'},
  {key: 'totalAmount', label: '价税合计'},
  {key: 'remark', label: '备注'},
];

const addModel = reactive({
  id: '',
  year: undefined as number | undefined,
  mapping: {} as Record<string, string>,
});
const tags = ref('0');

const rules = reactive({
  year: [{required: true, trigger: ['blur', 'change'], message: '请输入年度'}],
});

const tableList = ref<any[]>([]);
const getList = async () => {
  const res = await getConfigListApi();
  if (res && res.code == 200) {
    tableList.value = res.data;
  }
};

const resetMapping = () => {
  const m: Record<string, string> = {};
  FIELDS.forEach(f => { m[f.key] = ''; });
  addModel.mapping = m;
};

const addBtn = () => {
  tags.value = '0';
  dialog.title = '新增配置';
  addModel.id = '';
  addModel.year = undefined;
  resetMapping();
  dialog.visible = true;
  addForm.value?.resetFields();
};

const editBtn = (row: any) => {
  tags.value = '1';
  dialog.title = '编辑配置';
  addModel.id = row.id;
  addModel.year = row.year;
  resetMapping();
  // 把 JSON 拆回表单：{"发票号码":"invoiceNo"} => mapping.invoiceNo = "发票号码"
  if (row.configJson) {
    const json = JSON.parse(row.configJson);
    FIELDS.forEach(f => {
      Object.keys(json).forEach((excelCol: string) => {
        if (json[excelCol] == f.key) {
          addModel.mapping[f.key] = excelCol;
        }
      });
    });
  }
  dialog.visible = true;
  addForm.value?.clearValidate();
};

const deleteBtn = async (id: string | number) => {
  const confirm = await global.$myconfirm('确定删除该配置吗?');
  if (confirm) {
    const res = await deleteConfigApi(id);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getList();
    }
  }
};

const commit = () => {
  addForm.value?.validate(async (valid) => {
    if (!valid) return;
    // 把表单拼回 JSON：只保留填了的列名
    const json: Record<string, string> = {};
    FIELDS.forEach(f => {
      if (addModel.mapping[f.key]) {
        json[addModel.mapping[f.key]] = f.key;
      }
    });
    if (Object.keys(json).length == 0) {
      ElMessage.warning('至少填写一个列映射');
      return;
    }
    let res = null;
    if (tags.value == '0') {
      res = await addConfigApi({year: addModel.year, configJson: JSON.stringify(json)});
    } else {
      res = await editConfigApi({id: addModel.id, year: addModel.year, configJson: JSON.stringify(json)});
    }
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      dialog.visible = false;
      await getList();
    }
  });
};

onMounted(() => {
  getList();
});
</script>

<style scoped>
.dialog-form {
  height: 100%;
  overflow-y: auto;
  padding-right: 8px;
}
</style>
