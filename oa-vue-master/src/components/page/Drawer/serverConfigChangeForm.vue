<template>
  <div class="drawer-body">
    <el-row :gutter="10">
      <el-col :span="12">
        <div class="button-header">
          <el-button
            size="small"
            type="info"
            icon="el-icon-back"
            :disabled="disabled"
            @click="close"
            >返 回</el-button
          >
          <el-button
            size="small"
            type="primary"
            icon="el-icon-check"
            :disabled="disabled"
            :loading="disabled"
            @click="submitForm"
            >发 布</el-button
          >
        </div>
      </el-col>
      <el-col :span="12" v-if="ruleForm.info == '服务器配置调整'">
        <div class="button-header-right">
          <el-button
            type="primary"
            circle
            icon="el-icon-circle-plus-outline"
            @click="handleAdd"
            ></el-button
          >
        </div>
      </el-col>
    </el-row>

    <div class="table-main">
      <el-row :gutter="10">
        <el-col :span="12">
          <div class="table-main-left">
            <div class="table-main-header-title">{{ header }}</div>
            <table class="table table-width">
              <tbody>
                <tr>
                  <td class="td" style="width: 120px">
                    <span class="tag">*</span>流程标题
                  </td>
                  <td>
                    <el-input
                      placeholder="请输入标题"
                      v-model="ruleForm.title"
                    />
                  </td>
                </tr>
                <tr class="tr">
                  <td class="td" style="width: 120px">
                    <span class="tag">*</span>申请人
                  </td>
                  <td>
                    <el-input
                      disabled=""
                      placeholder="请输入申请人"
                      v-model="ruleForm.userName"
                    />
                  </td>
                </tr>
                <tr class="tr">
                  <td class="td" style="width: 120px">
                    <span class="tag">*</span>所属部门
                  </td>
                  <td>
                    <el-input
                      disabled=""
                      placeholder="请输入部门"
                      v-model="ruleForm.department"
                    />
                  </td>
                </tr>
                <tr class="tr">
                  <td class="td" style="width: 120px">
                    <span class="tag">*</span>业务需求
                  </td>
                  <td>
                    <el-select
                      style="width: 100%"
                      v-model="ruleForm.info"
                      placeholder="请选择业务需求"
                    >
                      <el-option label="服务器配置调整" value="服务器配置调整">
                      </el-option>
                      <el-option label="安全组规则更改" value="安全组规则更改">
                      </el-option>
                    </el-select>
                  </td>
                </tr>
                <tr class="tr">
                  <td class="td" style="width: 120px">
                    <span class="tag"></span>备注
                  </td>
                  <td>
                    <el-input
                      type="textarea"
                      :autosize="{ minRows: 4 }"
                      placeholder="请输入备注"
                      v-model="ruleForm.remark"
                    />
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="security-rules-panel" v-show="ruleForm.info == '安全组规则更改'">
            <div class="table-main-header-title"><span class="tag">*</span>入站规则内容</div>
            <div class="security-rules">
              <div class="section-label">变更方式</div>
              <el-radio-group v-model="mode" size="small">
                <el-radio-button label="single">单台 / 逐条</el-radio-button>
                <el-radio-button label="batch">批量（多台同规则）</el-radio-button>
              </el-radio-group>
              <div class="mode-tip">{{ mode === 'single' ? '每条规则各自指定主机，可多条。' : '粘贴多台服务器，以下规则统一应用到全部服务器。' }}</div>
              <div v-if="mode === 'batch'" class="batch-targets">
                <div class="section-label"><span class="required">*</span>目标服务器（每行：主机名 外网IP 内网IP；三项都要填）</div>
                <el-input class="server-input" :class="{ 'server-input-error': serverResult.invalid.length }" type="textarea" :rows="5" v-model="serverText" placeholder="server-01 203.0.113.10 10.0.0.1&#10;server-02 203.0.113.20 10.0.0.2" />
                <el-button size="small" @click="identifyServers">识别并去重</el-button>
                <span>已识别 {{ serverResult.servers.length }} 台服务器</span>
                <div v-if="serverResult.invalid.length" class="error server-error">请确认内网IP：第 {{ serverResult.invalid.join('、') }} 行缺少内网IP或IP格式不正确，补全后才能发布。</div>
                <div class="server-search">
                  <el-input v-model="serverSearchInput" size="small" clearable placeholder="输入主机名 / IP 过滤" @keyup.enter.native="searchServers" @clear="resetServerSearch" />
                  <el-button type="primary" size="small" icon="el-icon-search" @click="searchServers">搜索</el-button>
                  <el-button size="small" @click="resetServerSearch">重置</el-button>
                  <span class="server-search-count">显示 {{ filteredServers.length }} / {{ serverResult.servers.length }} 台</span>
                </div>
                <div class="server-preview" v-if="serverResult.servers.length">
                  <div v-for="(server, index) in filteredServers" :key="index">{{ server.host }} · {{ server.publicIp }} · {{ server.privateIp || '未填写内网IP' }}</div>
                  <div v-if="!filteredServers.length">暂无匹配的服务器</div>
                </div>
              </div>
              <div class="rules-toolbar">
                <span>入站规则 · 共 {{ rules.length }} 条规则</span>
                <div><el-button type="text" @click="expandAll(false)">全部折叠</el-button><el-button type="text" @click="expandAll(true)">全部展开</el-button></div>
              </div>
              <div class="rule-card" v-for="(rule, index) in rules" :key="index">
                <div class="rule-header">
                  <strong>规则 {{ index + 1 }}</strong>
                  <div class="rule-actions">
                    <el-button v-if="mode === 'single'" type="text" icon="el-icon-document-copy" @click="copyRule(index)">复制</el-button>
                    <el-button v-if="mode === 'single'" type="text" icon="el-icon-close" :disabled="rules.length === 1" @click="rules.splice(index, 1)">删除</el-button>
                    <el-button type="text" :icon="rule.expanded ? 'el-icon-arrow-up' : 'el-icon-arrow-down'" :aria-label="rule.expanded ? '折叠规则' : '展开规则'" @click="rule.expanded = !rule.expanded" />
                  </div>
                </div>
                <div class="rule-body" v-show="rule.expanded">
                  <template v-if="mode === 'single'">
                    <div class="section-label">目标主机（本条规则针对的服务器）</div>
                    <div class="host-fields">
                      <label><span class="required">*</span>服务器主机名<el-input v-model="rule.host" placeholder="服务器主机名" /></label>
                      <label><span class="required">*</span>服务器外网IP<el-input v-model="rule.publicIp" placeholder="外网IP" /></label>
                      <label><span class="required">*</span>服务器内网IP<el-input :class="{ 'field-input-error': rule.host.trim() && rule.publicIp.trim() && !rule.privateIp.trim() }" v-model="rule.privateIp" placeholder="内网IP" /><span v-if="rule.host.trim() && rule.publicIp.trim() && !rule.privateIp.trim()" class="error">请确认内网IP</span></label>
                    </div>
                  </template>
                  <div class="section-label">规则设置</div>
                  <div class="setting-fields">
                    <label><span class="required">*</span>规则操作<el-radio-group v-model="rule.operation" size="small"><el-radio-button label="新增" /><el-radio-button label="删除" /></el-radio-group></label>
                    <label><span class="required">*</span>方向<el-radio-group v-model="rule.direction" size="small"><el-radio-button label="入口" /><el-radio-button label="出口" /></el-radio-group></label>
                    <label><span class="required">*</span>策略<el-radio-group v-model="rule.policy" size="small"><el-radio-button label="放行" /><el-radio-button label="阻止" /></el-radio-group></label>
                    <label><span class="required">*</span>端口<el-input v-model="rule.port" placeholder="不限制端口填 ALL" @input="normalizePort(rule, $event)" /></label>
                  </div>
                  <div class="section-label">来源 IP / IP段</div>
                  <div class="source-input"><el-input type="textarea" :rows="3" v-model="rule.sourceText" placeholder="支持 IP 和 CIDR 网段，换行、逗号或空格分隔" /><el-button size="small" @click="identifySources(rule)">识别</el-button></div>
                  <div class="source-tags">已识别 {{ sources(rule).values.length - sources(rule).invalid.length }} 条：
                    <el-tag v-for="source in sources(rule).values" :key="source" :type="sources(rule).invalid.includes(source) ? 'danger' : source.includes('/') ? 'success' : 'info'" closable size="small" @close="removeSource(rule, source)">{{ source }}{{ source.includes('/') ? ' 网段' : '' }}</el-tag>
                  </div>
                  <div v-if="sources(rule).invalid.length" class="error">红色项不是有效的 IP / CIDR，请修正后提交。</div>
                  <div class="section-label">备注</div>
                  <el-input type="textarea" :rows="3" v-model="rule.remark" placeholder="规则备注，支持换行" />
                </div>
              </div>
              <div v-if="mode === 'single'" key="single-add-rule">
                <el-button class="add-rule" icon="el-icon-plus" @click="addRule">添加规则</el-button>
              </div>
              <div class="mode-tip">{{ impact }}</div>
            </div>
          </div>
          <div
            class="table-main-right"
            v-if="ruleForm.info == '服务器配置调整'"
          >
            <div v-for="(item, index) in ruleForm.rightList" :key="index">
              <table class="table child tr-bg relative">
                <tbody>
                  <tr v-for="(item1, index1) in item" :key="index1">
                    <td class="td">
                      <span class="tag" v-if="item1.tag">*</span
                      >{{ item1.name }}
                    </td>

                    <td v-if="item1.id == 'cpu'">
                      <el-input
                        placeholder="CPU"
                        v-model="item1.value"
                        size="small"
                      >
                        <template slot="append">核</template>
                      </el-input>
                    </td>

                    <td v-else-if="item1.id == 'memo'">
                      <el-input
                        placeholder="内存"
                        v-model="item1.value"
                        size="small"
                      >
                        <template slot="append">GB</template>
                      </el-input>
                    </td>
                    <td v-else>
                      <el-input
                        :placeholder="item1.name"
                        v-model="item1.value"
                        size="small"
                      >
                      </el-input>
                    </td>
                  </tr>

                  <div
                    v-if=""
                    class="delete-icon"
                    @click="handleDeleItem(index)"
                  >
                    <i class="el-icon-circle-close"></i>
                  </div>
                </tbody>
              </table>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
