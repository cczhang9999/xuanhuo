<template>
  <!-- 购买域名/域名列表 -->
  <div id="sub_domain_ddtl">
    <div class="sub_domain_list">
      <el-row style=""><!-- 按钮部分 -->
        <el-col :span="8">
          <el-input v-model="temp.name__icontains" placeholder="搜索域名名称" @keyup.enter.native="changeDomainName"
                    @clear="changeDomainName" clearable>
            <label style="width:64px;font-weight:400;" slot="prepend">域名名称</label>
            <el-button slot="append" icon="el-icon-search" @click="changeDomainName"></el-button>
          </el-input>
        </el-col>
        <el-col :span="12">
        </el-col>
        <el-col :span="4" class="sub_domain_list_button">
          <el-popover
              placement="right"
              width="400"
              v-model="visiblepopover"
              trigger="click">
            <el-input
                type="textarea"
                :rows="10"
                placeholder="换行搜索多个域名"
                v-model="temp.search">
            </el-input>
            <el-button type="primary" size="mini" style="width: 100%;margin-top: 5px;" @click="batchSearch">搜索
            </el-button>
            <el-button slot="reference" type="primary" size="mini" plain style="margin-right: 7px;">批量搜索</el-button>
          </el-popover>

          <el-button type="primary" size="mini" plain @click="batchRelationTemplateBtn">批量关联模板</el-button>
        </el-col>
      </el-row>
      <el-table v-loading="loading.list" :data="list.datas" stripe border :header-cell-style="tableBgColor"
                size="medium" @selection-change="changeSelection"><!-- 数据表部分 -->
        <el-table-column type="selection" width="55" align="center"></el-table-column>
        <el-table-column prop="id" label="id" align="center">
        </el-table-column>
        <el-table-column prop="name" label="域名" align="center">
        </el-table-column>
        <el-table-column prop="callback" label="回调地址" align="center">
        </el-table-column>
        <el-table-column prop="template_name" label="关联配置模板名称" align="center">
          <template slot-scope="scope">
            <template>
              <el-tag size="mini">{{ scope.row.template_name }}</el-tag>
            </template>
          </template>
        </el-table-column>
        <el-table-column prop="created_at" label="创建时间" align="center">
        </el-table-column>
        <el-table-column prop="updated_at" label="更新时间" align="center"></el-table-column>
        <el-table-column prop="from_system" label="来源" align="center">
          <template slot-scope="scope">
            <template>
              <span v-if="scope.row.from_system==1">流程系统</span>
              <span v-else-if="scope.row.from_system==2">域名系统</span>
              <span v-else>域名系统</span>
            </template>
          </template>
        </el-table-column>
        <el-table-column prop="from_user" label="操作人" align="center">
        </el-table-column>
      </el-table>
      <div class="sub_domain_pagination">
        <el-pagination background @size-change="changePaginationSize" @current-change="changePaginationPage"
                       :page-sizes="pagination.pageSizes" :page-size="pagination.size" :current-page="pagination.page"
                       layout="total, sizes, prev, pager, next, jumper" :total="pagination.total">
        </el-pagination>
      </div>
    </div>
    <!-- 弹层相关 -->
    <template>
      <el-dialog title="批量关联模板" class="domain_dialog" :visible.sync="show.isBatchRelationTemplate">
        <el-form :model="temp" label-width="100px" :rules="rules" ref="templateForm">
          <el-form-item label="选择模板:" prop="template_id">
            <el-select v-model="temp.template_id" style="width: 100%" clearable>
              <el-option :label="item.name" :value="item.id" v-for="(item,index) in list.templateListDatas"
                         :key="item.id"></el-option>
            </el-select>
          </el-form-item>
        </el-form>
        <span slot="footer" class="dialog-footer">
          <div>
            <el-button @click="show.isBatchRelationTemplate = false">取 消</el-button>
            <el-button type="primary" @click="batchRelationTemplateOK ">确 定</el-button>
          </div>
        </span>
      </el-dialog>
    </template>
  </div>
</template>

<script>
// 页面样式及图片相关
import style from "@/styles/variables.scss";
import {getSocket} from '@/utils/webSocket'
// 动态图片
import svgs from './../svgs';
import CusSvg from "@/components/Svg";

// 子系统模块
import subReq,{subWS} from "./../subReqDomain"; // 通用请求模块

// import tempdata from "./../tempdata";

const pageName = '购买域名/域名列表';
const pagePath = 'buy/batch_buy_domain';

