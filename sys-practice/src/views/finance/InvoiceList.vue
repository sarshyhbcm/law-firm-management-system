<template>
  <el-main>
    <el-tabs v-model="activeTab">
      <!-- Tab1：发票列表 -->
      <el-tab-pane label="发票列表" name="list">
        <el-form :model="searchParm" :inline="true" size="default">
          <el-form-item>
            <el-input placeholder="发票号码" v-model="searchParm.invoiceNo"></el-input>
          </el-form-item>
          <el-form-item>
            <el-input placeholder="购买方" v-model="searchParm.buyerName"></el-input>
          </el-form-item>
          <el-form-item>
            <el-select placeholder="归档状态" v-model="searchParm.isArchived" clearable style="width: 130px">
              <el-option label="未归档" :value="0"></el-option>
              <el-option label="已归档" :value="1"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-input-number v-model="searchParm.year" :min="2000" :max="2100" controls-position="right"
                             placeholder="年度" style="width: 130px"></el-input-number>
          </el-form-item>
          <el-form-item>
            <el-button icon="Search" @click="searchBtn">搜索</el-button>
            <el-button icon="Close" type="danger" plain @click="resetBtn">重置</el-button>
            <el-button icon="Upload" type="primary" @click="importBtn">导入发票</el-button>
          </el-form-item>
        </el-form>

        <el-table :data="tableList" border stripe>
          <el-table-column prop="invoiceNo" label="发票号码" align="center" min-width="170"></el-table-column>
          <el-table-column prop="importYear" label="年度" align="center" width="70"></el-table-column>
          <el-table-column prop="invoiceDate" label="开票日期" align="center" min-width="110"></el-table-column>
          <el-table-column prop="buyerName" label="购买方" align="center" min-width="160" show-overflow-tooltip></el-table-column>
          <el-table-column prop="amount" label="金额" align="center" min-width="90"></el-table-column>
          <el-table-column prop="taxAmount" label="税额" align="center" min-width="90"></el-table-column>
          <el-table-column prop="totalAmount" label="价税合计" align="center" min-width="100"></el-table-column>
          <el-table-column label="关联合同" align="center" min-width="160" show-overflow-tooltip>
            <template #default="scope">{{ contractNameMap[scope.row.contractId] || '-' }}</template>
          </el-table-column>
          <el-table-column label="承办律师" align="center" min-width="90">
            <template #default="scope">{{ lawyerNameMap[scope.row.lawyerId] || '-' }}</template>
          </el-table-column>
          <el-table-column label="归档状态" align="center" width="90">
            <template #default="scope">
              <el-tag v-if="scope.row.isArchived == 1" type="success">已归档</el-tag>
              <el-tag v-else type="warning">未归档</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center" width="190">
            <template #default="scope">
              <el-button type="primary" icon="Link" size="small" @click="archiveBtn(scope.row)">关联归档</el-button>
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
      </el-tab-pane>

      <!-- Tab2：导入记录 -->
      <el-tab-pane label="导入记录" name="log">
        <el-table :data="logList" border stripe>
          <el-table-column prop="year" label="年度" align="center" width="80"></el-table-column>
          <el-table-column prop="fileName" label="文件名" align="center" min-width="180"></el-table-column>
          <el-table-column label="Excel文件" align="center" min-width="100">
            <template #default="scope">
              <el-link v-if="scope.row.fileUrl" type="primary" :href="scope.row.fileUrl" target="_blank">下载留存文件</el-link>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="successCount" label="成功" align="center" width="70"></el-table-column>
          <el-table-column prop="failCount" label="失败" align="center" width="70"></el-table-column>
          <el-table-column prop="createTime" label="导入时间" align="center" min-width="160"></el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- 导入发票弹窗 -->
    <SysDialog title="导入发票" :width="importDialog.width" :height="importDialog.height" :visible="importDialog.visible"
               @on-close="importOnClose" @on-confirm="doImport">
      <template v-slot:content>
        <el-form label-width="110px" size="default">
          <el-form-item label="年度：">
            <el-input-number v-model="importYear" :min="2000" :max="2100" controls-position="right"></el-input-number>
          </el-form-item>
          <el-form-item label="Excel文件：">
            <el-upload
                :auto-upload="false"
                :limit="1"
                :on-change="onFileChange"
                :on-remove="onFileRemove"
                accept=".xlsx,.xls"
                :file-list="fileList"
            >
              <el-button type="primary" size="small">选择文件</el-button>
            </el-upload>
            <div style="color: #909399; font-size: 12px; margin-top: 5px">
              提示：导入前请先在"表头配置"里配好对应年度的列映射
            </div>
          </el-form-item>
          <el-form-item v-if="importResult" label="导入结果：">
            <div>
              <el-tag type="success">成功 {{ importResult.successCount }} 条</el-tag>
              <el-tag type="danger" style="margin-left: 5px">失败 {{ importResult.failCount }} 条</el-tag>
              <div v-if="importResult.errors" style="color: #f56c6c; font-size: 12px; margin-top: 5px">
                {{ importResult.errors }}
              </div>
            </div>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>

    <!-- 关联归档弹窗 -->
    <SysDialog title="关联归档" :width="archiveDialog.width" :height="archiveDialog.height" :visible="archiveDialog.visible"
               @on-close="archiveOnClose" @on-confirm="archiveCommit">
      <template v-slot:content>
        <el-form :model="archiveModel" ref="archiveForm" label-width="110px" size="default">
          <el-form-item label="关联合同：">
            <el-select v-model="archiveModel.contractId" filterable style="width: 100%">
              <el-option v-for="item in contractOptions" :key="item.id" :value="item.id"
                         :label="item.contractNo + ' - ' + item.clientName"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="承办律师：">
            <el-select v-model="archiveModel.lawyerId" clearable style="width: 100%">
              <el-option v-for="item in lawyerOptions" :key="item.id" :value="item.id" :label="item.name"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="合同原件：">
            <el-upload :show-file-list="false" :http-request="uploadArchive">
              <el-button type="primary" size="small">上传合同原件</el-button>
            </el-upload>
            <span v-if="archiveModel.archiveUrl" style="margin-left: 10px">
              <el-link type="primary" :href="archiveModel.archiveUrl" target="_blank">查看已上传</el-link>
            </span>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>
  </el-main>