// 安全组规则默认值、IP 校验和批量解析。
function createRule() {
  return { host: '', publicIp: '', privateIp: '', operation: '新增', direction: '入口', policy: '放行', port: '', sourceText: '', remark: '', expanded: true };
}

function validIp(value) {
  if (value.includes(':')) {
    if (!/^[\da-f:]+$/i.test(value)) return false;
    const halves = value.split('::');
    if (halves.length > 2) return false;
    const groups = halves.reduce((all, half) => all.concat(half ? half.split(':') : []), []);
    return groups.every(group => /^[\da-f]{1,4}$/i.test(group)) &&
      (halves.length === 2 ? groups.length < 8 : groups.length === 8);
  }
  const parts = value.split('.');
  return parts.length === 4 && parts.every(part => /^(0|[1-9]\d{0,2})$/.test(part) && Number(part) <= 255);
}

function parseSources(text) {
  const values = [...new Set(text.trim().split(/[\s,，;；]+/).filter(Boolean))];
  const invalid = values.filter(value => {
    const parts = value.split('/');
    return parts.length > 2 || !validIp(parts[0]) || (parts.length === 2 &&
      (!/^\d+$/.test(parts[1]) || Number(parts[1]) > (parts[0].includes(':') ? 128 : 32)));
  });
  return { values, invalid };
}