export default {
  name: 'BuyBatchbuydomain',
  menuName: pageName, // 用于功能页菜单显示控制
  menuPath: pagePath, // 用于功能页菜单显示控制
  components: {CusSvg},
  data() {
    return {
      pageName: pageName,
      visiblepopover: false,
      tableBgColor: { // 通用列表样式
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      temp: { // 对应sels的临时内容
        name__icontains: '', // 域名名称
        search: '', // 批量搜索
        template_id: '', // 选中的模板id
      },
      sels: { // TODO: 选项数据
        name__icontains: '',  // 域名名称
        search: '',  // 批量搜索处理后的数据
      },
      formData: {
        selections: [], // 表单勾选列表,id
      },
      pagination: { // 列表分页
        size: 10,
        page: 1,
        total: 0,
        pageSizes: ['10', '20', '50', '100', '500', '1000'],
      },
      list: { // 页面列表数据
        datas: [], // 主数据列表,
        templateListDatas: [], // 模板数据列表,
      },
      show: {
        isBatchRelationTemplate: false, // 批量备注操作
      },
      loading: {
        list: false,
      },
      rules: {
        template_id: [
          {
            required: true,
            message: "请选择模板",
            trigger: ["change", "blur"],
          },
        ],
      }
    };
  },
  created() {
    this.getDomains();
  }, // created
  methods: {
    /**
     * 批量关联模板按钮
     */
    batchRelationTemplateBtn() {
      if (this.formData.selections.length === 0) {
        this.$message.error("没有勾选数据,请在列表左侧重新勾选");
        return
      }
      this.show.isBatchRelationTemplate = true
      const params = {
        limit: 100000
      };
      const reqInfo = {
        pageName: this.pageName,
        urlName: 'get_buy_tem_list',
        own: this,
      };
      subReq(reqInfo, params).then((res, apiInfo) => {
        if (res.data && Array.isArray(res.data)) {
          this.list.templateListDatas = res.data
        } else {
          that.$message.error(`接口${apiInfo.desc}:返回出现问题...`);
        }
      }).catch((res) => {
        console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
      });
    },
    /**
     * 批量搜索
     */
    getRepeatNum(arr) {
      return arr.reduce(function (prev, next) {
        prev[next] = (prev[next] + 1) || 1;
        return prev;
      }, {});
    },
    /**
     * 搜索去重
     */
    promptDomainRepeat() {
      let strValue = this.temp.search.replace(/\n/g, ',');
      let domainGroup = strValue.split(',');
      let obj = this.getRepeatNum(domainGroup);
      let arr = [];
      for (let i in obj) {
        if (obj[i] > 1) {
          arr.push('域名[ ' + i + ' ]输入重复：' + obj[i] + '次');
        }
      }
      let newDatas = [];
      const h = this.$createElement;
      for (let i in arr) {
        newDatas.push(h('p', null, arr[i]));
      }
      // 有重复则提示
      if (arr.length > 0) {
        this.$notify({
          title: '重复域名已自动过滤',
          customClass: "messagetext",//自定义类名
          dangerouslyUseHTMLString: true,
          message: h('div', null, newDatas),
          type: 'warning',
          duration: 15000
        });
      }
    },
    /**
     * 关联模板确认
     */
    batchRelationTemplateOK() {
      const that = this
      this.$refs["templateForm"].validate((valid) => {
        if (valid) {
          const params = {
            template_id: this.temp.template_id,
            domains: this.formData.selections
          }
          const reqInfo = {
            pageName: this.pageName,
            urlName: 'ws_template_attach_domains',
            own: this,
          };
          const temName = this.list.templateListDatas.map(t=>{
            if (t.id===this.temp.template_id){
              return t.name
            }
          }).filter(n=>n!=null);
          // console.log("temName",temName)
          const paramsDesc = {
            temName: temName,
            domains: this.formData.selections,
          };
          subWS(reqInfo, params,paramsDesc,(req)=>{
            if(req.code==0){
              that.$message.info(req.msg)
              that.getDomains();
              that.show.isBatchRelationTemplate = false
            }else{
              that.$message.error(req.msg)
            }
          })
        }
      })
    },
    /**
     * 批量搜索按钮
     */
    batchSearch() {
      this.promptDomainRepeat()
      // 批量搜索域名去重
      const params = this.temp.search
      if (params.length === 0) {
        this.$notify({
          title: '请输入后搜索',
          customClass: "messagetext",//自定义类名
          type: 'warning',
          duration: 5000
        });
        return
      }
      let search = params.replace(/\n/g, ',')
      let arrData = search.split(',').map(e => e.trim()).filter(e => e != '')
      let tmpAd = this.testRepeat(arrData);
      if (tmpAd.length === 1) { // 为了python的当前问题处理 2022-03-25
        this.sels.search = tmpAd[0] + ',';
      } else {
        this.sels.search = tmpAd.join(',');
      }
      this.getDomains()
      // 还原操作
      this.temp.search = ""
      this.visiblepopover = false
    },
    /** 批量搜索域名重复去重 */
    testRepeat(arr) {
      let hash = [];
      for (let i = 0; i < arr.length; i++) {
        for (let j = i + 1; j < arr.length; j++) {
          if (arr[i] === arr[j]) {
            ++i;
          }
        }
        hash.push(arr[i]);
      }
      return hash;
    },
    /**
     * 变更域名名称
     */
    changeDomainName() {
      this.sels.name__icontains = this.temp.name__icontains.trim();
      this.sels.search = ""; // 单个搜索不能批量搜索
      this.pagination.page = 1 // 重置页数
      this.getDomains();
    }, // changeDomainName
    /**
     * 分页变更页数
     */
    changePaginationPage(page) {
      this.pagination.page = page;
      this.getDomains();
    }, // changePaginationPage
    /**
     * 分页变更页数据量
     */
    changePaginationSize(size) {
      this.pagination.size = size;
      this.pagination.page = 1 // 重置页数
      this.getDomains();
    }, // changePaginationSize
    /**
     *   得到域名列表
     */
    getDomains() {
      const params = {
        limit: this.pagination.size,
        page: this.pagination.page,
        name__icontains: this.sels.name__icontains,
        order_by: '-created_at',
        search: this.sels.search,
      };
      const reqInfo = {
        pageName: this.pageName,
        urlName: 'get_domain_list',
        own: this,
      };
      const that = this;
      subReq(reqInfo, params).then((res, apiInfo) => {
        let bakArr = [];
        if (res.data && Array.isArray(res.data)) {
          bakArr = res.data;
          if (res && res.count) {
            that.pagination.total = res.count;
          } else {
            that.pagination.total = 0;
          }
          that.list.datas = bakArr;
        } else {
          that.$message.error(`接口${apiInfo.desc}:返回出现问题...`);
        }
      }).catch((res) => {
        console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
      });
    }, // getDomains
    /**
     * 勾选控制
     */
    changeSelection(val) {
      let selIds = [];
      val.forEach((e) => {
        selIds.push(e.name);
      });
      this.formData.selections = selIds;
    },
  }, // methods
}
</script>

<style lang="scss" scoped>
#sub_domain_ddtl {
  width: 100%;
  height: 100%;

  .font-cyan {
    color: #13C2C2;
  }

  .el-row {
    margin: 8px 8px;
    width: calc(100% - 16px);
    overflow: hidden;

    .el-radio-button {
      margin: 0 6px;
      overflow: hidden;
      background: aliceblue !important;
      border: 0 !important;
    }

    .el-radio-button__inner, .el-checkbox-button__inner {
      background: aliceblue !important;
      border: 0 !important;
    }

    .is-active {
      .el-radio-button__inner {
        color: #00adb5 !important;
        border-bottom: 1px solid #00adb5 !important;
      }
    }

    .is-checked {
      .el-checkbox-button__inner {
        color: #00adb5 !important;
        // border-bottom: 1px solid #00adb5 !important;
        box-shadow: 0 0 0 0 !important;
      }
    }

    .el-input {
      margin: 0 4px;
      max-width: calc(100% - 8px);

      .el-button {
        padding: 10px !important;
      }
    }
  }

  .sub_domain_list {
    &_add {
      display: flex;
      align-items: center;
      justify-content: center;
      margin: 5px;

      .el-button {
        width: calc(100% - 16px);
      }
    }

    &_button {
      display: flex;
      justify-content: flex-end;
    }

    .el-row {
      padding: 0px 8px;
      width: calc(100% - 16px);
      display: flex;
      align-items: center;

      .el-col {

      }
    }

    .el-table {
      margin-left: 8px;
      margin-right: 8px;
      width: calc(100% - 16px);
    }

    .el-table__row {
      .col_svg {
        display: inline-block;
        margin-right: 4px;
        width: 16px;
        height: 16px;
        overflow: hidden;
        background-size: 100% 100%;
        background-position: 50% 50%;
      }
    }

    .sub_domain_pagination {
      margin-left: 8px;
      margin-right: 8px;
      width: calc(100% - 16px) !important;
    }
  }
}

.domain_dialog .el-dialog {
  width: 600px;
  display: flex;
  flex-direction: column;
  align-items: center; /*垂直居中*/
  justify-content: center; /*水平居中*/
  .el-dialog__header, .el-dialog__body, .el-dialog__footer {
    width: 100%;
  }

  .el-textarea {
    margin-top: 8px;
  }

  .el-dialog__title {
    margin-left: calc(50% - 36px);
  }
}

.messagetext {
  word-wrap: break-word;
  word-break: break-all;
}

.sub_domain_pagination {
  z-index: 9999;
}
</style>