</template>

<script setup lang="ts">
import {onMounted, reactive, ref, watch} from "vue";
import SysDialog from "@/components/SysDialog.vue";
import {ElMessage} from "element-plus";
import useInstance from "@/hooks/useInstance";
import {userStore} from "@/stores/user";
import {deleteInvoiceApi, editInvoiceApi, getInvoiceListApi, importInvoiceApi} from "@/api/invoice/index.ts";
import {getImportLogListApi} from "@/api/invoiceImportLog/index.ts";
import {getContractListApi} from "@/api/contract/index.ts";
import {getListApi} from "@/api/lawyer/index.ts";
import {uploadImageApi} from "@/api/upload/index.ts";

const {global} = useInstance();
const store = userStore();
const activeTab = ref('list');

// ============ 发票列表 ============
const searchParm = reactive({
  invoiceNo: "",
  buyerName: "",
  isArchived: undefined as number | undefined,
  year: undefined as number | undefined,
  currentPage: 1,
  pageSize: 10,
  total: 0,
});

const tableList = ref<any[]>([]);
const getList = async () => {
  const res = await getInvoiceListApi(searchParm);
  if (res && res.code == 200) {
    tableList.value = res.data.records;
    searchParm.total = res.data.total;
  }
};

// 合同/律师名称映射
const contractNameMap = ref<Record<string, string>>({});
const contractOptions = ref<any[]>([]);
const lawyerOptions = ref<any[]>([]);
const lawyerNameMap = ref<Record<string, string>>({});

