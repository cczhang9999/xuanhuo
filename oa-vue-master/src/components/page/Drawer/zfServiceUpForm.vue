<template>
  <!-- 服务器上线流程 -->
  <div class="drawer-body">
    <div class="button-header">
      <el-row :gutter="10">
        <el-col :span="12">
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
            @click="release"
            >发 布</el-button
          >

          <el-button
            v-if="!detail"
            size="small"
            type="primary"
            icon="el-icon-paperclip"
            @click="handleSaveDraft"
            >保存草稿
          </el-button>
        </el-col>
        <el-col :span="12">
          <div class="button-header-right">
            <el-button
              type="primary"
              size="small"
              icon="el-icon-download"
              @click="handleDownloadTemplate"
              >下载模板</el-button
            >
            <div class="upload-button">
              <el-button
                @click="uploadData"
                type="primary"
                size="small"
                :icon="uploadIcon"
              >
                {{ uploadText }}
              </el-button>
            </div>
            <el-button
              size="small"
              type="primary"
              icon="el-icon-circle-plus-outline"
              :disabled="btnStatus"
              @click="handleAddGroup"
              >手动添加</el-button
            >
          </div>
        </el-col>
      </el-row>
    </div>

    <div class="table-main">
      <el-row :gutter="10">
        <el-col :span="12">
          <div class="table-main-left">
            <div class="table-main-header-title">{{ header }}</div>
            <table class="table table-width">
              <tbody>
                <tr>
                  <td class="td"><span class="tag">*</span>流程标题</td>
                  <td colspan="3">
                    <el-input
                      placeholder="请输入流程标题"
                      v-model="title"
                      size="small"
                      suffix-icon="el-icon-edit"
                    >
                    </el-input>
                  </td>
                </tr>
                <tr>
                  <td class="td">
                    <span class="tag">*</span>{{ form.userName.name }}
                  </td>
                  <td>
                    <el-input
                      size="small"
                      :placeholder="'请输入' + form.userName.name"
                      v-model="form.userName.value"
                      disabled
                    >
                    </el-input>
                  </td>

                  <td class="td">
                    <span class="tag">*</span>{{ form.department.name }}
                  </td>
                  <td>
                    <el-select
                      v-model="form.department.value"
                      size="small"
                      class="select-width"
                      :placeholder="'请选择' + form.department.name"
                    >
                      <el-option
                        v-for="item in departmentOptions"
                        :key="item.value"
                        :label="item.label"
                        :value="item.value"
                      >
                      </el-option>
                    </el-select>
                  </td>
                </tr>

                <tr>
                  <td class="td">
                    <span class="tag">*</span>{{ form.project.name }}
                  </td>
                  <td>
                    <el-select
                      v-model="form.project.value"
                      size="small"
                      class="select-width"
                      :placeholder="'请选择' + form.project.name"
                    >
                      <el-option
                        v-for="item in projectOptions"
                        :key="item.value"
                        :label="item.label"
                        :value="item.value"
                      >
                      </el-option>
                    </el-select>
                  </td>

                  <td class="td">{{ form.ambience.name }}</td>
                  <td>
                    <el-select
                      v-model="form.ambience.value"
                      size="small"
                      class="select-width"
                      :placeholder="'请选择' + form.ambience.name"
                    >
                      <el-option
                        v-for="item in ambienceOptions"
                        :key="item.value"
                        :label="item.label"
                        :value="item.value"
                      >
                      </el-option>
                    </el-select>
                  </td>
                </tr>
                <tr class="tr common-start-fields-row">
                  <td class="td"><span class="tag">*</span>紧急度</td>
                  <td colspan="3">
                    <el-radio-group v-model="commonUrgency" size="small">
                      <el-radio label="高">高</el-radio>
                      <el-radio label="中">中</el-radio>
                      <el-radio label="低">低</el-radio>
                    </el-radio-group>
                  </td>
                </tr>
                <tr class="tr common-start-fields-row">
                  <td class="td"><span class="tag">*</span>期望时间</td>
                  <td colspan="3">
                    <el-radio-group v-model="expectTimeRadio" size="small" @change="onExpectTimeRadioChange">
                      <el-radio :label="1">按流程审批进行</el-radio>
                      <el-radio :label="2">
                        指定时间
                        <el-date-picker
                          type="datetime"
                          class="select-width expect-time-picker"
                          :disabled="expectTimeRadio === 1"
                          v-model="specifiedExpectTime"
                          size="small"
                          value-format="yyyy-MM-dd HH:mm:ss"
                          placeholder="选择指定时间"
                          :clearable="false"
                          :editable="false"
                          :picker-options="expireTimeOption"
                          @change="onSpecifiedExpectTimeChange"
                        />
                      </el-radio>
                    </el-radio-group>
                  </td>
                </tr>
                <tr class="tr">
                  <td class="td">预期完成时间</td>
                  <td colspan="3">
                    <el-date-picker
                      disabled
                      type="date"
                      size="small"
                      placeholder="接单人在审批环节填写"
                      class="select-width"
                      :clearable="false"
                      :editable="false"
                    />
                  </td>
                </tr>

                <tr>
                  <td class="td">{{ form.idcApprove.name }}</td>
                  <td colspan="3">
                    <el-switch
                      v-model="form.idcApprove.value"
                      active-text="是"
                      inactive-text="否"
                    >
                    </el-switch>
                  </td>
                </tr>
                <tr v-if="!form.idcApprove.value">
                  <td class="td"><span class="tag">*</span>安全组规则</td>
                  <td colspan="3">
                    <el-switch
                      v-model="isRules"
                      active-text="是"
                      inactive-text="否"
                    >
                    </el-switch>
                    <span style="color: red;">提示：默认放行堡垒机与zabbix</span>
                  </td>
                </tr>
                <tr v-if="!form.idcApprove.value">
                  <template v-if="!isRules">
                    <td class="td"><span class="tag">*</span>入站规则内容</td>
                    <td colspan="3">
                      <el-input v-model="form.rules.value" disabled> </el-input>
                    </td>
                  </template>
                  <template v-else>
                    <td class="td"><span class="tag">*</span>入站规则内容</td>
                    <td colspan="3">
                      <div
                        class="list-box"
                        v-for="(item, index) in dateList"
                        :key="index"
                      >
                        <el-input
                          style="margin: 5px"
                          v-model="item.ip"
                          placeholder="IP"
                        >
                        </el-input>
                        <el-input
                          style="margin: 5px"
                          v-model="item.port"
                          placeholder="端口"
                        >
                        </el-input>
                        <el-input
                          style="margin: 5px"
                          v-model="item.remark"
                          placeholder="备注"
                        >
                        </el-input>
                        <i
                          @click="addRow"
                          style="
                            font-size: 20px;
                            color: rgb(64, 158, 255);
                            cursor: pointer;
                            margin-right: 10px;
                          "
                          class="el-icon-circle-plus"
                        ></i>
                        <i
                          @click="deleteRow(index)"
                          v-if="dateList.length > 1"
                          style="
                            font-size: 20px;
                            color: rgb(245, 108, 108);
                            cursor: pointer;
                          "
                          class="el-icon-remove"
                        ></i>
                      </div>
                    </td>
                  </template>
                </tr>

                <tr>
                  <td class="td">
                    <span class="tag">*</span>{{ form.business.name }}
                  </td>
                  <td colspan="3">
                    <el-input
                      type="textarea"
                      :autosize="{ minRows: 2 }"
                      placeholder="请说明业务用途，如网络VPN、风控、TX-ZF..."
                      v-model="form.business.value"
                    >
                    </el-input>
                  </td>
                </tr>

                <tr>
                  <td class="td">{{ form.correlationApp.name }}</td>
                  <td colspan="3">
                    <el-input
                      type="textarea"
                      :autosize="{ minRows: 2 }"
                      :placeholder="'请输入' + form.correlationApp.name"
                      v-model="form.correlationApp.value"
                    >
                    </el-input>
                  </td>
                </tr>

                <!-- <tr>
                  <td class="td">
                    <span class="tag">*</span>{{ form.domainTagBelong.name }}
                  </td>
                  <td colspan="3">
                    <el-select
                      v-model="form.domainTagBelong.value"
                      size="small"
                      class="select-width"
                      :placeholder="'请选择' + form.domainTagBelong.name"
                    >
                      <el-option
                        v-for="item in domainTagBelongOptions"
                        :key="item.value"
                        :label="item.label"
                        :value="item.value"
                      >
                      </el-option>
                    </el-select>
                  </td>
                </tr> -->
                <tr>
                  <td class="td">{{ form.isdirect.name }}</td>
                  <td>
                    <!-- <el-select v-model="form.appConsumeType.value" size="small" class="select-width"
                  :placeholder="'请选择' + form.appConsumeType.name" disabled>
                  <el-option v-for="item in appConsumeTypeOptions" :key="item.value" :label="item.label"
                    :value="item.value">
                  </el-option>
                </el-select> -->
                    <el-switch
                      v-model="form.isdirect.value"
                      active-text="是"
                      inactive-text="否"
                    >
                    </el-switch>
                  </td>

                  <td class="td">
                    {{ form.isSupplyHealthCheckInterface.name }}
                  </td>
                  <td>
                    <el-switch
                      v-model="form.isSupplyHealthCheckInterface.value"
                      active-text="是"
                      inactive-text="否"
                    >
                    </el-switch>
                  </td>
                </tr>

                <tr>
                  <td class="td">{{ form.isApplyDomain.name }}</td>
                  <td>
                    <el-switch
                      v-model="form.isApplyDomain.value"
                      active-text="是"
                      inactive-text="否"
                    >
                    </el-switch>
                  </td>

                  <td class="td">{{ form.isNeedCertification.name }}</td>
                  <td>
                    <el-switch
                      v-model="form.isNeedCertification.value"
                      active-text="是"
                      inactive-text="否"
                    >
                    </el-switch>
                  </td>
                </tr>

                <tr>
                  <td class="td">{{ form.isSupportClusterDeploy.name }}</td>
                  <td>
                    <el-switch
                      v-model="form.isSupportClusterDeploy.value"
                      active-text="是"
                      inactive-text="否"
                    >
                    </el-switch>
                  </td>

                  <td class="td">{{ form.isTheSameConfAtCluster.name }}</td>
                  <td>
                    <el-switch
                      v-model="form.isTheSameConfAtCluster.value"
                      active-text="是"
                      inactive-text="否"
                    >
                    </el-switch>
                  </td>
                </tr>

                <tr>
                  <td class="td">{{ form.sourceRemark.name }}</td>
                  <td colspan="3">
                    <el-input
                      type="textarea"
                      :autosize="{ minRows: 2 }"
                      :placeholder="'请输入' + form.sourceRemark.name"
                      v-model="form.sourceRemark.value"
                    >
                    </el-input>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </el-col>

        <el-col :span="12">
          <div class="table-main-right" v-if="group.length > 0">
            <!-- 手动添加 -->
            <div v-if="!btnStatus" class="parent">
              <table
                class="table child tr-bg relative"
                v-for="(group, index) of group"
                :key="index"
              >
                <tbody>
                  <tr v-for="(info, key) of group" :key="key">
                    <td class="td">
                      <span class="tag" v-if="info.tag">*</span>{{ info.name }}
                    </td>
                    <td>
                      <div v-if="info.id == 'disk'">
                        <div
                          v-for="(disk, num) of info.disk"
                          :key="num"
                          class="disk-item flex"
                        >
                          <div class="disk-item-input">
                            <el-input
                              placeholder="请输入磁盘大小"
                              size="small"
                              v-model="disk.number"
                              oninput="value=value.replace(/[^\d]/g,'')"
                              class="input-with-select"
                            >
                              <el-select
                                v-model="disk.type"
                                slot="prepend"
                                placeholder="请选择"
                                class="input-with-1"
                              >
                                <el-option label="HDD" value="HDD"></el-option>
                                <el-option label="SSD" value="SSD"></el-option>
                              </el-select>
                              <el-select
                                v-model="disk.size"
                                slot="append"
                                placeholder="请选择"
                                class="input-with-2"
                              >
                                <el-option label="G" value="G"></el-option>
                                <el-option label="T" value="T"></el-option>
                              </el-select>
                            </el-input>
                          </div>
                          <div class="disk-item-button">
                            <el-tooltip
                              effect="dark"
                              content="添加一个硬盘"
                              placement="top"
                            >
                              <el-button
                                v-if="disk.add"
                                type="primary"
                                size="mini"
                                icon="el-icon-circle-plus-outline"
                                @click="handleAddDisk(index)"
                                circle
                              >
                              </el-button>
                            </el-tooltip>

                            <el-tooltip
                              effect="dark"
                              content="删除一个硬盘"
                              placement="top"
                            >
                              <el-button
                                v-if="disk.delete"
                                type="danger"
                                size="mini"
                                icon="el-icon-delete"
                                @click="handleDeleteDisk(index, num)"
                                circle
                              ></el-button>
                            </el-tooltip>
                          </div>
                        </div>
                      </div>

                      <el-tooltip
                        v-else-if="info.id == 'plateform'"
                        effect="dark"
                        content="如果列表内容不满足业务需求，可直接手动输入，然后回车选择输入的内容。"
                        placement="top"
                      >
                        <el-select
                          v-model="info.value"
                          size="small"
                          class="select-width"
                          :placeholder="'请选择' + info.name"
                          filterable
                          allow-create
                          default-first-option
                        >
                          <el-option
                            v-for="item in plateformOptions"
                            :key="item.value"
                            :label="item.label"
                            :value="item.value"
                          >
                          </el-option>
                        </el-select>
                      </el-tooltip>

                      <el-tooltip
                        v-else-if="info.id == 'area'"
                        effect="dark"
                        content="如果列表内容不满足业务需求，可直接手动输入，然后回车选择输入的内容。"
                        placement="top"
                      >
                        <el-select
                          v-model="info.value"
                          size="small"
                          class="select-width"
                          :placeholder="'请选择' + info.name"
                          filterable
                          allow-create
                          default-first-option
                        >
                          <el-option
                            v-for="item in areaOptions"
                            :key="item.value"
                            :label="item.label"
                            :value="item.value"
                          >
                          </el-option>
                        </el-select>
                      </el-tooltip>

                      <el-tooltip
                        v-else-if="info.id == 'system'"
                        effect="dark"
                        content="如果列表内容不满足业务需求，可直接手动输入，然后回车选择输入的内容。"
                        placement="top"
                      >
                        <el-select
                          v-model="info.value"
                          size="small"
                          class="select-width"
                          :placeholder="'请选择' + info.name"
                          filterable
                          allow-create
                          default-first-option
                        >
                          <el-option
                            v-for="item in systemOptions"
                            :key="item.value"
                            :label="item.label"
                            :value="item.value"
                          >
                          </el-option>
                        </el-select>
                      </el-tooltip>

                      <div v-else-if="info.id == 'CPU'">
                        <el-input
                          :placeholder="info.placeholder"
                          v-model="info.value"
                          size="small"
                          oninput="value=value.replace(/[^\d]/g,'')"
                        >
                          <template slot="append">核</template>
                        </el-input>
                      </div>

                      <el-input
                        v-else-if="info.id == 'ram'"
                        :placeholder="
                          info.placeholder
                            ? info.placeholder
                            : '请输入' + info.name
                        "
                        v-model="info.value"
                        size="small"
                        oninput="value=value.replace(/[^\d]/g,'')"
                      >
                        <template slot="append">GB</template>
                      </el-input>

                      <el-input
                        v-else-if="info.id == 'number'"
                        :placeholder="
                          info.placeholder
                            ? info.placeholder
                            : '请输入' + info.name
                        "
                        v-model="info.value"
                        size="small"
                        oninput="value=value.replace(/[^\d]/g,'')"
                      >
                        <template slot="append">台</template>
                      </el-input>

                      <el-input
                        v-else
                        :placeholder="
                          info.placeholder
                            ? info.placeholder
                            : '请输入' + info.name
                        "
                        v-model="info.value"
                        size="small"
                        suffix-icon="el-icon-edit"
                      >
                      </el-input>
                    </td>
                  </tr>
                  <el-tooltip effect="dark" content="删除此项" placement="top">
                    <div class="delete-icon" @click="handleDeleItem(index)">
                      <i class="el-icon-circle-close"></i>
                    </div>
                  </el-tooltip>
                </tbody>
              </table>
            </div>

            <!-- 批量导入 -->
            <div v-if="btnStatus" class="parent">
              <table
                class="table child tr-bg relative"
                v-for="(group, index) of group"
                :key="index"
              >
                <tbody>
                  <tr v-for="(info, key) of group" :key="key">
                    <td class="td">
                      <span class="tag" v-if="info.tag">*</span>{{ info.name }}
                    </td>
                    <td>
                      <el-tooltip
                        v-if="info.id == 'plateform'"
                        effect="dark"
                        content="如果列表内容不满足业务需求，可直接手动输入，然后回车选择输入的内容。"
                        placement="top"
                      >
                        <el-select
                          v-model="info.value"
                          size="small"
                          class="select-width"
                          :placeholder="'请选择' + info.name"
                          filterable
                          allow-create
                          default-first-option
                        >
                          <el-option
                            v-for="item in plateformOptions"
                            :key="item.value"
                            :label="item.label"
                            :value="item.value"
                          >
                          </el-option>
                        </el-select>
                      </el-tooltip>

                      <el-tooltip
                        v-else-if="info.id == 'area'"
                        effect="dark"
                        content="如果列表内容不满足业务需求，可直接手动输入，然后回车选择输入的内容。"
                        placement="top"
                      >
                        <el-select
                          v-model="info.value"
                          size="small"
                          class="select-width"
                          :placeholder="'请选择' + info.name"
                          filterable
                          allow-create
                          default-first-option
                        >
                          <el-option
                            v-for="item in areaOptions"
                            :key="item.value"
                            :label="item.label"
                            :value="item.value"
                          >
                          </el-option>
                        </el-select>
                      </el-tooltip>

                      <el-tooltip
                        v-else-if="info.id == 'system'"
                        effect="dark"
                        content="如果列表内容不满足业务需求，可直接手动输入，然后回车选择输入的内容。"
                        placement="top"
                      >
                        <el-select
                          v-model="info.value"
                          size="small"
                          class="select-width"
                          :placeholder="'请选择' + info.name"
                          filterable
                          allow-create
                          default-first-option
                        >
                          <el-option
                            v-for="item in systemOptions"
                            :key="item.value"
                            :label="item.label"
                            :value="item.value"
                          >
                          </el-option>
                        </el-select>
                      </el-tooltip>

                      <div v-else-if="info.id == 'CPU'">
                        <el-input
                          :placeholder="info.placeholder"
                          v-model="info.value"
                          size="small"
                          oninput="value=value.replace(/[^\d]/g,'')"
                        >
                          <template slot="append">核</template>
                        </el-input>
                      </div>

                      <el-input
                        v-else-if="info.id == 'ram'"
                        :placeholder="
                          info.placeholder
                            ? info.placeholder
                            : '请输入' + info.name
                        "
                        v-model="info.value"
                        size="small"
                        oninput="value=value.replace(/[^\d]/g,'')"
                      >
                        <template slot="append">GB</template>
                      </el-input>

                      <div v-else-if="info.id == 'disk'">
                        <el-input
                          placeholder="请输入磁盘大小"
                          v-model="info.value"
                          size="small"
                          suffix-icon="el-icon-edit"
                          oninput="value=value.replace(/[^A-Z0-9,/]/g,'')"
                        >
                        </el-input>
                      </div>

                      <el-input
                        v-else-if="info.id == 'number'"
                        :placeholder="
                          info.placeholder
                            ? info.placeholder
                            : '请输入' + info.name
                        "
                        v-model="info.value"
                        size="small"
                        oninput="value=value.replace(/[^\d]/g,'')"
                      >
                        <template slot="append">台</template>
                      </el-input>

                      <el-input
                        v-else
                        :placeholder="
                          info.placeholder
                            ? info.placeholder
                            : '请输入' + info.name
                        "
                        v-model="info.value"
                        size="small"
                        suffix-icon="el-icon-edit"
                      >
                      </el-input>
                    </td>
                  </tr>
                  <el-tooltip effect="dark" content="删除此项" placement="top">
                    <div class="delete-icon" @click="handleDeleItem(index)">
                      <i class="el-icon-circle-close"></i>
                    </div>
                  </el-tooltip>
                </tbody>
              </table>
            </div>
          </div>
        </el-col>
        <el-col
          :span="12"
          class="export_pane"
          v-if="isExport"
          :offset="group.length > 2 ? 12 : 0"
        >
          <div class="table-main-right">
            <div class="parent">
              <el-col :span="24">
                <el-form
                  size="small"
                  label-position="left"
                  class="demo-ruleForm"
                >
                  <el-form-item>
                    <el-input
                      :placeholder="'主机名/用途,IP要求,CPU,内存,磁盘,平台,台数,所在地区,操作系统,负载均衡器,备注\nzhuji01,192.1.1.1,512,8,HDD/22/T,阿里云,2,香港,Centos7.6,8080,JP\nzhuji02,192.1.1.1,512,8,SSD/22/G,香港机房,2,香港,Centos7.6,8080,JP\n\n\n一行一条，最多200行'"
                      type="textarea"
                      :rows="20"
                      v-model="textarea_csv"
                    >
                    </el-input>
                    <div>{{ stepone }}/200</div>
                  </el-form-item>
                  <el-form-item>
                    <el-row :gutter="20">
                      <el-col :span="3">
                        <!-- handleDeleItem -->
                        <el-tooltip
                          effect="dark"
                          content="关闭导入面板"
                          placement="top"
                        >
                          <el-button
                            plain
                            type="danger"
                            size="small"
                            @click="handleDeleItemisExport"
                            icon="el-icon-close"
                            >关闭</el-button
                          >
                        </el-tooltip>
                        <!-- <el-button type="primary" style="width:100%" @click="handleTemp" icon="el-icon-tickets">关闭</el-button> -->
                      </el-col>
                      <el-col :span="6">
                        <el-button
                          type="primary"
                          style="width: 100%"
                          @click="handleCsvText"
                          icon="el-icon-tickets"
                          >数据一键格式化</el-button
                        >
                      </el-col>
                      <el-col :span="4">
                        <el-button
                          type="primary"
                          style="width: 100%"
                          @click="handleTemp"
                          icon="el-icon-tickets"
                          >下载模板</el-button
                        >
                      </el-col>
                      <el-col :span="10">
                        <el-button
                          type="primary"
                          style="width: 100%"
                          @click="submitCsvText"
                          icon="el-icon-check"
                          >确认提交</el-button
                        >
                      </el-col>
                    </el-row>
                  </el-form-item>
                </el-form>
              </el-col>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
