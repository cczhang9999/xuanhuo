<template>
  <div class="drawer" v-loading="loading" element-loading-text="加载中" element-loading-spinner="el-icon-loading">
    <div v-if="detailId == 'environment'" class="row-detail-seal position-r">
      <img v-if="detailName == '生产灰度'" src="../../../assets/img/PRODGAY.png" />
      <img v-else-if="detailName == '预发灰度'" src="../../../assets/img/UATGAY.png" />
      <img v-else-if="detailName == '生产环境' || detailName == '生产'" src="../../../assets/img/PRO.png" />
      <img v-else-if="detailName == '预发环境' || detailName == '预发'" src="../../../assets/img/UAT.png" />
      <img v-else-if="detailName == '压测环境' || detailName == '压测'" src="../../../assets/img/UAT02.png" />
    </div>

    <table class="row-detail" v-for="(elem, index) in reviewData" :key="index">
      <tbody>
        <template v-if="kItem.status">
          <tr class="row-detail-title" v-for="(kItem, index) in elem.detail" :key="index">
            <td colspan="2">
              <el-divider content-position="left">{{ kItem.status }}</el-divider>
            </td>
          </tr>
        </template>
        <tr v-else class="row-item" :class="[kItem.children ? 'children' : '']">
          <td v-if="kItem.status">{{ kItem.status }}</td>

          <td v-if="!kItem.status" class="row-item-title">{{ kItem.name }}</td>

          <td class="row-item-info" v-if="!kItem.children && kItem.id != 'upload' && kItem.type != 'upload'">
            <div v-if="typeof kItem.value == 'boolean'">
              <el-tag v-if="kItem.value" type="success" size="small">是</el-tag>
              <el-tag v-else type="danger" size="small">否</el-tag>
              <span v-if="kItem.addi" style="margin-left: 18px;"><!-- 是否存在附加信息 2021-12-08 -->
                {{kItem.addi}}
              </span>
            </div>
            <div v-else-if="kItem.label">{{kItem.label}}</div>
            <div v-else-if="kItem.other">{{kItem.other}}</div>
            <div v-else-if="kItem.password">******</div>
            <div v-else class="row-item-html" v-html="kItem.value"></div>
          </td>

          <td class="row-item-info" v-else-if="!kItem.children && kItem.id == 'upload' || kItem.type == 'upload'">
            <div class="single-file" v-if="!kItem.files">
              <el-tooltip effect="dark" content="点击下载" placement="right-end">
                <el-link @click="onDownloadfile(kItem.link, kItem.value)" type="success">{{ kItem.value }}
                </el-link>
              </el-tooltip>
            </div>

            <div class="multiple-files" v-else v-for="file in kItem.files">
              <el-tooltip effect="dark" content="点击下载" placement="right-end">
                <el-link @click="onDownloadfile(file.link, file.value)" type="success">{{ file.value }}
                </el-link>
              </el-tooltip>
            </div>
          </td>

          <td class="row-item-info" v-else>
            <table class="row-item-children" v-for="oneFloorItem in kItem.children">
              <tbody>
                <tr v-for="twoFloorItem in oneFloorItem">
                  <td class="row-item-children-name">{{twoFloorItem.name}}</td>
                  <td class="row-item-children-info">
                    <div v-if="typeof twoFloorItem.value == 'boolean'">
                      <el-tag v-if="twoFloorItem.value" type="success" size="mini">是</el-tag>
                      <el-tag v-else type="danger" size="mini">否</el-tag>
                      <span v-if="twoFloorItem.addi" style="margin-left: 18px;"><!-- 是否存在附加信息 2021-12-08 -->
                        {{twoFloorItem.addi}}
                      </span>
                    </div>
                    <div v-else-if="twoFloorItem.label">{{twoFloorItem.label}}</div>
                    <div v-else class="row-item-html" v-html="twoFloorItem.value"></div>
                    <!-- {{typeof twoFloorItem.value == "boolean" ? twoFloorItem.value ? "是" : "否" : twoFloorItem.value}} -->
                  </td>
                </tr>
              </tbody>
            </table>
          </td>
        </tr>

        <tr class="row-item" v-if="index != 0">
          <td class="row-item-title">审批人</td>
          <td class="row-item-info">
            <el-tag>{{ elem.userName }}</el-tag>
          </td>
        </tr>

        <tr class="row-item" v-else>
          <td class="row-item-title">申请人</td>
          <td class="row-item-info">
            <el-tag>{{ elem.userName }}</el-tag>
          </td>
        </tr>

        <tr class="row-item">
          <td class="row-item-title">操作时间</td>
          <td class="row-item-info">{{ elem.operateTime }}</td>
        </tr>
      </tbody>
    </table>

  </div>
</template>

<script>
export default {
  props: {
    data: Object,
  },

  data() {
    return {
      list: null,
      reviewData: null,
      loading: true,
      detailId: null,
      cycleId: null,
      cycleName: null,
      detailName: null
    };
  },

  watch: {
    data(value) {
      this.list = value;
      this.getData(this.list.id);
    }
  },

  created() {
    this.getData(this.data.id);
  },

  methods: {
    getData(id) {
      let that = this;
      that.loading = true;
      that.$get(that.baseURL + that.site.taskHistory + "/" + id).then((res) => {
        if (res.code == 0) {
          res.object.actLog.forEach((e) => {
            if (e.detail) {
              e.detail = JSON.parse(e.detail.replace(/\n/g,'\\\\n'));
              if (e.detail.forEach) { // 容错 add 2021-10-26
                e.detail.forEach(item => {
                  if (item.id == 'environment') {
                    this.detailId = item.id;
                    this.detailName = item.value;
                  }
                  if (item.id == 'projectCycle') {
                    this.cycleId = item.id;
                    this.cycleName = item.value;
                  }
                  if (item.value instanceof Array) {
                    if (item.value[0] && typeof(item.value[0]) === 'object') {
                      // 该种条件不处理 2021-11-20
                    } else {
                      item.value = item.value.join(",");
                    }
                  }
                  // if (item.value != undefined &&
                  //   item.value != null &&
                  //   item.value != NaN &&
                  //   item.value != '' &&
                  //   typeof item.value != 'boolean' &&
                  //   typeof item.value != "number") {
                  //   item.value = item.value.replace(/\n/g, "<br/>");
                  // }
                });
              } else { // add 2021-10-26
              }
            }
          });
          this.reviewData = res.object.actLog;
          that.loading = false;
        }
      });
    },

    onDownloadfile(link, name) {
      this.$getdown(this.baseURL + this.site.filedownload, {
        filePath: link,
      }).then((res) => {
        this.downloadCode(res, "application/vnd.ms-excel", name);
      });
    },
    downloadCode(data, type, name) {
      let filename = name;
      let blob = new Blob([data]);
      var eleLink = document.createElement("a");
      eleLink.download = filename;
      eleLink.style.display = "none";
      eleLink.href = window.URL.createObjectURL(blob);
      document.body.appendChild(eleLink);
      eleLink.click();
      document.body.removeChild(eleLink);
    },
  },
};
</script>

<style lang="scss" scoped>

</style>