function parseServers(text) {
  const servers = [], invalid = [], seen = new Set();
  text.split(/\r?\n/).forEach((line, index) => {
    if (!line.trim()) return;
    const fields = line.trim().split(/[\s,，]+/);
    const [host, publicIp, privateIp = ''] = fields;
    if (fields.length !== 3 || !validIp(publicIp) || !validIp(privateIp)) {
      invalid.push(index + 1);
      return;
    }
    const key = [host, publicIp, privateIp].join('|');
    if (!seen.has(key)) { seen.add(key); servers.push({ host, publicIp, privateIp }); }
  });
  return { servers, invalid };
}

export default {
  props: {
    reboot: Boolean,
    theTitle: String,
    modelKey: String,
    modelId: String,
    draftId: String,
    formKey: String,
    detail: String,
    userId: String,
    header: String,
  },
  data() {
    return {
      mode: 'single',
      rules: [createRule()],
      serverText: '',
      serverSearchInput: '',
      serverSearchKeyword: '',
      ruleForm: {
        title: "",
        userName: "",
        department: "运维部门",
        info: "服务器配置调整",
        rightList: [
          [
            {
              name: "主机名",
              id: "host",
              value: "",
              tag: true,
            },
            {
              name: "IP",
              id: "ip",
              value: "",
              tag: true,
            },
            {
              name: "CPU",
              id: "cpu",
              value: "",
            },
            {
              name: "内存",
              id: "memo",
              value: "",
            },
            {
              name: "数据盘",
              id: "numDisk",
              value: "",
            },
            {
              name: "系统盘",
              id: "sysDisk",
              value: "",
            },
          ],
        ],
        remark: "",
      },
      disabled: false,
    };
  },
  computed: {
    filteredServers() {
      const keyword = this.serverSearchKeyword;
      return this.serverResult.servers.filter(server =>
        [server.host, server.publicIp, server.privateIp].some(value => value.toLowerCase().includes(keyword))
      );
    },
    serverResult() { return parseServers(this.serverText); },
    impact() {
      if (this.mode === 'batch') return `影响面：${this.serverResult.servers.length} 台服务器 × ${this.rules.length} 条规则 = ${this.serverResult.servers.length * this.rules.length} 项变更`;
      const hosts = new Set(this.rules.filter(rule => rule.host && rule.publicIp).map(rule => rule.host + '|' + rule.publicIp));
      return `影响面：${hosts.size} 台服务器，${this.rules.length} 条逐条规则（各自应用到指定主机）`;
    },
  },
  created() {
    this.getUserInfo();
  },
  methods: {
    searchServers() {
      this.serverSearchKeyword = this.serverSearchInput.trim().toLowerCase();
    },
    resetServerSearch() {
      this.serverSearchInput = '';
      this.serverSearchKeyword = '';
    },
    sources(rule) { return parseSources(rule.sourceText); },
    addRule() {
      if (this.mode !== 'single') return;
      this.rules.push(createRule());
    },
    copyRule(index) { this.rules.splice(index + 1, 0, { ...this.rules[index], expanded: true }); },
    expandAll(expanded) { this.rules.forEach(rule => { rule.expanded = expanded; }); },
    removeSource(rule, source) { rule.sourceText = this.sources(rule).values.filter(value => value !== source).join('\n'); },
    identifySources(rule) {
      const result = this.sources(rule);
      if (result.invalid.length) return this.$message.error('存在无效 IP / CIDR，请检查红色项');
      rule.sourceText = result.values.join('\n');
    },
    identifyServers() {
      if (this.serverResult.invalid.length) return this.$message.error('请确认内网IP：服务器列表存在缺少内网IP或IP格式不正确的行');
      this.serverText = this.serverResult.servers.map(server => [server.host, server.publicIp, server.privateIp].filter(Boolean).join(' ')).join('\n');
    },
    normalizePort(rule, value) {
      const text = String(value || '').toUpperCase();
      const letters = text.replace(/[^A-Z]/g, '');
      if (!/\d/.test(text) && ['A', 'AL', 'ALL'].includes(letters)) {
        rule.port = letters;
        return;
      }
      rule.port = text.replace(/\D/g, '');
    },
    validateSecurityRules() {
      if (this.mode === 'batch' && this.serverResult.invalid.length) return '请确认内网IP：批量服务器列表存在缺少内网IP或IP格式不正确的行';
      if (this.mode === 'batch' && !this.serverResult.servers.length) return '请填写批量服务器列表';
      for (let index = 0; index < this.rules.length; index++) {
        const rule = this.rules[index], prefix = `规则 ${index + 1}：`;
        if (this.mode === 'single') {
          if (!rule.host) return prefix + '请填写服务器主机名';
          if (!validIp(rule.publicIp)) return prefix + '请填写有效的服务器外网IP';
          if (!validIp(rule.privateIp)) return prefix + '请填写有效的服务器内网IP';
        }
        const port = String(rule.port || '').trim();
        if (!port) return prefix + '请填写端口';
        if (!/^\d+$/.test(port) && port !== 'ALL') return prefix + '端口只能填写数字或大写 ALL';
        if (this.sources(rule).invalid.length) return prefix + '来源 IP / IP段格式不正确';
      }
      return '';
    },
    securityDetailFields() {
      const lines = this.rules.map((rule, index) => {
        const target = this.mode === 'batch'
          ? ['适用服务器：全部目标服务器']
          : [
            `服务器主机名：${rule.host}`,
            `服务器外网IP：${rule.publicIp}`,
            `服务器内网IP：${rule.privateIp || '未填写'}`,
          ];
        const sources = this.sources(rule).values;
        return [
          `【规则 ${index + 1}】`,
          ...target,
          '',
          `规则操作：${rule.operation}`,
          `方向：${rule.direction}`,
          `策略：${rule.policy}`,
          `端口：${rule.port}`,
          '',
          `来源 IP / IP段（${sources.length} 条）：`,
          sources.length ? sources.map(value => `  ${value}`).join('\n') : '  未填写',
          '',
          '规则备注：',
          rule.remark || '未填写',
        ].join('\n');
      });
      const fields = [{ id: 'changeMode', name: '变更方式', value: this.mode === 'single' ? '单台 / 逐条' : '批量（多台同规则）' }];
      if (this.mode === 'batch') fields.push({ id: 'targetServers', name: '目标服务器', tp: 'textarea', value: this.serverResult.servers.map(server => `${server.host}；外网IP: ${server.publicIp}；内网IP: ${server.privateIp || '未填写'}`).join('\n') });
      fields.push({ id: 'content', name: '入站规则内容', tp: 'textarea', value: lines.join('\n\n') });
      fields.push({ id: 'impact', name: '影响面', value: this.impact });
      return fields;
    },
    handleAdd() {
      this.ruleForm.rightList.push([
        {
          name: "主机名",
          id: "host",
          value: "",
          tag: true,
        },
        {
          name: "IP",
          id: "ip",
          value: "",
          tag: true,
        },
        {
          name: "CPU",
          id: "cpu",
          value: "",
        },
        {
          name: "内存",
          id: "memo",
          value: "",
        },
        {
          name: "数据盘",
          id: "numDisk",
          value: "",
        },
        {
          name: "系统盘",
          id: "sysDisk",
          value: "",
        },
      ]);
    },
    handleDeleItem(index) {
      this.ruleForm.rightList.splice(index, 1);
    },
    // 获取部门
    getUserInfo() {
      this.$get(this.baseURL + this.site.userGet + "/" + this.userId, {})
        .then((res) => {
          if (res.code == 0) {
            this.ruleForm.userName = res.object.name || "";
          }
        })
        .catch((err) => {
          this.$message.error(err);
        });
    },
    submitForm() {
      if (this.disabled) return;
      this.ruleForm.title = this.ruleForm.title.trim();
      if (!this.ruleForm.title) return this.$message.error("请输入流程标题");
      if (!this.ruleForm.info) return this.$message.error("请选择服务器信息");
      if (this.ruleForm.info == "安全组规则更改") {
        const error = this.validateSecurityRules();
        if (error) return this.$message.error(error);
      }
      if (this.ruleForm.info == "服务器配置调整") {
        for (let index = 0; index < this.ruleForm.rightList.length; index++) {
          if (!this.ruleForm.rightList[index][0].value)
            return this.$message.warning("第" + (index + 1) + "列主机名未填写");
          if (!this.ruleForm.rightList[index][1].value)
            return this.$message.warning("第" + (index + 1) + "列IP未填写");
         
          if (
            !this.ruleForm.rightList[index][2].value &&
            !this.ruleForm.rightList[index][3].value &&
            !this.ruleForm.rightList[index][4].value &&
            !this.ruleForm.rightList[index][5].value
          )
            return this.$message.warning("第" + (index + 1) + "列CPU/内存/数据盘/系统盘至少填写一个");
        }
      }
      let data = [];
      if (this.ruleForm.info == "服务器配置调整") {
        data = [
          { status: "申请详情" },
          { id: "userName", name: "申请人", value: this.ruleForm.userName },
          { id: "department", name: "部门", value: this.ruleForm.department },
          { id: "info", name: "业务需求", value: this.ruleForm.info },
          { id: "remark", name: "备注", value: this.ruleForm.remark },
          {
            id: "content",
            name: "内容",
            value: "",
            children: this.ruleForm.rightList,
          },
        ];
      }
      if (this.ruleForm.info == "安全组规则更改") {
        data = [
          { status: "申请详情" },
          { id: "userName", name: "申请人", value: this.ruleForm.userName },
          { id: "department", name: "部门", value: this.ruleForm.department },
          { id: "info", name: "业务需求", value: this.ruleForm.info },
          ...this.securityDetailFields(),
          { id: "remark", name: "备注", value: this.ruleForm.remark },
        ];
      }
      this.disabled = true;
      this.$post(this.baseURL + this.site.taskStart + "/" + this.modelId, {
        detail: JSON.stringify([data]),
        type: this.modelKey,
        userId: this.userId,
        title: this.ruleForm.title,
      })
        .then((res) => {
          if (res.code == 0) {
            this.$message.success(res.msg);
            this.disabled = false;
            this.$emit("jump");
          } else {
            this.disabled = false;
            this.$message.error(res.msg);
          }
        })
        .catch((err) => {
          this.disabled = false;
          this.$message.error(err);
        });
    },
    //返回
    close() {
      this.$emit("refresh");
    },
  },
};
</script>