import { parseTime, uPfiterIpAdress } from "@/utils/validate";
import XLSX from "xlsx";
import commonStartFieldsMixin from "./commonStartFieldsMixin";
import { EXPECT_BY_PROCESS, isExpectByProcessValue } from "./commonProcessFields";

export default {
  mixins: [commonStartFieldsMixin],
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
      stepone: 0,
      textarea_csv: "",
      isExport: false,
      iTime: null,
      uploadText: "批量导入",
      uploadIcon: "el-icon-upload2",
      uploadLoading: false,
      expectTimeRadio: 1,
      specifiedExpectTime: "",
      expireTimeOption: {
        disabledDate(date) {
          return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
        },
      },

      projectOptions: [
        // {
        //   value: 'OUB',
        //   label: 'OUB'
        // }, {
        //   value: 'BW',
        //   label: 'BW'
        // }, {
        //   value: 'ZF',
        //   label: 'ZF'
        // }, {
        //   value: 'HOUTU',
        //   label: 'HOUTU'
        // }, {
        //   value: 'MIYOU',
        //   label: 'MIYOU'
        // }, {
        //   value: 'MIDOU',
        //   label: 'MIDOU'
        // }, {
        //   value: 'DOUQIU',
        //   label: 'DOUQIU'
        // }, {
        //   value: 'DJ',
        //   label: 'DJ'
        // }, {
        //   value: 'WANQD',
        //   label: 'WANQD'
        // }, {
        //   value: '中台',
        //   label: '中台'
        // }, {
        //   value: 'PAPA',
        //   label: 'PAPA'
        // }, {
        //   value: 'AICAO',
        //   label: 'AICAO'
        // }, {
        //   value: 'BMH',
        //   label: 'BMH'
        // }
      ],
      ambienceOptions: [
        {
          value: "测试",
          label: "测试",
        },
        {
          value: "预发",
          label: "预发",
        },
        {
          value: "生产",
          label: "生产",
        },
        {
          value: "公共",
          label: "公共",
        },
      ],
      domainTagBelongOptions: [
        {
          value: "ZF",
          label: "ZF",
        },
        {
          value: "DC",
          label: "DC",
        },
        {
          value: "BIB",
          label: "BIB",
        },
        {
          value: "CW",
          label: "CW",
        },
        {
          value: "chainup",
          label: "chainup",
        },
      ],
      appConsumeTypeOptions: [
        {
          value: "CPU",
          label: "CPU",
        },
        {
          value: "内存",
          label: "内存",
        },
        {
          value: "磁盘IO",
          label: "磁盘IO",
        },
        {
          value: "网络带宽",
          label: "网络带宽",
        },
      ],
      departmentOptions: [
        {
          value: "运维部",
          label: "运维部",
        },
        {
          value: "研发部",
          label: "研发部",
        },
        {
          value: "数据部",
          label: "数据部",
        },
        {
          value: "网络部",
          label: "网络部",
        },
        {
          value: "安全部",
          label: "安全部",
        },
      ],
      systemOptions: [
        {
          value: "CentOS 8.0",
          label: "CentOS 8.0",
        },
        {
          value: "CentOS 7.8",
          label: "CentOS 7.8",
        },
        {
          value: "CentOS 7.9",
          label: "CentOS 7.9",
        },
        {
          value: "CentOS 7.7",
          label: "CentOS 7.7",
        },
        {
          value: "CentOS 7.6",
          label: "CentOS 7.6",
        },
        {
          value: "CentOS 7.5",
          label: "CentOS 7.5",
        },
        {
          value: "CentOS 7.4",
          label: "CentOS 7.4",
        },
        {
          value: "Rocky 9.6",
          label: "Rocky 9.6",
        },
        {
          value: "Windows Server 2019",
          label: "Windows Server 2019",
        },
        {
          value: "Windows Server 2016",
          label: "Windows Server 2016",
        },
        {
          value: "Windows Server 2012",
          label: "Windows Server 2012",
        },
        {
          value: "Ubuntu 18.04",
          label: "Ubuntu 18.04",
        },
        {
          value: "Ubuntu 16.04",
          label: "Ubuntu 16.04",
        },
      ],
      title: "",
      disabled: false,
      form: {
        content: { id: "content", name: "机器配置", value: "", children: [] },
        // domainTagBelong: { id: "domainTagBelong", name: "域名项目", value: "" },
        applyTime: { id: "applyTime", name: "申请时间", value: "" },

        userName: { id: "userName", name: "申请人", value: this.getUserName() },

        department: { id: "department", name: "所在部门", value: "" },

        project: { id: "project", name: "所属项目", value: "" },

        ambience: { id: "ambience", name: "部署环境", value: "" },

        idcApprove: { id: "idcApprove", name: "是否机房服务器", value: false },
        rules: {
          id: "rules",
          name: "入站规则内容",
          value: "默认放行堡垒机与zabbix",
        },

        business: { id: "business", name: "所属业务", value: "" },

        correlationApp: { id: "correlationApp", name: "关联应用", value: "" },

        isdirect: { id: "isdirect", name: "应用部署", value: false },

        isSupplyHealthCheckInterface: {
          id: "isSupplyHealthCheckInterface",
          name: "检测接口",
          value: false,
        },

        isApplyDomain: { id: "isApplyDomain", name: "申请域名", value: false },

        isNeedCertification: {
          id: "isNeedCertification",
          name: "配置证书",
          value: false,
        },

        isSupportClusterDeploy: {
          id: "isSupportClusterDeploy",
          name: "集群部署",
          value: false,
        },

        isTheSameConfAtCluster: {
          id: "isTheSameConfAtCluster",
          name: "配置一致",
          value: false,
        },

        sourceRemark: { id: "sourceRemark", name: "其他需求", value: "" },
      },
      group: [],
      plateformOptions: [
        {
          value: "台湾机房",
          label: "台湾机房",
        },
        {
          value: "日本机房",
          label: "日本机房",
        },
        {
          // add 2024-04-08
          value: "香港机房",
          label: "香港机房",
        },
        {
          value: "小院机房",
          label: "小院机房",
        },
        {
          value: "阿里云",
          label: "阿里云",
        },
        {
          value: "谷歌云",
          label: "谷歌云",
        },
        {
          value: "微软云",
          label: "微软云",
        },
        {
          value: "华为云",
          label: "华为云",
        },
        {
          value: "腾讯云",
          label: "腾讯云",
        },
        {
          value: "亚马逊云",
          label: "亚马逊云",
        },
        {
          // add 2023-03-02
          value: "其他",
          label: "其他",
        },
      ],
      areaOptions: [
        {
          value: "香港",
          label: "香港",
        },
        {
          value: "台湾",
          label: "台湾",
        },
        {
          value: "深圳",
          label: "深圳",
        },
        {
          value: "日本",
          label: "日本",
        },
        {
          value: "新加坡",
          label: "新加坡",
        },
        {
          value: "菲律宾",
          label: "菲律宾",
        },
      ],
      activeNames: ["1", "2"],
      btnStatus: false,
      isRules: true,
      dateList: [
        {
          ip: "",
          port: "",
          remark: "",
        },
      ],
    };
  },
  computed: {},
  watch: {
    textarea_csv(value) {
      // let content = value.replace(/\n/g, ',')
      let content = value;
      content = content.split(/[\n]/).filter((d) => d);
      this.stepone = content.length;
    },
  },
  created() {
    let token = sessionStorage.getItem("token");
    this.Authorization = {
      Authorization: "bearer " + token,
    };
    /** 从草稿箱进入 */
    if (this.detail) {
      this.handleEditDraft(JSON.parse(this.detail));
    }
  },
  mounted() {
    this.initConfData();
    this.initExpectTimeFromCommon();
  }, // mounted

  methods: {
    initExpectTimeFromCommon() {
      const v = this.commonExpectDate || "";
      if (isExpectByProcessValue(v)) {
        this.expectTimeRadio = 1;
        this.specifiedExpectTime = "";
        this.commonExpectDate = EXPECT_BY_PROCESS;
        return;
      }
      this.expectTimeRadio = 2;
      this.specifiedExpectTime = v.length <= 10 ? `${v} 00:00:00` : v;
    },
    onExpectTimeRadioChange(val) {
      if (val === 1) {
        this.commonExpectDate = EXPECT_BY_PROCESS;
        return;
      }
      if (!this.specifiedExpectTime) {
        this.specifiedExpectTime = parseTime(new Date(), "{y}-{m}-{d} {h}:{i}:{s}");
      }
      this.commonExpectDate = this.specifiedExpectTime;
    },
    onSpecifiedExpectTimeChange(val) {
      this.commonExpectDate = val || "";
    },
    deleteRow(index) {
      this.dateList.splice(index, 1);
    },
    addRow() {
      this.dateList.push({
        ip: "",
        port: "",
        remark: "",
      });
    },
    /**
     * 下载模板
     */
    handleTemp() {
      let Header = [
        [
          "主机名/用途",
          "IP要求",
          "CPU",
          "内存",
          "磁盘",
          "平台",
          "台数",
          "所在地区",
          "操作系统",
          "负载均衡器",
          "备注",
        ],
      ];
      let exportArr = [
        [
          "zhuji01",
          "192.1.1.1",
          "512",
          "8",
          "HDD/22/T",
          "阿里云",
          "2",
          "香港",
          "Centos7.6",
          "8080",
          "JP",
        ],
        [
          "zhuji02",
          "192.1.1.1",
          "512",
          "8",
          "HDD/22/T",
          "阿里云",
          "2",
          "香港",
          "Centos7.6",
          "8080",
          "JP",
        ],
        [
          "zhuji03",
          "192.1.1.1",
          "512",
          "8",
          "HDD/22/T",
          "阿里云",
          "2",
          "香港",
          "Centos7.6",
          "8080",
          "JP",
        ],
        [],
        [],
        [],
        ["说明：\r一行一条，最多200行\r"],
      ];

      // 官方文档中的描述：converts an array of arrays of JS data to a worksheet.
      const headerWs = XLSX.utils.aoa_to_sheet(Header);
      const ws = XLSX.utils.sheet_add_json(headerWs, exportArr, {
        skipHeader: true,
        origin: "A2",
      });

      /* 新建空workbook，然后加入worksheet */
      const wb = XLSX.utils.book_new();

      // 可以自定义下载之后的sheetname
      XLSX.utils.book_append_sheet(wb, ws, "导入服务器模板");

      /* 生成xlsx文件 */
      XLSX.writeFile(wb, "导入服务器模板.xlsx");
    },
    /**
     * 提交数据到table中
     */
    submitCsvText() {
      if (!this.textarea_csv) {
        this.$message.warning("请输入导入的服务器");
        return;
      }
      this.handleCsvText();
      let list = [];
      let isOK = false;
      let fLine = true;
      const listX = this.textarea_csv.split("\n");
      console.log(listX,'11111111')
      listX.forEach((item) => {
        // if (fLine) {
        //   if (item.indexOf("主机名") !== -1) {
        //     // 存在 服务器 内容，认为是表头，直接到下一条
        //     return;
        //   }
        //   fLine = false;
        // }
        const itemData = item.split(",")
         
        if (itemData[1] && !uPfiterIpAdress(itemData[1]).flag) {
          isOK = true;
        }
        const param = [
          { id: "host", name: "主机名/用途", value: itemData[0] },

          {
            id: "ipClaim",
            name: "IP要求",
            value: itemData[1],
            placeholder: "请具体说明",
          },

          {
            id: "CPU",
            name: "CPU",
            value: itemData[2],
            placeholder: "请输入核心数",
            tag: true,
          },

          {
            id: "ram",
            name: "内存",
            value: itemData[3],
            placeholder: "请输入内存大小",
            tag: true,
          },

          {
            id: "disk",
            name: "磁盘",
            value: "",
            disk: [
              {
                number: itemData[4].split("/")[1],
                size: itemData[4].split("/")[2],
                type: itemData[4].split("/")[0],
                add: true,
                delete: false,
              },
            ],
            tag: true,
          },

          { id: "plateform", name: "平台", value: itemData[5], tag: true },
          { id: "number", name: "台数", value: itemData[6], tag: true },
          { id: "area", name: "所在地区", value: itemData[7] },
          { id: "system", name: "操作系统", value: itemData[8] },
          {
            id: "load",
            name: "负载均衡器",
            value: itemData[9],
            placeholder: "请输入监听端口",
          },
          { id: "other", name: "备注", value: itemData[10] },
        ];
        list.push(param);
      });
      if (isOK) {
        // this.$message.warning("导入列表第二项必须为IP");
        // return;
      }
      this.group = list;
    },
    /**
     * 格式化数据
     */
    handleCsvText() {
      // let content = this.textarea_csv.replace(/\n/g, ',')
      let content = this.textarea_csv;
      // content = content.replace(/\t/g, ",");
      content = content.split(/[\n]/).filter((d) => d);
      for (let i = 0; i < content.length; i++) {
        let cont = content[i];
        // cont = cont.trim();
        // if (cont.indexOf(" ") == -1) {
          // content[i] = cont.replace(/\s/g, ",");
        // }
      }

      this.textarea_csv = content.join("\n");
      this.stepone = content.length;
    },
    /**删除配置项 */
    handleDeleItemisExport() {
      this.textarea_csv = "";
      this.isExport = false;
    },
    uploadData() {
      this.isExport = true;
    },
    /**
     * 得到配置相关数据
     * 2022-05-18
     */
    initConfData() {
      // 采用服务器上线的流程名称
      this.$getConfCode("serverOnlineProcess", this, "projectOptions");
    }, // initConfData
    /** 回显草稿箱内容 */
    handleEditDraft(data) {
      let that = this;
      that.title = that.theTitle;
      data.forEach((item) => {
        if (item && item.id === "expectDate" && item.value) {
          that.commonExpectDate = item.value;
        }
        if (item.children && item.children.length != 0) {
          item.children.forEach(function (elem, index) {
            if (elem[4].disk) {
              that.btnStatus = false;
            } else {
              that.btnStatus = true;
            }
          });
        }

        for (let key in that.form) {
          if (that.form[key].id == item.id) {
            that.form[key].value = item.value;
            if (that.form[key].children && item.children) {
              that.group = item.children;
            }
          }
        }
      });
    },

    /** 获取账号名称 */
    getUserName() {
      let userData = JSON.parse(sessionStorage.getItem("user"));
      return userData.user.name;
    },

    /** 添加配置项 */
    handleAddGroup() {
      this.btnStatus = false;
      // this.isExport = false
      let item = [
        { id: "host", name: "主机名/用途", value: "" },
        { id: "ipClaim", name: "IP要求", value: "", placeholder: "请具体说明" },
        {
          id: "CPU",
          name: "CPU",
          value: "",
          placeholder: "请输入核心数",
          tag: true,
        },
        {
          id: "ram",
          name: "内存",
          value: "",
          placeholder: "请输入内存大小",
          tag: true,
        },
        {
          id: "disk",
          name: "磁盘",
          value: "",
          disk: [
            { number: "", size: "G", type: "HDD", add: true, delete: false },
          ],
          tag: true,
        },
        { id: "plateform", name: "平台", value: "阿里云", tag: true },
        { id: "number", name: "台数", value: "", tag: true },
        { id: "area", name: "所在地区", value: "香港" },
        { id: "system", name: "操作系统", value: "CentOS 7.9" },
        {
          id: "load",
          name: "负载均衡器",
          value: "",
          placeholder: "请输入监听端口",
        },
        { id: "other", name: "备注", value: "" },
      ];
      this.group.push(item);
    },

    /**删除配置项 */
    handleDeleItem(index) {
      this.group.splice(index, 1);
      // 恢复手动添加按钮使用
      if (this.group.length == 0) {
        this.btnStatus = false;
      }
    },

    /** 添加硬盘 */
    handleAddDisk(index) {
      let data = {
        number: "",
        size: "G",
        type: "HDD",
        add: false,
        delete: true,
      };
      this.group[index][4].disk.push(data);
    },

    /** 删除硬盘 */
    handleDeleteDisk(index, num) {
      this.group[index][4].disk.splice(num, 1);
    },

    /** 下载模板 */
    handleDownloadTemplate() {
      import("@/vendor/Export2Excel").then((excel) => {
        const tHeader = [
          "主机名/用途",
          "IP要求",
          "CPU",
          "内存",
          "磁盘",
          "平台",
          "台数",
          "所在地区",
          "操作系统",
          "负载均衡器",
          "备注",
        ];
        const data = [
          [
            "zhuji",
            "192.1.1.1",
            "6",
            "8",
            "512G/HDD,1T/HDD,512G/SSD",
            "阿里云",
            "2",
            "香港",
            "Centos7.6",
            "8080",
            "",
          ],
        ];
        excel.export_json_to_excel({
          header: tHeader,
          data,
          filename: "服务器上线列表",
          autoWidth: true,
          bookType: "xlsx",
        });
      });
    },

    /** 保存草稿 */
    handleSaveDraft() {
      let that = this;
      let contValue = [];
      that.form.content.children = that.group;
      for (let value in that.form) {
        contValue.push(that.form[value]);
      }
      let formData = new FormData();
      formData.append("title", that.title);
      formData.append("processDefinitionId", that.modelId);
      formData.append("formKey", that.formKey);
      formData.append("modelKey", that.modelKey);
      formData.append("userId", that.userId);
      formData.append("detail", JSON.stringify(contValue));
      that
        .$putFormData(that.baseURL + that.site.addDraftProcess, formData)
        .then((res) => {
          if (res.code == 0) {
            that.$message.success("保存草稿成功! 请稍后在草稿箱查看编辑。");
          } else {
            that.$message.error(res.msg);
          }
        })
        .catch((err) => {
          that.$message.error(err);
        });
    },

    /** 发布 */
    release() {
      let that = this;
      if (!that.title) {
        that.$message.warning("请输入流程标题");
        return;
      }
      if (!that.form.department.value) {
        that.$message.warning("请选择" + that.form.department.name);
        return;
      }
      if (!that.form.project.value) {
        that.$message.warning("请选择" + that.form.project.name);
        return;
      }
      if (!that.form.idcApprove.value) {
        if (that.isRules) {
          for (let index = 0; index < that.dateList.length; index++) {
            if (!that.dateList[index].ip)
              return this.$message.error("请输入IP");
            if (!that.dateList[index].port)
              return this.$message.error("请输入端口");
            if (!that.dateList[index].remark)
              return this.$message.error("请输入备注");
          }
        }
      }
      if (!that.form.business.value) {
        that.$message.warning("请说明业务用途，如网络VPN、风控、TX-ZF...");
        return;
      }
      if (that.expectTimeRadio === 2 && !that.specifiedExpectTime) {
        that.$message.warning("请选择指定时间");
        return;
      }
      that.commonExpectDate =
        that.expectTimeRadio === 1
          ? EXPECT_BY_PROCESS
          : that.specifiedExpectTime;
      // if (!that.form.domainTagBelong.value) {
      //   that.$message.warning("请选择" + that.form.domainTagBelong.name);
      //   return;
      // }
      // 处理机器配置字段
      if (!this.btnStatus) {
        that.group.map(function (item, index) {
          item.map((obj) => {
            if (obj.id == "disk") {
              obj.value = [];
              for (let i = 0; i < obj.disk.length; i++) {
                if (obj.disk[i].number != "") {
                  obj.value.push(
                    obj.disk[i].number +
                      obj.disk[i].size  +
                      "/" +
                      obj.disk[i].type
                  );
                }
              }
              obj.value = obj.value.join("\n");
            }
          });
        });
      }

      let valve = true;
      if (that.group.length != 0) {
        that.group.map(function (item, index) {
          for (let i = 0; i < item.length; i++) {
            // if (item[0].value == '') {
            //   setTimeout(() => {
            //     that.$message.warning('第' + (index + 1) + '列（用途）未填写');
            //   }, 500);
            //   valve = false;
            //   return;
            // }

            if (item[2].value == "") {
              setTimeout(() => {
                that.$message.warning("第" + (index + 1) + "列（CPU）未填写");
              }, 500);
              valve = false;
              return;
            } else if (/.*[^\d]+.*/.test(item[2].value)) {
              setTimeout(() => {
                that.$message.warning(
                  "第" + (index + 1) + "列（CPU）只允许输入数字"
                );
              }, 500);
              valve = false;
              return;
            }

            if (item[3].value == "") {
              setTimeout(() => {
                that.$message.warning("第" + (index + 1) + "列（内存）未填写");
              }, 500);
              valve = false;
              return;
            } else if (/.*[^\d]+.*/.test(item[3].value)) {
              setTimeout(() => {
                that.$message.warning(
                  "第" + (index + 1) + "列（内存）只允许输入数字"
                );
              }, 500);
              valve = false;
              return;
            }

            if (item[4].value == "") {
              setTimeout(() => {
                that.$message.warning("第" + (index + 1) + "列（磁盘）未填写");
              }, 500);
              valve = false;
              return;
            }

            if (item[5].value == "") {
              setTimeout(() => {
                that.$message.warning("第" + (index + 1) + "列（平台）未选择");
              }, 500);
              valve = false;
              return;
            }

            if (item[6].value == "") {
              setTimeout(() => {
                that.$message.warning("第" + (index + 1) + "列（台数）未填写");
              }, 500);
              valve = false;
              return;
            } else if (/.*[^\d]+.*/.test(item[6].value)) {
              setTimeout(() => {
                that.$message.warning(
                  "第" + (index + 1) + "列（台数）只允许输入数字"
                );
              }, 500);
              valve = false;
              return;
            }
          }
        });
      }

      if (!valve) return;

      that.form.content.children = that.group;

      that.form.applyTime.value = parseTime(
        new Date(),
        "{y}-{m}-{d} {h}:{i}:{s}"
      );

      let contValue = [{ status: "申请详情" }];
      let obj = JSON.parse(JSON.stringify(that.form));

      if (obj["idcApprove"].value) {
        delete obj["rules"];
      } else {
        if (this.isRules) {
          let arr = [];
          let str = "";
          this.dateList.forEach((item) => {
            str = `IP: ${item.ip}  端口: ${item.port}  备注: ${item.remark}`;
            arr.push(str);
          });
          obj["rules"].value = arr.join(",");
        }
      }

      for (let value in obj) {
        contValue.push(obj[value]);
      }
      that.disabled = true;
      that
        .$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
          detail: JSON.stringify([contValue]),
          keyWord: that.form.project.value, // 2022-05-18
          type: that.modelKey,
          userId: that.userId,
          title: that.title,
          // 草稿ID
          draftId: that.draftId,
        })
        .then((res) => {
          if (res.code == 0) {
            that.$message.success(res.msg);
            that.disabled = false;
            that.$emit("jump");
          } else {
            that.disabled = false;
            that.$message.error(res.msg);
          }
        })
        .catch((err) => {
          that.$message.error(err);
        });
    },

    /** 关闭窗口 */
    close() {
      this.$emit("refresh");
    },

    /** 单文件自动上传 */
    handleUpload() {
      let self = this;
      self.btnStatus = true;
      self.uploadLoading = true;
      self.uploadText = "导入中...";
      self.uploadIcon = "el-icon-loading";
      self.fileData = new FormData();
      self.$refs.upload.submit();
      let config = {
        headers: {
          "Content-Type": "multipart/form-data",
        },
      };
      self
        .$postUpload(
          self.baseURL + self.site.machineOnline,
          self.fileData,
          config
        )
        .then((res) => {
          self.uploadText = "批量导入";
          self.uploadIcon = "el-icon-upload2";
          self.uploadLoading = false;
          self.$refs["upload"].clearFiles();
          if (res.code == 0) {
            self.$message.success("导入成功");
            self.processingData(res.object);
          } else {
            self.btnStatus = false;
            self.$message.error(res.msg);
          }
        })
        .catch((e) => {
          self.$message.error("数据交互出现问题，请重试或调整文件后再试");
          self.uploadText = "批量导入";
          self.uploadIcon = "el-icon-upload2";
          self.uploadLoading = false;
          self.btnStatus = false;
          self.$refs["upload"].clearFiles();
        });
    },
    processingData(data) {
      this.group = [];
      data.forEach((item) => {
        item.host = item.host ? item.host.trim() : "";
        item.ipClaim = item.ipClaim ? item.ipClaim.trim() : "";
        item.plateform = item.plateform ? item.plateform.trim() : "";
        item.area = item.area ? item.area.trim() : "";
        item.system = item.system ? item.system.trim() : "";
        item.other = item.other ? item.other.trim() : "";
        this.group.push([
          { id: "host", name: "主机名/用途", value: item.host },
          {
            id: "ipClaim",
            name: "IP要求",
            value: item.ipClaim,
            placeholder: "请具体说明",
          },
          {
            id: "CPU",
            name: "CPU",
            value: item.CPU,
            placeholder: "请输入核心数",
            tag: true,
          },
          {
            id: "ram",
            name: "内存",
            value: item.ram,
            placeholder: "请输入内存大小",
            tag: true,
          },
          { id: "disk", name: "磁盘", value: item.disk, tag: true },
          { id: "plateform", name: "平台", value: item.plateform, tag: true },
          { id: "number", name: "台数", value: item.number, tag: true },
          { id: "area", name: "所在地区", value: item.area },
          { id: "system", name: "操作系统", value: item.system },
          {
            id: "load",
            name: "负载均衡器",
            value: item.load,
            placeholder: "请输入监听端口",
          },
          { id: "other", name: "备注", value: item.other },
        ]);
      });
      this.$refs["upload"].clearFiles();
    },
    uploadFile(file) {
      this.fileData.append("file", file.file);
    },
    handleUploadChang(file) {
      this.handleUpload();
    },
  },
};
</script>

<style lang="scss" scoped>
@import "./drawer.scss";
.publish-tip-banner {
  margin: 8px 0 12px;
}
.expect-time-picker {
  width: 220px;
  margin-left: 8px;
}
.expect-complete-hint {
  margin-top: 4px;
  color: #909399;
  font-size: 12px;
}

.disk-item {
  &-input {
    flex: 2;
    margin-right: 5px;
  }

  &-button {
    line-height: 32px;
  }
}

.disk-item + .disk-item {
  margin-top: 5px;
}

.delete-icon_isExport {
  top: auto;
  right: 1.4%;
}
.list-box {
  margin-bottom: 10px;
  display: flex;
  align-items: center;

  &:last-of-type {
    margin-bottom: 0;
  }
}
</style>