const loadOptions = async () => {
  const [contractRes, lawyerRes] = await Promise.all([
    getContractListApi({currentPage: 1, pageSize: 100}),
    getListApi({name: '', currentPage: 1, pageSize: 100}),
  ]);
  if (contractRes && contractRes.code == 200) {
    contractOptions.value = contractRes.data.records;
    const map: Record<string, string> = {};
    contractRes.data.records.forEach((item: any) => {
      map[item.id] = item.contractNo + ' - ' + item.clientName;
    });
    contractNameMap.value = map;
  }
  if (lawyerRes && lawyerRes.code == 200) {
    lawyerOptions.value = lawyerRes.data.records;
    const map: Record<string, string> = {};
    lawyerRes.data.records.forEach((item: any) => { map[item.id] = item.name; });
    lawyerNameMap.value = map;
  }
};

const searchBtn = () => { searchParm.currentPage = 1; getList(); };
const resetBtn = () => {
  searchParm.invoiceNo = "";
  searchParm.buyerName = "";
  searchParm.isArchived = undefined;
  searchParm.year = undefined;
  searchParm.currentPage = 1;
  getList();
};
const sizeChange = (size: number) => { searchParm.pageSize = size; getList(); };
const currentChange = (page: number) => { searchParm.currentPage = page; getList(); };

const deleteBtn = async (id: string | number) => {
  const confirm = await global.$myconfirm('确定删除该发票记录吗?');
  if (confirm) {
    const res = await deleteInvoiceApi(id);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getList();
    }
  }
};

// ============ 导入 ============
const importDialog = reactive({visible: false, width: 560, height: 320});
const importYear = ref<number | undefined>(undefined);
const importResult = ref<any>(null);
const fileList = ref<any[]>([]);
const selectedFile = ref<File | null>(null);

const importOnClose = () => {
  importDialog.visible = false;
  importResult.value = null;
  fileList.value = [];
  selectedFile.value = null;
};

const importBtn = () => {
  importYear.value = undefined;
  importResult.value = null;
  fileList.value = [];
  selectedFile.value = null;
  importDialog.visible = true;
};

// 选择文件时记录文件（auto-upload=false 所以不会立刻上传）
const onFileChange = (file: any) => {
  selectedFile.value = file.raw || null;
};

const onFileRemove = () => {
  selectedFile.value = null;
};

// 点"确定"才真正导入
const doImport = async () => {
  if (!importYear.value) {
    ElMessage.warning('请先选择年度');
    return;
  }
  if (!selectedFile.value) {
    ElMessage.warning('请先选择Excel文件');
    return;
  }
  const res = await importInvoiceApi(selectedFile.value, importYear.value, store.getUserId);
  if (res && res.code == 200) {
    importResult.value = res.data;
    ElMessage.success(res.msg);
    await getList();
    await getLogList();
  }
};

// ============ 导入记录 ============
const logList = ref<any[]>([]);
const getLogList = async () => {
  const res = await getImportLogListApi();
  if (res && res.code == 200) {
    logList.value = res.data;
  }
};
watch(activeTab, (val) => {
  if (val == 'log') getLogList();
});

// ============ 关联归档 ============
const archiveDialog = reactive({visible: false, width: 560, height: 330});
const archiveModel = reactive({id: '', contractId: '', lawyerId: '', archiveUrl: ''});
const archiveOnClose = () => { archiveDialog.visible = false; };

const archiveBtn = (row: any) => {
  Object.assign(archiveModel, {
    id: row.id,
    contractId: row.contractId || '',
    lawyerId: row.lawyerId || '',
    archiveUrl: row.archiveUrl || '',
  });
  archiveDialog.visible = true;
};

const uploadArchive = async (options: any) => {
  const res = await uploadImageApi(options.file);
  if (res && res.code == 200) {
    archiveModel.archiveUrl = res.data;
    ElMessage.success('合同原件上传成功');
  }
};

const archiveCommit = async () => {
  if (!archiveModel.contractId) {
    ElMessage.warning('请选择关联合同');
    return;
  }
  const res = await editInvoiceApi({
    id: archiveModel.id,
    contractId: archiveModel.contractId,
    lawyerId: archiveModel.lawyerId || undefined,
    archiveUrl: archiveModel.archiveUrl || undefined,
    isArchived: 1,
  });
  if (res && res.code == 200) {
    ElMessage.success(res.msg);
    archiveDialog.visible = false;
    await getList();
  }
};

onMounted(() => {
  getList();
  loadOptions();
});
</script>