<style lang="scss" scoped>
@import "./drawer.scss";

.list-box {
  margin-bottom: 10px;
  display: flex;
  align-items: center;

  &:last-of-type {
    margin-bottom: 0;
  }
}
.table-main-right {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
}
.security-rules-panel {
  padding: 10px;
  background: #fff;
}
.security-rules {
  padding: 8px;
  color: #606266;
.section-label { margin: 12px 0 8px; }
.mode-tip { margin: 16px 0; padding: 12px 16px; background: #eef8f7; border-left: 4px solid #20b2aa; }
.rules-toolbar, .rule-header { display: flex; align-items: center; justify-content: space-between; gap: 12px; }
.rule-card { margin-bottom: 16px; border: 1px solid #dfe5ed; border-radius: 6px; overflow: hidden; }
.rule-header { padding: 10px 16px; background: #f6f8fa; flex-wrap: wrap; }
.rule-actions { margin-left: auto; white-space: nowrap; }
.rule-body { padding: 4px 16px 16px; }
.host-fields, .setting-fields { display: grid; gap: 16px; grid-template-columns: repeat(3, minmax(0, 1fr)); }
.setting-fields { grid-template-columns: repeat(4, minmax(0, 1fr)); }
label > .el-input, label > .el-radio-group { display: block; margin-top: 8px; }
.required, .error { color: #f56c6c; }
.error { margin-top: 8px; }
.server-error { padding: 8px 10px; border: 1px solid #f56c6c; border-radius: 4px; background: #fef0f0; }
.server-input-error::v-deep .el-textarea__inner,
.field-input-error::v-deep .el-input__inner { border-color: #f56c6c; }
.source-input { display: flex; align-items: flex-start; gap: 12px; }
.source-tags { margin-top: 8px; }
.source-tags .el-tag { margin: 0 6px 6px 0; }
.add-rule { width: 100%; border-style: dashed; color: #20a89f; padding: 16px; }
.batch-targets { margin-bottom: 16px; padding: 16px; border: 1px solid #dfe5ed; border-radius: 6px; }
.batch-targets > .section-label { margin-top: 0; }
.batch-targets > .el-button { margin: 10px 12px 0 0; }
.server-search { display: flex; align-items: center; flex-wrap: wrap; gap: 8px; margin-top: 12px; }
.server-search > .el-input { flex: 1; min-width: 160px; }
.server-search > .el-button { margin-left: 0; }
.server-search-count { white-space: nowrap; }
.server-preview { max-height: 180px; overflow: auto; margin-top: 10px; line-height: 24px; }
@media (max-width: 700px) { .host-fields { grid-template-columns: 1fr; } }
}
</style>
